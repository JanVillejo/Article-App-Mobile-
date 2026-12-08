package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentWelcomeBinding
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.setOnSingleClickListener

class WelcomeFragment : Fragment(R.layout.fragment_welcome) {
    private var _binding: FragmentWelcomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWelcomeBinding.bind(view)
        binding.loginMaterialButton.text = getString(R.string.login)
        binding.loginMaterialButton.setOnSingleClickListener {
            (requireActivity() as MainActivity).openLogIn()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
