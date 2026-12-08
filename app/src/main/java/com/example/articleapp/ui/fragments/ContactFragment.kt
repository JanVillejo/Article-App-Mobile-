package com.example.articleapp.ui.fragments

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.articleapp.R
import com.example.articleapp.databinding.FragmentContactBinding
import com.example.articleapp.ui.main.MainActivity
import com.example.articleapp.utils.setOnSingleClickListener

class ContactFragment : Fragment(R.layout.fragment_contact) {
    private var _binding: FragmentContactBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentContactBinding.bind(view)
        binding.contactSendMaterialButton.setOnSingleClickListener {
            val email = binding.contactEmailEditText.text.toString().trim()
            if (binding.contactNameEditText.text.isNullOrBlank() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() ||
                binding.contactSubjectEditText.text.isNullOrBlank() ||
                binding.contactMessageEditText.text.isNullOrBlank()
            ) {
                Toast.makeText(requireContext(), "Please complete all fields with a valid email.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Contact form. Message submission will be enabled when the API is available.", Toast.LENGTH_LONG).show()
            }
        }
    }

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
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
