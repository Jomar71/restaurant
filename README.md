# Carta Postres AR

Carta de postres interactiva de alta gastronomía con **Realidad Aumentada 3D a tamaño real (escala 1:1 · plato Ø 24 cm)** en dos versiones listas para producción:

1. **Web App / PWA + WebAR para Android y iPhone (`index.html`, lista para GitHub Pages)**: los clientes escanean un QR en la mesa y ven los postres a tamaño real sin descargar ninguna app (ARCore / Scene Viewer en Android y AR Quick Look en iPhone, con visor 3D giratorio en PC o móviles sin AR).
2. **App Android nativa (`app/`, Kotlin + Jetpack Compose + ARCore + SceneView)**: `minSdk 26`, `targetSdk 34`, orientación vertical.

## Publicación inmediata en GitHub Pages (Android + iPhone)

1. Sube esta carpeta a un repositorio en GitHub.
2. En el repositorio, ve a **Settings > Pages**.
3. En **Build and deployment > Source**, elige **Deploy from a branch**.
4. Selecciona la rama **`main`** y la carpeta **`/ (root)`**, y pulsa **Save**.
5. En ~1 minuto tendrás tu enlace HTTPS (ej. `https://tu-usuario.github.io/tu-repo/`). Ábrelo desde **Chrome en Android** o **Safari en iPhone** (o compártelo en un código QR de mesa).

### Probarlo localmente en tu PC (sin `npm`)

```powershell
python -m http.server 8080
```

Luego abre `http://localhost:8080` en tu navegador.

> **Nota sobre modelos `.glb` en la versión Web**: si sustituyes los modelos placeholder por modelos reales, actualiza tanto `web-assets/models/*.glb` (versión Web / GitHub Pages) como `app/src/main/assets/models/*.glb` (versión Android nativa).

---

## Estructura del proyecto (App Android Nativa + Web PWA)

```text
app_restaruantes/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/models/
        │   ├── tarta_queso.glb
        │   ├── coulant_chocolate.glb
        │   ├── tiramisu.glb
        │   ├── creme_brulee.glb
        │   ├── brownie.glb
        │   └── churros.glb
        ├── res/
        │   ├── drawable/ic_launcher_foreground.xml
        │   ├── drawable-nodpi/
        │   │   ├── dessert_tarta_queso.jpg
        │   │   ├── dessert_coulant.jpg
        │   │   ├── dessert_tiramisu.jpg
        │   │   ├── dessert_creme_brulee.jpg
        │   │   ├── dessert_brownie.jpg
        │   │   └── dessert_churros.jpg
        │   └── values/
        │       ├── strings.xml
        │       └── themes.xml
        └── java/com/cartapostres/ar/
            ├── MainActivity.kt
            ├── ar/ArAvailabilityHelper.kt
            ├── model/Dessert.kt
            └── ui/
                ├── ar/
                │   ├── DessertArScreen.kt
                │   └── Fallback3DViewer.kt
                ├── components/LuxuryOrnaments.kt
                ├── menu/MenuScreen.kt
                ├── onboarding/OnboardingScreen.kt
                └── theme/
                    ├── Color.kt
                    ├── Theme.kt
                    └── Type.kt
```

## Compilación en Android Studio

1. Abre **Android Studio Ladybug (2024.2+)** o superior con **JDK 17** configurado.
2. Selecciona **File > Open** y elige la carpeta raíz de este proyecto.
3. Espera a que Gradle sincronice las dependencias (`io.github.sceneview:arsceneview:2.2.1`, `com.google.ar:core:1.45.0`, Jetpack Compose BOM).
4. Conecta un dispositivo Android físico con **Android 8.0+ (API 26+)** y depuración USB activada (recomendado para probar ARCore sobre una mesa real) o ejecuta en un emulador con soporte de cámara virtual ARCore.
5. Pulsa **Run (`app`)**.

## Requisitos de ARCore

- **Dispositivo compatible**: listado en los [dispositivos compatibles con Google ARCore](https://developers.google.com/ar/devices).
- **Google Play Services for AR**: instalado y actualizado desde Google Play.
- **OpenGL ES 3.0+** (`glEsVersion="0x00030000"`).
- **Permisos**:
  - `CAMERA`: obligatorio para la sesión de ARCore y detección de planos horizontales.
  - `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: declarados para compatibilidad con extensiones de ARCore que lo requieran.
- **Modo Fallback automático**: en `AndroidManifest.xml`, `com.google.ar.core` está configurado como `optional` y `android.hardware.camera.ar` con `required="false"`. Si el dispositivo no soporta ARCore, falta el permiso de cámara o falta el archivo `.glb`, la app muestra automáticamente un **visor 3D giratorio no-AR** con el botón **"Colocar en mi mesa"** para reintentar.

## Cómo sustituir los modelos `.glb` placeholder por modelos reales

Los 6 archivos incluidos en `app/src/main/assets/models/` son modelos glTF 2.0 binarios (`.glb`) placeholder funcionales (plato de 24 cm + volumen representativo de cada postre). Para sustituirlos por escaneos fotogramétricos o modelos 3D reales, reemplaza los archivos manteniendo exactamente estos nombres:

| Postre | Ruta del archivo `.glb` |
| :--- | :--- |
| Tarta de Queso Cremosa | `app/src/main/assets/models/tarta_queso.glb` |
| Coulant de Chocolate | `app/src/main/assets/models/coulant_chocolate.glb` |
| Tiramisú Clásico | `app/src/main/assets/models/tiramisu.glb` |
| Crème Brûlée | `app/src/main/assets/models/creme_brulee.glb` |
| Brownie con Helado | `app/src/main/assets/models/brownie.glb` |
| Churros con Chocolate | `app/src/main/assets/models/churros.glb` |

> **Nota**: `app/build.gradle.kts` incluye `noCompress += listOf("glb", "gltf", "filamat", "ktx")` para que SceneView/Filament cargue los activos sin descompresión adicional. Si tienes modelos en `.usdz` (iOS/RealityKit), conviértelos a `.glb` (glTF 2.0) con Blender o `usd2gltf` antes de copiarlos a `assets/models/`.

## Calibración de escala real (1:1 · plato Ø 24 cm)

- En ARCore y Filament, **1.0 unidad del mundo = 1 metro**.
- Todos los postres se proyectan tomando como referencia un diámetro de plato estándar de **24 cm (`0.24f` metros)** definido en `Dessert.PLATE_DIAMETER_METERS`.
- Al instanciar cada `ModelNode`, la app aplica:
  - `scaleToUnits = dessert.plateDiameterMeters` (`0.24f`): garantiza que el diámetro total del plato en el mundo real mida exactamente 24 cm aunque el archivo `.glb` externo haya sido exportado en centímetros o con otra escala arbitraria.
  - `centerOrigin = Position(x = 0f, y = -1f, z = 0f)`: centra el plato en X/Z y apoya la base (`y = 0`) directamente sobre el plano horizontal detectado sin flotar ni hundirse.
- **Buenas prácticas al exportar tus `.glb` reales**:
  1. Incluye el plato de 24 cm como malla más ancha del modelo (sin cubiertos ni elementos lejanos que amplíen artificialmente el *bounding box*, ya que `scaleToUnits` usa la dimensión máxima del modelo).
  2. Orienta el eje **+Y hacia arriba** (estándar glTF 2.0) y coloca el pivote en el centro inferior del plato.
  3. Mantén el peso de cada `.glb` por debajo de **5–8 MB** con texturas PBR comprimidas (JPEG/WebP 1024×1024 o 2048×2048) para una carga instantánea en mesa.
- **Bloqueo de escala**: el gesto de pellizco (*pinch-to-scale*) está **bloqueado a 1:1 (24 cm) por defecto**. El usuario puede pulsar el indicador superior `"Tamaño real · 24 cm"` para desbloquear el escalado libre (`0.5×–2.0×`) y volver a pulsar para restaurar la escala real exacta.
