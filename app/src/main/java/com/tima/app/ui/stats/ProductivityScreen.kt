package com.tima.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.R
import com.tima.app.core.LanguageManager
import com.tima.app.data.db.DailyTaskStats
import com.tima.app.domain.model.ProductivityPeriod
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProductivityScreen(viewModel: ProductivityViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locale = Locale.forLanguageTag(LanguageManager.current().tag)
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    val rangeLabel = if (state.range.start == state.range.end) {
        state.range.start.format(dateFormatter)
    } else {
        "${state.range.start.format(dateFormatter)} – ${state.range.end.format(dateFormatter)}"
    }
    val progress = state.progress
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(Modifier.padding(top = 18.dp)) {
                Text(stringResource(R.string.screen_stats), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.productivity_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductivityPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = { viewModel.setPeriod(period) },
                        label = { Text(stringResource(when (period) {
                            ProductivityPeriod.DAY -> R.string.productivity_day
                            ProductivityPeriod.WEEK -> R.string.productivity_week
                            ProductivityPeriod.MONTH -> R.string.productivity_month
                        })) },
                    )
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.shiftDate(-1) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(R.string.productivity_previous))
                }
                Text(rangeLabel, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { viewModel.shiftDate(1) }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(R.string.productivity_next))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(stringResource(R.string.productivity_total), state.counts.total, Modifier.weight(1f))
                StatCard(stringResource(R.string.productivity_completed), state.counts.completed, Modifier.weight(1f))
                StatCard(stringResource(R.string.productivity_incomplete), state.counts.incomplete, Modifier.weight(1f))
            }
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.productivity_completion_rate), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        Text(if (state.counts.total == 0) "—" else "${(progress * 100).roundToInt()}%", fontWeight = FontWeight.Bold, color = primary)
                    }
                    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                    Text(
                        stringResource(R.string.productivity_progress_caption, state.counts.completed, state.counts.total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.productivity_history), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        LegendDot(primary, stringResource(R.string.productivity_completed))
                        LegendDot(secondary, stringResource(R.string.productivity_incomplete))
                    }
                    ProductivityBarChart(state.history, primary, secondary, Modifier.fillMaxWidth().height(150.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(state.history.firstOrNull()?.let { java.time.LocalDate.ofEpochDay(it.dateEpochDay).format(DateTimeFormatter.ofPattern("d MMM", locale)) }.orEmpty(), style = MaterialTheme.typography.labelSmall)
                        Text(state.history.lastOrNull()?.let { java.time.LocalDate.ofEpochDay(it.dateEpochDay).format(DateTimeFormatter.ofPattern("d MMM", locale)) }.orEmpty(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Text(stringResource(R.string.productivity_daily_records), style = MaterialTheme.typography.titleMedium)
        }
        items(state.history.asReversed(), key = { it.dateEpochDay }) { record ->
            HistoryRow(record, dateFormatter)
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Canvas(Modifier.size(9.dp)) { drawCircle(color) }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ProductivityBarChart(
    history: List<DailyTaskStats>,
    completedColor: Color,
    incompleteColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        if (history.isEmpty()) return@Canvas
        val maxTotal = history.maxOfOrNull { it.total }?.coerceAtLeast(1) ?: 1
        val slot = size.width / history.size
        val barWidth = slot * 0.58f
        history.forEachIndexed { index, day ->
            if (day.total == 0) return@forEachIndexed
            val x = index * slot + (slot - barWidth) / 2f
            val totalHeight = size.height * day.total / maxTotal.toFloat()
            val completedHeight = totalHeight * day.completed / day.total.toFloat()
            val incompleteHeight = totalHeight - completedHeight
            val top = size.height - totalHeight
            drawRoundRect(
                color = incompleteColor,
                topLeft = Offset(x, top),
                size = Size(barWidth, incompleteHeight),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
            drawRoundRect(
                color = completedColor,
                topLeft = Offset(x, size.height - completedHeight),
                size = Size(barWidth, completedHeight),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
        }
    }
}

@Composable
private fun HistoryRow(record: DailyTaskStats, formatter: DateTimeFormatter) {
    val date = java.time.LocalDate.ofEpochDay(record.dateEpochDay)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(date.format(formatter), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.productivity_daily_completed, record.completed, record.total),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            "${if (record.total == 0) 0 else (record.completed * 100f / record.total).roundToInt()}%",
            fontWeight = FontWeight.SemiBold,
        )
    }
}
