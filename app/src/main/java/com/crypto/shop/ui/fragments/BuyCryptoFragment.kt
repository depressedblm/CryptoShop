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
import com.crypto.shop.databinding.FragmentBuyCryptoBinding
import com.crypto.shop.ui.adapters.CryptoAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BuyCryptoFragment : Fragment() {

    private var _binding: FragmentBuyCryptoBinding? = null
    private val binding get() = _binding!!

    private val viewModel by lazy { (requireActivity().application as App).sharedViewModel }

    private lateinit var adapter: CryptoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBuyCryptoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = CryptoAdapter { crypto ->
            showBuyDialog(crypto)
        }
        binding.cryptoRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.cryptoRecyclerView.adapter = adapter

        binding.cryptoRecyclerView.addItemDecoration(
            androidx.recyclerview.widget.DividerItemDecoration(
                requireContext(),
                LinearLayoutManager.VERTICAL
            )
        )
    }

    private fun observeData() {
        // Показываем прогресс бар при начале загрузки
        binding.progressBar.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cryptocurrencies.collectLatest { cryptos ->
                adapter.submitList(cryptos)

                // Обновляем UI в зависимости от состояния данных
                if (cryptos.isNotEmpty()) {
                    binding.progressBar.visibility = View.GONE
                    binding.emptyState.visibility = View.GONE
                    binding.cryptoRecyclerView.visibility = View.VISIBLE
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.emptyState.visibility = View.VISIBLE
                    binding.cryptoRecyclerView.visibility = View.GONE
                }
            }
        }
    }

    private fun showBuyDialog(crypto: com.crypto.shop.data.models.Cryptocurrency) {
        // Проверяем, авторизован ли пользователь
        if (viewModel.currentUser.value == null) {
            Toast.makeText(requireContext(), "Сначала войдите в систему", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = BuySellDialogFragment.newInstance(
            type = "BUY",
            crypto = crypto,
            onConfirm = { amount ->
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.buyCryptocurrency(crypto.id, amount) { success ->
                        if (success) {
                            Toast.makeText(requireContext(), "Покупка ${crypto.name} успешна!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Недостаточно средств для покупки", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
        dialog.show(parentFragmentManager, "buy_dialog")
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