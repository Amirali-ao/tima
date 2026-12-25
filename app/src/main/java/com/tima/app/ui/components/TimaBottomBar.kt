package com.tima.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tima.app.ui.navigation.TopLevel

@Composable
fun TimaBottomBar(selectedRoute: String?, onSelect: (TopLevel) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).navigationBarsPadding().padding(horizontal = 5.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        TopLevel.entries.forEachIndexed { index, destination ->
            if (index == 3) Box(Modifier.weight(1.15f), contentAlignment = Alignment.Center) {
                IconButton(onClick = onAdd, modifier = Modifier.size(66.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add task", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                }
            }
            val selected = destination.route == selectedRoute
            val tint by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary, tween(180), label = "tabTint")
            val scale by animateFloatAsState(if (selected) 1.06f else 1f, spring(dampingRatio = 0.62f), label = "tabScale")
            val label = stringResource(destination.label)
            Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                .clickable(role = Role.Tab, onClick = { onSelect(destination) }).padding(horizontal = 2.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(destination.icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp).graphicsLayer { scaleX=scale; scaleY=scale })
                Text(label, color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}
