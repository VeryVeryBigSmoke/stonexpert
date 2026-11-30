package com.example.stonexpert.fragments.shopping

import android.graphics.Paint
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.stonexpert.R
import com.example.stonexpert.adapters.ViewPager2Images
import com.example.stonexpert.data.CartProduct
import com.example.stonexpert.databinding.FragmentProductDetailsBinding
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.helper.getProductPrice
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.hideBottomNavigationView
import com.example.stonexpert.viewmodel.DetailsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

@AndroidEntryPoint
class ProductDetailsFragment: Fragment() {
    private val args by navArgs<ProductDetailsFragmentArgs>()
    private lateinit var binding: FragmentProductDetailsBinding
    private val viewModel by viewModels<DetailsViewModel>()
    private val viewPagerAdapter by lazy { ViewPager2Images() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        hideBottomNavigationView()
        binding = FragmentProductDetailsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val product = args.product

        setupViewpager()

        binding.imageClose.setOnClickListener {
            findNavController().navigateUp()
        }

        fun validateAndCalculatePrice(): Double? {
            val enText = binding.edEn.text.toString().replace(",", ".").trim()
            val boyText = binding.edBoy.text.toString().replace(",", ".").trim()
            val kalinlikText = binding.edKalinlik.text.toString().replace(",", ".").trim()

            val en = enText.toDoubleOrNull()
            val boy = boyText.toDoubleOrNull()
            val kalinlik = kalinlikText.toDoubleOrNull()

            var isValid = true

            if (en == null || en < 1.0) {
                if (enText.isNotEmpty()) {
                    binding.edEn.error = "En 1'den küçük olamaz"
                }
                isValid = false
            } else {
                binding.edEn.error = null
            }

            if (boy == null || boy < 1.0) {
                if (boyText.isNotEmpty()) {
                    binding.edBoy.error = "Boy 1'den küçük olamaz"
                }
                isValid = false
            } else {
                binding.edBoy.error = null
            }

            if (kalinlik == null || kalinlik < 0.01) {
                if (kalinlikText.isNotEmpty()) {
                    binding.edKalinlik.error = "Kalınlık 0.01'den küçük olamaz"
                }
                isValid = false
            } else {
                binding.edKalinlik.error = null
            }

            if (!isValid || en == null || boy == null || kalinlik == null) {
                binding.tvCalculatedPrice.text = "Hesaplanan Tutar: ${CurrencyManager.formatPrice(0.0, requireContext())}"
                return null
            }

            val enBD = BigDecimal.valueOf(en)
            val boyBD = BigDecimal.valueOf(boy)
            val kalinlikBD = BigDecimal.valueOf(kalinlik)
            val volumeBD = enBD.multiply(boyBD).multiply(kalinlikBD)
            val unitPriceAfterDiscount = product.offerPercentage.getProductPrice(product.price)
            val unitPriceBD = BigDecimal.valueOf(unitPriceAfterDiscount)
            val finalPriceBD = volumeBD.multiply(unitPriceBD).setScale(2, RoundingMode.HALF_UP)
            val finalPrice = finalPriceBD.toDouble()

            binding.tvCalculatedPrice.text = "Hesaplanan Tutar: ${CurrencyManager.formatPrice(finalPrice, requireContext())}"
            return finalPrice
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateAndCalculatePrice()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.edEn.addTextChangedListener(textWatcher)
        binding.edBoy.addTextChangedListener(textWatcher)
        binding.edKalinlik.addTextChangedListener(textWatcher)

        binding.buttonAddToCart.setOnClickListener {
            val enText = binding.edEn.text.toString().replace(",", ".").trim()
            val boyText = binding.edBoy.text.toString().replace(",", ".").trim()
            val kalinlikText = binding.edKalinlik.text.toString().replace(",", ".").trim()

            val en = enText.toDoubleOrNull()
            val boy = boyText.toDoubleOrNull()
            val kalinlik = kalinlikText.toDoubleOrNull()

            if (en == null || en < 1.0) {
                binding.edEn.requestFocus()
                binding.edEn.error = "En 1'den küçük olamaz"
                Toast.makeText(requireContext(), "En 1'den küçük veya boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (boy == null || boy < 1.0) {
                binding.edBoy.requestFocus()
                binding.edBoy.error = "Boy 1'den küçük olamaz"
                Toast.makeText(requireContext(), "Boy 1'den küçük veya boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (kalinlik == null || kalinlik < 0.01) {
                binding.edKalinlik.requestFocus()
                binding.edKalinlik.error = "Kalınlık 0.01'den küçük olamaz"
                Toast.makeText(requireContext(), "Kalınlık 0.01'den küçük veya boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val volumeM3 = en * boy * kalinlik
            if (product.stockInM3 < 1.0 || volumeM3 > product.stockInM3) {
                Toast.makeText(requireContext(), "Üzgünüz, yetersiz stok! Mevcut stok: ${product.stockInM3} m³", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val calculatedPrice = validateAndCalculatePrice() ?: return@setOnClickListener
            val customProduct = product.copy(price = calculatedPrice)
            viewModel.addUpdateProductInCart(CartProduct(customProduct, 1, en, boy, kalinlik))
        }

        lifecycleScope.launchWhenStarted {
            viewModel.addToCart.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.buttonAddToCart.startAnimation()
                    }
                    is Resource.Success -> {
                        binding.buttonAddToCart.revertAnimation()
                        Toast.makeText(requireContext(), "Ürün başarıyla sepete eklendi", Toast.LENGTH_SHORT).show()
                    }
                    is Resource.Error -> {
                        binding.buttonAddToCart.stopAnimation()
                        binding.buttonAddToCart.revertAnimation()
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }

        binding.apply {
            tvProductName.text = product.name
            tvProductStock.text = String.format(Locale.US, "Mevcut Stok: %.2f m³", product.stockInM3)
            val unitPriceAfterDiscount = product.offerPercentage.getProductPrice(product.price)
            if (product.offerPercentage != null && product.offerPercentage > 0f) {
                tvProductPrice.text = CurrencyManager.formatPricePerM3(unitPriceAfterDiscount, requireContext())
                tvProductPrice.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))

                tvProductOldPrice.visibility = View.VISIBLE
                tvProductOldPrice.text = CurrencyManager.formatPricePerM3(product.price, requireContext())
                tvProductOldPrice.paintFlags = tvProductOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvProductPrice.text = CurrencyManager.formatPricePerM3(product.price, requireContext())
                tvProductPrice.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                tvProductOldPrice.visibility = View.GONE
            }
            tvProductDescription.text = product.description
            tvCalculatedPrice.text = "Hesaplanan Tutar: ${CurrencyManager.formatPrice(0.0, requireContext())}"
        }

        viewPagerAdapter.differ.submitList(product.images)
    }

    private fun setupViewpager() {
        binding.viewPagerProductImages.adapter = viewPagerAdapter
    }
}
