package com.example.stonexpert.fragments.shopping

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.stonexpert.R
import com.example.stonexpert.adapters.HomeViewpagerAdapter
import com.example.stonexpert.databinding.FragmentHomeBinding
import com.example.stonexpert.fragments.categories.GranitFragment
import com.example.stonexpert.fragments.categories.MainCategoryFragment
import com.example.stonexpert.fragments.categories.MermerFragment
import com.example.stonexpert.fragments.categories.PorselenFragment
import com.example.stonexpert.fragments.categories.QuartzFragment
import com.example.stonexpert.viewmodel.MainCategoryViewmodel
import com.google.android.material.tabs.TabLayoutMediator

class HomeFragment: Fragment(R.layout.fragment_home) {
    private lateinit var binding: FragmentHomeBinding
    private val viewModel by activityViewModels<MainCategoryViewmodel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val categoriesFragments = arrayListOf<Fragment>(
            MainCategoryFragment(),
            MermerFragment(),
            GranitFragment(),
            QuartzFragment(),
            PorselenFragment()
        )

        binding.viewpagerHome.isUserInputEnabled = false
        val viewPager2Adapter =
            HomeViewpagerAdapter(categoriesFragments, childFragmentManager, lifecycle)
        binding.viewpagerHome.adapter = viewPager2Adapter
        TabLayoutMediator(binding.tabLayout, binding.viewpagerHome) { tab, position ->
            when (position){
                0 -> tab.text = "Tümü"
                1 -> tab.text = "Mermer"
                2 -> tab.text = "Granit"
                3 -> tab.text = "Quartz"
                4 -> tab.text = "Porselen"
            }
        }.attach()

        binding.edSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
