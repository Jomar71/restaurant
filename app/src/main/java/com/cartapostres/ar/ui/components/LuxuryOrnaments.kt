package com.cartapostres.ar.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cartapostres.ar.ui.theme.CreamSerif
import com.cartapostres.ar.ui.theme.GoldHairline
import com.cartapostres.ar.ui.theme.GoldHighlight
import com.cartapostres.ar.ui.theme.GoldPrimary
import com.cartapostres.ar.ui.theme.MatteBlack
import com.cartapostres.ar.ui.theme.MatteBlackElevated

/**
 * Marco doble dorado con esquinas escalonadas fiel al diseño de la carta de referencia.
 */
@Composable
fun OrnateGoldFrame(
    modifier: Modifier = Modifier,
    outerPadding: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MatteBlack)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            val w = size.width
            val h = size.height
            val notch = 16.dp.toPx()
            val innerInset = 5.dp.toPx()

            fun buildNotchedRect(inset: Float, n: Float): Path = Path().apply {
                val left = inset
                val top = inset
                val right = w - inset
                val bottom = h - inset

                moveTo(left + n, top)
                lineTo(right - n, top)
                lineTo(right - n, top + n * 0.65f)
                lineTo(right, top + n)
                lineTo(right, bottom - n)
                lineTo(right - n * 0.65f, bottom - n)
                lineTo(right - n, bottom)
                lineTo(left + n, bottom)
                lineTo(left + n, bottom - n * 0.65f)
                lineTo(left, bottom - n)
                lineTo(left, top + n)
                lineTo(left + n * 0.65f, top + n)
                close()
            }

            drawPath(
                path = buildNotchedRect(0f, notch),
                color = GoldPrimary.copy(alpha = 0.78f),
                style = Stroke(width = 1.1.dp.toPx())
            )
            drawPath(
                path = buildNotchedRect(innerInset, notch * 0.85f),
                color = GoldHairline.copy(alpha = 0.55f),
                style = Stroke(width = 0.7.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding + 8.dp),
            content = content
        )
    }
}

/**
 * Ornamento central de ramas de laurel doradas bajo el subtítulo de la carta.
 */
@Composable
fun GoldLaurelFlourish(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .width(156.dp)
            .height(22.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height * 0.56f
        val stroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)

        // Tallo izquierdo y derecho cruzados
        val leftStem = Path().apply {
            moveTo(cx + 10f, cy + 5f)
            quadraticTo(cx - 26f, cy - 2f, cx - 64f, cy - 6f)
        }
        val rightStem = Path().apply {
            moveTo(cx - 10f, cy + 5f)
            quadraticTo(cx + 26f, cy - 2f, cx + 64f, cy - 6f)
        }
        drawPath(leftStem, GoldPrimary.copy(alpha = 0.85f), style = stroke)
        drawPath(rightStem, GoldPrimary.copy(alpha = 0.85f), style = stroke)

        // Hojas simétricas
        val leafOffsets = listOf(18f, 32f, 46f, 58f)
        leafOffsets.forEachIndexed { i, dx ->
            val scale = 1f - i * 0.1f
            listOf(-1f, 1f).forEach { dir ->
                val baseX = cx + dir * dx
                val baseY = cy - i * 1.4f
                val upperLeaf = Path().apply {
                    moveTo(baseX, baseY)
                    quadraticTo(baseX + dir * 4f * scale, baseY - 8f * scale, baseX + dir * 10f * scale, baseY - 7f * scale)
                    quadraticTo(baseX + dir * 5f * scale, baseY - 2f * scale, baseX, baseY)
                }
                val lowerLeaf = Path().apply {
                    moveTo(baseX, baseY)
                    quadraticTo(baseX + dir * 3f * scale, baseY + 6f * scale, baseX + dir * 9f * scale, baseY + 5f * scale)
                    quadraticTo(baseX + dir * 4f * scale, baseY + 1f * scale, baseX, baseY)
                }
                drawPath(upperLeaf, GoldHighlight.copy(alpha = 0.78f), style = Stroke(width = 0.9.dp.toPx()))
                drawPath(lowerLeaf, GoldPrimary.copy(alpha = 0.68f), style = Stroke(width = 0.9.dp.toPx()))
            }
        }
    }
}

/**
 * Línea divisoria dorada fina con desvanecimiento lateral.
 */
@Composable
fun GoldHairlineDivider(
    modifier: Modifier = Modifier,
    alpha: Float = 0.55f
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.8.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        GoldPrimary.copy(alpha = alpha),
                        GoldHighlight.copy(alpha = alpha + 0.15f),
                        GoldPrimary.copy(alpha = alpha),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * Botón premium con animación spring suave y acento dorado.
 */
@Composable
fun SpringGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springGoldButtonScale"
    )

    val containerColor = if (filled) GoldPrimary else MatteBlackElevated
    val contentColor = if (filled) MatteBlack else CreamSerif
    val borderStroke = BorderStroke(
        width = 0.9.dp,
        brush = Brush.horizontalGradient(listOf(GoldHairline, GoldHighlight, GoldHairline))
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(4.dp),
        color = containerColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (filled) MatteBlack else GoldHighlight,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (filled) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.6.sp,
                    color = contentColor
                ),
                maxLines = 1
            )
        }
    }
}
