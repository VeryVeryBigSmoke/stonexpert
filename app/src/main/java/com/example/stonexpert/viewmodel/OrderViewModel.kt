package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.order.Order
import com.example.stonexpert.utilities.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
): ViewModel() {
    private val _order = MutableStateFlow<Resource<Order>>(Resource.Unspecified())
    val order = _order.asStateFlow()

    fun placeOrder(order: Order) {
        viewModelScope.launch {
            _order.emit(Resource.Loading())
        }
        val currentUser = auth.currentUser
        val orderWithUser = order.copy(
            userId = currentUser?.uid ?: "",
            userEmail = currentUser?.email ?: ""
        )
        firestore.runBatch { batch ->
            firestore.collection("user")
                .document(auth.uid!!)
                .collection("orders")
                .document()
                .set(orderWithUser)
            firestore.collection("orders").document().set(orderWithUser)
            firestore.collection("user").document(auth.uid!!).collection("cart").get()
                .addOnSuccessListener {
                    it.documents.forEach { doc ->
                        doc.reference.delete()
                    }
                }
        }.addOnSuccessListener {
            decreaseStockForOrderedProducts(orderWithUser)
            viewModelScope.launch {
                _order.emit(Resource.Success(orderWithUser))
            }
        }.addOnFailureListener {
            viewModelScope.launch {
                _order.emit(Resource.Error(it.message.toString()))
            }
        }
    }

    private fun decreaseStockForOrderedProducts(order: Order) {
        for (cartProduct in order.products) {
            val productId = cartProduct.product.id
            if (productId.isNotBlank() && productId != "0") {
                val orderedM3 = if (cartProduct.en > 0 && cartProduct.boy > 0 && cartProduct.kalinlik > 0) {
                    val volumeBD = BigDecimal.valueOf(cartProduct.en)
                        .multiply(BigDecimal.valueOf(cartProduct.boy))
                        .multiply(BigDecimal.valueOf(cartProduct.kalinlik))
                    volumeBD.multiply(BigDecimal.valueOf(cartProduct.quantity.toLong())).toDouble()
                } else {
                    cartProduct.quantity.toDouble()
                }

                firestore.collection("products").document(productId).get()
                    .addOnSuccessListener { doc ->
                        val currentStock = doc.getDouble("stockInM3") ?: cartProduct.product.stockInM3
                        val newStock = maxOf(0.0, currentStock - orderedM3)
                        val newStockRounded = BigDecimal.valueOf(newStock).setScale(2, RoundingMode.HALF_UP).toDouble()
                        doc.reference.update("stockInM3", newStockRounded)
                    }
            }
        }
    }
}
