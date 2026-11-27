package com.example.belrubconv.databinding

import android.view.View
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

@BindingAdapter("android:onClick")
fun setOnClickListener(view: View, listener: View.OnClickListener?) {
    view.setOnClickListener(listener)
}

@BindingAdapter("onNavigationClick")
fun setOnNavigationClick(view: View, destinationId: Int) {
    view.setOnClickListener {
        val navController = (view.context as? Fragment)?.findNavController()
        navController?.navigate(destinationId)
    }
}