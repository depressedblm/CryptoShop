package com.crypto.shop.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.crypto.shop.data.models.Cryptocurrency
import com.crypto.shop.databinding.ItemCryptoBinding
import java.text.NumberFormat
import java.util.*

class CryptoAdapter(
    private val onItemClick: (Cryptocurrency) -> Unit
) : ListAdapter<Cryptocurrency, CryptoAdapter.CryptoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CryptoViewHolder {
        val binding = ItemCryptoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CryptoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CryptoViewHolder, position: Int) {
        val crypto = getItem(position)
        holder.bind(crypto)
        holder.itemView.setOnClickListener { onItemClick(crypto) }
    }

    class CryptoViewHolder(private val binding: ItemCryptoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(crypto: Cryptocurrency) {
            binding.cryptoName.text = crypto.name
            binding.cryptoSymbol.text = crypto.symbol
            val formatter = NumberFormat.getCurrencyInstance(Locale.US)
            binding.cryptoPrice.text = formatter.format(crypto.price)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<Cryptocurrency>() {
        override fun areItemsTheSame(oldItem: Cryptocurrency, newItem: Cryptocurrency): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Cryptocurrency, newItem: Cryptocurrency): Boolean {
            return oldItem == newItem
        }
    }
}