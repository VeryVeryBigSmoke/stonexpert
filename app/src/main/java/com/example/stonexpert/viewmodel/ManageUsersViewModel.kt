package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.adapters.UserItem
import com.example.stonexpert.data.User
import com.example.stonexpert.utilities.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Admin paneli üzerinden kayıtlı kullanıcıları listeleme, kullanıcı bilgilerini güncelleme,
 * hesap dondurma/pasifleştirme ve kullanıcı silme işlemlerini yöneten ViewModel.
 */
@HiltViewModel
class ManageUsersViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _users = MutableStateFlow<Resource<List<UserItem>>>(Resource.Unspecified())
    val users: StateFlow<Resource<List<UserItem>>> = _users.asStateFlow()

    init {
        fetchAllUsers()
    }

    /**
     * Firestore user koleksiyonundaki tüm kullanıcı hesaplarını canlı olarak çek
     */
    fun fetchAllUsers() {
        viewModelScope.launch {
            _users.emit(Resource.Loading())
        }
        firestore.collection("user").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _users.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val userList = value.documents.mapNotNull { doc ->
                    val user = doc.toObject(User::class.java)
                    if (user != null) UserItem(doc.id, user) else null
                }
                viewModelScope.launch {
                    _users.emit(Resource.Success(userList))
                }
            }
        }
    }

    /**
     * Seçilen kullanıcının bilgilerini Firestore üzerinde güncelle
     */
    fun updateUser(userId: String, updatedUser: User, onResult: (Resource<Unit>) -> Unit) {
        firestore.collection("user").document(userId)
            .set(updatedUser)
            .addOnSuccessListener {
                onResult(Resource.Success(Unit))
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error(e.message.toString()))
            }
    }

    /**
     * Belirtilen IDye sahip kullanıcı belgesini veritabanından kalıcı olarak sil
     */
    fun deleteUser(userId: String, onResult: (Resource<Unit>) -> Unit) {
        firestore.collection("user").document(userId)
            .delete()
            .addOnSuccessListener {
                onResult(Resource.Success(Unit))
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error(e.message.toString()))
            }
    }
}
