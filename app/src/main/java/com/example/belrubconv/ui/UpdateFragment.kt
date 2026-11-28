package com.example.belrubconv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.belrubconv.databinding.FragmentUpdateBinding
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.utils.Logger

class UpdateFragment : Fragment() {

    private var _binding: FragmentUpdateBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
    }

    private fun setupUI() {
        binding.checkButton.setOnClickListener { checkForUpdates() }
        binding.downloadButton.setOnClickListener { downloadUpdate() }
        binding.installButton.setOnClickListener { installUpdate() }
    }

    private fun checkForUpdates() {
        Logger.info("Checking for updates...")
        binding.progressBar.visibility = View.VISIBLE
        binding.checkButton.isEnabled = false

        val updateManager = UpdateManager(requireContext())
        val updateResponse = updateManager.checkForUpdates()

        if (updateResponse != null) {
            binding.updateStatusTextView.text = "Доступно обновление: ${updateResponse.latestVersion.versionName}"
            binding.updateStatusTextView.visibility = View.VISIBLE
            binding.updateAvailableTextView.visibility = if (updateResponse.updateAvailable) View.VISIBLE else View.GONE
            binding.updateRequiredTextView.visibility = if (updateResponse.updateRequired) View.VISIBLE else View.GONE
        } else {
            binding.updateStatusTextView.text = "Обновлений нет"
            binding.updateStatusTextView.visibility = View.VISIBLE
            binding.updateAvailableTextView.visibility = View.GONE
            binding.updateRequiredTextView.visibility = View.GONE
        }

        binding.progressBar.visibility = View.GONE
        binding.checkButton.isEnabled = true
    }

    private fun downloadUpdate() {
        val updateManager = UpdateManager(requireContext())
        binding.progressBar.visibility = View.VISIBLE
        binding.downloadButton.isEnabled = false

        updateManager.checkForUpdates()?.let { response ->
            if (response.updateAvailable) {
                updateManager.downloadUpdate(response.latestVersion)
            }
        }
    }

    private fun installUpdate() {
        Logger.info("Installing update...")
        binding.progressBar.visibility = View.VISIBLE

        val updateManager = UpdateManager(requireContext())
        updateManager.installUpdate()

        binding.progressBar.visibility = View.GONE
        binding.installButton.isEnabled = false
    }

    private fun observeViewModel() {
        // Placeholder for ViewModel integration
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}