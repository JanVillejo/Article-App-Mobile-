package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.articleapp.R
import com.example.articleapp.ui.main.MainActivity

class AboutFragment : Fragment(R.layout.fragment_about) {
    override fun onStart() {
        super.onStart()
        (requireActivity() as MainActivity).apply {
            setToolbarVisible(true)
            showBackArrow(true)
        }
    }
    override fun onStop() {
        (requireActivity() as MainActivity).apply {
            showBackArrow(false)
            setToolbarVisible(false)
        }
        super.onStop()
    }
}
