# Gems Mines Predictor

Aplicación Android en Kotlin + Jetpack Compose.

## Funciones

- Entrada de imagen desde galería.
- Entrada de imagen desde captura de pantalla guardada.
- Entrada directa por cámara.
- Selector de número de bombas, mínimo 2.
- Selector de número de casillas propuestas según las bombas elegidas.
- Superposición de cuadrícula 5x5 sobre la imagen.
- Cálculo de probabilidad teórica.

## Generar APK en GitHub

1. Crea un repositorio nuevo en GitHub.
2. Sube todos los archivos de este proyecto al repositorio.
3. Entra en la pestaña `Actions`.
4. Selecciona `Build Android APK`.
5. Pulsa `Run workflow`.
6. Al terminar, descarga el artefacto `GemsMines-debug-apk`.
7. Dentro estará `app-debug.apk`.

## Aviso

La app no garantiza la predicción real de bombas. Es una herramienta probabilística para distribuir casillas y calcular riesgo.
