package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.Category
import com.example.stonexpert.data.Product
import com.example.stonexpert.utilities.Resource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ürün kategorisi için
 * veritabanından süzülmüş ürün verilerini çeken ViewModel
 * 'MainCategoryViewmodel' sınıfındaki stok filtreleme mantığı
 */
class CategoryViewmodel(
    private val firestore: FirebaseFirestore,
    private val category: Category
): ViewModel() {
    private val _offerProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val offerProducts = _offerProducts.asStateFlow()

    private val _bestProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val bestProducts = _bestProducts.asStateFlow()

    private var allOfferProducts = listOf<Product>()
    private var allBestProducts = listOf<Product>()
    private var currentQuery = ""

    init {
        fetchOfferProducts()
        fetchBestProducts()
    }

    /**
     * Seçili kategoriye ait indirimli fırsat ürünlerini çeker
     * MainCategoryViewmodel.fetchBestDeals fonksiyonundaki gibi stok kontrolü
     */
    fun fetchOfferProducts() {
        viewModelScope.launch {
            _offerProducts.emit(Resource.Loading())
        }
        firestore.collection("products")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    viewModelScope.launch {
                        _offerProducts.emit(Resource.Error(error.message.toString()))
                    }
                    return@addSnapshotListener
                }
                if (value != null) {
                    val products = value.documents.mapNotNull { doc ->
                        val p = doc.toObject(Product::class.java)
                        val rawStock = doc.getDouble("stockInM3")
                        p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                    }.filter { it.stockInM3 >= 1.0 }
                    val categoryProducts = products.filter { p -> p.category.equals(category.category, ignoreCase = true) }
                    val offerProducts = categoryProducts.filter { p -> p.offerPercentage != null }
                    allOfferProducts = offerProducts
                    filterCategoryProducts(currentQuery)
                }
            }
    }

    /**
     * 'fetchOfferProducts' fonksiyonu ile aynı veri çekme adımlarını uygular; farkı sadece indirim şartı aramadan
     * ilgili kategorideki tüm aktif ürünleri döndürmesidir.
     */
    fun fetchBestProducts() {
        viewModelScope.launch {
            _bestProducts.emit(Resource.Loading())
        }
        firestore.collection("products")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    viewModelScope.launch {
                        _bestProducts.emit(Resource.Error(error.message.toString()))
                    }
                    return@addSnapshotListener
                }
                if (value != null) {
                    val allProducts = value.documents.mapNotNull { doc ->
                        val p = doc.toObject(Product::class.java)
                        val rawStock = doc.getDouble("stockInM3")
                        p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                    }.filter { it.stockInM3 >= 1.0 }
                    val categoryProducts = allProducts.filter { p -> p.category.equals(category.category, ignoreCase = true) }
                    allBestProducts = categoryProducts
                    filterCategoryProducts(currentQuery)
                }
            }
    }

    fun searchProducts(query: String) {
        currentQuery = query
        filterCategoryProducts(query)
    }

    private fun filterCategoryProducts(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _offerProducts.emit(Resource.Success(allOfferProducts))
                _bestProducts.emit(Resource.Success(allBestProducts))
            } else {
                val q = query.trim().lowercase()
                val filteredOffers = allOfferProducts.filter {
                    it.name.lowercase().contains(q) || (it.description?.lowercase()?.contains(q) == true)
                }
                val filteredBest = allBestProducts.filter {
                    it.name.lowercase().contains(q) || (it.description?.lowercase()?.contains(q) == true)
                }
                _offerProducts.emit(Resource.Success(filteredOffers))
                _bestProducts.emit(Resource.Success(filteredBest))
            }
        }
    }
}
