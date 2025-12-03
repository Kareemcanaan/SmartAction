package com.smartaction.app.data.repository

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.smartaction.app.domain.model.ClassificationResult
import com.smartaction.app.domain.model.IntentCategory
import com.smartaction.app.domain.repository.InferenceRepository
import com.smartaction.app.domain.repository.ModelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InferenceRepositoryImpl(
    private val context: Context,
    private val modelRepository: ModelRepository
) : InferenceRepository {

    private var llmInference: LlmInference? = null
    
    private val systemPrompt = """You are an Android intent classifier. Classify the following text into one category: [Navigation, Shopping, Coding, General]. Output ONLY the category name."""

    override suspend fun initialize(): Result<Unit> = withContext(Dispatchers.Default) {
        try {
            val modelPath = modelRepository.getModelPath()
                ?: return@withContext Result.failure(Exception("Model not found"))

            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelPath)
                .setMaxTokens(10)
                .setTemperature(0.1f)
                .setTopK(1)
                .build()

            llmInference = LlmInference.createFromOptions(context, options)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isInitialized(): Boolean = llmInference != null

    override suspend fun classifyText(text: String): Result<ClassificationResult> = 
        withContext(Dispatchers.Default) {
            try {
                val inference = llmInference 
                    ?: return@withContext Result.failure(Exception("Inference not initialized"))

                val startTime = System.currentTimeMillis()
                
                val prompt = "$systemPrompt\n\nText: $text"
                val response = inference.generateResponse(prompt)
                
                val inferenceTime = System.currentTimeMillis() - startTime
                
                val category = IntentCategory.fromString(response.trim())
                
                Result.success(
                    ClassificationResult(
                        category = category,
                        originalText = text,
                        inferenceTimeMs = inferenceTime
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override fun release() {
        llmInference?.close()
        llmInference = null
    }
}
