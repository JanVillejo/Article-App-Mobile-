package com.example.articleapp.ui.auth.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.articleapp.databinding.ActivitySplashscreenBinding
import com.example.articleapp.ui.auth.viewmodel.SplashViewModel
import com.example.articleapp.ui.auth.viewmodel.SplashViewState
import com.example.articleapp.ui.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashscreenBinding
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashscreenBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        observeRefreshToken()
        viewModel.doRefreshToken()
    }

    private fun observeRefreshToken() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.splashStateFlow.collect { viewState ->
                    handleViewState(viewState)
                }
            }
        }
    }

    private fun handleViewState(viewState: SplashViewState) {
        when (viewState) {
            is SplashViewState.Loading -> Unit

            is SplashViewState.SuccessRefreshToken -> {
                val intent = MainActivity.getIntent(this)
                startActivity(intent)
                finish()
            }

            is SplashViewState.PopupError -> {
                val intent = MainActivity.getIntent(this)
                startActivity(intent)
                finish()
            }

            is SplashViewState.Idle -> Unit
        }
    }

    companion object {
        fun getIntent(context: Context): Intent {
            return Intent(context, SplashScreenActivity::class.java)
        }
    }
}