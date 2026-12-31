package com.syzygyhub.base.features.start.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.syzygyhub.base.R
import com.syzygyhub.ui.android.theme.syzygyTheme

/** The blank start screen: the app's name and nothing else. Replace it with your first screen. */
@Composable
fun StartScreen() {
    val theme = syzygyTheme()
    Box(
        modifier = Modifier.fillMaxSize().background(theme.colors.background).safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = theme.typography.display,
            color = theme.colors.textPrimary,
        )
    }
}
