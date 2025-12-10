package com.crypto.shop.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.crypto.shop.data.models.UserCrypto
import com.crypto.shop.databinding.ItemUserCryptoBinding
import java.text.NumberFormat
import java.util.*

class UserCryptoAdapter(
    private val onItemClick: (UserCrypto) -> Unit
) : ListAdapter<UserCrypto, UserCryptoAdapter.UserCryptoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserCryptoViewHolder {
        val binding = ItemUserCryptoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserCryptoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserCryptoViewHolder, position: Int) {
        val userCrypto = getItem(position)
        holder.bind(userCrypto)
        holder.itemView.setOnClickListener { onItemClick(userCrypto) }
    }

    class UserCryptoViewHolder(private val binding: ItemUserCryptoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(userCrypto: UserCrypto) {
            binding.cryptoId.text = userCrypto.cryptoId.uppercase()
            binding.cryptoAmount.text = String.format("%.6f", userCrypto.amount)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<UserCrypto>() {
        override fun areItemsTheSame(oldItem: UserCrypto, newItem: UserCrypto): Boolean {
            return oldItem.username == newItem.username && oldItem.cryptoId == newItem.cryptoId
        }

        override fun areContentsTheSame(oldItem: UserCrypto, newItem: UserCrypto): Boolean {
            return oldItem == newItem
        }
    }
}