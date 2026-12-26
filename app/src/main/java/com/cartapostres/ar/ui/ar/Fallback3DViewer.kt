package com.cartapostres.ar.ui.ar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cartapostres.ar.model.Dessert
import com.cartapostres.ar.ui.components.GoldHairlineDivider
import com.cartapostres.ar.ui.components.SpringGoldButton
import com.cartapostres.ar.ui.theme.CreamSerif
import com.cartapostres.ar.ui.theme.CreamSoft
import com.cartapostres.ar.ui.theme.GoldHairline
import com.cartapostres.ar.ui.theme.GoldHighlight
import com.cartapostres.ar.ui.theme.GoldPrimary
import com.cartapostres.ar.ui.theme.MatteBlack
import com.cartapostres.ar.ui.theme.MatteBlackElevated
import com.cartapostres.ar.ui.theme.MatteBlackTranslucent
import com.cartapostres.ar.ui.theme.WarmMuted
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visor 3D giratorio no-AR (fallback) cuando ARCore no está disponible,
 * faltan permisos o no se encuentra el modelo .glb.
 * Incluye el botón "Colocar en mi mesa" para reintentar el modo AR.
 */
@Composable
fun Fallback3DViewer(
    dessert: Dessert,
    hasModelAsset: Boolean,
    reasonMessage: String,
    onRetryAr: () -> Unit,
    onBack: () -> Unit
) {
    var autoRotate by remember { mutableStateOf(true) }
    var showLabel by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1815), MatteBlack, Color(0xFF0D0C0B))
                )
            )
    ) {
        if (hasModelAsset) {
            SceneView3DTurntable(
                dessert = dessert,
                autoRotate = autoRotate,
                onTapModel = { showLabel = !showLabel }
            )
        } else {
            ProceduralPlateTurntable(
                dessert = dessert,
                autoRotate = autoRotate,
                onTap = { showLabel = !showLabel }
            )
        }

        // Barra superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MatteBlackTranslucent,
                shape = CircleShape,
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.7f))
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver a la carta",
                        tint = CreamSerif
                    )
                }
            }

            Surface(
                color = MatteBlackTranslucent,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "Vista 3D · Plato Ø 24 cm",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldHighlight,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Surface(
                color = MatteBlackTranslucent,
                shape = CircleShape,
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.7f))
            ) {
                IconButton(
                    onClick = { autoRotate = !autoRotate },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (autoRotate) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Alternar giro automático",
                        tint = GoldPrimary
                    )
                }
            }
        }

        // Panel inferior con etiqueta del postre, aviso de fallback y botón "Colocar en mi mesa"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = showLabel,
                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                exit = fadeOut() + scaleOut(targetScale = 0.94f)
            ) {
                FloatingDessertLabelCard(
                    dessert = dessert,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Surface(
                color = MatteBlackElevated.copy(alpha = 0.92f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(0.7.dp, GoldHairline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = reasonMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SpringGoldButton(
                        text = "Colocar en mi mesa",
                        icon = Icons.Rounded.ViewInAr,
                        filled = true,
                        onClick = onRetryAr,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneView3DTurntable(
    dessert: Dessert,
    autoRotate: Boolean,
    onTapModel: () -> Unit
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val childNodes = rememberNodes()
    val cameraNode = rememberCameraNode(engine) {
        position = Position(x = 0f, y = 0.22f, z = 0.38f)
        lookAt(Position(0f, 0.025f, 0f))
    }
    val cameraManipulator = rememberCameraManipulator(
        orbitHomePosition = cameraNode.worldPosition,
        targetPosition = Position(0f, 0.025f, 0f)
    )

    var modelNode by remember(dessert.id) { mutableStateOf<ModelNode?>(null) }
    var rotationY by remember(dessert.id) { mutableFloatStateOf(0f) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(dessert.id) {
        childNodes.clear()
        val instance = runCatching {
            modelLoader.createModelInstance(assetFileLocation = dessert.modelAssetPath)
        }.getOrNull()

        if (instance != null) {
            val node = ModelNode(
                modelInstance = instance,
                scaleToUnits = dessert.plateDiameterMeters,
                centerOrigin = Position(x = 0f, y = -1f, z = 0f)
            )
            modelNode = node
            childNodes += node
        }
    }

    Scene(
        modifier = Modifier.fillMaxSize(),
        engine = engine,
        modelLoader = modelLoader,
        cameraNode = cameraNode,
        cameraManipulator = cameraManipulator,
        childNodes = childNodes,
        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { _, _ -> onTapModel() }
        ),
        onFrame = { frameTimeNanos ->
            if (autoRotate && modelNode != null) {
                if (lastFrameNanos != 0L) {
                    val dtSeconds = (frameTimeNanos - lastFrameNanos) / 1_000_000_000f
                    rotationY = (rotationY + dtSeconds * 24f) % 360f
                    modelNode?.rotation = Rotation(y = rotationY)
                }
            }
            lastFrameNanos = frameTimeNanos
        }
    )
}

/**
 * Fallback visual procedural en Canvas si el archivo .glb no existe en assets/models/.
 */
@Composable
private fun ProceduralPlateTurntable(
    dessert: Dessert,
    autoRotate: Boolean,
    onTap: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fallbackSpin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "turntableAngle"
    )
    val effectiveAngle = if (autoRotate) angle else 35f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(260.dp)) {
            val cx = size.width / 2f
            val cy = size.height * 0.48f
            val rx = size.width * 0.42f
            val ry = size.height * 0.16f

            // Plato giratorio 24 cm
            drawOval(
                color = Color(0xFF231F1C),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = GoldPrimary.copy(alpha = 0.85f),
                topLeft = Offset(cx - rx, cy - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Brillo rotatorio sobre el borde
            val rad = Math.toRadians(effectiveAngle.toDouble())
            val glintX = cx + (rx * 0.82f) * cos(rad).toFloat()
            val glintY = cy + (ry * 0.82f) * sin(rad).toFloat()
            drawCircle(
                color = GoldHighlight.copy(alpha = 0.8f),
                radius = 4.dp.toPx(),
                center = Offset(glintX, glintY)
            )

            // Volumen placeholder del postre
            val dessertRx = rx * 0.44f
            val dessertRy = ry * 0.52f
            drawOval(
                color = CreamSerif.copy(alpha = 0.18f),
                topLeft = Offset(cx - dessertRx, cy - dessertRy - 26.dp.toPx()),
                size = Size(dessertRx * 2f, dessertRy * 2f + 22.dp.toPx())
            )
            drawOval(
                color = GoldHighlight.copy(alpha = 0.7f),
                topLeft = Offset(cx - dessertRx, cy - dessertRy - 26.dp.toPx()),
                size = Size(dessertRx * 2f, dessertRy * 2f + 22.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}

/**
 * Etiqueta flotante premium reutilizada en AR y en el visor 3D fallback.
 */
@Composable
fun FloatingDessertLabelCard(
    dessert: Dessert,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MatteBlackTranslucent,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.9.dp, GoldPrimary.copy(alpha = 0.8f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dessert.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = CreamSerif,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = dessert.priceFormatted,
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldHighlight
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dessert.description,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                color = CreamSoft
            )
            Spacer(modifier = Modifier.height(6.dp))
            GoldHairlineDivider(alpha = 0.4f)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dessert.allergens,
                style = MaterialTheme.typography.bodySmall,
                color = WarmMuted
            )
        }
    }
}
