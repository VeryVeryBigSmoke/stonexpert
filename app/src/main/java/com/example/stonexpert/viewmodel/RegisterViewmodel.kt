package com.example.stonexpert.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.User
import com.example.stonexpert.utilities.Constants.INTRODUCTION_KEY
import com.example.stonexpert.utilities.Constants.USER_COLLECTION
import com.example.stonexpert.utilities.RegisterFieldState
import com.example.stonexpert.utilities.RegisterValidation
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.translateFirebaseError
import com.example.stonexpert.utilities.validateEmail
import com.example.stonexpert.utilities.validatePassword
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewmodel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val sp: SharedPreferences
) : ViewModel() {
    private val _register = MutableStateFlow<Resource<User>>(Resource.Unspecified())
    val register: Flow<Resource<User>> = _register

    private val _validation = Channel<RegisterFieldState>()
    val validation = _validation.receiveAsFlow()

    fun createAccountWithEmailAndPassword(user: User, password: String) {
        if (checkValidation(user, password)) {
            _register.value = Resource.Loading()
            firebaseAuth.createUserWithEmailAndPassword(user.email, password)
                .addOnSuccessListener { authResult ->
                    authResult.user?.let {
                        saveUserInfo(it.uid, user, password)
                    }
                }
                .addOnFailureListener { e ->
                    val msg = e.message?.lowercase() ?: ""
                    if (msg.contains("already in use") || msg.contains("email-already-in-use")) {
                        db.collection(USER_COLLECTION)
                            .whereEqualTo("email", user.email)
                            .get()
                            .addOnSuccessListener { querySnapshot ->
                                if (querySnapshot.isEmpty) {
                                    _register.value = Resource.Error("PERMANENTLY_DELETED")
                                } else {
                                    firebaseAuth.signInWithEmailAndPassword(user.email, password)
                                        .addOnSuccessListener { signInResult ->
                                            val uid = signInResult.user?.uid
                                            if (uid != null) {
                                                saveUserInfo(uid, user, password)
                                            }
                                        }
                                        .addOnFailureListener {
                                            _register.value = Resource.Error("Bu e-posta adresi zaten kullanımda. Lütfen Giriş Yap ekranından giriş yapın.")
                                        }
                                }
                            }
                            .addOnFailureListener {
                                _register.value = Resource.Error("Bu e-posta adresi zaten kullanımda. Lütfen Giriş Yap ekranından giriş yapın.")
                            }
                    } else {
                        _register.value = Resource.Error(translateFirebaseError(e.message))
                    }
                }
        } else {
            val registerFieldState = RegisterFieldState(
                validateEmail(user.email),
                validatePassword(password),
            )
            viewModelScope.launch {
                _validation.send(registerFieldState)
            }
        }
    }

    private fun saveUserInfo(userUid: String, user: User, password: String) {
        sp.edit().putBoolean(INTRODUCTION_KEY, true).apply()
        db.collection(USER_COLLECTION).document(userUid).set(user)
            .addOnSuccessListener {
                if (firebaseAuth.currentUser == null) {
                    firebaseAuth.signInWithEmailAndPassword(user.email, password)
                        .addOnSuccessListener {
                            _register.value = Resource.Success(user)
                        }
                        .addOnFailureListener { e ->
                            _register.value = Resource.Error(translateFirebaseError(e.message))
                        }
                } else {
                    _register.value = Resource.Success(user)
                }
            }
            .addOnFailureListener { e ->
                _register.value = Resource.Error(e.message.toString())
            }
    }

    private fun checkValidation(user: User, password: String): Boolean {
        val emailValidation = validateEmail(user.email)
        val passwordValidation = validatePassword(password)
        return (emailValidation is RegisterValidation.Success) && (passwordValidation is RegisterValidation.Success)
    }
}
