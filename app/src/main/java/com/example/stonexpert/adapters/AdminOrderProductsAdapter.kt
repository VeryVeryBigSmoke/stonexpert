package com.example.stonexpert.adapters

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.data.CartProduct
import com.example.stonexpert.databinding.AdminOrderProductItemBinding
import java.util.Locale

class AdminOrderProductsAdapter : RecyclerView.Adapter<AdminOrderProductsAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: AdminOrderProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val diffCallback = object : DiffUtil.ItemCallback<CartProduct>() {
        override fun areItemsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem.product.id == newItem.product.id &&
                    oldItem.en == newItem.en &&
                    oldItem.boy == newItem.boy &&
                    oldItem.kalinlik == newItem.kalinlik
        }

        override fun areContentsTheSame(oldItem: CartProduct, newItem: CartProduct): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        return ProductViewHolder(
            AdminOrderProductItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val cartProduct = differ.currentList[position]

        holder.binding.apply {
            tvAdminOrderProductName.text = cartProduct.product.name
            tvAdminOrderProductQty.text = "Adet: ${cartProduct.quantity}"
            tvAdminOrderProductPrice.text = String.format(Locale.US, "₺ %.2f", cartProduct.product.price * cartProduct.quantity)

            if (cartProduct.en > 0 && cartProduct.boy > 0 && cartProduct.kalinlik > 0) {
                val unitVolumeM3 = cartProduct.en * cartProduct.boy * cartProduct.kalinlik
                val totalVolumeM3 = unitVolumeM3 * cartProduct.quantity
                tvAdminOrderProductM3.visibility = View.VISIBLE
                tvAdminOrderProductM3.text = "${cartProduct.en}m x ${cartProduct.boy}m x ${cartProduct.kalinlik}m (Toplam: ${String.format(Locale.US, "%.2f", totalVolumeM3)} m³)"
            } else {
                tvAdminOrderProductM3.visibility = View.GONE
            }

            val firstImg = cartProduct.product.images.firstOrNull() ?: ""
            Glide.with(holder.itemView).load(firstImg).error(ColorDrawable(Color.BLACK)).into(imgAdminOrderProduct)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}
