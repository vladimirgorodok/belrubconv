package com.example.belrubconv.update

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import com.example.belrubconv.databinding.FragmentUpdateBinding
import com.example.belrubconv.ui.UpdateViewModel
import com.example.belrubconv.utils.Logger
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.utils.DateUtils
import kotlinx.coroutines.launch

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
        observeViewModel()
    }

    private fun setupUI() {
        binding.checkButton.setOnClickListener {
            checkForUpdates()
        }

        binding.downloadButton.setOnClickListener {
            downloadUpdate()
        }

        binding.installButton.setOnClickListener {
            installUpdate()
        }

        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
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
            binding.updateAvailableTextView.visibility = View.VISIBLE
            binding.updateRequiredTextView.visibility = View.VISIBLE
            binding.updateRequiredTextView.text = "Обновление обязательно"
        } else {
            binding.updateStatusTextView.text = "Обновлений нет"
            binding.updateStatusTextView.visibility = View.VISIBLE
            binding.updateAvailableTextView.visibility = View.GONE
            binding.updateRequiredTextView.visibility = View.GONE
        }
    }

    private fun downloadUpdate() {
        val updateManager = UpdateManager(requireContext())
        val latestVersion = updateManager.latestVersion

        if (latestVersion == null) {
            Logger.error("No latest version available")
            return
        }

        Logger.info("Downloading update: ${latestVersion.versionName}")
        binding.progressBar.visibility = View.VISIBLE
        binding.downloadButton.isEnabled = false

        updateManager.downloadUpdate(latestVersion)

        binding.downloadProgressTextView.text = "Скачивание..."
    }

    private fun installUpdate() {
        Logger.info("Installing update...")
        binding.progressBar.visibility = View.VISIBLE

        val updateManager = UpdateManager(requireContext())
        updateManager.installUpdate()

        binding.progressBar.visibility = View.GONE
        binding.installButton.isEnabled = false

        Logger.info("Update installed successfully")
    }

    private fun observeViewModel() {
        // Placeholder for ViewModel integration
        binding.checkButton.setOnClickListener {
            checkForUpdates()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}