package com.tima.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tima.app.R

private data class TutorialStep(val title: Int, val description: Int)

@Composable
fun TutorialScreen(onFinish: () -> Unit) {
    val steps = remember {
        listOf(
            TutorialStep(R.string.tutorial_welcome_title, R.string.tutorial_welcome_body),
            TutorialStep(R.string.tutorial_tasks_title, R.string.tutorial_tasks_body),
            TutorialStep(R.string.tutorial_timeline_title, R.string.tutorial_timeline_body),
            TutorialStep(R.string.tutorial_month_title, R.string.tutorial_month_body),
            TutorialStep(R.string.tutorial_theme_title, R.string.tutorial_theme_body),
        )
    }
    val icons = listOf(
        Icons.Rounded.Home,
        Icons.Rounded.TaskAlt,
        Icons.Rounded.Schedule,
        Icons.Rounded.CalendarMonth,
        Icons.Rounded.Palette,
    )
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index]

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("TIMA", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onFinish) { Text(stringResource(R.string.tutorial_skip)) }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Icon(icons[index], contentDescription = null, modifier = Modifier.size(68.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(step.title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(step.description), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.indices.forEach { dot ->
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(if (dot == index) 10.dp else 7.dp).clip(CircleShape)
                            .background(if (dot == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
            Text(stringResource(R.string.tutorial_step, index + 1, steps.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (index > 0) {
                OutlinedButton(onClick = { index-- }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.tutorial_back))
                }
            }
            Button(onClick = { if (index == steps.lastIndex) onFinish() else index++ }, modifier = Modifier.weight(1f)) {
                Text(stringResource(if (index == steps.lastIndex) R.string.tutorial_get_started else R.string.tutorial_next))
            }
        }
    }
}
