package com.cartapostres.ar.model

import androidx.annotation.DrawableRes
import com.cartapostres.ar.R

/**
 * Representa un postre de la carta interactiva con su referencia fotográfica
 * y su modelo 3D calibrado a tamaño real (plato de 24 cm de diámetro).
 */
data class Dessert(
    val id: String,
    val name: String,
    val description: String,
    val allergens: String,
    val priceFormatted: String,
    val priceEuros: Double,
    @DrawableRes val imageRes: Int,
    val modelAssetPath: String,
    val plateDiameterMeters: Float = PLATE_DIAMETER_METERS
) {
    companion object {
        /** Diámetro estándar de referencia del plato en metros (24 cm = 0.24 m) para escala 1:1. */
        const val PLATE_DIAMETER_METERS: Float = 0.24f
    }
}

object DessertCatalog {
    val items: List<Dessert> = listOf(
        Dessert(
            id = "tarta_queso",
            name = "Tarta de Queso Cremosa",
            description = "Cremosa al horno con compota de frutos rojos",
            allergens = "Alérgenos: lácteos, gluten, huevo",
            priceFormatted = "8,50 €",
            priceEuros = 8.50,
            imageRes = R.drawable.dessert_tarta_queso,
            modelAssetPath = "models/tarta_queso.glb"
        ),
        Dessert(
            id = "coulant_chocolate",
            name = "Coulant de Chocolate",
            description = "Corazón fundido de cacao con helado de vainilla",
            allergens = "Alérgenos: gluten, lácteos, huevo",
            priceFormatted = "9,00 €",
            priceEuros = 9.00,
            imageRes = R.drawable.dessert_coulant,
            modelAssetPath = "models/coulant_chocolate.glb"
        ),
        Dessert(
            id = "tiramisu",
            name = "Tiramisú Clásico",
            description = "Mascarpone artesanal, café y cacao puro",
            allergens = "Alérgenos: lácteos, gluten, huevo",
            priceFormatted = "8,00 €",
            priceEuros = 8.00,
            imageRes = R.drawable.dessert_tiramisu,
            modelAssetPath = "models/tiramisu.glb"
        ),
        Dessert(
            id = "creme_brulee",
            name = "Crème Brûlée",
            description = "Crema de vainilla bourbon con azúcar caramelizado",
            allergens = "Alérgenos: lácteos, huevo",
            priceFormatted = "8,50 €",
            priceEuros = 8.50,
            imageRes = R.drawable.dessert_creme_brulee,
            modelAssetPath = "models/creme_brulee.glb"
        ),
        Dessert(
            id = "brownie",
            name = "Brownie con Helado",
            description = "Bizcocho tibio de chocolate, avellanas y vainilla",
            allergens = "Alérgenos: gluten, lácteos, frutos secos",
            priceFormatted = "8,50 €",
            priceEuros = 8.50,
            imageRes = R.drawable.dessert_brownie,
            modelAssetPath = "models/brownie.glb"
        ),
        Dessert(
            id = "churros",
            name = "Churros con Chocolate",
            description = "Crujientes artesanos con taza de chocolate negro",
            allergens = "Alérgenos: gluten, lácteos",
            priceFormatted = "7,50 €",
            priceEuros = 7.50,
            imageRes = R.drawable.dessert_churros,
            modelAssetPath = "models/churros.glb"
        )
    )

    fun findById(id: String): Dessert? = items.firstOrNull { it.id == id }
}
