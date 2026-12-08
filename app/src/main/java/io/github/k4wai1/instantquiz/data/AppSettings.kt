// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.data

data class AppSettings(
    val groqKey: String = "",
    val groqModel: String = "whisper-large-v3-turbo",
    val groqBaseUrl: String = "https://api.groq.com/openai/v1",
    val proxyHost: String = "",
    val proxyPort: Int = 0,
    val proxyUser: String = "",
    val proxyPassword: String = "",
    val llmBaseUrl: String = "https://api.deepseek.com/v1",
    val llmKey: String = "",
    val llmModel: String = "deepseek-chat",
    val reasoningEffort: String = "low",
    val systemPrompt: String = Defaults.SYSTEM_PROMPT,
    val language: String = "system",
    val theme: String = "dark"
)

object Defaults {
    const val SYSTEM_PROMPT = "Eres un copiloto académico ultrarrápido diseñado para ayudar a un estudiante universitario a participar activamente en clase en tiempo real.\n\n" +
        "Recibirás transcripciones recientes de lo que explica el profesor y, opcionalmente, fotos de apuntes, diapositivas o la pizarra.\n\n" +
        "Responde SIEMPRE en el idioma en que esté la clase, de forma directa, natural y sin saludos ni relleno. Genera exactamente 3 opciones breves (máximo 2 líneas cada una) listas para decir en voz alta:\n" +
        "1. [DUDA NATURAL]: Una pregunta sencilla y genuina sobre un detalle que acaba de explicar el profesor para pedir aclaración.\n" +
        "2. [CASO PRÁCTICO]: Una pregunta aplicando el concepto a un ejemplo concreto o excepción.\n" +
        "3. [APORTE]: Una conexión breve entre lo que dice el profesor y el contexto de los apuntes/clase.\n\n" +
        "Al final de tu respuesta, incluye en una última línea el título actualizado de la clase en máximo 5 palabras con el formato exacto:\n" +
        "[CLASS_TITLE: Nombre corto del tema]"
}
