// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import io.github.k4wai1.instantquiz.ui.InstantQuizRoot
import io.github.k4wai1.instantquiz.ui.MainViewModel
import io.github.k4wai1.instantquiz.ui.theme.InstantQuizTheme
import io.github.k4wai1.instantquiz.util.ImageStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory(application) }

    private var cameraFile: File? = null
    private var cameraUri: Uri? = null

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.toggleRecording()
    }

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = cameraUri
        if (success && uri != null) {
            viewModel.addImage(ImageStore.saveUri(this, uri))
        }
        cameraFile?.delete()
        cameraFile = null
        cameraUri = null
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addImages(uris.mapNotNull { uri -> ImageStore.saveUri(this, uri) })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val storedTheme = runBlocking {
            runCatching {
                (application as InstantQuizApp).container.settingsRepository.settings.first().theme
            }.getOrDefault("dark")
        }
        if (storedTheme == "light") {
            setTheme(R.style.Theme_InstantQuiz_Light)
        }
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val state by viewModel.uiState.collectAsState()
            val lightTheme = state.settings.theme == "light"
            SideEffect { applySystemBars(lightTheme) }
            InstantQuizTheme(lightTheme = lightTheme) {
                InstantQuizRoot(
                    viewModel = viewModel,
                    onRecordToggle = ::handleRecordToggle,
                    onCamera = ::handleCamera,
                    onGallery = ::launchGallery
                )
            }
        }
    }

    private fun applySystemBars(light: Boolean) {
        val color = if (light) 0xFFF3F3FA.toInt() else 0xFF0D0E14.toInt()
        window.statusBarColor = color
        window.navigationBarColor = color
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = light
        controller.isAppearanceLightNavigationBars = light
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBuffer()
    }

    private fun handleRecordToggle() {
        if (viewModel.uiState.value.isRecording) {
            viewModel.toggleRecording()
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            viewModel.toggleRecording()
        } else {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun handleCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val dir = File(cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraFile = file
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    private fun launchGallery() {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
}
