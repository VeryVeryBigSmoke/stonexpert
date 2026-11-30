package com.example.stonexpert.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.data.Product
import com.example.stonexpert.databinding.SpecialRvItemBinding
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.helper.getProductPrice

class SpecialProductsAdapter: RecyclerView.Adapter<SpecialProductsAdapter.SpecialProductsViewHolder>() {
    inner class SpecialProductsViewHolder(val binding: SpecialRvItemBinding) :
        RecyclerView.ViewHolder(binding.root){

            fun bind(product: Product) {
                binding.apply {
                    Glide.with(itemView).load(product.images[0]).into(imageSpecialRvItem)
                    tvSpecialProductName.text = product.name
                    val priceAfterOffer = product.offerPercentage.getProductPrice(product.price)
                    tvSpecialProductPrice.text = CurrencyManager.formatPrice(priceAfterOffer, itemView.context, showDecimals = false)

                    if (product.offerPercentage != null && product.offerPercentage > 0f) {
                        tvSpecialProductOldPrice.visibility = View.VISIBLE
                        tvSpecialProductOldPrice.text = CurrencyManager.formatPrice(product.price, itemView.context, showDecimals = false)
                        tvSpecialProductOldPrice.paintFlags = tvSpecialProductOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    } else {
                        tvSpecialProductOldPrice.visibility = View.GONE
                    }
                }
            }
        }

    val diffCallback = object : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpecialProductsViewHolder {
        val binding = SpecialRvItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SpecialProductsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SpecialProductsViewHolder, position: Int) {
        val product = differ.currentList[position]
        holder.bind(product)

        holder.itemView.setOnClickListener {
            onClick?.invoke(product)
        }
        holder.binding.btnAddToCart.setOnClickListener {
            onClick?.invoke(product)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
    var onClick: ((Product) -> Unit)? = null
}
