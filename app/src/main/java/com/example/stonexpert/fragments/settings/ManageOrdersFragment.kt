package com.example.stonexpert.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.adapters.AdminOrderProductsAdapter
import com.example.stonexpert.adapters.AllOrdersAdapter
import com.example.stonexpert.data.order.OrderStatus
import com.example.stonexpert.databinding.FragmentAdminOrdersBinding
import com.example.stonexpert.utilities.Resource
import com.example.stonexpert.viewmodel.AdminOrderItem
import com.example.stonexpert.viewmodel.ManageOrdersViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class ManageOrdersFragment : Fragment() {
    private lateinit var binding: FragmentAdminOrdersBinding
    private val viewModel by viewModels<ManageOrdersViewModel>()
    private val ordersAdapter by lazy { AllOrdersAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAdminOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRv()

        binding.imageCloseAdminOrders.setOnClickListener {
            findNavController().navigateUp()
        }

        var ordersList = emptyList<AdminOrderItem>()

        ordersAdapter.onClick = { order ->
            val adminOrderItem = ordersList.find { it.order.orderId == order.orderId }
            if (adminOrderItem != null) {
                showOrderDetailsDialog(adminOrderItem)
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.allOrders.collectLatest {
                when (it) {
                    is Resource.Loading -> {
                        binding.progressbarAdminOrders.visibility = View.VISIBLE
                    }
                    is Resource.Success -> {
                        binding.progressbarAdminOrders.visibility = View.GONE
                        ordersList = it.data ?: emptyList()
                        ordersAdapter.differ.submitList(ordersList.map { it.order })
                        if (ordersList.isEmpty()) {
                            binding.tvEmptyAdminOrders.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyAdminOrders.visibility = View.GONE
                        }
                    }
                    is Resource.Error -> {
                        binding.progressbarAdminOrders.visibility = View.GONE
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun setupRv() {
        binding.rvAdminOrders.apply {
            adapter = ordersAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun showOrderDetailsDialog(adminOrderItem: AdminOrderItem) {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_admin_order_details, null)
        val tvDate = view.findViewById<TextView>(R.id.tvAdminOrderDate)
        val tvOrderId = view.findViewById<TextView>(R.id.tvAdminOrderId)
        val tvUser = view.findViewById<TextView>(R.id.tvAdminOrderUser)
        val tvAddress = view.findViewById<TextView>(R.id.tvAdminOrderAddress)
        val tvTotalPrice = view.findViewById<TextView>(R.id.tvAdminOrderTotalPrice)
        val rvProducts = view.findViewById<RecyclerView>(R.id.rvAdminOrderProducts)
        val spinnerStatus = view.findViewById<Spinner>(R.id.spinnerOrderStatus)
        val btnUpdate = view.findViewById<Button>(R.id.btnUpdateOrderStatus)

        val order = adminOrderItem.order
        tvDate.text = "Tarih: ${order.date}"
        tvOrderId.text = "Sipariş No: #${order.orderId}"
        tvUser.text = "Kullanıcı: ${if (order.userEmail.isNotBlank()) order.userEmail else order.userId}"
        tvAddress.text = "Adres: ${order.address.fullName}, ${order.address.street}, ${order.address.city} - ${order.address.phone}"
        tvTotalPrice.text = "Toplam Tutar: ₺ ${order.totalPrice}"

        val productsAdapter = AdminOrderProductsAdapter()
        rvProducts.apply {
            adapter = productsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
        productsAdapter.differ.submitList(order.products)

        val statuses = listOf(
            OrderStatus.Ordered.status,
            OrderStatus.Confirmed.status,
            OrderStatus.Shipped.status,
            OrderStatus.Delivered.status
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = adapter

        val currentPosition = statuses.indexOf(order.orderStatus)
        if (currentPosition >= 0) {
            spinnerStatus.setSelection(currentPosition)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(view)
            .create()

        btnUpdate.setOnClickListener {
            val selectedStatus = spinnerStatus.selectedItem.toString()
            viewModel.updateOrderStatus(adminOrderItem, selectedStatus) { res ->
                when (res) {
                    is Resource.Success -> {
                        Toast.makeText(requireContext(), "Sipariş durumu güncellendi: $selectedStatus", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                    is Resource.Error -> {
                        Toast.makeText(requireContext(), "Hata: ${res.message}", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }
        }

        dialog.show()
    }
}
