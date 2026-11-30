package com.example.stonexpert.adapters

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.stonexpert.data.User
import com.example.stonexpert.databinding.ManageUsersRvItemBinding

data class UserItem(
    val id: String,
    val user: User
)

class ManageUsersAdapter : RecyclerView.Adapter<ManageUsersAdapter.UserViewHolder>() {

    class UserViewHolder(val binding: ManageUsersRvItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val diffCallback = object : DiffUtil.ItemCallback<UserItem>() {
        override fun areItemsTheSame(oldItem: UserItem, newItem: UserItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: UserItem, newItem: UserItem): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        return UserViewHolder(
            ManageUsersRvItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val userItem = differ.currentList[position]
        val user = userItem.user

        holder.binding.apply {
            tvUserName.text = "${user.firstName} ${user.lastName}"
            tvUserEmail.text = user.email
            tvUserRole.text = user.role

            if (user.isDeactivated) {
                tvUserStatus.text = "Pasif"
                tvUserStatus.setTextColor(Color.parseColor("#F44336"))
            } else {
                tvUserStatus.text = "Aktif"
                tvUserStatus.setTextColor(Color.parseColor("#4CAF50"))
            }

            Glide.with(holder.itemView).load(user.imagePath).error(ColorDrawable(Color.BLACK)).into(imageUserAvatar)

            root.setOnClickListener {
                onClick?.invoke(userItem)
            }
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    var onClick: ((UserItem) -> Unit)? = null
}
