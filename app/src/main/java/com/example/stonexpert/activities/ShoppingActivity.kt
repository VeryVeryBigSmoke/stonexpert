package com.example.stonexpert.activities

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.stonexpert.R
import com.example.stonexpert.databinding.ActivityShoppingBinding
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.CartViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Bottomnav, sepet sembolü, canlı döviz kuru
 */
@AndroidEntryPoint
class ShoppingActivity : AppCompatActivity() {

    val binding by lazy {
        ActivityShoppingBinding.inflate(layoutInflater)
    }

    val viewModel by viewModels<CartViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val navController = findNavController(R.id.shoppingHostFragment)
        binding.bottomNavigation.setupWithNavController(navController)

        // Alt gezinme menüsündeki sekme tıklamalarını dinler ve sekme değişiminde kök Fragment'lara dönülmesini sağlar.
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeFragment -> {
                    if (navController.currentDestination?.id != R.id.homeFragment) {
                        val popped = navController.popBackStack(R.id.homeFragment, false)
                        if (!popped) {
                            navController.navigate(R.id.homeFragment)
                        }
                    }
                    true
                }
                R.id.cartFragment -> {
                    if (navController.currentDestination?.id != R.id.cartFragment) {
                        navController.navigate(R.id.cartFragment)
                    }
                    true
                }
                R.id.profileFragment -> {
                    if (navController.currentDestination?.id != R.id.profileFragment) {
                        val popped = navController.popBackStack(R.id.profileFragment, false)
                        if (!popped) {
                            navController.navigate(R.id.profileFragment)
                        }
                    }
                    true
                }
                else -> false
            }
        }

        // Uygulama açılışında canlı döviz kurlarını arka planda günceller.
        lifecycleScope.launch {
            CurrencyManager.fetchAndCacheRates(this@ShoppingActivity)
        }

        // Sepetteki ürün sayısına göre alt gezinme çubuğundaki sepet rozetini (badge) günceller veya kaldırır.
        lifecycleScope.launchWhenStarted {
            viewModel.cartProducts.collectLatest {
                when(it){
                    is Resource.Success ->{
                        val count = it.data?.size ?: 0
                        val bottomNavigation = binding.bottomNavigation
                        if (count > 0) {
                            bottomNavigation.getOrCreateBadge(R.id.cartFragment).apply {
                                number = count
                                isVisible = true
                                backgroundColor = resources.getColor(R.color.g_blue)
                            }
                        } else {
                            bottomNavigation.removeBadge(R.id.cartFragment)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}
