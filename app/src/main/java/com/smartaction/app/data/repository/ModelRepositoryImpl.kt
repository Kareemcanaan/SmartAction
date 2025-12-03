package com.smartaction.app.data.repository

import android.content.Context
import com.smartaction.app.domain.repository.ModelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class ModelRepositoryImpl(
    private val context: Context
) : ModelRepository {

    companion object {
        private const val MODEL_FILENAME = "gemma-2b-it-gpu-int4.bin"
        // Replace with actual model URL
        private const val MODEL_URL = "https://storage.googleapis.com/mediapipe-models/llm_inference/gemma-2b-it-gpu-int4/latest/gemma-2b-it-gpu-int4.bin"
    }

    private val modelFile: File
        get() = File(context.filesDir, MODEL_FILENAME)

    override suspend fun isModelDownloaded(): Boolean = withContext(Dispatchers.IO) {
        modelFile.exists() && modelFile.length() > 0
    }

    override suspend fun downloadModel(onProgress: (Int) -> Unit): Result<Unit> = 
        withContext(Dispatchers.IO) {
            try {
                val url = URL(MODEL_URL)
                val connection = url.openConnection() as HttpURLConnection
                connection.connect()

                val fileLength = connection.contentLength
                val input = connection.inputStream
                val output = FileOutputStream(modelFile)

                val buffer = ByteArray(8192)
                var total = 0L
                var count: Int

                while (input.read(buffer).also { count = it } != -1) {
                    total += count
                    if (fileLength > 0) {
                        val progress = (total * 100 / fileLength).toInt()
                        withContext(Dispatchers.Main) {
                            onProgress(progress)
                        }
                    }
                    output.write(buffer, 0, count)
                }

                output.flush()
                output.close()
                input.close()

                Result.success(Unit)
            } catch (e: Exception) {
                modelFile.delete()
                Result.failure(e)
            }
        }

    override fun getModelPath(): String? {
        return if (modelFile.exists()) modelFile.absolutePath else null
    }
}
