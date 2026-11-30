package com.example.stonexpert.adapters

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.databinding.AdminImageRvItemBinding

class AdminImagesAdapter : RecyclerView.Adapter<AdminImagesAdapter.AdminImageViewHolder>() {

    class AdminImageViewHolder(val binding: AdminImageRvItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val diffCallback = object : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminImageViewHolder {
        return AdminImageViewHolder(
            AdminImageRvItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: AdminImageViewHolder, position: Int) {
        val imagePath = differ.currentList[position]
        holder.binding.apply {
            Glide.with(holder.itemView).load(imagePath).error(ColorDrawable(Color.BLACK)).into(imgProductAdmin)

            imgDeleteAdminImage.setOnClickListener {
                onDeleteClick?.invoke(imagePath)
            }
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onDeleteClick: ((String) -> Unit)? = null
}
