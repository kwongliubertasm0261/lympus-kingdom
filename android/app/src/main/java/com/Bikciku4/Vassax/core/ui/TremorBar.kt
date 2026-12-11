package com.Bikciku4.Vassax.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.Bikciku4.Vassax.core.theme.AlertRed
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.StoneRaised
import com.Bikciku4.Vassax.core.theme.TempleGold

@Composable
fun TremorBar(
    progress: Float,
    warning: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(shape)
            .background(StoneRaised)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .clip(shape)
                .background(
                    if (warning) {
                        Brush.horizontalGradient(listOf(AlertRed, LightGold))
                    } else {
                        Brush.horizontalGradient(listOf(TempleGold, LightGold))
                    }
                )
        )
    }
}
