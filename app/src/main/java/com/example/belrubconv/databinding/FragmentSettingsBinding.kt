package com.example.belrubconv.databinding

import android.view.View
import androidx.databinding.BindingAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.fragment.viewModels

fun Fragment.settingsBinding(): FragmentSettingsBinding? {
    return (this as? Fragment)?.findViewById(R.id.settings_fragment)?.let {
        FragmentSettingsBinding(it)
    }
}

fun Fragment.updateInfoBinding(): FragmentSettingsBinding? {
    return (this as? Fragment)?.findViewById(R.id.settings_fragment)?.let {
        FragmentSettingsBinding(it)
    }
}