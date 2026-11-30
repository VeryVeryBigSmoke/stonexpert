package com.example.stonexpert.fragments.shopping

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.adapters.AddressSuggestionsAdapter
import com.example.stonexpert.data.Address
import com.example.stonexpert.databinding.FragmentAddressBinding
import com.example.stonexpert.helper.NominatimManager
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.AddressViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddressFragment: Fragment() {
    private lateinit var binding: FragmentAddressBinding
    private val viewModel by viewModels<AddressViewModel>()
    private val suggestionsAdapter by lazy { AddressSuggestionsAdapter() }
    private var searchJob: Job? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            getCurrentLocationAndReverseGeocode()
        } else {
            Toast.makeText(requireContext(), "Konum izni verilmedi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageAddressClose.setOnClickListener {
            findNavController().navigateUp()
        }

        setupSuggestionsRv()

        lifecycleScope.launchWhenStarted {
            viewModel.addNewAddress.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.progressbarAddress.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarAddress.visibility = View.INVISIBLE
                        findNavController().navigateUp()
                    }
                    is Resource.Error -> {
                        binding.progressbarAddress.visibility = View.INVISIBLE
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collectLatest {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                if (it.contains("adres başlığı", ignoreCase = true)) {
                    binding.edAddressTitle.requestFocus()
                    binding.edAddressTitle.error = it
                }
            }
        }

        binding.edSearchAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                searchJob?.cancel()
                if (query.length >= 3) {
                    searchJob = lifecycleScope.launch {
                        delay(400) // Debounce 400ms
                        val results = NominatimManager.searchAddress(query)
                        if (results.isNotEmpty()) {
                            suggestionsAdapter.differ.submitList(results)
                            binding.rvAddressSuggestions.visibility = View.VISIBLE
                        } else {
                            binding.rvAddressSuggestions.visibility = View.GONE
                        }
                    }
                } else {
                    binding.rvAddressSuggestions.visibility = View.GONE
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        suggestionsAdapter.onClick = { result ->
            binding.apply {
                if (result.road.isNotBlank()) edStreet.setText(result.road)
                if (result.district.isNotBlank()) edCity.setText(result.district)
                if (result.city.isNotBlank()) edState.setText(result.city)
                rvAddressSuggestions.visibility = View.GONE
            }
            Toast.makeText(requireContext(), "Adres dolduruldu", Toast.LENGTH_SHORT).show()
        }

        binding.btnUseCurrentLocation.setOnClickListener {
            checkLocationPermissionAndFetch()
        }

        binding.apply {
            buttonSave.setOnClickListener {
                val addressTitle = edAddressTitle.text.toString().trim()
                val fullName = edFullName.text.toString().trim()
                val street = edStreet.text.toString().trim()
                val phone = edPhone.text.toString().trim()
                val city = edCity.text.toString().trim()
                val state = edState.text.toString().trim()

                if (addressTitle.isEmpty()) {
                    edAddressTitle.requestFocus()
                    edAddressTitle.error = "Adres başlığı boş olamaz"
                    return@setOnClickListener
                }

                if (fullName.isEmpty()) {
                    edFullName.requestFocus()
                    edFullName.error = "Tam isim boş olamaz"
                    return@setOnClickListener
                }

                if (street.isEmpty()) {
                    edStreet.requestFocus()
                    edStreet.error = "Adres satırı boş olamaz"
                    return@setOnClickListener
                }

                val digitsOnly = phone.filter { it.isDigit() }
                if (digitsOnly.length < 10 || digitsOnly.length > 15 || !android.util.Patterns.PHONE.matcher(phone).matches()) {
                    edPhone.requestFocus()
                    edPhone.error = "Geçerli bir telefon numarası girin (Örn: 05551234567)"
                    Toast.makeText(requireContext(), "Lütfen geçerli bir telefon numarası girin", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (city.isEmpty()) {
                    edCity.requestFocus()
                    edCity.error = "İlçe boş olamaz"
                    return@setOnClickListener
                }

                if (state.isEmpty()) {
                    edState.requestFocus()
                    edState.error = "Şehir boş olamaz"
                    return@setOnClickListener
                }

                val address = Address(addressTitle, fullName, street, phone, city, state)
                viewModel.addAddress(address)
            }
        }
    }

    private fun setupSuggestionsRv() {
        binding.rvAddressSuggestions.apply {
            adapter = suggestionsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun checkLocationPermissionAndFetch() {
        val fineGranted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCurrentLocationAndReverseGeocode()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    private fun getCurrentLocationAndReverseGeocode() {
        binding.progressbarAddress.visibility = View.VISIBLE
        val locationManager = requireContext().getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            binding.progressbarAddress.visibility = View.GONE
            Toast.makeText(requireContext(), "Konum servisi kullanılamıyor", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            var bestLocation: Location? = null

            for (provider in providers) {
                if (locationManager.isProviderEnabled(provider)) {
                    val loc = locationManager.getLastKnownLocation(provider)
                    if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                        bestLocation = loc
                    }
                }
            }

            if (bestLocation != null) {
                fetchReverseGeocode(bestLocation.latitude, bestLocation.longitude)
            } else {
                var locationFound = false
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!locationFound) {
                            locationFound = true
                            locationManager.removeUpdates(this)
                            fetchReverseGeocode(location.latitude, location.longitude)
                        }
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                val activeProvider = providers.firstOrNull { locationManager.isProviderEnabled(it) }
                if (activeProvider != null) {
                    locationManager.requestLocationUpdates(activeProvider, 0L, 0f, listener)
                } else {
                    binding.progressbarAddress.visibility = View.GONE
                    Toast.makeText(requireContext(), "Lütfen cihazınızın GPS servisini açın", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: SecurityException) {
            binding.progressbarAddress.visibility = View.GONE
            Toast.makeText(requireContext(), "Konum izni eksik: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchReverseGeocode(lat: Double, lon: Double) {
        lifecycleScope.launch {
            val result = NominatimManager.reverseGeocode(lat, lon)
            binding.progressbarAddress.visibility = View.GONE
            if (result != null) {
                binding.apply {
                    if (result.road.isNotBlank()) edStreet.setText(result.road)
                    if (result.district.isNotBlank()) edCity.setText(result.district)
                    if (result.city.isNotBlank()) edState.setText(result.city)
                }
                Toast.makeText(requireContext(), "Mevcut konum adresiniz dolduruldu", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Adres bulunamadı", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
