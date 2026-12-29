package com.tima.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** A calm, generous radius system for native-feeling app surfaces. */
object Radius {
    val Small = 12.dp
    val Medium = 18.dp
    val Large = 24.dp
    val XLarge = 30.dp
}

val TimaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(Radius.Small),
    medium = RoundedCornerShape(Radius.Medium),
    large = RoundedCornerShape(Radius.Large),
    extraLarge = RoundedCornerShape(Radius.XLarge),
)
