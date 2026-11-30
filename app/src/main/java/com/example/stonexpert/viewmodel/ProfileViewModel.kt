package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.User
import com.example.stonexpert.utilities.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {
    private val _user = MutableStateFlow<Resource<User>>(Resource.Unspecified())
    val user = _user.asStateFlow()

    init {
        getUser()
    }

    fun getUser(){
        viewModelScope.launch {
            _user.emit(Resource.Loading())
        }
        firestore.collection("user").document(auth.uid!!)
            .addSnapshotListener { value, error ->
                if(error != null){
                    viewModelScope.launch {
                        _user.emit(Resource.Error(error.message.toString()))
                    }
                }
                else{
                    val user = value?.toObject(User::class.java)
                    user?.let {
                        viewModelScope.launch {
                            _user.emit(Resource.Success(user))
                        }
                    }
                }
            }
    }

    fun logout() {
        auth.signOut()
    }

    private fun generateDeactivationCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6).map { chars.random() }.joinToString("")
    }

    fun deactivateAccount(password: String, onResult: (Resource<String>) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (email == null) {
            onResult(Resource.Error("Kullanıcı e-postası bulunamadı"))
            return
        }
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                val code = generateDeactivationCode()
                val updates = mapOf(
                    "isDeactivated" to true,
                    "deactivatedAt" to dateFormat,
                    "deactivationCode" to code
                )
                firestore.collection("user").document(user.uid)
                    .update(updates)
                    .addOnSuccessListener {
                        auth.signOut()
                        onResult(Resource.Success(code))
                    }
                    .addOnFailureListener { e ->
                        onResult(Resource.Error(e.message.toString()))
                    }
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error("Şifre doğrulama hatası: ${e.message}"))
            }
    }

    fun deleteAccountPermanently(password: String, onResult: (Resource<Unit>) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email == null) {
            onResult(Resource.Error("Kullanıcı oturumu bulunamadı"))
            return
        }
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                firestore.collection("user").document(user.uid).delete()
                    .addOnSuccessListener {
                        user.delete()
                            .addOnSuccessListener {
                                auth.signOut()
                                onResult(Resource.Success(Unit))
                            }
                            .addOnFailureListener {
                                auth.signOut()
                                onResult(Resource.Success(Unit))
                            }
                    }
                    .addOnFailureListener { e ->
                        onResult(Resource.Error("Veritabanı silme hatası: ${e.message}"))
                    }
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error("Şifre doğrulama hatası: ${e.message}"))
            }
    }
}
