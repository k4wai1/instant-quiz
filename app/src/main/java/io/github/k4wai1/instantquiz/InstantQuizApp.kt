// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz

import android.app.Application
import io.github.k4wai1.instantquiz.audio.AudioRingBuffer
import io.github.k4wai1.instantquiz.di.AppContainer

class InstantQuizApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AudioRingBuffer.refresh(this)
    }
}
