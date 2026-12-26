package com.syzygyhub.base.features.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.syzygyhub.base.R
import com.syzygyhub.ui.android.components.buttons.SecondaryButton
import com.syzygyhub.ui.android.components.cards.CardView
import com.syzygyhub.ui.android.components.navigation.AppBar
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import com.syzygyhub.ui.android.tokens.Spacing

@Composable
fun HomeScreen(onOpenSettings: () -> Unit) {
    Scaffold(topBar = { AppBar(title = stringResource(R.string.home_title)) }) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            CardView(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Spacing.md)) {
                    Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.home_signed_in), style = MaterialTheme.typography.bodyMedium)
                }
            }
            SecondaryButton(
                text = stringResource(R.string.settings_title),
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    SyzygyThemeProvider {
        HomeScreen(onOpenSettings = {})
    }
}
