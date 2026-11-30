package com.example.stonexpert.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.stonexpert.databinding.FragmentCurrencyBinding
import com.example.stonexpert.helper.CurrencyManager
import kotlinx.coroutines.launch

class CurrencyFragment : Fragment() {
    private lateinit var binding: FragmentCurrencyBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCurrencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageCloseCurrency.setOnClickListener {
            findNavController().navigateUp()
        }

        val currentCurrency = CurrencyManager.getSelectedCurrency(requireContext())
        updateSelectedUI(currentCurrency)

        binding.linearCurrencyTRY.setOnClickListener { selectCurrency("TRY") }
        binding.linearCurrencyUSD.setOnClickListener { selectCurrency("USD") }
        binding.linearCurrencyEUR.setOnClickListener { selectCurrency("EUR") }
        binding.linearCurrencyGBP.setOnClickListener { selectCurrency("GBP") }
        binding.linearCurrencySAR.setOnClickListener { selectCurrency("SAR") }
    }

    private fun selectCurrency(code: String) {
        CurrencyManager.setSelectedCurrency(requireContext(), code)
        updateSelectedUI(code)

        lifecycleScope.launch {
            val success = CurrencyManager.fetchAndCacheRates(requireContext())
            if (!success && code != "TRY") {
                Toast.makeText(requireContext(), "Bağlantı kurulamadı. Varsayılan TL fiyatları kullanılacaktır.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(requireContext(), "Para birimi $code olarak seçildi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateSelectedUI(code: String) {
        binding.apply {
            imgCheckTRY.visibility = if (code == "TRY") View.VISIBLE else View.GONE
            imgCheckUSD.visibility = if (code == "USD") View.VISIBLE else View.GONE
            imgCheckEUR.visibility = if (code == "EUR") View.VISIBLE else View.GONE
            imgCheckGBP.visibility = if (code == "GBP") View.VISIBLE else View.GONE
            imgCheckSAR.visibility = if (code == "SAR") View.VISIBLE else View.GONE
        }
    }
}
