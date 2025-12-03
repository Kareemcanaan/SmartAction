package com.smartaction.app.domain.model

data class ClassificationResult(
    val category: IntentCategory,
    val originalText: String,
    val inferenceTimeMs: Long
)
