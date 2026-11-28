package com.example.belrubconv.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.belrubconv.R
import com.example.belrubconv.databinding.FragmentSettingsBinding
import com.example.belrubconv.update.UpdateManager
import com.example.belrubconv.update.UpdatePreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

        binding.checkUpdatesButton.setOnClickListener {
            checkForUpdates()
        }

        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun checkForUpdates() {
        val prefs = UpdatePreferencesManager(requireContext())
        val lastCheck = prefs.getLastUpdateTime()
        val now = System.currentTimeMillis()

        if (now - lastCheck > 86400000) { // 24 hours
            CoroutineScope(Dispatchers.IO).launch {
                val updateManager = UpdateManager(requireContext())
                val updateInfo = updateManager.checkForUpdates()
                withContext(Dispatchers.Main) {
                    if (updateInfo != null && updateInfo.updateAvailable) {
                        binding.updateStatusTextView.text = "Доступно обновление: ${updateInfo.latestVersion.versionName}"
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