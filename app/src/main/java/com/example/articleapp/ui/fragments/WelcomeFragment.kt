package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentWelcomeBinding

class WelcomeFragment : Fragment(R.layout.fragment_welcome) {

    private var _binding: FragmentWelcomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWelcomeBinding.bind(view)

        val activity = requireActivity() as MainActivity

        binding.getStartedMaterialButton.setOnClickListener { activity.openGetStarted() }
        binding.loginMaterialButton.setOnClickListener { activity.openLogIn() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}