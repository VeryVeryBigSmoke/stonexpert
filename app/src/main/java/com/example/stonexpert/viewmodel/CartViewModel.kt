package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.CartProduct
import com.example.stonexpert.firebase.FirebaseCommon
import com.example.stonexpert.helper.getProductPrice
import com.example.stonexpert.utilities.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val firebaseCommon: FirebaseCommon
): ViewModel(){

    private val _cartProducts =
        MutableStateFlow<Resource<List<CartProduct>>>(Resource.Unspecified())
    val cartProducts = _cartProducts.asStateFlow()

    val productsPrice = cartProducts.map {
        when(it){
            is Resource.Success -> {
                calculatePrice(it.data!!)
            }
            else -> null
        }
    }
    private val _deleteDialog = MutableSharedFlow<CartProduct>()
    val deleteDialog = _deleteDialog.asSharedFlow()
    private var cartProductDocuments = emptyList<DocumentSnapshot>()

    fun deleteCartProduct(cartProduct: CartProduct) {
        val index = cartProducts.value.data?.indexOf(cartProduct)
        if (index != null && index != -1) {
            val documentId = cartProductDocuments[index].id
            firestore.collection("user").document(auth.uid!!).collection("cart").document(documentId).delete()
        }
    }

    fun clearCart() {
        viewModelScope.launch { _cartProducts.emit(Resource.Loading()) }
        firestore.collection("user").document(auth.uid!!).collection("cart").get()
            .addOnSuccessListener { querySnapshot ->
                val batch = firestore.batch()
                querySnapshot.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                batch.commit().addOnFailureListener { e ->
                    viewModelScope.launch { _cartProducts.emit(Resource.Error(e.message.toString())) }
                }
            }
            .addOnFailureListener { e ->
                viewModelScope.launch { _cartProducts.emit(Resource.Error(e.message.toString())) }
            }
    }

    private fun calculatePrice(data: List<CartProduct>): Float {
        var totalBD = BigDecimal.ZERO
        for (cartProduct in data) {
            val unitPrice = cartProduct.product.offerPercentage.getProductPrice(cartProduct.product.price)
            val unitPriceBD = BigDecimal.valueOf(unitPrice)
            val qtyBD = BigDecimal.valueOf(cartProduct.quantity.toLong())
            val itemTotalBD = unitPriceBD.multiply(qtyBD)
            totalBD = totalBD.add(itemTotalBD)
        }
        return totalBD.setScale(2, RoundingMode.HALF_UP).toFloat()
    }

    init {
        getCartProducts()
    }

    private fun getCartProducts(){
        viewModelScope.launch { _cartProducts.emit(Resource.Loading()) }
        firestore.collection("user").document(auth.uid!!).collection("cart")
            .addSnapshotListener{ value, error ->
                if(error != null || value == null){
                    viewModelScope.launch { _cartProducts.emit(Resource.Error(error?.message.toString())) }
                }else{
                    cartProductDocuments = value.documents
                    val cartProducts = value.toObjects(CartProduct::class.java)
                    viewModelScope.launch { _cartProducts.emit(Resource.Success(cartProducts)) }
                }
            }
    }

    fun changeQuantity(
        cartProduct: CartProduct,
        quantityChanging: FirebaseCommon.QuantityChanging
    ){
        val index = cartProducts.value.data?.indexOf(cartProduct)
        if(index != null && index != -1) {
            val documentId = cartProductDocuments[index].id
            when (quantityChanging) {
                FirebaseCommon.QuantityChanging.INCREASE -> {
                    viewModelScope.launch { _cartProducts.emit(Resource.Loading()) }
                    firebaseCommon.increaseQuantity(documentId) { _, e ->
                        if (e != null) {
                            viewModelScope.launch { _cartProducts.emit(Resource.Error(e.message.toString())) }
                        }
                    }
                }
                FirebaseCommon.QuantityChanging.DECREASE -> {
                    if (cartProduct.quantity == 1) {
                        viewModelScope.launch { _deleteDialog.emit(cartProduct) }
                        return
                    }
                    firebaseCommon.decreaseQuantity(documentId) { _, e ->
                        if (e != null) {
                            viewModelScope.launch { _cartProducts.emit(Resource.Error(e.message.toString())) }
                        }
                    }
                }
            }
        }
    }
}
