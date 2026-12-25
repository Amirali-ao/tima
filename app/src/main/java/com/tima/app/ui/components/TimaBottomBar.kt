package com.tima.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tima.app.ui.navigation.TopLevel

/** Floating navigation dock with individual animated TIMA glyphs. */
@Composable
fun TimaBottomBar(
    selectedRoute: String?,
    onSelect: (TopLevel) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var addTrigger by remember { mutableIntStateOf(0) }
    val dockShape = RoundedCornerShape(27.dp)
    Row(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 13.dp, vertical = 7.dp)
            .shadow(12.dp, dockShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.11f))
            .clip(dockShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f), dockShape)
            .padding(horizontal = 5.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopLevel.entries.forEachIndexed { index, destination ->
            if (index == 2) {
                Box(Modifier.weight(0.92f), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(54.dp)
                            .shadow(5.dp, CircleShape, ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(role = Role.Button) { addTrigger++; onAdd() },
                        contentAlignment = Alignment.Center,
                    ) {
                        TimaAnimatedIcon(
                            kind = TimaIconKind.ADD,
                            selected = false,
                            trigger = addTrigger,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }

            var tapTrigger by remember(destination.route) { mutableIntStateOf(0) }
            val selected = destination.route == selectedRoute
            val tint by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                tween(200),
                label = "tabTint",
            )
            val label = stringResource(destination.label)
            val iconKind = when (destination) {
                TopLevel.Home -> TimaIconKind.HOME
                TopLevel.Tasks -> TimaIconKind.TASKS
                TopLevel.Calendar -> TimaIconKind.CALENDAR
                TopLevel.Stats -> TimaIconKind.STATS
                TopLevel.Settings -> TimaIconKind.SETTINGS
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(17.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f) else Color.Transparent)
                    .clickable(role = Role.Tab) { tapTrigger++; onSelect(destination) }
                    .padding(horizontal = 2.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                TimaAnimatedIcon(
                    kind = iconKind,
                    selected = selected,
                    trigger = tapTrigger,
                    modifier = Modifier.size(25.dp),
                    tint = tint,
                )
                Text(label, color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}
