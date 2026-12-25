package com.tima.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tima.app.R
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.components.ScreenHeader
import com.tima.app.ui.components.SelectableCard
import com.tima.app.ui.theme.TimaBlue

@Composable
fun ThemeScreen(current: ThemeMode, onSelect: (ThemeMode) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(stringResource(R.string.theme_title), onBack = onBack)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                stringResource(R.string.theme_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ThemeMode.entries.forEach { mode ->
                SelectableCard(selected = current == mode, onClick = { onSelect(mode) }) {
                    ThemePreview(mode)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(mode.labelRes()), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(mode.descRes()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun ThemeMode.descRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system_desc
    ThemeMode.LIGHT -> R.string.theme_light_desc
    ThemeMode.DARK -> R.string.theme_dark_desc
    ThemeMode.SAKURA -> R.string.theme_sakura_desc
    ThemeMode.CHRISTMAS -> R.string.theme_christmas_desc
}

private val LightBg = TimaBlue.Ice
private val DarkBg = TimaBlue.Midnight
private val DarkCard = Color(0xFF1A2742)
private val SakuraBg = Color(0xFFFFF7FA)
private val SakuraCard = Color(0xFFFFEAF2)
private val SakuraAccent = Color(0xFFB83280)
private val ChristmasBg = Color(0xFFF7FAF5)
private val ChristmasCard = Color(0xFFDDF3E4)
private val ChristmasAccent = Color(0xFF176B45)

@Composable
private fun ThemePreview(mode: ThemeMode) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .size(width = 64.dp, height = 84.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        when (mode) {
            ThemeMode.LIGHT -> MiniScreen(LightBg, Color.White)
            ThemeMode.DARK -> MiniScreen(DarkBg, DarkCard)
            ThemeMode.SAKURA -> MiniScreen(SakuraBg, SakuraCard, SakuraAccent)
            ThemeMode.CHRISTMAS -> MiniScreen(ChristmasBg, ChristmasCard, ChristmasAccent)
            ThemeMode.SYSTEM -> Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxSize()) { MiniScreen(LightBg, Color.White) }
                Box(Modifier.weight(1f).fillMaxSize()) { MiniScreen(DarkBg, DarkCard) }
            }
        }
    }
}

@Composable
private fun MiniScreen(bg: Color, card: Color, accent: Color = TimaBlue.Primary) {
    Column(
        Modifier.fillMaxSize().background(bg).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(4.dp)).background(accent))
        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(card))
        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(card))
    }
}
