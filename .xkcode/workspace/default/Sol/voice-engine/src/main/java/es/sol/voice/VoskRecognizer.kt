package es.sol.voice

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.os.Handler
import android.os.Looper
import com.alexanderkou.vosk.Vosk
import com.alexanderkou.vosk.VoskRecognizer
import com.alexanderkou.vosk.VoskRecognizerListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

class VoskRecognizer(private val context: Context) {

    private var recognizer: VoskRecognizer? = null
    private val _isRecognizing = MutableStateFlow(false)
    val isRecognizing: StateFlow<Boolean> = _isRecognizing
    
    private val handler = Handler(Looper.getMainLooper())
    
    init {
        Vosk.setLogLevel(Vosk.LOG_INFO)
    }

    fun initialize(modelPath: String): Boolean {
        return try {
            val model = Vosk.createModel(modelPath)
            recognizer = Vosk.createRecognizer(model, 0.0f)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun startRecognizing(audioStream: VoskAudioStream) {
        _isRecognizing.value = true
        recognizer?.let { rec ->
            rec.addListener(object : VoskRecognizerListener {
                override fun onResult(hypothesis: String) {
                    handler.post {
                        audioStream.onSpeechRecognized(hypothesis)
                    }
                }
                
                override fun onError(error: String) {
                    handler.post {
                        audioStream.onRecognitionError(error)
                    }
                }
                
                override fun onFinalResult(hypothesis: String) {
                    handler.post {
                        audioStream.onFinalRecognized(hypothesis)
                    }
                }
            })
            rec.start()
        }
    }

    fun stopRecognizing() {
        _isRecognizing.value = false
        recognizer?.stop()
        recognizer?.removeListeners()
    }

    fun isInitialized(): Boolean = recognizer != null
}

interface VoskAudioStream {
    fun onSpeechRecognized(text: String)
    fun onRecognitionError(error: String)
    fun onFinalRecognized(text: String)
}
