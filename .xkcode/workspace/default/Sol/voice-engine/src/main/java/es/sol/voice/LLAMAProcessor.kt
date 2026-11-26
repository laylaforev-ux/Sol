package es.sol.voice

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.github.gltfn.llama.cpp.Llama
import com.github.gltfn.llama.cpp.LlamaContext
import com.github.gltfn.llama.cpp.LlamaModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class LLAMAProcessor(private val context: Context) {

    private var model: LlamaModel? = null
    private var context: LlamaContext? = null
    private val handler = Handler(Looper.getMainLooper())
    
    suspend fun initialize(modelPath: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val modelFile = File(modelPath)
            model = LlamaModel.create(modelFile.absolutePath)
            this@LLAMAProcessor.context = LlamaContext.create(model)
            Result.success(true)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun generateResponse(prompt: String, maxTokens: Int = 100): Result<String> = withContext(Dispatchers.IO) {
        try {
            val ctx = this.context ?: return@withContext Result.failure(IllegalStateException("Context not initialized"))
            
            // Tokenize the prompt
            val tokens = ctx.tokenize(prompt, true, false)
            if (tokens.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Empty prompt"))
            }
            
            // Create session
            val session = ctx.createSession()
            session.setTokens(tokens)
            
            // Generate response
            val generated = session.generate(maxTokens)
            val responseText = ctx.detokenize(generated)
            
            session.destroy()
            Result.success(responseText)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun isInitialized(): Boolean = model != null && context != null

    fun shutdown() {
        context?.close()
        model?.close()
    }
}
