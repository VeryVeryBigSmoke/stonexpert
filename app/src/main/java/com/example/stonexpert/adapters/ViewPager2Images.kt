package com.example.stonexpert.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.R

class ViewPager2Images: RecyclerView.Adapter<ViewPager2Images.ViewPager2ImagesViewHolder>() {

    class ViewPager2ImagesViewHolder(val imageView: ImageView):
        RecyclerView.ViewHolder(imageView){
            fun bind(imagePath: String){
                Glide.with(itemView).load(imagePath).into(imageView)
            }
        }

    private val diffCallback = object : DiffUtil.ItemCallback<String>(){
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewPager2ImagesViewHolder {
        val imageView = LayoutInflater.from(parent.context)
            .inflate(R.layout.viewpager_image_item, parent, false) as ImageView
        return ViewPager2ImagesViewHolder(imageView)
    }
    override fun onBindViewHolder(holder: ViewPager2ImagesViewHolder, position: Int) {
        val image = differ.currentList[position]
        holder.bind(image)
    }
    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}
