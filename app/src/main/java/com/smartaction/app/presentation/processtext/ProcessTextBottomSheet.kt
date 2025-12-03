package com.smartaction.app.presentation.processtext

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.smartaction.app.databinding.BottomSheetProcessTextBinding
import com.smartaction.app.domain.model.IntentCategory

class ProcessTextBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetProcessTextBinding? = null
    private val binding get() = _binding!!

    private var selectedText: String = ""
    private var onDismissListener: (() -> Unit)? = null
    private var onActionClickListener: ((IntentCategory, String) -> Unit)? = null

    companion object {
        const val TAG = "ProcessTextBottomSheet"
        private const val ARG_TEXT = "text"

        fun newInstance(text: String): ProcessTextBottomSheet {
            return ProcessTextBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_TEXT, text)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedText = arguments?.getString(ARG_TEXT) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetProcessTextBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.tvSelectedText.text = "\"$selectedText\""
        binding.progressBar.visibility = View.VISIBLE
    }

    fun updateState(state: ProcessTextUiState) {
        when (state) {
            is ProcessTextUiState.Loading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.tvStatus.text = "Analyzing..."
                binding.btnAction.visibility = View.GONE
                binding.tvError.visibility = View.GONE
                binding.tvInferenceTime.visibility = View.GONE
            }
            is ProcessTextUiState.SensitiveDataDetected -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "⚠️ Sensitive Data Detected"
                binding.tvError.text = "This text may contain sensitive information (credit card, SSN). Processing aborted for your privacy."
                binding.tvError.visibility = View.VISIBLE
                binding.btnAction.visibility = View.GONE
                binding.tvInferenceTime.visibility = View.GONE
            }
            is ProcessTextUiState.Success -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "Category: ${state.result.category.name}"
                binding.tvError.visibility = View.GONE
                
                val timeText = if (state.fromCache) {
                    "⚡ From cache"
                } else {
                    "⏱️ ${state.result.inferenceTimeMs}ms"
                }
                binding.tvInferenceTime.text = timeText
                binding.tvInferenceTime.visibility = View.VISIBLE
                
                setupActionButton(state.result.category)
            }
            is ProcessTextUiState.Error -> {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = "Error"
                binding.tvError.text = state.message
                binding.tvError.visibility = View.VISIBLE
                binding.btnAction.visibility = View.GONE
                binding.tvInferenceTime.visibility = View.GONE
            }
            else -> {}
        }
    }

    private fun setupActionButton(category: IntentCategory) {
        val buttonText = when (category) {
            IntentCategory.NAVIGATION -> "📍 Open in Maps"
            IntentCategory.SHOPPING -> "🛒 Search Amazon"
            IntentCategory.CODING -> "💻 Search Stack Overflow"
            IntentCategory.GENERAL -> "🔍 Web Search"
        }
        
        binding.btnAction.text = buttonText
        binding.btnAction.visibility = View.VISIBLE
        binding.btnAction.setOnClickListener {
            onActionClickListener?.invoke(category, selectedText)
        }
    }

    fun setOnDismissListener(listener: () -> Unit) {
        onDismissListener = listener
    }

    fun setActionClickListener(listener: (IntentCategory, String) -> Unit) {
        onActionClickListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        onDismissListener?.invoke()
        _binding = null
    }
}
