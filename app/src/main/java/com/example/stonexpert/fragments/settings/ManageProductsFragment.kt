package com.example.stonexpert.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.stonexpert.R
import com.example.stonexpert.adapters.ManageProductsViewPagerAdapter
import com.example.stonexpert.databinding.FragmentManageProductsBinding
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ManageProductsFragment : Fragment() {
    private lateinit var binding: FragmentManageProductsBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentManageProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageCloseManageProducts.setOnClickListener {
            findNavController().navigateUp()
        }

        val fragments = listOf(
            CurrentProductsFragment(),
            AddProductFragment()
        )

        val adapter = ManageProductsViewPagerAdapter(fragments, childFragmentManager, lifecycle)
        binding.viewPagerManageProducts.adapter = adapter

        TabLayoutMediator(binding.tabLayoutManageProducts, binding.viewPagerManageProducts) { tab, position ->
            when (position) {
                0 -> tab.text = "Mevcut Ürünler"
                1 -> tab.text = "Ürün Ekle"
            }
        }.attach()
    }
}
