package com.example.stonexpert.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.stonexpert.data.Product
import com.example.stonexpert.utilities.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Admin paneli için ürün ekleme, güncelleme, silme ve Cloudinary görsel yükleme işlemlerini yöneten ViewModel
 */
@HiltViewModel
class ManageProductsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    application: Application
) : AndroidViewModel(application) {

    private val _products = MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val products: StateFlow<Resource<List<Product>>> = _products.asStateFlow()

    init {
        fetchAllProducts()
    }

    /**
     * Firestore products koleksiyonundaki tüm ürünleri addSnapshotListener ile çeker.
     * Eski ürünlerde varsayılan stok değerini 100 m olarak eşler
     */
    fun fetchAllProducts() {
        viewModelScope.launch {
            _products.emit(Resource.Loading())
        }
        firestore.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _products.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val productList = value.documents.mapNotNull { doc ->
                    val p = doc.toObject(Product::class.java)
                    val rawStock = doc.getDouble("stockInM3")
                    p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                }
                viewModelScope.launch {
                    _products.emit(Resource.Success(productList))
                }
            }
        }
    }

    /**
     * Yeni bir ürünü veritabanına ekler.
     * Seçilen görselleri önce Cloudinary servisine yükler, oluşturulan URL'ler ile ürünü Firestore'a kaydeder
     */
    fun addProduct(
        name: String,
        category: String,
        price: Double,
        stockInM3: Double,
        description: String,
        offerPercentage: Float?,
        imageUris: List<Uri>,
        onResult: (Resource<Product>) -> Unit
    ) {
        if (name.isBlank() || category.isBlank() || price <= 0) {
            onResult(Resource.Error("Lütfen gerekli alanları doldurun"))
            return
        }

        viewModelScope.launch {
            onResult(Resource.Loading())
            try {
                val uploadedUrls = mutableListOf<String>()
                for (uri in imageUris) {
                    val url = uploadImageToCloudinary(uri)
                    if (url.isNotBlank()) {
                        uploadedUrls.add(url)
                    }
                }
                val productId = UUID.randomUUID().toString()
                val newProduct = Product(
                    id = productId,
                    name = name,
                    category = category,
                    price = price,
                    offerPercentage = offerPercentage,
                    description = description,
                    images = uploadedUrls,
                    stockInM3 = stockInM3
                )
                firestore.collection("products").document(productId).set(newProduct)
                    .addOnSuccessListener {
                        onResult(Resource.Success(newProduct))
                    }
                    .addOnFailureListener { e ->
                        onResult(Resource.Error(e.message.toString()))
                    }
            } catch (e: Exception) {
                onResult(Resource.Error("Görsel yükleme hatası: ${e.message}"))
            }
        }
    }

    /**
     * Mevcut bir ürünün bilgilerini günceller
     * addProduct fonksiyonuna benzer şekilde çalışır
     */
    fun updateProduct(
        productId: String,
        updatedProduct: Product,
        newImageUris: List<Uri>,
        onResult: (Resource<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(Resource.Loading())
            try {
                val uploadedUrls = mutableListOf<String>()
                for (uri in newImageUris) {
                    val url = uploadImageToCloudinary(uri)
                    if (url.isNotBlank()) {
                        uploadedUrls.add(url)
                    }
                }
                val finalImages = updatedProduct.images + uploadedUrls
                val finalProduct = updatedProduct.copy(images = finalImages)

                firestore.collection("products").document(productId).set(finalProduct)
                    .addOnSuccessListener {
                        onResult(Resource.Success(Unit))
                    }
                    .addOnFailureListener { e ->
                        onResult(Resource.Error(e.message.toString()))
                    }
            } catch (e: Exception) {
                onResult(Resource.Error("Görsel yükleme hatası: ${e.message}"))
            }
        }
    }

    /**
     * Belirtilen IDye sahip ürünü Firestore products koleksiyonundan kalıcı olarak siler
     */
    fun deleteProduct(productId: String, onResult: (Resource<Unit>) -> Unit) {
        firestore.collection("products").document(productId).delete()
            .addOnSuccessListener {
                onResult(Resource.Success(Unit))
            }
            .addOnFailureListener { e ->
                onResult(Resource.Error(e.message.toString()))
            }
    }

    /**
     * Yerel cihazdan seçilen bir görsel Uri'sini Cloudinary bulut servisine yükleyip güvenli erişim URL'sini döndürür
     */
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
}
