package com.example.stonexpert.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stonexpert.data.Address
import com.example.stonexpert.utilities.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
): ViewModel() {
    private val _addNewAddress = MutableStateFlow<Resource<Address>>(Resource.Unspecified())
    val addNewAddress = _addNewAddress.asStateFlow()
    private val _error = MutableSharedFlow<String>()
    val error = _error.asSharedFlow()

    fun addAddress(address: Address) {
        val digitsOnly = address.phone.filter { it.isDigit() }
        val isPhoneValid = digitsOnly.length in 10..15 && android.util.Patterns.PHONE.matcher(address.phone).matches()

        if (!isPhoneValid) {
            viewModelScope.launch {
                _error.emit("Geçerli bir telefon numarası girin (Örn: 05551234567)")
            }
            return
        }

        if (!validateInputs(address)) {
            viewModelScope.launch {
                _error.emit("Lütfen tüm alanları doldurunuz")
            }
            return
        }

        viewModelScope.launch {
            _addNewAddress.emit(Resource.Loading())
            firestore.collection("user").document(auth.uid!!).collection("address")
                .get()
                .addOnSuccessListener { querySnapshot ->
                    val existingAddresses = querySnapshot.toObjects(Address::class.java)
                    val titleExists = existingAddresses.any {
                        it.addressTitle.trim().equals(address.addressTitle.trim(), ignoreCase = true)
                    }
                    if (titleExists) {
                        viewModelScope.launch {
                            _addNewAddress.emit(Resource.Unspecified())
                            _error.emit("Bu adres başlığı ('${address.addressTitle}') ile kayıtlı bir adresiniz zaten var. Lütfen farklı bir adres başlığı girin.")
                        }
                    } else {
                        firestore.collection("user").document(auth.uid!!).collection("address")
                            .document().set(address).addOnSuccessListener {
                                viewModelScope.launch { _addNewAddress.emit(Resource.Success(address)) }
                            }.addOnFailureListener { e ->
                                viewModelScope.launch { _addNewAddress.emit(Resource.Error(e.message.toString())) }
                            }
                    }
                }
                .addOnFailureListener { e ->
                    viewModelScope.launch { _addNewAddress.emit(Resource.Error(e.message.toString())) }
                }
        }
    }

    private fun validateInputs(address: Address): Boolean {
        return address.addressTitle.trim().isNotEmpty() &&
                address.city.trim().isNotEmpty() &&
                address.phone.trim().isNotEmpty() &&
                address.state.trim().isNotEmpty() &&
                address.fullName.trim().isNotEmpty() &&
                address.street.trim().isNotEmpty()
    }
}
