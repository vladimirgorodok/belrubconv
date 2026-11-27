package com.example.belrubconv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.belrubconv.R
import com.example.belrubconv.databinding.FragmentCurrencyConverterBinding
import com.example.belrubconv.viewmodel.CurrencyViewModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class CurrencyConverterFragment : Fragment() {
    private var _binding: FragmentCurrencyConverterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CurrencyViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCurrencyConverterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        observeViewModel()
        
        // Load exchange rate when fragment is created
        viewModel.loadExchangeRate()
    }

    private fun setupUI() {
        binding.convertButton.setOnClickListener {
            val amount = binding.amountEditText.text.toString().toDoubleOrNull()
            if (amount != null) {
                viewModel.convertCurrency(amount)
            } else {
                Toast.makeText(requireContext(), "Введите корректную сумму", Toast.LENGTH_SHORT).show()
            }
        }

        binding.retryButton.setOnClickListener {
            viewModel.clearError()
            viewModel.loadExchangeRate()
        }
    }

    private fun observeViewModel() {
        viewModel.exchangeRate.observe(viewLifecycleOwner) { rate ->
            binding.rateTextView.text = "1 BYN = $rate RUB"
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.convertButton.isEnabled = !isLoading
            binding.amountEditText.isEnabled = !isLoading
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                binding.errorTextView.text = error
                binding.errorTextView.visibility = View.VISIBLE
                binding.retryButton.visibility = View.VISIBLE
            } else {
                binding.errorTextView.visibility = View.GONE
                binding.retryButton.visibility = View.GONE
            }
        }

        viewModel.convertedAmount.observe(viewLifecycleOwner) { convertedAmount ->
            binding.resultTextView.text = "Результат: $convertedAmount RUB"
            binding.resultTextView.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}