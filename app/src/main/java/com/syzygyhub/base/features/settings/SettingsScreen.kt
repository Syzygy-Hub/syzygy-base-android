package com.syzygyhub.base.features.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.syzygyhub.base.BuildConfig
import com.syzygyhub.base.R
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.ui.android.components.buttons.DestructiveButton
import com.syzygyhub.ui.android.components.display.ListRow
import com.syzygyhub.ui.android.components.navigation.AppBar
import com.syzygyhub.ui.android.components.navigation.BackButton
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import com.syzygyhub.ui.android.tokens.Spacing

@Composable
fun SettingsScreen(
    config: AppConfig,
    isDemoMode: Boolean,
    onBack: () -> Unit,
    onLogout: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(R.string.settings_title),
                navigationIcon = { BackButton(onClick = onBack) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
        ) {
            ListRow(title = stringResource(R.string.version), subtitle = BuildConfig.VERSION_NAME)
            ListRow(title = stringResource(R.string.environment), subtitle = config.environment)
            ListRow(
                title = stringResource(R.string.api_base_url),
                subtitle =
                    if (isDemoMode) {
                        stringResource(R.string.demo_mode)
                    } else {
                        config.baseUrl ?: stringResource(R.string.not_set)
                    },
            )
            DestructiveButton(
                text = stringResource(R.string.log_out),
                onClick = onLogout,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(Spacing.lg),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SyzygyThemeProvider {
        SettingsScreen(AppConfig("", "dev"), isDemoMode = true, onBack = {}, onLogout = {})
    }
}
