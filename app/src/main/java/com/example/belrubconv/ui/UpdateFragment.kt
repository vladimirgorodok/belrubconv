package com.example.belrubconv.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.belrubconv.BuildConfig
import com.example.belrubconv.databinding.FragmentUpdateBinding
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.update.UpdatePreferencesManager
import com.example.belrubconv.utils.DateUtils
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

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
        resetResultState()
        setupUI()
    }

    private fun setupUI() {
        binding.checkButton.setOnClickListener { checkForUpdates() }
        binding.downloadButton.setOnClickListener { downloadUpdate() }
        binding.installButton.setOnClickListener { installUpdate() }
        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.checkUpdatesButton.visibility = View.GONE

        binding.updateCurrentVersion.text = "Текущая версия: ${BuildConfig.VERSION_NAME}"

        val lastCheck = UpdatePreferencesManager(requireContext()).getLastUpdateTime()
        binding.updateStatusTextView.text = if (lastCheck > 0) {
            "Последняя проверка: ${DateUtils.formatDateTime(Date(lastCheck))}"
        } else {
            "Проверка ещё не выполнялась"
        }

        val manager = UpdateManager(requireContext().applicationContext)
        binding.installButton.isEnabled = manager.getApkFile() != null
    }

    private fun resetResultState() {
        binding.progressBar.visibility = View.GONE
        binding.updateAvailableTextView.visibility = View.GONE
        binding.updateRequiredTextView.visibility = View.GONE
        binding.downloadButton.isEnabled = false
        binding.installButton.isEnabled = false
        binding.updateLatestVersion.text = "Доступная версия: —"
    }

    private fun checkForUpdates() {
        setBusy(true)
        binding.updateStatusTextView.text = "Проверка обновлений..."

        viewLifecycleOwner.lifecycleScope.launch {
            val manager = UpdateManager(requireContext().applicationContext)
            val response = withContext(Dispatchers.IO) { manager.checkForUpdatesBlocking() }

            UpdatePreferencesManager(requireContext()).saveLastUpdateTime(System.currentTimeMillis())

            if (response == null) {
                binding.updateStatusTextView.text =
                    "Не удалось проверить обновления. Проверьте подключение к интернету."
                setBusy(false)
                return@launch
            }

            binding.updateLatestVersion.text = "Доступная версия: ${response.latestVersion.versionName}"

            if (response.updateAvailable) {
                binding.updateAvailableTextView.visibility = View.VISIBLE
                binding.updateRequiredTextView.visibility =
                    if (response.updateRequired) View.VISIBLE else View.GONE
                binding.downloadButton.isEnabled = true
                binding.updateStatusTextView.text = buildString {
                    append("Доступно обновление ${response.latestVersion.versionName}")
                    if (response.latestVersion.changelog.isNotBlank()) {
                        append("\n\n")
                        append(response.latestVersion.changelog.trim().take(400))
                    }
                }
            } else {
                binding.updateAvailableTextView.visibility = View.GONE
                binding.updateRequiredTextView.visibility = View.GONE
                binding.updateStatusTextView.text = "У вас актуальная версия"
            }
            setBusy(false)
        }
    }

    private fun downloadUpdate() {
        setBusy(true)
        binding.updateStatusTextView.text = "Скачивание обновления..."

        viewLifecycleOwner.lifecycleScope.launch {
            val manager = UpdateManager(requireContext().applicationContext)
            val response = withContext(Dispatchers.IO) { manager.checkForUpdatesBlocking() }

            if (response?.updateAvailable == true) {
                manager.downloadUpdate(response.latestVersion)
                binding.updateStatusTextView.text =
                    "Скачивание запущено. Дождитесь уведомления и нажмите «Установить»."
                binding.installButton.isEnabled = false
            } else {
                binding.updateStatusTextView.text = "Обновлений нет"
            }
            setBusy(false)
        }
    }

    private fun installUpdate() {
        Logger.info("Installing update...")
        val manager = UpdateManager(requireContext().applicationContext)

        if (!manager.isUpdateDownloaded()) {
            binding.updateStatusTextView.text = "Обновление ещё не скачано"
            return
        }

        binding.updateStatusTextView.text = "Запуск установки..."

        try {
            manager.installUpdate()
        } catch (e: Exception) {
            Logger.error("Cannot start installer", e)
            binding.updateStatusTextView.text = "Не удалось запустить установщик: ${e.message}"
        }
    }

    private fun setBusy(busy: Boolean) {
        binding.progressBar.visibility = if (busy) View.VISIBLE else View.GONE
        binding.checkButton.isEnabled = !busy
        binding.downloadButton.isEnabled = !busy && binding.downloadButton.isEnabled
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
