// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import io.github.k4wai1.instantquiz.R
import io.github.k4wai1.instantquiz.data.ChatMessageEntity
import io.github.k4wai1.instantquiz.data.ChatSessionEntity
import io.github.k4wai1.instantquiz.ui.theme.Background
import io.github.k4wai1.instantquiz.ui.theme.Lavender
import io.github.k4wai1.instantquiz.ui.theme.Mint
import io.github.k4wai1.instantquiz.ui.theme.Outline
import io.github.k4wai1.instantquiz.ui.theme.Rose
import io.github.k4wai1.instantquiz.ui.theme.Sky
import io.github.k4wai1.instantquiz.ui.theme.Surface as QuizSurface
import io.github.k4wai1.instantquiz.ui.theme.SurfaceHigh
import io.github.k4wai1.instantquiz.ui.theme.TextPrimary
import io.github.k4wai1.instantquiz.ui.theme.TextSecondary
import io.github.k4wai1.instantquiz.util.DateFormatter
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private const val SCREEN_MAIN = "main"
private const val SCREEN_SETTINGS = "settings"
private const val SCREEN_CREDITS = "credits"

@Composable
fun InstantQuizRoot(
    viewModel: MainViewModel,
    onRecordToggle: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var screen by rememberSaveable { mutableStateOf(SCREEN_MAIN) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.status) {
        val message = state.status
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatus()
        }
    }

    when (screen) {
        SCREEN_SETTINGS -> SettingsScreen(
            settings = state.settings,
            onBack = { screen = SCREEN_MAIN },
            onSave = { updated ->
                viewModel.updateSettings(updated)
                applyLanguage(updated.language)
                screen = SCREEN_MAIN
            },
            onRestore = viewModel::restorePrompt
        )
        SCREEN_CREDITS -> CreditsScreen(onBack = { screen = SCREEN_MAIN })
        else -> ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ChatDrawer(
                    state = state,
                    onSelect = { id -> viewModel.selectChat(id) },
                    onNew = { viewModel.createChat() },
                    onDelete = { id -> viewModel.deleteChat(id) },
                    onRename = { id, title -> viewModel.renameChat(id, title) },
                    close = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            MainScaffold(
                state = state,
                snackbarHostState = snackbarHostState,
                onMenu = { scope.launch { drawerState.open() } },
                onSettings = { screen = SCREEN_SETTINGS },
                onCredits = { screen = SCREEN_CREDITS },
                onRecordToggle = onRecordToggle,
                onWindow = viewModel::transcribe,
                onClearBuffer = viewModel::clearRecording,
                onCamera = onCamera,
                onGallery = onGallery,
                onRemoveImage = viewModel::removeImage,
                onSend = viewModel::sendText
            )
        }
    }
}

private fun applyLanguage(language: String) {
    val locales = when (language) {
        "es" -> LocaleListCompat.forLanguageTags("es")
        "en" -> LocaleListCompat.forLanguageTags("en")
        else -> LocaleListCompat.getEmptyLocaleList()
    }
    AppCompatDelegate.setApplicationLocales(locales)
}

@Composable
private fun MainScaffold(
    state: UiState,
    snackbarHostState: SnackbarHostState,
    onMenu: () -> Unit,
    onSettings: () -> Unit,
    onCredits: () -> Unit,
    onRecordToggle: () -> Unit,
    onWindow: (Int) -> Unit,
    onClearBuffer: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onRemoveImage: (File) -> Unit,
    onSend: (String) -> Unit
) {
    Scaffold(
        topBar = {
            QuizTopBar(
                title = state.currentSession?.title ?: stringResource(R.string.app_name),
                onMenu = onMenu,
                onSettings = onSettings,
                onCredits = onCredits
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                MessageList(state.messages, state.settings.language)
            }
            RecorderPanel(state, onRecordToggle, onWindow, onClearBuffer)
            InputBar(
                pendingImages = state.pendingImages,
                busy = state.busy,
                onCamera = onCamera,
                onGallery = onGallery,
                onRemoveImage = onRemoveImage,
                onSend = onSend
            )
        }
    }
}

@Composable
fun QuizTopBar(
    title: String,
    onMenu: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    onCredits: (() -> Unit)? = null
) {
    Surface(color = QuizSurface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onMenu != null) {
                IconButton(onClick = onMenu) {
                    Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.chats), tint = TextSecondary)
                }
            }
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back), tint = TextSecondary)
                }
            }
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
            if (onSettings != null) {
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings), tint = TextSecondary)
                }
            }
            if (onCredits != null) {
                IconButton(onClick = onCredits) {
                    Icon(Icons.Default.Info, contentDescription = stringResource(R.string.credits), tint = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun MessageList(messages: List<ChatMessageEntity>, language: String) {
    if (messages.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.no_messages),
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(32.dp)
            )
        }
        return
    }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(messages, key = { it.id }) { message ->
            MessageBubble(message, language)
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessageEntity, language: String) {
    val isUser = message.role == "user"
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val accent = if (isUser) Lavender else Mint
    val imagePaths = message.imagePaths.ifEmpty { listOfNotNull(message.imagePath) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 330.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(QuizSurface)
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            if (message.audioWindowMinutes != null) {
                Text(
                    text = "${message.audioWindowMinutes} min",
                    color = Sky,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
            }
            if (imagePaths.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    imagePaths.forEach { path ->
                        LocalThumbnail(
                            path = path,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Text(text = message.content, color = TextPrimary, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    color = TextSecondary,
                    fontSize = 10.sp
                )
                if (!isUser) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.copy),
                        color = Sky,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(message.content))
                                Toast.makeText(context, R.string.copied, Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalThumbnail(path: String, modifier: Modifier = Modifier) {
    val bitmap = remember(path) { decodeSampled(path) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier
                .background(SurfaceHigh)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("IMG", color = TextSecondary, fontSize = 11.sp)
        }
    }
}

private fun decodeSampled(path: String): android.graphics.Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) {
            sample *= 2
        }
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    } catch (_: Exception) {
        null
    }
}

private const val WAVE_BARS = 40

@Composable
private fun RecorderPanel(
    state: UiState,
    onRecordToggle: () -> Unit,
    onWindow: (Int) -> Unit,
    onClearBuffer: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }
    Surface(color = QuizSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isRecording) Rose else TextSecondary)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = stringResource(if (state.isRecording) R.string.recording else R.string.buffer),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = formatDuration(state.bufferMs),
                    color = if (state.isRecording) Rose else Sky,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (state.busy) {
                    Spacer(Modifier.size(8.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = Mint
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Waveform(
                    level = state.audioLevel,
                    active = state.isRecording,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                )
                Spacer(Modifier.size(8.dp))
                IconButton(
                    onClick = { confirmClear = true },
                    enabled = state.bufferMs > 0 && !state.busy,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.clear_recording),
                        tint = if (state.bufferMs > 0 && !state.busy) Rose.copy(alpha = 0.85f) else TextSecondary.copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.size(4.dp))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (state.isRecording) Rose else Lavender)
                        .clickable { onRecordToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(if (state.isRecording) R.string.stop else R.string.record),
                        color = Background,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 5, 10, 20).forEach { minutes ->
                    val enabled = state.bufferMs >= minutes * 60_000L / 2 && !state.busy
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (enabled) SurfaceHigh else QuizSurface,
                        border = BorderStroke(1.dp, if (enabled) Sky.copy(alpha = 0.5f) else Outline),
                        modifier = Modifier.clickable(enabled = enabled) { onWindow(minutes) }
                    ) {
                        Text(
                            text = "${minutes}m",
                            color = if (enabled) Sky else TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.clear_recording)) },
            text = { Text(stringResource(R.string.clear_recording_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearBuffer()
                }) { Text(stringResource(R.string.ok), color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun Waveform(level: Float, active: Boolean, modifier: Modifier = Modifier) {
    var bars by remember { mutableStateOf(List(WAVE_BARS) { 0f }) }
    LaunchedEffect(level, active) {
        bars = bars.drop(1) + level.coerceIn(0f, 1f)
    }
    val brush = Brush.horizontalGradient(listOf(Lavender, Sky, Mint))
    Canvas(modifier = modifier) {
        val gap = size.width / (WAVE_BARS * 3f)
        val barWidth = (size.width - gap * (WAVE_BARS - 1)) / WAVE_BARS
        bars.forEachIndexed { index, value ->
            val idle = 0.10f + 0.07f * abs(sin(index * 0.55f))
            val amplitude = if (active) 0.08f + value * 0.92f else idle
            val barHeight = (size.height * amplitude).coerceAtLeast(barWidth)
            val x = index * (barWidth + gap)
            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Composable
private fun InputBar(
    pendingImages: List<File>,
    busy: Boolean,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onRemoveImage: (File) -> Unit,
    onSend: (String) -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    Surface(color = QuizSurface) {
        Column(Modifier.padding(8.dp)) {
            if (pendingImages.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pendingImages.forEach { file ->
                        Box {
                            LocalThumbnail(
                                path = file.absolutePath,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            IconButton(
                                onClick = { onRemoveImage(file) },
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Background.copy(alpha = 0.75f), CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.remove_image),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.attach), tint = Sky)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.camera)) },
                            onClick = {
                                menuOpen = false
                                onCamera()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.gallery)) },
                            onClick = {
                                menuOpen = false
                                onGallery()
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.message_hint), fontSize = 13.sp) },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Sky,
                        unfocusedBorderColor = Outline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = Sky
                    )
                )
                Spacer(Modifier.size(6.dp))
                IconButton(
                    onClick = {
                        if (text.isNotBlank() || pendingImages.isNotEmpty()) {
                            onSend(text)
                            text = ""
                        }
                    },
                    enabled = (text.isNotBlank() || pendingImages.isNotEmpty()) && !busy
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = stringResource(R.string.send),
                        tint = if ((text.isNotBlank() || pendingImages.isNotEmpty()) && !busy) Mint else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatDrawer(
    state: UiState,
    onSelect: (String) -> Unit,
    onNew: () -> Unit,
    onDelete: (String) -> Unit,
    onRename: (String, String) -> Unit,
    close: () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = QuizSurface) {
        Column(
            Modifier
                .fillMaxHeight()
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.chats),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onNew) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_chat), tint = Mint)
                }
            }
            HorizontalDivider(color = Outline)
            Spacer(Modifier.height(8.dp))
            if (state.sessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_chats),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
            LazyColumn(Modifier.weight(1f)) {
                items(state.sessions, key = { it.id }) { session ->
                    ChatRow(
                        session = session,
                        current = state.currentSession?.id == session.id,
                        language = state.settings.language,
                        onSelect = {
                            onSelect(session.id)
                            close()
                        },
                        onDelete = { onDelete(session.id) },
                        onRename = { title -> onRename(session.id, title) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatRow(
    session: ChatSessionEntity,
    current: Boolean,
    language: String,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    onRename: (String) -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (current) SurfaceHigh else QuizSurface)
            .clickable { onSelect() }
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = session.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showRename = true }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.rename), tint = TextSecondary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { confirmDelete = true }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_chat), tint = Rose.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = DateFormatter.format(session.updatedAt, language),
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_chat)) },
            text = { Text(stringResource(R.string.delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text(stringResource(R.string.ok), color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
    if (showRename) {
        RenameDialog(
            initial = session.title,
            onDismiss = { showRename = false },
            onConfirm = { title ->
                showRename = false
                onRename(title)
            }
        )
    }
}

@Composable
private fun RenameDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename)) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                label = { Text(stringResource(R.string.rename_hint)) }
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value) }) { Text(stringResource(R.string.ok), color = Mint) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) SurfaceHigh else QuizSurface,
        border = BorderStroke(1.dp, if (selected) Lavender else Outline),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (selected) Lavender else TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun LabeledField(label: String, value: String, onValueChange: (String) -> Unit, password: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (password) {
            androidx.compose.ui.text.input.PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Sky,
            unfocusedBorderColor = Outline,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = Sky
        )
    )
}
