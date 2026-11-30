package com.example.stonexpert.fragments.shopping

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.CartProductAdapter
import com.example.stonexpert.data.CartProduct
import com.example.stonexpert.databinding.FragmentCartBinding
import com.example.stonexpert.firebase.FirebaseCommon
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.utilities.VerticalItemDecoration
import com.example.stonexpert.viewmodel.CartViewModel
import kotlinx.coroutines.flow.collectLatest

class CartFragment: Fragment(R.layout.fragment_cart) {
    private lateinit var binding: FragmentCartBinding
    private val cartAdapter by lazy { CartProductAdapter() }
    private val viewModel by activityViewModels<CartViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCartBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCartRv()

        binding.imageCloseCart.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvClearCart.setOnClickListener {
            val alertDialog = AlertDialog.Builder(requireContext()).apply {
                setTitle("Sepeti Temizle")
                setMessage("Sepetteki tüm ürünleri silmek istediğinize emin misiniz?")
                setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
                setPositiveButton("Evet") { dialog, _ ->
                    viewModel.clearCart()
                    dialog.dismiss()
                }
            }
            alertDialog.create()
            alertDialog.show()
        }

        var totalPrice = 0f
        lifecycleScope.launchWhenStarted {
            viewModel.productsPrice.collectLatest {
                it?.let { price ->
                    totalPrice = it
                    binding.tvTotalPrice.text = CurrencyManager.formatPrice(price.toDouble(), requireContext())
                }
            }
        }

        cartAdapter.onProductClick = {
            val b = Bundle().apply {
                putParcelable("product", it.product)
            }
            findNavController().navigate(R.id.action_cartFragment_to_productDetailsFragment,b)
        }

        cartAdapter.onPlusClick = {
            viewModel.changeQuantity(it, FirebaseCommon.QuantityChanging.INCREASE)
        }

        cartAdapter.onMinusClick = {
            viewModel.changeQuantity(it, FirebaseCommon.QuantityChanging.DECREASE)
        }

        cartAdapter.onDeleteClick = { cartProduct ->
            val alertDialog = AlertDialog.Builder(requireContext()).apply {
                setTitle("Ürünü Sepetten Çıkar")
                setMessage("Bu ürünü sepetten çıkarmak istediğinize emin misiniz?")
                setNegativeButton("İptal") { dialog, _ -> dialog.dismiss() }
                setPositiveButton("Evet") { dialog, _ ->
                    viewModel.deleteCartProduct(cartProduct)
                    dialog.dismiss()
                }
            }
            alertDialog.create()
            alertDialog.show()
        }

        binding.buttonCheckout.setOnClickListener {
            val action = CartFragmentDirections.actionCartFragmentToBillingFragment(totalPrice,cartAdapter.differ.currentList.toTypedArray(),true)
            findNavController().navigate(action)
        }

        lifecycleScope.launchWhenStarted{
            viewModel.deleteDialog.collectLatest { cartProduct ->
                val alertDialog = AlertDialog.Builder(requireContext()).apply {
                    setTitle("Ürünü Sepetten Çıkar")
                    setMessage("Ürünü sepetten silmek istediğinize emin misiniz?")
                    setNegativeButton("İptal"){
                        dialog,_-> dialog.dismiss()
                    }
                    setPositiveButton("Evet"){
                        dialog,_-> viewModel.deleteCartProduct(cartProduct)
                        dialog.dismiss()
                    }
                }
                alertDialog.create()
                alertDialog.show()
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.cartProducts.collectLatest {
                when(it){
                    is Resource.Loading -> {
                        binding.progressbarCart.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarCart.visibility = View.INVISIBLE
                        if(it.data!!.isEmpty()){
                            showEmptyCart()
                            hideOthersViews()
                        }else{
                            hideEmptyCart()
                            cartAdapter.differ.submitList(it.data)
                            showOthersViews()
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarCart.visibility = View.INVISIBLE
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun showOthersViews(){
        binding.apply {
            rvCart.visibility = View.VISIBLE
            totalBoxContainer.visibility = View.VISIBLE
            buttonCheckout.visibility = View.VISIBLE
            tvClearCart.visibility = View.VISIBLE
        }
    }

    private fun hideOthersViews(){
        binding.apply {
            rvCart.visibility = View.GONE
            totalBoxContainer.visibility = View.GONE
            buttonCheckout.visibility = View.GONE
            tvClearCart.visibility = View.GONE
        }
    }

    private fun hideEmptyCart(){
        binding.apply {
            layoutCartEmpty.visibility = View.GONE
        }
    }
    private fun showEmptyCart(){
        binding.apply {
            layoutCartEmpty.visibility = View.VISIBLE
        }
    }

    private fun setupCartRv() {
        binding.rvCart.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            adapter = cartAdapter
            addItemDecoration(VerticalItemDecoration())
        }
    }
}
