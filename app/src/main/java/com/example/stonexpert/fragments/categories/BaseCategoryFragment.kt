package com.example.stonexpert.fragments.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.BestProductAdapter
import com.example.stonexpert.databinding.FragmentBaseCategoryBinding
import com.example.stonexpert.utilities.showBottomNavigationView

open class BaseCategoryFragment: Fragment(R.layout.fragment_base_category) {
    private lateinit var binding: FragmentBaseCategoryBinding
    protected val offerAdapter: BestProductAdapter by lazy { BestProductAdapter() }
    protected val bestProducts : BestProductAdapter by lazy { BestProductAdapter() }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBaseCategoryBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupOfferRv()
        setupBestProductsRv()

        bestProducts.onClick = {
            val b = Bundle().apply { putParcelable("product", it) }
            findNavController().navigate(R.id.action_homeFragment_to_productDetailsFragment, b)
        }
        offerAdapter.onClick = {
            val b = Bundle().apply { putParcelable("product", it) }
            findNavController().navigate(R.id.action_homeFragment_to_productDetailsFragment, b)
        }


        binding.rvOffer.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                if (!recyclerView.canScrollHorizontally(1) && dx != 0) {
                    onOfferPagingRequest()
                }
            }
        })
        binding.nestedScrollBaseCategory.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener{
                v,_,scrollY,_,_ ->
            if (v.getChildAt(0).bottom <= v.height + scrollY){
                onBestProductsPagingRequest()
            }
        })
    }

    protected fun updateEmptyState(offersEmpty: Boolean, bestEmpty: Boolean) {
        if (offersEmpty && bestEmpty) {
            binding.tvEmptyCategory.visibility = View.VISIBLE
            binding.rvOffer.visibility = View.GONE
            binding.tvBestProducts.visibility = View.GONE
            binding.rvBestProducts.visibility = View.GONE
        } else {
            binding.tvEmptyCategory.visibility = View.GONE
            if (!offersEmpty) {
                binding.rvOffer.visibility = View.VISIBLE
            } else {
                binding.rvOffer.visibility = View.GONE
            }
            if (!bestEmpty) {
                binding.tvBestProducts.visibility = View.VISIBLE
                binding.rvBestProducts.visibility = View.VISIBLE
            } else {
                binding.tvBestProducts.visibility = View.GONE
                binding.rvBestProducts.visibility = View.GONE
            }
        }
    }

    open fun onOfferPagingRequest() {
        //todo
    }
    open fun onBestProductsPagingRequest() {
        //todo
    }
    private fun setupBestProductsRv() {
        binding.rvBestProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.VERTICAL, false)
            adapter = bestProducts
        }
    }
    private fun setupOfferRv() {
        binding.rvOffer.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = offerAdapter
        }
    }
    override fun onResume(){
        super.onResume()
        showBottomNavigationView()
    }

    protected fun showLoading() {
        binding.baseCategoryProgressBar.visibility = View.VISIBLE
    }

    protected fun hideLoading() {
        binding.baseCategoryProgressBar.visibility = View.GONE
    }
}
