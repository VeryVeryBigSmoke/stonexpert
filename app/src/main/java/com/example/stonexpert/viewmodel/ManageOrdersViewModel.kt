package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.order.Order
import com.example.stonexpert.utilities.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Admin paneli için sipariş listesini ve belge ID bilgilerini bir arada tutan veri class
 */
data class AdminOrderItem(
    val documentId: String,
    val order: Order
)

/**
 * Admin paneli üzerinden tüm müşteri siparişlerini görüntüleme ve
 * sipariş durumunu güncelleme işlemlerini yöneten ViewModel
 */
@HiltViewModel
class ManageOrdersViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _allOrders = MutableStateFlow<Resource<List<AdminOrderItem>>>(Resource.Unspecified())
    val allOrders: StateFlow<Resource<List<AdminOrderItem>>> = _allOrders.asStateFlow()

    init {
        fetchAllOrders()
    }

    /**
     * Firestore orders genel sipariş koleksiyonundan tüm siparişleri çeker
     */
    fun fetchAllOrders() {
        viewModelScope.launch {
            _allOrders.emit(Resource.Loading())
        }
        firestore.collection("orders").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _allOrders.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val orders = value.documents.mapNotNull { doc ->
                    val order = doc.toObject(Order::class.java)
                    if (order != null) AdminOrderItem(doc.id, order) else null
                }
                viewModelScope.launch {
                    _allOrders.emit(Resource.Success(orders))
                }
            }
        }
    }

    /**
     * Seçilen siparişin durumunu günceller
     * Hem genel orders koleksiyonunda hem de müşterinin kişisel "user/{userId}/orders" alt koleksiyonunda senkronize güncelleme yapar
     */
    fun updateOrderStatus(adminOrderItem: AdminOrderItem, newStatus: String, onResult: (Resource<Unit>) -> Unit) {
        val orderDocId = adminOrderItem.documentId
        val order = adminOrderItem.order

        firestore.collection("orders").document(orderDocId)
            .update("orderStatus", newStatus)
            .addOnSuccessListener {
                val updateTargetUserId = order.userId
                if (updateTargetUserId.isNotBlank()) {
                    updateUserOrderInFirestore(updateTargetUserId, order.orderId, newStatus, onResult)
                } else {
                    firestore.collection("user").get()
                        .addOnSuccessListener { usersSnapshot ->
                            var pendingUpdates = usersSnapshot.documents.size
                            if (pendingUpdates == 0) {
                                onResult(Resource.Success(Unit))
                                return@addOnSuccessListener
                            }
                            for (userDoc in usersSnapshot.documents) {
                                userDoc.reference.collection("orders")
                                    .whereEqualTo("orderId", order.orderId)
                                    .get()
                                    .addOnSuccessListener { querySnapshot ->
                                        for (doc in querySnapshot.documents) {
                                            doc.reference.update("orderStatus", newStatus)
                                        }
                                        pendingUpdates--
                                        if (pendingUpdates <= 0) {
                                            onResult(Resource.Success(Unit))
                                        }
                                    }
                                    .addOnFailureListener {
                                        pendingUpdates--
                                        if (pendingUpdates <= 0) {
                                            onResult(Resource.Success(Unit))
                                        }
                                    }
                            }
                        }
                        .addOnFailureListener {
                            onResult(Resource.Success(Unit))
                        }
                }
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error(e.message.toString()))
            }
    }

    /**
     * Müşterinin kendi user/{userId}/orders koleksiyonundaki sipariş durumunu güncelleyen yardımcı fonksiyon
     * updateOrderStatus içerisindeki veritabanı senkronizasyon adımı için çağrılır
     */
    private fun updateUserOrderInFirestore(userId: String, orderId: Long, newStatus: String, onResult: (Resource<Unit>) -> Unit) {
        firestore.collection("user").document(userId).collection("orders")
            .whereEqualTo("orderId", orderId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                for (doc in querySnapshot.documents) {
                    doc.reference.update("orderStatus", newStatus)
                }
                onResult(Resource.Success(Unit))
            }
            .addOnFailureListener {
                onResult(Resource.Success(Unit))
            }
    }
}
