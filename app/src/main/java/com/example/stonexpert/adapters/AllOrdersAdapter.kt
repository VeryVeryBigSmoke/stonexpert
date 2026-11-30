package com.example.stonexpert.adapters

import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.R
import com.example.stonexpert.data.order.Order
import com.example.stonexpert.data.order.OrderStatus
import com.example.stonexpert.data.order.getOrderStatus
import com.example.stonexpert.databinding.OrderItemBinding

class AllOrdersAdapter : RecyclerView.Adapter<AllOrdersAdapter.OrdersViewHolder>() {

    class OrdersViewHolder(private val binding: OrderItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.apply {
                tvOrderId.text = "Sipariş #${order.orderId}"
                tvOrderDate.text = order.date
                tvOrderStatus.text = order.orderStatus
                val context = itemView.context

                val colorDrawable = when (getOrderStatus(order.orderStatus)){
                    is OrderStatus.Ordered -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_orange_yellow))
                    }
                    is OrderStatus.Confirmed -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_green))
                    }
                    is OrderStatus.Delivered -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_green))
                    }
                    is OrderStatus.Shipped -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_green))
                    }
                    is OrderStatus.Canceled -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_red))
                    }
                    is OrderStatus.Returned -> {
                        ColorDrawable(ContextCompat.getColor(context, R.color.g_red))
                    }
                }
                imageOrderState.setImageDrawable(colorDrawable)
            }
        }
    }

    private val diffUtil = object : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean {
            return oldItem.orderId == newItem.orderId
        }

        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdersViewHolder {
        return OrdersViewHolder(
            OrderItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: OrdersViewHolder, position: Int) {
        val order = differ.currentList[position]
        holder.bind(order)

        holder.itemView.setOnClickListener {
            onClick?.invoke(order)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onClick: ((Order) -> Unit)? = null
}
