package com.crypto.shop.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.crypto.shop.App
import com.crypto.shop.databinding.FragmentMyCryptoBinding
import com.crypto.shop.ui.adapters.UserCryptoAdapter
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MyCryptoFragment : Fragment() {

    private var _binding: FragmentMyCryptoBinding? = null
    private val binding get() = _binding!!

    private val viewModel by lazy { (requireActivity().application as App).sharedViewModel }

    private lateinit var adapter: UserCryptoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyCryptoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()
        checkAuthentication()
    }

    private fun setupRecyclerView() {
        adapter = UserCryptoAdapter { userCrypto ->
            showSellDialog(userCrypto)
        }
        binding.myCryptoRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.myCryptoRecyclerView.adapter = adapter

        binding.myCryptoRecyclerView.addItemDecoration(
            androidx.recyclerview.widget.DividerItemDecoration(
                requireContext(),
                LinearLayoutManager.VERTICAL
            )
        )
    }

    private fun observeData() {
        // Показываем прогресс бар при начале загрузки
        binding.progressBar.visibility = View.VISIBLE

        // Объединяем потоки пользовательских криптовалют и всех криптовалют для расчета баланса
        viewLifecycleOwner.lifecycleScope.launch {
            combine(
                viewModel.userCryptocurrencies,
                viewModel.cryptocurrencies
            ) { userCryptos, allCryptos ->
                Pair(userCryptos, allCryptos)
            }.collect { (userCryptos, allCryptos) ->
                adapter.submitList(userCryptos)
                updateTotalBalance(userCryptos, allCryptos)

                // Показываем/скрываем состояния
                binding.progressBar.visibility = View.GONE
                if (viewModel.currentUser.value == null) {
                    binding.notLoggedInState.visibility = View.VISIBLE
                    binding.myCryptoRecyclerView.visibility = View.GONE
                    binding.totalBalanceCard.visibility = View.GONE
                    binding.emptyState.visibility = View.GONE
                } else if (userCryptos.isEmpty()) {
                    binding.notLoggedInState.visibility = View.GONE
                    binding.myCryptoRecyclerView.visibility = View.GONE
                    binding.totalBalanceCard.visibility = View.GONE
                    binding.emptyState.visibility = View.VISIBLE
                } else {
                    binding.notLoggedInState.visibility = View.GONE
                    binding.myCryptoRecyclerView.visibility = View.VISIBLE
                    binding.totalBalanceCard.visibility = View.VISIBLE
                    binding.emptyState.visibility = View.GONE
                }
            }
        }

        // Отслеживаем текущего пользователя
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentUser.collect { user ->
                if (user != null) {
                    // Пользователь авторизован, загружаем его данные
                    binding.notLoggedInState.visibility = View.GONE
                    binding.welcomeText.text = "Добро пожаловать, ${user.username}!"
                } else {
                    // Пользователь не авторизован
                    binding.notLoggedInState.visibility = View.VISIBLE
                    binding.myCryptoRecyclerView.visibility = View.GONE
                    binding.totalBalanceCard.visibility = View.GONE
                    binding.emptyState.visibility = View.GONE
                }
            }
        }
    }

    private fun checkAuthentication() {
        if (viewModel.currentUser.value == null) {
            binding.notLoggedInState.visibility = View.VISIBLE
            binding.myCryptoRecyclerView.visibility = View.GONE
            binding.totalBalanceCard.visibility = View.GONE
        }
    }

    private fun updateTotalBalance(userCryptos: List<com.crypto.shop.data.models.UserCrypto>, allCryptos: List<com.crypto.shop.data.models.Cryptocurrency>) {
        var total = 0.0

        userCryptos.forEach { userCrypto ->
            val crypto = allCryptos.find { it.id == userCrypto.cryptoId }
            crypto?.let {
                total += it.price * userCrypto.amount
            }
        }

        binding.totalBalanceTextView.text = String.format("$%.2f", total)
        binding.cryptoCountText.text = "Криптовалюты: ${userCryptos.size}"
    }

    private fun showSellDialog(userCrypto: com.crypto.shop.data.models.UserCrypto) {
        val crypto = viewModel.cryptocurrencies.value.find { it.id == userCrypto.cryptoId }
        crypto?.let {
            val dialog = BuySellDialogFragment.newInstance(
                type = "SELL",
                crypto = it,
                maxAmount = userCrypto.amount,
                onConfirm = { amount ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        viewModel.sellCryptocurrency(userCrypto.cryptoId, amount) { success ->
                            if (success) {
                                Toast.makeText(requireContext(), "Продажа ${it.name} успешна!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Ошибка при продаже", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
            dialog.show(parentFragmentManager, "sell_dialog")
        } ?: run {
            Toast.makeText(requireContext(), "Ошибка: криптовалюта не найдена", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем данные при возвращении на фрагмент
        if (viewModel.currentUser.value != null) {
            viewModel.refreshData()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}