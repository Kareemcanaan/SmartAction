package com.smartaction.app.presentation.processtext

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.smartaction.app.di.ViewModelFactory
import com.smartaction.app.domain.model.IntentCategory
import com.smartaction.app.presentation.main.MainActivity
import kotlinx.coroutines.launch

class ProcessTextActivity : AppCompatActivity() {

    private val viewModel: ProcessTextViewModel by viewModels { ViewModelFactory.getInstance(this) }
    private var bottomSheet: ProcessTextBottomSheet? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val selectedText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()

        if (selectedText.isNullOrBlank()) {
            finish()
            return
        }

        // Check if model is available before showing UI
        if (!viewModel.isModelAvailable()) {
            showModelNotAvailableDialog()
            return
        }

        showBottomSheet(selectedText)
        observeState()
        
        viewModel.processText(selectedText)
    }

    private fun showModelNotAvailableDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("AI Model Required")
            .setMessage("SmartAction requires the AI model to be downloaded first.\n\nOpen the app to download the model (~1.5GB).")
            .setPositiveButton("Open App") { _, _ ->
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showBottomSheet(text: String) {
        bottomSheet = ProcessTextBottomSheet.newInstance(text)
        bottomSheet?.show(supportFragmentManager, ProcessTextBottomSheet.TAG)
        
        bottomSheet?.setOnDismissListener {
            finish()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    bottomSheet?.updateState(state)
                    
                    if (state is ProcessTextUiState.Success) {
                        bottomSheet?.setActionClickListener { category, text ->
                            handleAction(category, text)
                        }
                    }
                }
            }
        }
    }

    private fun handleAction(category: IntentCategory, text: String) {
        when (category) {
            IntentCategory.NAVIGATION -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$text"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
            IntentCategory.SHOPPING -> {
                val intent = Intent(Intent.ACTION_VIEW, 
                    Uri.parse("https://www.amazon.com/s?k=${Uri.encode(text)}"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
            IntentCategory.CODING -> {
                val intent = Intent(Intent.ACTION_VIEW, 
                    Uri.parse("https://stackoverflow.com/search?q=${Uri.encode(text)}"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
            IntentCategory.GENERAL -> {
                val intent = Intent(Intent.ACTION_WEB_SEARCH)
                intent.putExtra("query", text)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        bottomSheet = null
    }
}
