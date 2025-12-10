package com.crypto.shop.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.crypto.shop.R
import com.crypto.shop.data.models.Transaction
import com.crypto.shop.databinding.ItemTransactionBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = getItem(position)
        holder.bind(transaction)
    }

    class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.transactionType.text = when (transaction.type) {
                "BUY" -> "Покупка"
                "SELL" -> "Продажа"
                else -> transaction.type
            }

            binding.transactionCrypto.text = transaction.cryptocurrency
            binding.transactionAmount.text = String.format("%.6f", transaction.amount)

            val formatter = NumberFormat.getCurrencyInstance(Locale.US)
            binding.transactionPrice.text = formatter.format(transaction.price)
            binding.transactionTotal.text = formatter.format(transaction.total)

            val date = Date(transaction.timestamp)
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            binding.transactionDate.text = dateFormat.format(date)

            // Set color based on transaction type
            val color = when (transaction.type) {
                "BUY" -> ContextCompat.getColor(binding.root.context, R.color.green)
                "SELL" -> ContextCompat.getColor(binding.root.context, R.color.red)
                else -> ContextCompat.getColor(binding.root.context, R.color.black)
            }
            binding.transactionType.setTextColor(color)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}