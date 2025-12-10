package com.crypto.shop.ui.fragments

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.crypto.shop.data.models.Cryptocurrency
import com.crypto.shop.databinding.DialogBuySellBinding
import java.text.NumberFormat
import java.util.*

class BuySellDialogFragment : DialogFragment() {

    private lateinit var binding: DialogBuySellBinding

    private val type: String by lazy { arguments?.getString(ARG_TYPE) ?: "BUY" }
    private val crypto: Cryptocurrency by lazy {
        arguments?.getParcelable<Cryptocurrency>(ARG_CRYPTO) ?: throw IllegalArgumentException("Crypto is required")
    }
    private val maxAmount: Double by lazy { arguments?.getDouble(ARG_MAX_AMOUNT, Double.MAX_VALUE) ?: Double.MAX_VALUE }

    companion object {
        private const val ARG_TYPE = "type"
        private const val ARG_CRYPTO = "crypto"
        private const val ARG_MAX_AMOUNT = "max_amount"

        fun newInstance(type: String, crypto: Cryptocurrency, maxAmount: Double = Double.MAX_VALUE, onConfirm: (Double) -> Unit): BuySellDialogFragment {
            val args = Bundle().apply {
                putString(ARG_TYPE, type)
                putParcelable(ARG_CRYPTO, crypto)
                putDouble(ARG_MAX_AMOUNT, maxAmount)
            }
            val fragment = BuySellDialogFragment()
            fragment.arguments = args
            fragment.onConfirm = onConfirm
            return fragment
        }
    }

    private lateinit var onConfirm: (Double) -> Unit

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogBuySellBinding.inflate(layoutInflater)

        val title = if (type == "BUY") "Купить ${crypto.name}" else "Продать ${crypto.name}"
        val buttonText = if (type == "BUY") "Купить" else "Продать"

        binding.titleTextView.text = title
        binding.confirmButton.text = buttonText

        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        binding.currentPriceTextView.text = "Текущая цена: ${formatter.format(crypto.price)}"

        if (type == "SELL") {
            binding.maxAmountTextView.visibility = android.view.View.VISIBLE
            binding.maxAmountTextView.text = "Доступно: ${String.format("%.6f", maxAmount)}"
        }

        binding.amountEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateTotal()
            }
        })

        binding.confirmButton.setOnClickListener {
            val amountText = binding.amountEditText.text.toString()
            if (amountText.isEmpty()) {
                Toast.makeText(requireContext(), "Введите количество", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toDoubleOrNull() ?: 0.0
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Количество должно быть больше 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (type == "SELL" && amount > maxAmount) {
                Toast.makeText(requireContext(), "Недостаточно средств", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onConfirm(amount)
            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        calculateTotal()

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }

    private fun calculateTotal() {
        val amountText = binding.amountEditText.text.toString()
        val amount = amountText.toDoubleOrNull() ?: 0.0
        val total = amount * crypto.price
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        binding.totalTextView.text = "Общая стоимость: ${formatter.format(total)}"
        binding.confirmButton.isEnabled = amount > 0
    }
}