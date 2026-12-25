package com.tima.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tima.app.R
import com.tima.app.core.LanguageManager
import com.tima.app.domain.model.AppLanguage
import com.tima.app.ui.components.ScreenHeader
import com.tima.app.ui.components.SelectableCard
import com.tima.app.ui.components.TimaIconKind

@Composable
fun LanguageScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf(LanguageManager.current()) }

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(stringResource(R.string.language_title), onBack = onBack, iconKind = TimaIconKind.LANGUAGE)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                stringResource(R.string.language_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppLanguage.entries.forEach { language ->
                SelectableCard(
                    selected = selected == language,
                    onClick = {
                        if (selected != language) {
                            selected = language
                            LanguageManager.apply(language) // recreates the activity with the new locale
                        }
                    },
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            language.tag.uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(language.nativeNameRes()), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(
                                if (language == AppLanguage.PERSIAN) R.string.language_dir_rtl else R.string.language_dir_ltr,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
