package com.example.stonexpert.fragments.shopping

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.AddressAdapter
import com.example.stonexpert.adapters.BillingProductsAdapter
import com.example.stonexpert.data.Address
import com.example.stonexpert.data.CartProduct
import com.example.stonexpert.data.order.OrderStatus
import com.example.stonexpert.databinding.FragmentBillingBinding
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.utilities.HorizontalItemDecoration
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.BillingViewModel
import com.example.stonexpert.viewmodel.OrderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class BillingFragment: Fragment() {
    private lateinit var binding: FragmentBillingBinding
    private val addressAdapter by lazy { AddressAdapter() }
    private val billingProductsAdapter by lazy { BillingProductsAdapter() }
    private val billingViewModel by viewModels<BillingViewModel>()
    private val args by navArgs<BillingFragmentArgs>()
    private var products = emptyList<CartProduct>()
    private var totalPrice = 0f
    private var selectedAddress: Address? = null
    private val orderViewModel by viewModels<OrderViewModel>()

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        products = args.products.toList()
        totalPrice = args.totalPrice
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBillingBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBillingProductsRv()
        setupAddressRv()

        if(!args.payment){
            binding.apply {
                buttonPlaceOrder.visibility = View.INVISIBLE
                totalBoxContainer.visibility = View.INVISIBLE
                middleLine.visibility = View.INVISIBLE
                bottomLine.visibility = View.INVISIBLE
            }
        }

        binding.imageAddAddress.setOnClickListener {
            findNavController().navigate(R.id.action_billingFragment_to_addressFragment)
        }

        binding.imageCloseBilling.setOnClickListener {
            findNavController().navigateUp()
        }

        lifecycleScope.launchWhenStarted{
            billingViewModel.address.collectLatest {
                when(it){
                    is Resource.Loading ->{
                        binding.progressbarAddress.visibility = View.VISIBLE
                    }
                    is Resource.Success ->{
                        binding.progressbarAddress.visibility = View.GONE
                        addressAdapter.differ.submitList(it.data)
                    }
                    is Resource.Error ->{
                        binding.progressbarAddress.visibility = View.GONE
                        Toast.makeText(requireContext(), "Hata: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
        lifecycleScope.launchWhenStarted {
            orderViewModel.order.collectLatest {
                when(it){
                    is Resource.Loading ->{
                        binding.buttonPlaceOrder.startAnimation()
                    }
                    is Resource.Success ->{
                        binding.buttonPlaceOrder.revertAnimation()
                        findNavController().navigateUp()
                        Toast.makeText(requireContext(), "Siparişiniz başarıyla oluşturuldu", Toast.LENGTH_SHORT).show()
                    }
                    is Resource.Error ->{
                        binding.buttonPlaceOrder.revertAnimation()
                        Toast.makeText(requireContext(), "Hata: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
        billingProductsAdapter.differ.submitList(products)
        binding.tvTotalPrice.text = CurrencyManager.formatPrice(totalPrice.toDouble(), requireContext())
        addressAdapter.onClick={
            selectedAddress = it
        }

        addressAdapter.onLongClick = { addressToDelete ->
            AlertDialog.Builder(requireContext()).apply {
                setTitle("Adresi Sil")
                setMessage("'${addressToDelete.addressTitle}' adresini silmek istediğinize emin misiniz?")
                setNegativeButton("İptal") { d, _ -> d.dismiss() }
                setPositiveButton("Sil") { d, _ ->
                    d.dismiss()
                    billingViewModel.deleteAddress(addressToDelete)
                    Toast.makeText(requireContext(), "Adres silindi", Toast.LENGTH_SHORT).show()
                }
            }.create().show()
        }

        binding.buttonPlaceOrder.setOnClickListener {
            if(selectedAddress == null){
                Toast.makeText(requireContext(), "Lütfen bir adres seçin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showOrderConfirmationDialog()
        }
    }
    private fun showOrderConfirmationDialog(){
        val dialog = AlertDialog.Builder(requireContext()).apply {
            setTitle("Sipariş Onayı")
            setMessage("Siparişinizi onaylıyor musunuz?")
            setNegativeButton("İptal"){
                dialog,_ -> dialog.dismiss()
            }
            setPositiveButton("Evet"){
                dialog,_ ->
                val order = com.example.stonexpert.data.order.Order(
                    OrderStatus.Ordered.status,
                    totalPrice,
                    products,
                    selectedAddress!!
                )
                orderViewModel.placeOrder(order)
                dialog.dismiss()
            }
        }
        dialog.create()
        dialog.show()
    }
    private fun setupAddressRv(){
        binding.rvAddress.apply{
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL,false)
            adapter = addressAdapter
            addItemDecoration(HorizontalItemDecoration())
        }
    }
    private fun setupBillingProductsRv(){
        binding.rvProducts.apply{
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL,false)
            adapter = billingProductsAdapter
            addItemDecoration(HorizontalItemDecoration())
        }
    }
}
