package com.tima.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** One radius scale for the entire app. */
object Radius {
    val Small = 16.dp
    val Medium = 20.dp
    val Large = 26.dp
    val XLarge = 32.dp
}

val TimaShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(Radius.Small),
    medium = RoundedCornerShape(Radius.Medium),
    large = RoundedCornerShape(Radius.Large),
    extraLarge = RoundedCornerShape(Radius.XLarge),
)
