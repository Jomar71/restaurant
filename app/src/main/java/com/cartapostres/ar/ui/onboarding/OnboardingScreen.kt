package com.cartapostres.ar.ui.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ViewInAr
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cartapostres.ar.ui.components.GoldHairlineDivider
import com.cartapostres.ar.ui.components.GoldLaurelFlourish
import com.cartapostres.ar.ui.components.OrnateGoldFrame
import com.cartapostres.ar.ui.components.SpringGoldButton
import com.cartapostres.ar.ui.theme.CreamSerif
import com.cartapostres.ar.ui.theme.CreamSoft
import com.cartapostres.ar.ui.theme.GoldHairline
import com.cartapostres.ar.ui.theme.GoldHighlight
import com.cartapostres.ar.ui.theme.GoldPrimary
import com.cartapostres.ar.ui.theme.WarmMuted

/**
 * Pantalla de bienvenida que introduce la experiencia de Realidad Aumentada a escala real (1:1).
 */
@Composable
fun OnboardingScreen(
    onContinue: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "onboardingAlpha"
    )

    OrnateGoldFrame(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabecera de la carta
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "POSTRES",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Experiencia gastronómica en 3D",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoldLaurelFlourish()
            }

            // Ilustración animada de detección de mesa + plato calibrado a 24 cm
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TableCalibrationIllustration(
                    modifier = Modifier.size(210.dp)
                )
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Apunta a tu mesa para ver el postre a tamaño real",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = CreamSerif
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Cada plato se proyecta a escala real 1:1 tomando como referencia nuestro plato artesanal de 24 cm.",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                    textAlign = TextAlign.Center,
                    color = CreamSoft.copy(alpha = 0.85f)
                )
            }

            // Puntos clave + botón CTA
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoldHairlineDivider()
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FeaturePill(title = "1:1", subtitle = "Plato 24 cm")
                    FeaturePill(title = "360°", subtitle = "Giro suave")
                    FeaturePill(title = "AR", subtitle = "Sobre tu mesa")
                }
                Spacer(modifier = Modifier.height(22.dp))
                SpringGoldButton(
                    text = "Explorar la carta",
                    icon = Icons.Rounded.ViewInAr,
                    filled = true,
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturePill(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = GoldHighlight
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = WarmMuted
        )
    }
}

@Composable
private fun TableCalibrationIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "plateScan")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dashPhase"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.56f

        // Plano de mesa en perspectiva (rejilla dorada sutil)
        val gridStroke = Stroke(
            width = 0.9.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), dashPhase)
        )
        drawOval(
            color = GoldPrimary.copy(alpha = 0.30f),
            topLeft = Offset(cx - size.width * 0.46f * pulse, cy - size.height * 0.19f * pulse),
            size = Size(size.width * 0.92f * pulse, size.height * 0.38f * pulse),
            style = gridStroke
        )

        // Plato de 24 cm
        val plateW = size.width * 0.72f
        val plateH = size.height * 0.28f
        drawOval(
            color = GoldPrimary.copy(alpha = 0.88f),
            topLeft = Offset(cx - plateW / 2f, cy - plateH / 2f),
            size = Size(plateW, plateH),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawOval(
            color = GoldHairline.copy(alpha = 0.55f),
            topLeft = Offset(cx - plateW * 0.36f, cy - plateH * 0.34f),
            size = Size(plateW * 0.72f, plateH * 0.68f),
            style = Stroke(width = 1.dp.toPx())
        )

        // Silueta estilizada del postre en el centro
        drawCircle(
            color = CreamSerif.copy(alpha = 0.16f),
            radius = size.width * 0.13f,
            center = Offset(cx, cy - size.height * 0.08f)
        )
        drawCircle(
            color = GoldHighlight.copy(alpha = 0.75f),
            radius = size.width * 0.13f,
            center = Offset(cx, cy - size.height * 0.08f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Cota de calibración 24 cm debajo del plato
        val rulerY = cy + plateH * 0.72f
        val leftX = cx - plateW / 2f
        val rightX = cx + plateW / 2f
        drawLine(
            color = GoldPrimary.copy(alpha = 0.75f),
            start = Offset(leftX, rulerY),
            end = Offset(rightX, rulerY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = GoldPrimary.copy(alpha = 0.75f),
            start = Offset(leftX, rulerY - 6.dp.toPx()),
            end = Offset(leftX, rulerY + 6.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = GoldPrimary.copy(alpha = 0.75f),
            start = Offset(rightX, rulerY - 6.dp.toPx()),
            end = Offset(rightX, rulerY + 6.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }
}
