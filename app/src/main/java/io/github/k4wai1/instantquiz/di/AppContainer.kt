// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.di

import android.content.Context
import io.github.k4wai1.instantquiz.audio.AudioController
import io.github.k4wai1.instantquiz.data.AppDatabase
import io.github.k4wai1.instantquiz.data.ChatDao
import io.github.k4wai1.instantquiz.data.SettingsRepository
import io.github.k4wai1.instantquiz.network.DeepSeekChatClient
import io.github.k4wai1.instantquiz.network.GroqTranscriptionClient

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.build(context)
    val chatDao: ChatDao = database.chatDao()
    val settingsRepository = SettingsRepository(context)
    val audioController = AudioController(context)
    val groqClient = GroqTranscriptionClient()
    val llmClient = DeepSeekChatClient()
}
