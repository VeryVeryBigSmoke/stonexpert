package com.example.stonexpert.fragments.categories

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.stonexpert.data.Category
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.CategoryViewmodel
import com.example.stonexpert.viewmodel.factory.BaseCategoryViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

@AndroidEntryPoint
class MermerFragment: BaseCategoryFragment() {

    @Inject
    lateinit var firestore: FirebaseFirestore

    val viewModel by viewModels<CategoryViewmodel>{
        BaseCategoryViewModelFactory(firestore, Category.Mermer)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        var isOfferEmpty = true
        var isBestEmpty = true

        lifecycleScope.launchWhenStarted {
            viewModel.offerProducts.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }
                    is Resource.Success -> {
                        hideLoading()
                        isOfferEmpty = it.data.isNullOrEmpty()
                        offerAdapter.differ.submitList(it.data)
                        updateEmptyState(isOfferEmpty, isBestEmpty)
                    }
                    is Resource.Error -> {
                        hideLoading()
                        Snackbar.make(requireView(), it.message.toString(), Snackbar.LENGTH_LONG).show()
                    }
                    else -> Unit
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.bestProducts.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        showLoading()
                    }
                    is Resource.Success -> {
                        hideLoading()
                        isBestEmpty = it.data.isNullOrEmpty()
                        bestProducts.differ.submitList(it.data)
                        updateEmptyState(isOfferEmpty, isBestEmpty)
                    }
                    is Resource.Error -> {
                        hideLoading()
                        Snackbar.make(requireView(), it.message.toString(), Snackbar.LENGTH_LONG).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    override fun onBestProductsPagingRequest() {
        super.onBestProductsPagingRequest()
        viewModel.fetchBestProducts()
    }
}
