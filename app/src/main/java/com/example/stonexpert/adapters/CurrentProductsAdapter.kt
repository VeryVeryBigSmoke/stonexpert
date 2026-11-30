package com.example.stonexpert.adapters

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.data.Product
import com.example.stonexpert.databinding.CurrentProductRvItemBinding

class CurrentProductsAdapter : RecyclerView.Adapter<CurrentProductsAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: CurrentProductRvItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val diffCallback = object : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        return ProductViewHolder(
            CurrentProductRvItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = differ.currentList[position]

        holder.binding.apply {
            tvProductName.text = product.name
            tvProductPrice.text = "₺ ${product.price} / m³"
            tvProductStock.text = "Stok: ${product.stockInM3} m³"
            tvCategory.text = product.category

            val firstImage = product.images.firstOrNull() ?: ""
            Glide.with(holder.itemView).load(firstImage).error(ColorDrawable(Color.BLACK)).into(imgProduct)

            root.setOnClickListener {
                onClick?.invoke(product)
            }
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onClick: ((Product) -> Unit)? = null
}
