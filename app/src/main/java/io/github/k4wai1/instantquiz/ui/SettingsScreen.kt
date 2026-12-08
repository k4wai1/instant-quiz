// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.k4wai1.instantquiz.R
import io.github.k4wai1.instantquiz.data.AppSettings
import io.github.k4wai1.instantquiz.data.Defaults
import io.github.k4wai1.instantquiz.ui.theme.Background
import io.github.k4wai1.instantquiz.ui.theme.Outline
import io.github.k4wai1.instantquiz.ui.theme.Sky
import io.github.k4wai1.instantquiz.ui.theme.TextPrimary
import io.github.k4wai1.instantquiz.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSave: (AppSettings) -> Unit,
    onRestore: () -> Unit
) {
    var draft by remember(settings) { mutableStateOf(settings) }
    Scaffold(
        topBar = { QuizTopBar(title = stringResource(R.string.settings), onBack = onBack) },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "STT · Groq",
                color = Sky,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            LabeledField(
                label = stringResource(R.string.groq_key),
                value = draft.groqKey,
                onValueChange = { draft = draft.copy(groqKey = it) },
                password = true
            )
            LabeledField(
                label = stringResource(R.string.groq_model),
                value = draft.groqModel,
                onValueChange = { draft = draft.copy(groqModel = it) }
            )
            LabeledField(
                label = stringResource(R.string.groq_base_url),
                value = draft.groqBaseUrl,
                onValueChange = { draft = draft.copy(groqBaseUrl = it) }
            )
            Text(
                text = stringResource(R.string.proxy_section),
                color = Sky,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            LabeledField(
                label = stringResource(R.string.proxy_host),
                value = draft.proxyHost,
                onValueChange = { draft = draft.copy(proxyHost = it) }
            )
            LabeledField(
                label = stringResource(R.string.proxy_port),
                value = if (draft.proxyPort > 0) draft.proxyPort.toString() else "",
                onValueChange = { draft = draft.copy(proxyPort = it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0) }
            )
            LabeledField(
                label = stringResource(R.string.proxy_user),
                value = draft.proxyUser,
                onValueChange = { draft = draft.copy(proxyUser = it) }
            )
            LabeledField(
                label = stringResource(R.string.proxy_password),
                value = draft.proxyPassword,
                onValueChange = { draft = draft.copy(proxyPassword = it) },
                password = true
            )
            Text(
                text = "LLM · OpenAI-compatible",
                color = Sky,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            LabeledField(
                label = stringResource(R.string.llm_base_url),
                value = draft.llmBaseUrl,
                onValueChange = { draft = draft.copy(llmBaseUrl = it) }
            )
            LabeledField(
                label = stringResource(R.string.llm_key),
                value = draft.llmKey,
                onValueChange = { draft = draft.copy(llmKey = it) },
                password = true
            )
            LabeledField(
                label = stringResource(R.string.llm_model),
                value = draft.llmModel,
                onValueChange = { draft = draft.copy(llmModel = it) }
            )
            Text(
                text = stringResource(R.string.reasoning_effort),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("none", "low", "medium", "high").forEach { effort ->
                    ChoiceChip(
                        label = effort,
                        selected = draft.reasoningEffort == effort,
                        onClick = { draft = draft.copy(reasoningEffort = effort) }
                    )
                }
            }
            Text(
                text = stringResource(R.string.language),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(
                    label = stringResource(R.string.language_system),
                    selected = draft.language == "system",
                    onClick = { draft = draft.copy(language = "system") }
                )
                ChoiceChip(
                    label = stringResource(R.string.language_spanish),
                    selected = draft.language == "es",
                    onClick = { draft = draft.copy(language = "es") }
                )
                ChoiceChip(
                    label = stringResource(R.string.language_english),
                    selected = draft.language == "en",
                    onClick = { draft = draft.copy(language = "en") }
                )
            }
            Text(
                text = stringResource(R.string.theme),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip(
                    label = stringResource(R.string.theme_dark),
                    selected = draft.theme == "dark",
                    onClick = { draft = draft.copy(theme = "dark") }
                )
                ChoiceChip(
                    label = stringResource(R.string.theme_light),
                    selected = draft.theme == "light",
                    onClick = { draft = draft.copy(theme = "light") }
                )
            }
            Text(
                text = stringResource(R.string.system_prompt),
                color = TextSecondary,
                fontSize = 12.sp
            )
            OutlinedTextField(
                value = draft.systemPrompt,
                onValueChange = { draft = draft.copy(systemPrompt = it) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 10,
                maxLines = 22,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sky,
                    unfocusedBorderColor = Outline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = Sky
                )
            )
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = {
                        draft = draft.copy(systemPrompt = Defaults.SYSTEM_PROMPT)
                        onRestore()
                    }
                ) {
                    Text(stringResource(R.string.restore_default))
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = { onSave(draft) }) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}
