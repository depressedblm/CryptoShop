package com.crypto.shop.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.crypto.shop.App
import com.crypto.shop.R
import com.crypto.shop.databinding.FragmentProfileBinding
import com.crypto.shop.ui.activities.LoginActivity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel by lazy { (requireActivity().application as App).sharedViewModel }

    private var lastBalance: Double = 0.0
    private var lastPortfolioValue: Double = 0.0
    private var lastPrices: Map<String, Double> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeData()
        setupClickListeners()
    }

    private fun observeData() {
        // Отслеживаем изменения пользователя
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                user?.let {
                    binding.usernameTextView.text = it.username
                    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
                    binding.balanceTextView.text = formatter.format(it.balance)

                    // Показываем изменение баланса
                    showBalanceChange(it.balance)
                }
            }
        }

        // Отслеживаем изменения портфеля криптовалют
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.userCryptocurrencies.collect { userCryptos ->
                updatePortfolioInfo(userCryptos, viewModel.cryptocurrencies.value)
            }
        }

        // Также отслеживаем изменения цен криптовалют для пересчета портфеля
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cryptocurrencies.collect { cryptos ->
                updatePortfolioInfo(viewModel.userCryptocurrencies.value, cryptos)
                // Показываем уведомление об изменении цен
                showPriceChanges(cryptos)
            }
        }
    }

    private fun updatePortfolioInfo(
        userCryptos: List<com.crypto.shop.data.models.UserCrypto>,
        allCryptos: List<com.crypto.shop.data.models.Cryptocurrency>
    ) {
        val cryptoCount = userCryptos.size
        binding.cryptoCountText.text = cryptoCount.toString()

        val totalPortfolioValue = calculatePortfolioValue(userCryptos, allCryptos)
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        binding.portfolioValueText.text = formatter.format(totalPortfolioValue)

        // Показываем изменение стоимости портфеля
        showPortfolioValueChange(totalPortfolioValue)

        // Обновляем детали портфеля
        updatePortfolioDetails(userCryptos, allCryptos)
    }

    private fun calculatePortfolioValue(
        userCryptos: List<com.crypto.shop.data.models.UserCrypto>,
        allCryptos: List<com.crypto.shop.data.models.Cryptocurrency>
    ): Double {
        var total = 0.0
        userCryptos.forEach { userCrypto ->
            val crypto = allCryptos.find { it.id == userCrypto.cryptoId }
            crypto?.let {
                total += it.price * userCrypto.amount
            }
        }
        return total
    }

    private fun updatePortfolioDetails(
        userCryptos: List<com.crypto.shop.data.models.UserCrypto>,
        allCryptos: List<com.crypto.shop.data.models.Cryptocurrency>
    ) {
        if (userCryptos.isEmpty()) {
            binding.portfolioDetailsText.visibility = View.GONE
            return
        }

        binding.portfolioDetailsText.visibility = View.VISIBLE
        val portfolioDetails = buildString {
            userCryptos.forEach { userCrypto ->
                val crypto = allCryptos.find { it.id == userCrypto.cryptoId }
                crypto?.let {
                    val value = it.price * userCrypto.amount
                    append("${crypto.name}: ${String.format("%.6f", userCrypto.amount)} (${NumberFormat.getCurrencyInstance(Locale.US).format(value)})\n")
                }
            }
        }
        binding.portfolioDetailsText.text = portfolioDetails.trim()
    }

    // Новая функция для показа изменений баланса
    private fun showBalanceChange(newBalance: Double) {
        if (lastBalance > 0) {
            val change = newBalance - lastBalance
            if (Math.abs(change) > 0.01) { // Показываем только значительные изменения
                val changeText = if (change > 0) {
                    "▲ +${NumberFormat.getCurrencyInstance(Locale.US).format(change)}"
                } else {
                    "▼ ${NumberFormat.getCurrencyInstance(Locale.US).format(change)}"
                }

                // Показываем цветом изменение
                val color = if (change > 0) {
                    ContextCompat.getColor(requireContext(), R.color.green)
                } else {
                    ContextCompat.getColor(requireContext(), R.color.red)
                }
                binding.balanceTextView.setTextColor(color)

                // Через 2 секунды возвращаем обычный цвет
                binding.balanceTextView.postDelayed({
                    binding.balanceTextView.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                }, 2000)

                Toast.makeText(requireContext(), "Баланс: $changeText", Toast.LENGTH_SHORT).show()
            }
        }
        lastBalance = newBalance
    }

    // Новая функция для показа изменений стоимости портфеля
    private fun showPortfolioValueChange(newPortfolioValue: Double) {
        if (lastPortfolioValue > 0) {
            val change = newPortfolioValue - lastPortfolioValue
            if (Math.abs(change) > 0.01) { // Показываем только значительные изменения
                val changePercent = if (lastPortfolioValue > 0) {
                    (change / lastPortfolioValue) * 100
                } else 0.0

                val changeText = if (change > 0) {
                    "▲ +${NumberFormat.getCurrencyInstance(Locale.US).format(change)} (${String.format("%.2f", changePercent)}%)"
                } else {
                    "▼ ${NumberFormat.getCurrencyInstance(Locale.US).format(change)} (${String.format("%.2f", changePercent)}%)"
                }

                // Показываем цветом изменение
                val color = if (change > 0) {
                    ContextCompat.getColor(requireContext(), R.color.green)
                } else {
                    ContextCompat.getColor(requireContext(), R.color.red)
                }
                binding.portfolioValueText.setTextColor(color)

                // Через 2 секунды возвращаем обычный цвет
                binding.portfolioValueText.postDelayed({
                    binding.portfolioValueText.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                }, 2000)
            }
        }
        lastPortfolioValue = newPortfolioValue
    }

    // Новая функция для показа изменений цен
    private fun showPriceChanges(cryptos: List<com.crypto.shop.data.models.Cryptocurrency>) {
        val currentPrices = cryptos.associate { it.id to it.price }

        if (lastPrices.isNotEmpty()) {
            var significantChanges = 0

            cryptos.forEach { crypto ->
                val lastPrice = lastPrices[crypto.id] ?: return@forEach
                val change = crypto.price - lastPrice
                val changePercent = (change / lastPrice) * 100

                if (Math.abs(changePercent) > 0.1) { // Показываем только значительные изменения (>0.1%)
                    significantChanges++
                    val symbol = if (change > 0) "▲" else "▼"
                    val message = "${crypto.name} $symbol ${"%.2f".format(Math.abs(changePercent))}%"
                    println("Цена изменилась: $message")
                }
            }

            if (significantChanges > 0) {
                Toast.makeText(requireContext(), "Изменение цен: $significantChanges криптовалют", Toast.LENGTH_SHORT).show()
            }
        }
        lastPrices = currentPrices
    }

    private fun setupClickListeners() {
        binding.logoutButton.setOnClickListener {
            viewModel.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        binding.refreshButton.setOnClickListener {
            viewModel.refreshData()
            Toast.makeText(requireContext(), "Данные обновлены", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем данные при возвращении на фрагмент
        viewModel.refreshData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}