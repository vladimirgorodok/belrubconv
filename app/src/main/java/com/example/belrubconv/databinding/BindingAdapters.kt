package com.example.belrubconv.databinding

import android.view.View
import androidx.databinding.BindingAdapter
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

@BindingAdapter("onNavigationClick")
fun setOnNavigationClick(view: View, destinationId: Int) {
    view.setOnClickListener {
        val navController = (view.context as? Fragment)?.findNavController()
        navController?.navigate(destinationId)
    }
}