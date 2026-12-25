package com.tima.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tima.app.ui.navigation.TopLevel
import com.tima.app.domain.model.ThemeMode

/** Flat bar with equal-width tabs; the selection pill springs in behind the icon. */
@Composable
fun TimaBottomBar(
    selectedRoute: String?,
    onSelect: (TopLevel) -> Unit,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().selectableGroup()) {
            TopLevel.entries.forEach { dest ->
                BarItem(dest, dest.route == selectedRoute, themeMode == ThemeMode.CHRISTMAS, Modifier.weight(1f)) { onSelect(dest) }
            }
        }
    }
}

@Composable
private fun BarItem(dest: TopLevel, selected: Boolean, showSnowflake: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(200), label = "barColor",
    )
    val pill by animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "barPill")
    val scale by animateFloatAsState(
        if (selected) 1.12f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "barScale",
    )
    Column(
        modifier.selectable(selected = selected, role = Role.Tab, onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(width = 52.dp, height = 30.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { scaleX = 0.5f + 0.5f * pill; alpha = pill }
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
            )
            Icon(dest.icon, contentDescription = null, tint = color,
                modifier = Modifier.size(22.dp).graphicsLayer { scaleX = scale; scaleY = scale })
            if (showSnowflake) {
                Text("❄", Modifier.align(Alignment.TopEnd).padding(end = 8.dp), fontSize = 9.sp, color = MaterialTheme.colorScheme.tertiary)
            }
        }
        Text(stringResource(dest.label), color = color, style = MaterialTheme.typography.labelSmall,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
