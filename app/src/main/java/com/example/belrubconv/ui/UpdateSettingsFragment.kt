package com.example.belrubconv.update

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.belrubconv.databinding.FragmentUpdateBinding
import com.example.belrubconv.utils.Logger
import kotlinx.coroutines.launch

class UpdateSettingsFragment : Fragment() {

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
        binding.checkUpdatesButton.setOnClickListener {
            val updateManager = UpdateManager(requireContext())
            val updateInfo = updateManager.checkForUpdates()

            if (updateInfo != null) {
                binding.updateStatusTextView.text = "Обновление доступно: ${updateInfo.versionName}"
                binding.updateStatusTextView.visibility = View.VISIBLE

                if (updateInfo.updateAvailable) {
                    binding.downloadButton.visibility = View.VISIBLE
                    binding.installButton.visibility = View.VISIBLE
                }
            } else {
                binding.updateStatusTextView.text = "Обновлений нет"
                binding.updateStatusTextView.visibility = View.VISIBLE
            }
        }

        binding.downloadButton.setOnClickListener {
            val updateManager = UpdateManager(requireContext())
            val latestVersion = updateManager.getLatestVersion()
            if (latestVersion != null) {
                updateManager.downloadUpdate(latestVersion)
            }
        }

        binding.installButton.setOnClickListener {
            val updateManager = UpdateManager(requireContext())
            val latestVersion = updateManager.getLatestVersion()
            if (latestVersion != null) {
                updateManager.installUpdate()
            }
        }

        binding.dismissButton.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}