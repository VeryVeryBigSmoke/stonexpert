package com.example.stonexpert.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.stonexpert.data.User
import com.example.stonexpert.utilities.RegisterValidation
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.validateEmail
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@HiltViewModel
class UserAccountViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    application: Application
) : AndroidViewModel(application) {
    private val _user = MutableStateFlow<Resource<User>>(Resource.Unspecified())
    val user = _user.asStateFlow()

    private val _updateInfo = MutableStateFlow<Resource<User>>(Resource.Unspecified())
    val updateInfo = _updateInfo.asStateFlow()

    private val _resetPassword = MutableSharedFlow<Resource<String>>()
    val resetPassword = _resetPassword.asSharedFlow()

    private val _updateEmail = MutableSharedFlow<Resource<String>>()
    val updateEmail = _updateEmail.asSharedFlow()

    init {
        getUser()
    }

    fun getUser(){
        viewModelScope.launch{
            _user.emit(Resource.Loading())
        }
        firestore.collection("user").document(auth.uid!!).get()
            .addOnSuccessListener {
                val user = it.toObject(User::class.java)
                user?.let{ fetchedUser ->
                    viewModelScope.launch {
                        _user.emit(Resource.Success(fetchedUser))
                    }
                }
            }.addOnFailureListener{
                viewModelScope.launch {
                    _user.emit(Resource.Error(it.message.toString()))
                }
            }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _resetPassword.emit(Resource.Loading())
        }
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                viewModelScope.launch {
                    _resetPassword.emit(Resource.Success(email))
                }
            }
            .addOnFailureListener {
                viewModelScope.launch {
                    _resetPassword.emit(Resource.Error(it.message.toString()))
                }
            }
    }

    fun updateEmail(newEmail: String, password: String) {
        val user = auth.currentUser
        if (user == null || newEmail.isBlank() || password.isBlank()) {
            viewModelScope.launch {
                _updateEmail.emit(Resource.Error("E-posta ve şifre boş olamaz"))
            }
            return
        }
        val validation = validateEmail(newEmail)
        if (validation !is RegisterValidation.Success) {
            viewModelScope.launch {
                _updateEmail.emit(Resource.Error("Geçersiz e-posta formatı"))
            }
            return
        }

        viewModelScope.launch {
            _updateEmail.emit(Resource.Loading())
        }

        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(user.email!!, password)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.verifyBeforeUpdateEmail(newEmail)
                    .addOnSuccessListener {
                        firestore.collection("user").document(auth.uid!!)
                            .update("email", newEmail)
                            .addOnSuccessListener {
                                viewModelScope.launch {
                                    _updateEmail.emit(Resource.Success(newEmail))
                                }
                            }
                            .addOnFailureListener { e ->
                                viewModelScope.launch {
                                    _updateEmail.emit(Resource.Error(e.message.toString()))
                                }
                            }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch {
                            _updateEmail.emit(Resource.Error(e.message.toString()))
                        }
                    }
            }
            .addOnFailureListener { e ->
                viewModelScope.launch {
                    _updateEmail.emit(Resource.Error("Şifre doğrulama hatası: ${e.message}"))
                }
            }
    }

    fun updateUser(user: User, imageUri: Uri?) {
        val areInputsValid = validateEmail(user.email) is RegisterValidation.Success
                && user.firstName.trim().isNotEmpty()
                && user.lastName.trim().isNotEmpty()
        if (!areInputsValid) {
            viewModelScope.launch {
                _updateInfo.emit(Resource.Error("Alanları Kontrol Edin"))
            }
            return
        }
        viewModelScope.launch {
            _updateInfo.emit(Resource.Loading())
        }
        if (imageUri == null) {
            saveUserInformation(user, true)
        } else {
            saveUserInformationWithNewImage(user, imageUri)
        }
    }

    private fun saveUserInformationWithNewImage(user: User, imageUri: Uri) {
        viewModelScope.launch {
            try {
                val imageUrl = uploadImageToCloudinary(imageUri)
                saveUserInformation(user.copy(imagePath = imageUrl), false)
            } catch (e: Exception) {
                viewModelScope.launch {
                    _updateInfo.emit(Resource.Error(e.message.toString()))
                }
            }
        }
    }

    private suspend fun uploadImageToCloudinary(imageUri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(imageUri)
            .unsigned("stonex_pp")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String ?: ""
                    continuation.resume(url)
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception(error.description))
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }

    private fun saveUserInformation(user: User, shouldRetrieveOldImage: Boolean) {
        firestore.runTransaction { transaction ->
            val documentRef = firestore.collection("user").document(auth.uid!!)
            if (shouldRetrieveOldImage) {
                val currentUser = transaction.get(documentRef).toObject(User::class.java)
                val newUser = user.copy(imagePath = currentUser?.imagePath ?: "")
                transaction.set(documentRef, newUser)
            } else {
                transaction.set(documentRef, user)
            }
        }.addOnSuccessListener {
            viewModelScope.launch {
                _updateInfo.emit(Resource.Success(user))
            }
        }.addOnFailureListener {
            viewModelScope.launch {
                _updateInfo.emit(Resource.Error(it.message.toString()))
            }
        }
    }
}
