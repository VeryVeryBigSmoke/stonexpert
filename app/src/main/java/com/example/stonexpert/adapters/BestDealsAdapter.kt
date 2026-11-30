package com.example.stonexpert.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.data.Product
import com.example.stonexpert.databinding.BestDealsRvItemBinding
import com.example.stonexpert.helper.CurrencyManager
import com.example.stonexpert.helper.getProductPrice

class BestDealsAdapter: RecyclerView.Adapter<BestDealsAdapter.BestDealsViewHolder>() {

    inner class BestDealsViewHolder(val binding: BestDealsRvItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product){
            binding.apply {
                Glide.with(itemView).load(product.images[0]).into(imgBestDeal)
                product.offerPercentage?.let {
                    val priceAfterOffer = it.getProductPrice(product.price)
                    tvNewPrice.text = CurrencyManager.formatPrice(priceAfterOffer, itemView.context, showDecimals = false)
                }
                tvOldPrice.text = CurrencyManager.formatPrice(product.price, itemView.context, showDecimals = false)
                tvOldPrice.paintFlags = tvOldPrice.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                tvDealProductName.text = product.name
            }
        }
    }

    private val diffCallback = object : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BestDealsViewHolder {
        return BestDealsViewHolder(
            BestDealsRvItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: BestDealsViewHolder, position: Int) {
        val product = differ.currentList[position]
        holder.bind(product)
        holder.itemView.setOnClickListener {
            onClick?.invoke(product)
        }
        holder.binding.btnSeeProduct.setOnClickListener {
            onClick?.invoke(product)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onClick: ((Product) -> Unit)? = null
}
