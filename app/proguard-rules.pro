# Keep ARCore and SceneView / Filament native bindings
-keep class com.google.ar.** { *; }
-keep class com.google.android.filament.** { *; }
-keep class io.github.sceneview.** { *; }
-dontwarn com.google.ar.**
-dontwarn com.google.android.filament.**
