# Instant Quiz

<p align="center">
  <img src="assets/logo.png" alt="Logo de Instant Quiz" width="160" />
</p>

<p align="center">
  <strong>Levanta la mano sin perder el hilo de la clase.</strong>
</p>

<p align="center">
  English · <a href="README.md">English</a>
</p>

Instant Quiz es un asistente de Android ultraligero y de código abierto para participar rápido en clase. Mantiene un buffer de audio circular en segundo plano, transcribe los últimos **1, 5, 10 o 20 minutos** con **Groq Whisper** y envía la transcripción junto con fotos opcionales de tus apuntes o de la pizarra a **DeepSeek V4.1** (o cualquier endpoint multimodal compatible con OpenAI) para generar preguntas y aportes breves listos para decir en voz alta.

## Características

- **Buffer circular de 20 minutos:** un servicio en primer plano graba PCM mono a 16 kHz en bloques rotativos de 60 segundos y exporta clips `.m4a` de 64 kbps bajo demanda.
- **Intervención en un toque:** pulsa `1m`, `5m`, `10m` o `20m` para transcribir esa ventana y recibir tres opciones breves: duda natural, caso práctico y aporte conectado. Una onda compacta en vivo muestra el nivel de audio y acompaña a un botón de grabación pequeño, con una acción confirmada para borrar la grabación.
- **Contexto visual:** adjunta una foto desde la cámara del sistema o la galería; la imagen se comprime y se envía con el siguiente mensaje.
- **Chats persistentes por clase:** lista compacta con títulos actualizados automáticamente y fechas localizadas (`Lunes, 07/12/2026` en español, `Monday, 12/07/2026` en inglés).
- **Control total:** configura las claves de Groq y del LLM, la URL base, el modelo, el proxy HTTP opcional de Groq, el `reasoning_effort`, edita o restaura el system prompt, cambia el idioma de la interfaz y elige el tema.
- **Interfaz Dark Pastel Neon:** paleta oscura inspirada en Catppuccin por defecto con un tema claro opcional, sin animaciones pesadas y compilación release optimizada con R8.
- **Privacidad por diseño:** las claves se guardan en DataStore, el audio vive en la caché de la app y las imágenes en almacenamiento privado. Sin analíticas.

## Requisitos

- Android 8.0 (API 26) o superior.
- Una clave API de [Groq](https://console.groq.com) para transcribir.
- Una clave API y un endpoint multimodal compatible con OpenAI para el LLM (DeepSeek por defecto).

## Compilación

Las compilaciones se ejecutan en GitHub Actions y se publican como artifacts del workflow. Sube una rama o lanza el workflow manualmente y descarga el APK. Los tags de versión (`v*`) además publican un GitHub Release con un APK debug y un APK release, ambos firmados con la misma clave del proyecto para que puedan actualizarse entre sí:

```bash
gh run list --limit 1
gh run watch <run-id> --exit-status
gh run download <run-id> -D ./dist
```

La compilación local es opcional para mantenedores y se evita en este repositorio porque es lenta en hardware modesto:

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
chmod +x scripts/audit.sh
./scripts/audit.sh
./gradlew assembleDebug --no-daemon
```

Toolchain: Gradle 8.7, AGP 8.5.2, Kotlin 1.9.24, `compileSdk 34`, `minSdk 26`, Java 17.

## Uso

1. Abre **Configuración** y pega tus claves de Groq y del LLM.
2. Elige o crea un chat de clase.
3. Pulsa el botón central **Grabar**. El temporizador del buffer empieza.
4. Cuando quieras intervenir, toca una píldora de tiempo. La app transcribe esa ventana y pide al LLM tres opciones breves.
5. Si quieres, adjunta una foto de la pizarra o de tus apuntes antes de enviar una pregunta manual.
6. Pulsa **Copiar** en una respuesta y dila en clase.

## Estructura del proyecto

```text
app/src/main/java/io/github/k4wai1/instantquiz/
  audio/       servicio de captura, ring buffer y exportador AAC
  data/        entidades Room, DAO, base de datos y ajustes DataStore
  di/          contenedor manual AppContainer
  network/     clientes de Groq y del LLM multimodal
  ui/          tema Compose, pantallas y view model
  util/        compresión de imágenes y fechas localizadas
docs/          arquitectura, pipeline de audio, API e interfaz
scripts/       script de auditoría
```

## Documentación

- [Arquitectura](docs/architecture.md)
- [Pipeline de audio](docs/audio-pipeline.md)
- [Clientes de API](docs/api-clients.md)
- [Pantallas](docs/ui-screens.md)
- [Flujo autónomo](docs/autonomy.md)

## Contribuir

Lee [AGENTS.md](AGENTS.md) y [ROADMAP.md](ROADMAP.md). Trabaja hito por hito, mantén `docs/` sincronizado, ejecuta `./scripts/audit.sh` y pide una revisión de solo lectura antes de marcar un hito como completado.

## Licencia

Instant Quiz es software libre publicado bajo la **GNU General Public License v3.0 o posterior** (`GPL-3.0-or-later`). Consulta [LICENSE](LICENSE).

## Autoría

Hecho por [k4wai1](https://github.com/k4wai1).
