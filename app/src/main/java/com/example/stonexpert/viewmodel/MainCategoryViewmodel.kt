package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.Product
import com.example.stonexpert.utilities.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Ana sayfa (Home/MainCategory) ürün akışını, arama ve filtreleme işlevlerini yöneten ViewModel
 * Stok miktarı 1 altında olan ürünleri müşterilere göstermemek üzere otomatik olarak filtreler
 */
@HiltViewModel
class MainCategoryViewmodel @Inject constructor(
    private val firestore: FirebaseFirestore
): ViewModel() {
    private val _specialProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val specialProducts: StateFlow<Resource<List<Product>>> = _specialProducts.asStateFlow()
    private val _bestDealsProducts =
        MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val bestDealsProducts: StateFlow<Resource<List<Product>>> = _bestDealsProducts.asStateFlow()
    private val _bestProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Unspecified())
    val bestProducts: StateFlow<Resource<List<Product>>> = _bestProducts.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var allSpecialProducts = listOf<Product>()
    private var allBestDealsProducts = listOf<Product>()
    private var allBestProducts = listOf<Product>()

    init {
        fetchSpecialProducts()
        fetchBestDeals()
        fetchBestProducts()
    }

    /**
     * Special Products listesini Firestore veritabanından canlı olarak çeker
     * Stoğu 1 m veya üzerinde olan aktif ürünleri süzerek specialProducts akışına yayar
     */
    fun fetchSpecialProducts() {
        viewModelScope.launch {
            _specialProducts.emit(Resource.Loading())
        }
        firestore.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _specialProducts.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val specialProductsList = value.documents.mapNotNull { doc ->
                    val p = doc.toObject(Product::class.java)
                    val rawStock = doc.getDouble("stockInM3")
                    p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                }.filter { it.stockInM3 >= 1.0 }
                allSpecialProducts = specialProductsList
                filterProductsByCurrentQuery()
            }
        }
    }

    /**
     * fetchSpecialProducts mantığı
     * Ek olarak sadece indirim oranı tanımlanmış (offerPercentage != null) fırsat ürünlerini filtresine dahil eder
     */
    fun fetchBestDeals() {
        viewModelScope.launch {
            _bestDealsProducts.emit(Resource.Loading())
        }
        firestore.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _bestDealsProducts.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val products = value.documents.mapNotNull { doc ->
                    val p = doc.toObject(Product::class.java)
                    val rawStock = doc.getDouble("stockInM3")
                    p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                }.filter { it.stockInM3 >= 1.0 }
                val bestDealsProducts = products.filter { it.offerPercentage != null }
                allBestDealsProducts = bestDealsProducts
                filterProductsByCurrentQuery()
            }
        }
    }

    /**
     * fetchSpecialProducts fonksiyonuna benzer
     */
    fun fetchBestProducts() {
        viewModelScope.launch {
            _bestProducts.emit(Resource.Loading())
        }
        firestore.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                viewModelScope.launch {
                    _bestProducts.emit(Resource.Error(error.message.toString()))
                }
                return@addSnapshotListener
            }
            if (value != null) {
                val bestProducts = value.documents.mapNotNull { doc ->
                    val p = doc.toObject(Product::class.java)
                    val rawStock = doc.getDouble("stockInM3")
                    p?.copy(id = doc.id, stockInM3 = rawStock ?: 100.0)
                }.filter { it.stockInM3 >= 1.0 }
                allBestProducts = bestProducts
                filterProductsByCurrentQuery()
            }
        }
    }

    /**
     * Kullanıcının arama çubuğuna girdiği metne göre ürün adı ve açıklamasında canlı filtreleme yap
     */
    fun searchProducts(query: String) {
        _searchQuery.value = query
        filterProductsByCurrentQuery()
    }

    private fun filterProductsByCurrentQuery() {
        val query = _searchQuery.value
        viewModelScope.launch {
            if (query.isBlank()) {
                _specialProducts.emit(Resource.Success(allSpecialProducts))
                _bestDealsProducts.emit(Resource.Success(allBestDealsProducts))
                _bestProducts.emit(Resource.Success(allBestProducts))
            } else {
                val q = query.trim().lowercase()
                val filteredSpecial = allSpecialProducts.filter {
                    it.name.lowercase().contains(q) || (it.description?.lowercase()?.contains(q) == true)
                }
                val filteredDeals = allBestDealsProducts.filter {
                    it.name.lowercase().contains(q) || (it.description?.lowercase()?.contains(q) == true)
                }
                val filteredBest = allBestProducts.filter {
                    it.name.lowercase().contains(q) || (it.description?.lowercase()?.contains(q) == true)
                }
                _specialProducts.emit(Resource.Success(filteredSpecial))
                _bestDealsProducts.emit(Resource.Success(filteredDeals))
                _bestProducts.emit(Resource.Success(filteredBest))
            }
        }
    }
}
