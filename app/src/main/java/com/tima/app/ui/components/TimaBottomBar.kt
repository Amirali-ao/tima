package com.tima.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.navigation.TopLevel

/**
 * Raised active-tab navigation inspired by the supplied reference.
 * The selected icon floats above the bar while the label remains inside it.
 */
@Composable
fun TimaBottomBar(
    selectedRoute: String?,
    onSelect: (TopLevel) -> Unit,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .height(88.dp),
    ) {
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(66.dp)
                .shadow(14.dp, shape, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.14f))
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
                .padding(horizontal = 3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopLevel.entries.forEach { dest ->
                val selected = dest.route == selectedRoute
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.88f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "navIconScale",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clickable(role = Role.Tab, onClick = { onSelect(dest) }),
                ) {
                    if (selected) {
                        Column(
                            modifier = Modifier.align(Alignment.TopCenter),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(62.dp)
                                    .shadow(5.dp, CircleShape, ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    dest.icon,
                                    contentDescription = stringResource(dest.label),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(29.dp).scale(scale),
                                )
                                if (themeMode == ThemeMode.CHRISTMAS) {
                                    Text("❄", modifier = Modifier.align(Alignment.TopEnd).offset(x = (-3).dp, y = 2.dp), fontSize = 10.sp, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                        Text(
                            stringResource(dest.label),
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    } else {
                        Column(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(Modifier.size(25.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    dest.icon,
                                    contentDescription = stringResource(dest.label),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(23.dp).scale(scale),
                                )
                                if (themeMode == ThemeMode.CHRISTMAS) {
                                    Text("❄", modifier = Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp), fontSize = 8.sp, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                            Text(
                                stringResource(dest.label),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
