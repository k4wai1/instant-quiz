// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.k4wai1.instantquiz.BuildConfig
import io.github.k4wai1.instantquiz.R
import io.github.k4wai1.instantquiz.ui.theme.Background
import io.github.k4wai1.instantquiz.ui.theme.Mint
import io.github.k4wai1.instantquiz.ui.theme.Sky
import io.github.k4wai1.instantquiz.ui.theme.TextPrimary
import io.github.k4wai1.instantquiz.ui.theme.TextSecondary

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Scaffold(
        topBar = { QuizTopBar(title = stringResource(R.string.credits), onBack = onBack) },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(26.dp))
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${stringResource(R.string.version)} ${BuildConfig.VERSION_NAME}",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.developer),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "k4wai1",
                color = Sky,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.license),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "GNU GPL-3.0",
                color = Mint,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.credits_body),
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { uriHandler.openUri("https://github.com/k4wai1/instant-quiz") }) {
                Text(stringResource(R.string.source_code), color = Sky)
            }
            Text(
                text = "© 2026 k4wai1",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
