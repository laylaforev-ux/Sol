# Sol - Asistente de Voz FOSS para Android

Asistente de voz 100% libre y abierto basado en Kotlin + Jetpack Compose.
Funciona completamente offline con Vosk para reconocimiento de voz y llama.cpp para
procesamiento de lenguaje natural. Sin Google Play Services, sin Firebase, sin
analíticas - completamente respetuoso con la privacidad.

## Características
- **Activación por voz**: "Hey Sol" con animación de escucha
- **Interfaz flotante**: Modo siempre disponible como Google Assistant
- **Asistente del sistema**: Se puede establecer como VoiceInteractionService
- **Offline primero**: Reconocimiento con Vosk, modelos descargables
- **Extensible**: Soporte para endpoints OpenAI-compatibles
- **Multi-idioma**: Principalmente español, fácil de extender

## Requisitos
- Android 6.0 (API 26+) recomendado
- 2GB RAM mínimo para modelos llama.cpp
- Espacio para modelos de voz (Vosk ~50MB, llama ~200MB)

## Instalación
1. Clonar el repositorio
2. Abrir en Android Studio
3. Configurar modelos de Vosk y llama.cpp en `voice-engine`
4. Compilar con Gradle

## Uso
- **Activación**: "Hey Sol" (o gesto/botón de inicio si configurado como asistente predeterminado)
- **Comandos**: Abrir apps, poner alarmas, enviar mensajes, controlar WiFi/Bluetooth, buscar en web, obtener hora/clima
- **Configuración**: Ajustar modelo, idioma, endpoints en la pantalla de configuración

## Licencia
- Código: GPLv3
- Dependencias: Todas FOSS verificadas
- LICENSE incluido en raíz del repositorio

## Desarrollo
- Kotlin 1.9, Compose 2.1, Material 3
- Arquitectura MVVM con Clean Architecture principles
- Servicio en primer plano para escucha continua
- Compatible con F-Droid (metadata incluido)

## Capturas de pantalla
![Interfaz principal](assets/screenshot_main.png)
![Pantalla de bienvenida](assets/screenshot_welcome.png)

## Roadmap
- [x] Estructura base y build system
- [ ] Integración Vosk + llama.cpp
- [ ] Servicio en primer plano con wakeword
- [ ] UI asistente flotante
- [ ] Comandos básicos (web, hora, clima)
- [ ] Configuración de modelos
- [ ] GitHub Actions y F-Droid metadata

## Contribuir
Ver CONTRIBUTING.md para detalles de desarrollo y pruebas.

---
*Construido con amor para la comunidad FOSS*
