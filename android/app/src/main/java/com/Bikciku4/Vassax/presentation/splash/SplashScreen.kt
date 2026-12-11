package com.Bikciku4.Vassax.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.core.di.ServiceLocator
import com.Bikciku4.Vassax.core.theme.EchoTeal
import com.Bikciku4.Vassax.core.theme.LightGold
import com.Bikciku4.Vassax.core.theme.StoneRaised
import com.Bikciku4.Vassax.core.theme.TempleGold
import com.Bikciku4.Vassax.core.theme.TextMuted
import com.Bikciku4.Vassax.core.theme.TextSecondary
import kotlin.random.Random

private data class Spark(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val color: Color
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    var handed by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished && !handed) {
            handed = true
            onFinished()
        }
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }

    val titleAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "titleAlpha"
    )
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(680, delayMillis = 260, easing = FastOutSlowInEasing),
        label = "subtitleAlpha"
    )

    val transition = rememberInfiniteTransition(label = "splash")
    val ringOne by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "ringOne"
    )
    val ringTwo by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "ringTwo"
    )
    val ringThree by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3800, easing = LinearEasing), RepeatMode.Restart),
        label = "ringThree"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )

    val sparks = remember { buildSparks() }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x6B07070B),
                            Color(0xA60B0B0F),
                            Color(0xC7111018),
                            Color(0xDB07070B)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (spark in sparks) {
                drawCircle(
                    color = spark.color.copy(alpha = spark.alpha),
                    radius = spark.radius,
                    center = Offset(spark.x * size.width, spark.y * size.height)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(132.dp))
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val base = size.minDimension / 2f
                    drawRing(base, ringOne, 0.34f)
                    drawRing(base, ringTwo, 0.22f)
                    drawRing(base, ringThree, 0.13f)
                }
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    TempleGold.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            scaleX = breathe
                            scaleY = breathe
                        }
                )
            }
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = stringResource(R.string.title_line_one),
                style = MaterialTheme.typography.displayLarge,
                color = LightGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha }
            )
            Text(
                text = stringResource(R.string.title_line_two),
                style = MaterialTheme.typography.displayLarge,
                color = TempleGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = subtitleAlpha }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = subtitleAlpha }
            )
            Spacer(modifier = Modifier.height(54.dp))
            LinearProgressIndicator(
                color = TempleGold,
                trackColor = StoneRaised,
                modifier = Modifier
                    .width(190.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRing(
    base: Float,
    phase: Float,
    peakAlpha: Float
) {
    val radius = base * (0.42f + phase * 0.58f)
    val alpha = peakAlpha * (1f - phase)
    drawCircle(
        color = TempleGold.copy(alpha = alpha),
        radius = radius,
        style = Stroke(width = 3f)
    )
}

private fun buildSparks(): List<Spark> {
    val random = Random(1337)
    val palette = listOf(
        TempleGold,
        LightGold,
        EchoTeal,
        Color(0xFFF7F2E4),
        Color(0xFFBB8F3A)
    )
    return (0 until 210).map {
        val bright = random.nextFloat() < 0.45f
        Spark(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = if (bright) 1.0f + random.nextFloat() * 2.4f else 0.6f + random.nextFloat() * 1.3f,
            alpha = if (bright) 0.35f + random.nextFloat() * 0.55f else 0.12f + random.nextFloat() * 0.26f,
            color = palette[random.nextInt(palette.size)]
        )
    }
}
