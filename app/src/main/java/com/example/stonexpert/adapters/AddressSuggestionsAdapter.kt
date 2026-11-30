package com.example.stonexpert.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.stonexpert.databinding.AddressSuggestionRvItemBinding
import com.example.stonexpert.helper.NominatimResult

class AddressSuggestionsAdapter : RecyclerView.Adapter<AddressSuggestionsAdapter.SuggestionViewHolder>() {

    class SuggestionViewHolder(val binding: AddressSuggestionRvItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val diffCallback = object : DiffUtil.ItemCallback<NominatimResult>() {
        override fun areItemsTheSame(oldItem: NominatimResult, newItem: NominatimResult): Boolean {
            return oldItem.displayName == newItem.displayName
        }

        override fun areContentsTheSame(oldItem: NominatimResult, newItem: NominatimResult): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        return SuggestionViewHolder(
            AddressSuggestionRvItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val result = differ.currentList[position]
        holder.binding.tvSuggestionName.text = result.displayName

        holder.itemView.setOnClickListener {
            onClick?.invoke(result)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onClick: ((NominatimResult) -> Unit)? = null
}
