package com.tahfidzku.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Bentuk sudut sesuai Stitch Tahfidzku Design System:
// small (chip/badge) = 8dp, medium (button/input) = 12dp, large (card/dialog) = 16dp, extraLarge = 24dp
val TahfidzkuShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)
