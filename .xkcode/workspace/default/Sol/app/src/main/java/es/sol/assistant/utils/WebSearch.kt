package es.sol.assistant.utils

import android.net.Uri
import android.util.Log
import com.squareup.okhttp.OkHttpClient
import com.squareup.okhttp.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WebSearch {
    private val client = OkHttpClient()
    private val userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
    
    suspend fun search(query: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val encodedQuery = Uri.encode(query)
            // Usar DuckDuckGo API (gratis, sin clave)
            val url = "https://duckduckgo.com/html/?q=$encodedQuery&format=json"
            
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .build()
            
            val response = client.newCall(request).execute()
            val html = response.body?.string() ?: ""
            
            // Extraer resultados de búsqueda
            val results = parseSearchResults(html)
            Result.success(results)
        } catch (e: Exception) {
            Log.e("WebSearch", "Error searching", e)
            Result.failure(e)
        }
    }
    
    private fun parseSearchResults(html: String): String {
        // Simple parsing para resultados de búsqueda
        // En producción usar HTML parser adecuado
        val results = mutableListOf<String>()
        
        // Extraer títulos y URLs de resultados
        val titlePattern = "<a[^>]*class=\\"result__title\\"[^>]*>(.*?)<\\/a>"
        val urlPattern = "<a[^>]*href=\\"(.*?\\")[^>]*>"
        
        // Simple implementation - mejorar con HTML parser
        return "Resultados de búsqueda para: " + html.substring(0, 200)
    }
}