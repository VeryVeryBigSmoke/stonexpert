package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.translateFirebaseError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
):
        ViewModel(){
            private val _login = MutableSharedFlow<Resource<String>>()
            val login = _login.asSharedFlow()
            private val _resetPassword = MutableSharedFlow<Resource<String>>()
            val resetPassword = _resetPassword.asSharedFlow()


            fun login (email: String, password: String){
                viewModelScope.launch {
                    _login.emit(Resource.Loading())
                }
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener { authResult ->
                        val uid = authResult.user?.uid
                        if (uid != null) {
                            firestore.collection("user").document(uid).get()
                                .addOnSuccessListener { document ->
                                    if (!document.exists()) {
                                        firebaseAuth.signOut()
                                        viewModelScope.launch {
                                            _login.emit(Resource.Error("PERMANENTLY_DELETED"))
                                        }
                                    } else {
                                        val isDeactivated = document.getBoolean("isDeactivated") ?: false
                                        if (isDeactivated) {
                                            firebaseAuth.signOut()
                                            viewModelScope.launch {
                                                _login.emit(Resource.Error("DEACTIVATED"))
                                            }
                                        } else {
                                            viewModelScope.launch {
                                                _login.emit(Resource.Success(uid))
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    firebaseAuth.signOut()
                                    viewModelScope.launch {
                                        _login.emit(Resource.Error("Hesap bilgileri okunamadı"))
                                    }
                                }
                        }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch {
                            _login.emit(Resource.Error(translateFirebaseError(e.message)))
                        }
                    }
            }

            fun reactivateAndLogin(email: String, password: String, code: String) {
                viewModelScope.launch {
                    _login.emit(Resource.Loading())
                }
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener { authResult ->
                        val uid = authResult.user?.uid
                        if (uid != null) {
                            firestore.collection("user").document(uid).get()
                                .addOnSuccessListener { document ->
                                    if (!document.exists()) {
                                        firebaseAuth.signOut()
                                        viewModelScope.launch {
                                            _login.emit(Resource.Error("PERMANENTLY_DELETED"))
                                        }
                                    } else {
                                        val savedCode = document.getString("deactivationCode") ?: ""
                                        if (savedCode.equals(code.trim(), ignoreCase = true)) {
                                            val updates = mapOf(
                                                "isDeactivated" to false,
                                                "deactivatedAt" to "",
                                                "deactivationCode" to ""
                                            )
                                            firestore.collection("user").document(uid)
                                                .update(updates)
                                                .addOnSuccessListener {
                                                    viewModelScope.launch {
                                                        _login.emit(Resource.Success(uid))
                                                    }
                                                }
                                                .addOnFailureListener { e ->
                                                    firebaseAuth.signOut()
                                                    viewModelScope.launch {
                                                        _login.emit(Resource.Error("Durum güncellenemedi: ${e.message}"))
                                                    }
                                                }
                                        } else {
                                            firebaseAuth.signOut()
                                            viewModelScope.launch {
                                                _login.emit(Resource.Error("Geçersiz kod. Hesabınız yeniden etkinleştirilemedi."))
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    firebaseAuth.signOut()
                                    viewModelScope.launch {
                                        _login.emit(Resource.Error("Hesap bilgileri okunamadı: ${e.message}"))
                                    }
                                }
                        }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch {
                            _login.emit(Resource.Error(translateFirebaseError(e.message)))
                        }
                    }
            }

            fun resetPassword(email: String){
                viewModelScope.launch {
                    _resetPassword.emit(Resource.Loading())
                }
                firebaseAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {
                        viewModelScope.launch {
                            _resetPassword.emit(Resource.Success(email))
                        }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch {
                            _resetPassword.emit(Resource.Error(translateFirebaseError(e.message)))
                        }
                    }
            }
}
