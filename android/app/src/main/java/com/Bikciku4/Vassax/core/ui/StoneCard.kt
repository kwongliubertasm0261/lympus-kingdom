package com.Bikciku4.Vassax.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.StoneSurface

@Composable
fun StoneCard(
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    container: Color = StoneSurface,
    border: Color = Color.White.copy(alpha = 0.08f),
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Surface(
        modifier = modifier.shadow(elevation = 10.dp, shape = shape, clip = false),
        shape = shape,
        color = container,
        border = BorderStroke(1.dp, border)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = corner)
                    .height(1.dp)
                    .background(LightGold.copy(alpha = 0.22f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}
