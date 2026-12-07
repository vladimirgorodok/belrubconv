package com.example.belrubconv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.belrubconv.BuildConfig
import com.example.belrubconv.database.ExchangeRateDatabaseHelper
import com.example.belrubconv.databinding.FragmentSettingsBinding
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.update.UpdatePreferencesManager
import com.example.belrubconv.utils.DateUtils
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSwitches()
        setupButtons()
        showStatus()
    }

    private fun setupSwitches() {
        val prefs = UpdatePreferencesManager(requireContext())
        binding.autoUpdateSwitch.isChecked = prefs.isAutoUpdateEnabled()
        binding.wifiOnlySwitch.isChecked = prefs.isWifiOnlyUpdate()

        binding.autoUpdateSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.saveAutoUpdateEnabled(isChecked)
            Logger.debug("Auto update enabled: $isChecked")
        }

        binding.wifiOnlySwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.saveWifiOnlyUpdate(isChecked)
            Logger.debug("Wifi only update: $isChecked")
        }
    }

    private fun setupButtons() {
        binding.checkUpdatesButton.setOnClickListener { runUpdateCheck(force = false) }
        binding.manualCheckButton.setOnClickListener { runUpdateCheck(force = true) }
        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun runUpdateCheck(force: Boolean) {
        val prefs = UpdatePreferencesManager(requireContext())
        val lastCheck = prefs.getLastUpdateTime()
        val now = System.currentTimeMillis()

        if (!force && now - lastCheck < 24 * 60 * 60 * 1000L) {
            showStatus("Последняя проверка была недавно")
            return
        }

        binding.checkUpdatesButton.isEnabled = false
        binding.manualCheckButton.isEnabled = false
        showStatus("Проверка обновлений...")

        viewLifecycleOwner.lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) {
                UpdateManager(requireContext().applicationContext).checkForUpdatesBlocking()
            }
            prefs.saveLastUpdateTime(System.currentTimeMillis())

            showStatus(
                when {
                    response == null -> "Не удалось проверить обновления: нет связи с сервером"
                    response.updateAvailable ->
                        "Доступна версия ${response.latestVersion.versionName}"
                    else -> "У вас актуальная версия ${BuildConfig.VERSION_NAME}"
                }
            )
            binding.checkUpdatesButton.isEnabled = true
            binding.manualCheckButton.isEnabled = true
        }
    }

    private fun showStatus(text: String? = null) {
        val prefs = UpdatePreferencesManager(requireContext())
        val lastCheck = prefs.getLastUpdateTime()

        binding.updateStatusTextView.text = text ?: if (lastCheck > 0) {
            "Последняя проверка: ${DateUtils.formatDateTime(Date(lastCheck))}"
        } else {
            "Проверка ещё не выполнялась"
        }

        val lastRate = runCatching {
            ExchangeRateDatabaseHelper(requireContext()).getLatestExchangeRateTimestamp()
        }.getOrDefault(0L)

        binding.settingsLastUpdateTextView.text = buildString {
            append(if (lastCheck > 0) DateUtils.formatDateTime(Date(lastCheck)) else "---")
            append(" • текущая версия ")
            append(BuildConfig.VERSION_NAME)
            if (lastRate > 0) {
                append("\nкурс от ")
                append(DateUtils.formatDateTime(Date(lastRate)))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
