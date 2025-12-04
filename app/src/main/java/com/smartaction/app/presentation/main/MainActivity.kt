package com.smartaction.app.presentation.main

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.smartaction.app.databinding.ActivityMainBinding
import com.smartaction.app.di.ViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels { ViewModelFactory.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeState()
    }

    private fun setupUI() {
        binding.btnDownload.setOnClickListener {
            viewModel.downloadModel()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retryDownload()
        }

        binding.btnSkip.setOnClickListener {
            viewModel.skipDownload()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun updateUI(state: MainUiState) {
        when (state) {
            is MainUiState.Checking -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.tvStatus.text = "Checking model status..."
                binding.tvDescription.visibility = View.GONE
                binding.btnDownload.visibility = View.GONE
                binding.btnSkip.visibility = View.GONE
                binding.btnRetry.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
            is MainUiState.NeedsDownload -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "Enable AI Features?"
                binding.tvDescription.text = "Download Gemma 2B model (~1.5GB) for on-device AI classification.\n\n✓ 100% private - no data sent to servers\n✓ Works offline after download\n✓ One-time download"
                binding.tvDescription.visibility = View.VISIBLE
                binding.btnDownload.visibility = View.VISIBLE
                binding.btnSkip.visibility = View.VISIBLE
                binding.btnRetry.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
            is MainUiState.Skipped -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "AI Features Disabled"
                binding.tvDescription.text = "The app will not process text selections without the AI model.\n\nYou can download it anytime from this screen."
                binding.tvDescription.visibility = View.VISIBLE
                binding.btnDownload.text = "Download Model Now"
                binding.btnDownload.visibility = View.VISIBLE
                binding.btnSkip.visibility = View.GONE
                binding.btnRetry.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
            is MainUiState.Downloading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.progressBar.isIndeterminate = false
                binding.progressBar.progress = state.progress
                binding.tvStatus.text = "Downloading model... ${state.progress}%"
                binding.tvDescription.visibility = View.GONE
                binding.btnDownload.visibility = View.GONE
                binding.btnSkip.visibility = View.GONE
                binding.btnRetry.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
            is MainUiState.Ready -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "✓ Ready!"
                binding.tvDescription.text = "Select text in any app to use SmartAction.\n\nThe app will appear in the text selection menu."
                binding.tvDescription.visibility = View.VISIBLE
                binding.btnDownload.visibility = View.GONE
                binding.btnSkip.visibility = View.GONE
                binding.btnRetry.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
            is MainUiState.Error -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "Error occurred"
                binding.tvDescription.visibility = View.GONE
                binding.tvError.text = state.message
                binding.tvError.visibility = View.VISIBLE
                binding.btnDownload.visibility = View.GONE
                binding.btnSkip.visibility = View.GONE
                binding.btnRetry.visibility = View.VISIBLE
            }
        }
    }
}
