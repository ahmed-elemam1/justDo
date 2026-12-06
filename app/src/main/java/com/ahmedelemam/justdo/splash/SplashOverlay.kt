package com.ahmedelemam.justdo.splash

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * justDo's splash, fully drawn in Compose. The system splash is a plain Iris frame
 * (transparent icon), so this reads as one continuous animation:
 * discs + mark + wordmark animate in → hold until the app is ready → dissolve into the app.
 */
private const val SplashHoldMillis = 400L
@Composable
fun SplashOverlay(isAppReady: Boolean, onFinished: () -> Unit) {
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val ready by rememberUpdatedState(isAppReady)

    val discsIn = remember { Animatable(0f) } // discs grow from the corners
    val markIn = remember { Animatable(0f) }  // mark pops in, wordmark rises
    val exit = remember { Animatable(0f) }    // discs expand, mark lifts, layer fades

    LaunchedEffect(Unit) {
        if (reduceMotion) {
            discsIn.snapTo(1f)
            markIn.snapTo(1f)
        } else {
            coroutineScope {
                launch { discsIn.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow)) }
                launch {
                    delay(80)
                    markIn.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow))
                }
            }
        }
        snapshotFlow { ready }.first { it } // hold until preferences are loaded
        if (!reduceMotion) {
            delay(SplashHoldMillis)
            exit.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
        }
        onFinished()
    }

    val iris = colorResource(R.color.justdo_iris)
    val irisPressed = colorResource(R.color.justdo_iris_pressed)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f - exit.value }
            .background(iris)
            .pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            },
    ) {
        val discScale = discsIn.value * (1f + exit.value * 1.5f)
        Disc(280.dp, irisPressed, discScale, Modifier.align(Alignment.TopEnd).offset(x = 96.dp, y = (-96).dp))
        Disc(160.dp, irisPressed, discScale, Modifier.align(Alignment.BottomStart).offset(x = (-64).dp, y = (-120).dp))

        Image(
            painter = painterResource(R.drawable.ic_splash_mark),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .size(288.dp)
                .graphicsLayer {
                    val s = (0.6f + 0.4f * markIn.value) * (1f + exit.value * 0.15f)
                    scaleX = s
                    scaleY = s
                    alpha = markIn.value.coerceIn(0f, 1f)
                },
        )

        Image(
            painter = painterResource(R.drawable.splash_branding),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp)
                .size(width = 200.dp, height = 80.dp)
                .graphicsLayer {
                    alpha = markIn.value.coerceIn(0f, 1f)
                    translationY = (1f - markIn.value) * 16.dp.toPx()
                },
        )
    }
}

@Composable
private fun Disc(size: Dp, color: Color, scale: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(color, CircleShape),
    )
}