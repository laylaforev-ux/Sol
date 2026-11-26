    private fun getWeatherInfo(): String {
        // Implementación simple de clima (sin API key requerida)
        val weatherApis = listOf(
            "https://wttr.in/?format=%l:+%c+%t",
            "https://api.weatherapi.com/v1/current.json?key=DEMO_KEY&q=Madrid"
        )
        return "No puedo obtener clima sin internet o API key"
    }
    
    private fun openAppByName(appName: String) {
        try {
            val packageManager = context.packageManager
            val intent = packageManager.getLaunchIntentForPackage(appName)
            if (intent != null) {
                _responses.emit("Abriendo $appName")
                speakReply("Abriendo $appName")
                context.startActivity(intent)
            } else {
                _responses.emit("No encontré la aplicación $appName")
                speakReply("No encontré esa aplicación")
            }
        } catch (e: Exception) {
            _responses.emit("Error abriendo aplicación")
            speakReply("No pude abrir la aplicación")
        }
    }
    
    private suspend fun processWithLLM(query: String): String {
        val response = llamaProcessor?.generateResponse(query, 100) ?: return "No pude procesar"
        if (response.isSuccess) {
            return response.getOrNull() ?: "No entendí"
        }
        return "Error procesando con modelo"
    }