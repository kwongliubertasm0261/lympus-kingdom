package com.Bikciku4.Vassax.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.Bikciku4.Vassax.core.theme.StoneWarm

data class StatusChip(
    val text: String,
    val accent: Color,
    val iconRes: Int? = null
)

@Composable
fun ChipRow(
    chips: List<StatusChip>,
    modifier: Modifier = Modifier
) {
    if (chips.size < 2) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (chip in chips) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StoneWarm,
                border = BorderStroke(1.dp, chip.accent.copy(alpha = 0.4f)),
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = chip.text
                        }
                ) {
                    if (chip.iconRes != null) {
                        Image(
                            painter = painterResource(chip.iconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = chip.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = chip.accent
                    )
                }
            }
        }
    }
}
