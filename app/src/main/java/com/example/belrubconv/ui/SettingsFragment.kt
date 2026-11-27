package com.example.belrubconv.update

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.belrubconv.databinding.FragmentSettingsBinding
import com.example.belrubconv.utils.Logger
import com.example.belrubconv.utils.UpdatePreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
        setupUI()
    }

    private fun setupUI() {
        binding.autoUpdateSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            Logger.debug("Auto update: $isChecked")
            UpdatePreferencesManager(requireContext()).saveAutoUpdateEnabled(isChecked)
            Toast.makeText(requireContext(), "Автоматические проверки: $isChecked", Toast.LENGTH_SHORT).show()
        }

        binding.wifiOnlySwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            Logger.debug("WiFi only update: $isChecked")
            UpdatePreferencesManager(requireContext()).saveWifiOnlyUpdate(isChecked)
            Toast.makeText(requireContext(), "Только Wi-Fi: $isChecked", Toast.LENGTH_SHORT).show()
        }

        binding.manualCheckButton.setOnClickListener {
            checkForUpdates()
        }

        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    private fun checkForUpdates() {
        val prefs = UpdatePreferencesManager(requireContext())
        val lastCheck = prefs.getLastUpdateTime()
        val now = System.currentTimeMillis()

        if (now - lastCheck > 86400000) { // 24 hours
            CoroutineScope(Dispatchers.IO).launch {
                val updateInfo = UpdateManager.checkForUpdates()
                if (updateInfo != null) {
                    CoroutineScope(Dispatchers.Main).launch {
                        binding.updateStatusTextView.text = "Доступно обновление: ${updateInfo.versionName}"
                        binding.updateStatusTextView.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}