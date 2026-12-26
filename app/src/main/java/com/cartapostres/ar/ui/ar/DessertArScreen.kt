package com.cartapostres.ar.ui.ar

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.cartapostres.ar.ar.ArAvailabilityHelper
import com.cartapostres.ar.ar.ArSupportStatus
import com.cartapostres.ar.model.Dessert
import com.cartapostres.ar.ui.theme.CreamSerif
import com.cartapostres.ar.ui.theme.CreamSoft
import com.cartapostres.ar.ui.theme.GoldHairline
import com.cartapostres.ar.ui.theme.GoldHighlight
import com.cartapostres.ar.ui.theme.GoldPrimary
import com.cartapostres.ar.ui.theme.MatteBlack
import com.cartapostres.ar.ui.theme.MatteBlackTranslucent
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironment
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView
import kotlin.math.roundToInt

/**
 * Pantalla de Realidad Aumentada con ARCore + SceneView.
 *
 * Funcionalidades:
 * - Detección de planos horizontales (mesas)
 * - Escala real 1:1 calibrada a un diámetro de plato conocido de 24 cm (0.24 m)
 * - Giro automático suave sobre el eje vertical
 * - Pellizco para escalar (bloqueado a tamaño real por defecto, desbloqueable)
 * - Arrastre para reposicionar sobre la mesa
 * - Toque sobre el plato para mostrar/ocultar la etiqueta flotante AR
 * - Feedback háptico al colocar el plato
 * - Fallback automático a visor 3D giratorio no-AR si ARCore o el modelo no están disponibles
 */
@Composable
fun DessertArScreen(
    dessert: Dessert,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var arStatus by remember { mutableStateOf(ArAvailabilityHelper.checkArCoreAvailability(context)) }
    val hasModelAsset = remember(dessert.modelAssetPath) {
        ArAvailabilityHelper.assetExists(context, dessert.modelAssetPath)
    }
    var arSessionFailed by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] == true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && arStatus != ArSupportStatus.UNSUPPORTED) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    val canUseAr = hasCameraPermission &&
        hasModelAsset &&
        arStatus == ArSupportStatus.SUPPORTED_INSTALLED &&
        !arSessionFailed

    if (!canUseAr) {
        val reason = when {
            !hasModelAsset -> "No se encontró el archivo 3D (${dessert.modelAssetPath}). Mostrando visor 3D giratorio."
            arStatus == ArSupportStatus.UNSUPPORTED -> "ARCore no está disponible en este dispositivo. Mostrando visor 3D interactivo."
            arStatus == ArSupportStatus.SUPPORTED_NEEDS_INSTALL -> "Se requiere instalar o actualizar Google Play Services for AR para colocar el postre en tu mesa."
            !hasCameraPermission -> "Concede permiso de cámara para proyectar el postre sobre tu mesa a tamaño real."
            else -> "No se pudo iniciar la sesión de ARCore. Puedes reintentar o explorar el modelo en 3D."
        }
        Fallback3DViewer(
            dessert = dessert,
            hasModelAsset = hasModelAsset,
            reasonMessage = reason,
            onRetryAr = {
                arSessionFailed = false
                arStatus = ArAvailabilityHelper.checkArCoreAvailability(context)
                if (!hasCameraPermission) {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                }
            },
            onBack = onBack
        )
        return
    }

    ArTableScene(
        dessert = dessert,
        onBack = onBack,
        onSessionError = { arSessionFailed = true }
    )
}

@Composable
private fun ArTableScene(
    dessert: Dessert,
    onBack: () -> Unit,
    onSessionError: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val environment = rememberEnvironment(engine)
    val sceneView = rememberView(engine)
    val collisionSystem = rememberCollisionSystem(sceneView)
    val cameraNode = rememberARCameraNode(engine)
    val childNodes = rememberNodes()

    var currentFrame by remember { mutableStateOf<Frame?>(null) }
    var horizontalPlaneDetected by remember { mutableStateOf(false) }
    var trackingFailure by remember { mutableStateOf<TrackingFailureReason?>(null) }

    var placedAnchorNode by remember { mutableStateOf<AnchorNode?>(null) }
    var placedModelNode by remember { mutableStateOf<ModelNode?>(null) }
    var baseRealScale by remember { mutableStateOf(Scale(1f)) }

    var isAutoRotating by remember { mutableStateOf(true) }
    var isScaleLocked by remember { mutableStateOf(true) } // Bloqueado a escala real 1:1 por defecto
    var userScaleFactor by remember { mutableFloatStateOf(1.0f) }
    var showFloatingLabel by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    var currentRotationY by remember { mutableFloatStateOf(0f) }
    var lastFrameTimestamp by remember { mutableLongStateOf(0L) }

    fun placeDessertAt(frame: Frame, screenX: Float, screenY: Float, isReposition: Boolean) {
        val hitResult = frame.hitTest(screenX, screenY).firstOrNull { hit ->
            val trackable = hit.trackable
            trackable is Plane &&
                trackable.trackingState == TrackingState.TRACKING &&
                trackable.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
                trackable.isPoseInPolygon(hit.hitPose)
        } ?: return

        val newAnchor = runCatching { hitResult.createAnchor() }.getOrNull() ?: return

        if (isReposition && placedAnchorNode != null) {
            placedAnchorNode?.anchor?.detach()
            placedAnchorNode?.anchor = newAnchor
            return
        }

        // Limpiar nodo anterior si existía
        placedAnchorNode?.let { old ->
            childNodes -= old
            old.anchor.detach()
            old.destroy()
        }

        val modelInstance = runCatching {
            modelLoader.createModelInstance(assetFileLocation = dessert.modelAssetPath)
        }.getOrNull() ?: return

        // Calibración exacta 1:1: diámetro de plato conocido = 24 cm (0.24 m)
        val modelNode = ModelNode(
            modelInstance = modelInstance,
            scaleToUnits = dessert.plateDiameterMeters,
            centerOrigin = Position(x = 0f, y = -1f, z = 0f)
        ).apply {
            isEditable = false
            rotation = Rotation(y = currentRotationY)
        }

        baseRealScale = modelNode.scale
        userScaleFactor = 1.0f

        val anchorNode = AnchorNode(engine = engine, anchor = newAnchor).apply {
            addChildNode(modelNode)
        }

        childNodes += anchorNode
        placedAnchorNode = anchorNode
        placedModelNode = modelNode
        showFloatingLabel = true
        statusBanner = null

        ArAvailabilityHelper.triggerPlacementHaptic(context, view)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatteBlack)
    ) {
        ARScene(
            modifier = Modifier.fillMaxSize(),
            childNodes = childNodes,
            engine = engine,
            view = sceneView,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            environment = environment,
            collisionSystem = collisionSystem,
            cameraNode = cameraNode,
            planeRenderer = placedAnchorNode == null,
            sessionConfiguration = { session, config ->
                config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
                config.instantPlacementMode = Config.InstantPlacementMode.LOCAL_Y_UP
                config.depthMode = if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                    Config.DepthMode.AUTOMATIC
                } else {
                    Config.DepthMode.DISABLED
                }
            },
            onSessionFailed = {
                onSessionError()
            },
            onTrackingFailureChanged = { reason ->
                trackingFailure = reason
            },
            onSessionUpdated = { session, updatedFrame ->
                currentFrame = updatedFrame

                if (!horizontalPlaneDetected) {
                    horizontalPlaneDetected = session
                        .getAllTrackables(Plane::class.java)
                        .any {
                            it.trackingState == TrackingState.TRACKING &&
                                it.type == Plane.Type.HORIZONTAL_UPWARD_FACING
                        }
                }

                // Giro automático suave sobre el eje vertical (Y)
                if (isAutoRotating && placedModelNode != null) {
                    val ts = updatedFrame.timestamp
                    if (lastFrameTimestamp != 0L) {
                        val dtSeconds = ((ts - lastFrameTimestamp) / 1_000_000_000f).coerceIn(0f, 0.1f)
                        currentRotationY = (currentRotationY + dtSeconds * 22f) % 360f
                        placedModelNode?.rotation = Rotation(y = currentRotationY)
                    }
                    lastFrameTimestamp = ts
                } else {
                    lastFrameTimestamp = updatedFrame.timestamp
                }
            },
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { motionEvent, node ->
                    val frame = currentFrame ?: return@rememberOnGestureListener
                    if (placedAnchorNode == null) {
                        placeDessertAt(frame, motionEvent.x, motionEvent.y, isReposition = false)
                    } else if (node != null) {
                        // Tocar el plato muestra/oculta la etiqueta flotante AR
                        showFloatingLabel = !showFloatingLabel
                    } else {
                        // Tocar otra zona de la mesa reposiciona suavemente el plato
                        placeDessertAt(frame, motionEvent.x, motionEvent.y, isReposition = true)
                        ArAvailabilityHelper.triggerPlacementHaptic(context, view)
                    }
                },
                onScroll = { _, moveEvent, _, _ ->
                    // Arrastrar para reposicionar sobre el plano horizontal de la mesa
                    val frame = currentFrame ?: return@rememberOnGestureListener
                    if (placedAnchorNode != null) {
                        placeDessertAt(frame, moveEvent.x, moveEvent.y, isReposition = true)
                    }
                },
                onScale = { detector, _, _ ->
                    if (placedModelNode == null) return@rememberOnGestureListener
                    if (isScaleLocked) {
                        statusBanner = "Escala bloqueada a tamaño real (24 cm). Pulsa el candado para ajustar."
                    } else {
                        userScaleFactor = (userScaleFactor * detector.scaleFactor).coerceIn(0.5f, 2.0f)
                        placedModelNode?.scale = Scale(
                            x = baseRealScale.x * userScaleFactor,
                            y = baseRealScale.y * userScaleFactor,
                            z = baseRealScale.z * userScaleFactor
                        )
                    }
                }
            )
        )

        // Barra superior HUD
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
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.75f))
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver a la carta",
                        tint = CreamSerif
                    )
                }
            }

            // Indicador de escala real 1:1 (bloqueo / desbloqueo)
            val currentCm = (dessert.plateDiameterMeters * 100f * userScaleFactor).roundToInt()
            Surface(
                color = MatteBlackTranslucent,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.9.dp, GoldPrimary.copy(alpha = 0.85f)),
                modifier = Modifier.clickable {
                    isScaleLocked = !isScaleLocked
                    if (isScaleLocked) {
                        userScaleFactor = 1.0f
                        placedModelNode?.scale = baseRealScale
                        statusBanner = "Escala real 1:1 restaurada (plato Ø 24 cm)"
                    } else {
                        statusBanner = "Pellizca para escalar libremente"
                    }
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isScaleLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = "Bloquear escala real",
                        tint = GoldHighlight,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isScaleLocked) "Tamaño real · 24 cm" else "Escala libre · $currentCm cm",
                        style = MaterialTheme.typography.labelLarge,
                        color = CreamSerif
                    )
                }
            }

            // Botón pausar/reanudar rotación
            Surface(
                color = MatteBlackTranslucent,
                shape = CircleShape,
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.75f))
            ) {
                IconButton(
                    onClick = { isAutoRotating = !isAutoRotating },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isAutoRotating) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Alternar giro",
                        tint = GoldPrimary
                    )
                }
            }
        }

        // Zona inferior: etiqueta flotante AR + instrucciones de colocación / controles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = placedAnchorNode != null && showFloatingLabel,
                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(
                        initialScale = 0.90f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    ),
                exit = fadeOut() + scaleOut(targetScale = 0.92f)
            ) {
                FloatingDessertLabelCard(
                    dessert = dessert,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            val instructionText = when {
                trackingFailure != null -> "Mueve el teléfono suavemente con buena iluminación"
                placedAnchorNode == null && !horizontalPlaneDetected ->
                    "Apunta a tu mesa y mueve el teléfono lentamente para detectar la superficie"
                placedAnchorNode == null ->
                    "Mesa detectada · Toca la superficie para colocar ${dessert.name} a tamaño real"
                statusBanner != null -> statusBanner!!
                else -> "Arrastra para mover · Toca el plato para ver u ocultar la ficha"
            }

            Surface(
                color = MatteBlackTranslucent,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.8.dp, GoldHairline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = instructionText,
                        style = MaterialTheme.typography.bodyMedium.copy(color = CreamSoft),
                        textAlign = if (placedAnchorNode == null) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )

                    if (placedAnchorNode != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                placedAnchorNode?.let { old ->
                                    childNodes -= old
                                    old.anchor.detach()
                                    old.destroy()
                                }
                                placedAnchorNode = null
                                placedModelNode = null
                                showFloatingLabel = false
                                userScaleFactor = 1.0f
                                isScaleLocked = true
                                statusBanner = null
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Recolocar plato",
                                tint = GoldHighlight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
