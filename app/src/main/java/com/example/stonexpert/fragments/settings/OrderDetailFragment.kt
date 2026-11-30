package com.example.stonexpert.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.adapters.BillingProductsAdapter
import com.example.stonexpert.data.order.Order
import com.example.stonexpert.data.order.OrderStatus
import com.example.stonexpert.data.order.getOrderStatus
import com.example.stonexpert.databinding.FragmentOrderDetailBinding
import com.example.stonexpert.utilities.VerticalItemDecoration
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OrderDetailFragment: Fragment() {
    private lateinit var binding: FragmentOrderDetailBinding
    private val billingProductsAdapter by lazy { BillingProductsAdapter() }
    private val args by navArgs<OrderDetailFragmentArgs>()

    @Inject
    lateinit var firestore: FirebaseFirestore

    @Inject
    lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val initialOrder = args.order
        setupOrderRv()

        binding.imageCloseOrder.setOnClickListener {
            findNavController().navigateUp()
        }

        displayOrder(initialOrder)

        // Real-time snapshot listener for this order
        auth.uid?.let { uid ->
            firestore.collection("user").document(uid)
                .collection("orders")
                .whereEqualTo("orderId", initialOrder.orderId)
                .addSnapshotListener { value, error ->
                    if (error == null && value != null && !value.isEmpty) {
                        val updatedOrder = value.documents[0].toObject(Order::class.java)
                        if (updatedOrder != null) {
                            displayOrder(updatedOrder)
                        }
                    }
                }
        }

        billingProductsAdapter.differ.submitList(initialOrder.products)
    }

    private fun displayOrder(order: Order) {
        binding.apply {
            tvOrderId.text = "Sipariş No #${order.orderId}"
            stepView.setSteps(
                mutableListOf(
                    OrderStatus.Ordered.status,
                    OrderStatus.Confirmed.status,
                    OrderStatus.Shipped.status,
                    OrderStatus.Delivered.status
                )
            )
            val currentOrderState = when(getOrderStatus(order.orderStatus)){
                is OrderStatus.Ordered -> 0
                is OrderStatus.Confirmed -> 1
                is OrderStatus.Shipped -> 2
                is OrderStatus.Delivered -> 3
                else -> 0
            }
            stepView.go(currentOrderState, false)
            if(currentOrderState == 3){
                stepView.done(true)
            } else {
                stepView.done(false)
            }
            tvFullName.text = order.address.fullName
            tvAddress.text = "${order.address.street} ${order.address.city}"
            tvPhoneNumber.text = order.address.phone
            tvTotalPrice.text = "₺ ${order.totalPrice}"
        }
    }

    private fun setupOrderRv(){
        binding.rvProducts.apply {
            adapter = billingProductsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL,false)
            addItemDecoration(VerticalItemDecoration())
        }
    }
}
