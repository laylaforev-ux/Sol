# Contributing to Sol

Gracias por considerar contribuir a Sol. Este documento explica cómo configurar su entorno de desarrollo y enviar cambios.

## Código de Conducta
Siga el Código de Conducta de GitHub en [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

## Requisitos previos
- Android Studio Flamingo o superior
- Kotlin 1.9+
- Git
- Espacio en disco para modelos Vosk y llama.cpp (~300MB)

## Configuración
1. Clonar el repositorio
   ```bash
   git clone https://github.com/tu-usuario/Sol.git
   cd Sol
   ```
2. Abrir en Android Studio
3. Descargar modelos:
   - Vosk: `es.sol.voice.vosk-model-es` (español)
   - Llama.cpp: modelos GGUF de Hugging Face
4. Colocar modelos en `app/src/main/assets/vosk_models/`

## Rama de desarrollo
```bash
git checkout -b feature/nombre-funcionalidad
```

## Enviar cambios
1. Asegurarse de que las pruebas pasan
   ```bash
   ./gradlew test
   ./gradlew connectedDebugAndroidTest
   ```
2. Enviar PR a `main`
   - Llenar plantilla de PR
   - Explicar qué cambia y por qué
   - Asegurarse de que CI pasa

## Estilo de código
- Seguir estilo de Google para Kotlin
- Usar Compose con Material 3
- Nombres de variables en español (preferido) o inglés
- Comentarios en español

## Revisión de PR
Contributors deben revisar al menos un PR de otros antes de enviar el suyo.

## Licencia
Al contribuir, acepta licenciar su código bajo GPLv3. Trabajos no-code (documentación, assets) pueden ser Apache 2.0.

## Contacto
Para preguntas, abrir un issue o contactar maintainer en GitHub.
