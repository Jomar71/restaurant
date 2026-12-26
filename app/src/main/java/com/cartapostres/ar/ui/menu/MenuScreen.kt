package com.cartapostres.ar.ui.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cartapostres.ar.model.Dessert
import com.cartapostres.ar.ui.components.GoldHairlineDivider
import com.cartapostres.ar.ui.components.GoldLaurelFlourish
import com.cartapostres.ar.ui.components.OrnateGoldFrame
import com.cartapostres.ar.ui.components.SpringGoldButton
import com.cartapostres.ar.ui.theme.CreamSerif
import com.cartapostres.ar.ui.theme.GoldHairline
import com.cartapostres.ar.ui.theme.GoldPrimary
import com.cartapostres.ar.ui.theme.MatteBlackSurface
import com.cartapostres.ar.ui.theme.WarmMuted

/**
 * Pantalla principal de la carta de postres con diseño editorial negro mate,
 * tipografía serif crema, líneas doradas y cuadrícula desplazable de 6 postres.
 */
@Composable
fun MenuScreen(
    desserts: List<Dessert>,
    onViewOnTable: (Dessert) -> Unit,
    onShowOnboarding: () -> Unit
) {
    OrnateGoldFrame(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                MenuHeader(onShowOnboarding = onShowOnboarding)
            }

            itemsIndexed(
                items = desserts,
                key = { _, dessert -> dessert.id }
            ) { index, dessert ->
                DessertMenuCard(
                    dessert = dessert,
                    index = index,
                    onViewOnTable = { onViewOnTable(dessert) }
                )
            }

            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldHairlineDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Todos los postres se proyectan a escala real (plato Ø 24 cm)",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuHeader(
    onShowOnboarding: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp)
    ) {
        IconButton(
            onClick = onShowOnboarding,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(34.dp)
                .border(0.8.dp, GoldHairline.copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Cómo funciona la vista AR",
                tint = GoldPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "POSTRES",
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Carta diseñada por nosotros",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            GoldLaurelFlourish()
        }
    }
}

@Composable
private fun DessertMenuCard(
    dessert: Dessert,
    index: Int,
    onViewOnTable: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    AnimatedVisibility(
        visible = revealed,
        enter = fadeIn(
            animationSpec = spring(stiffness = Spring.StiffnessVeryLow)
        ) + slideInVertically(
            initialOffsetY = { (index + 1) * 18 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    ) {
        Surface(
            color = MatteBlackSurface,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(0.6.dp, GoldHairline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                // Fotografía enmarcada en oro
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.52f)
                        .border(1.dp, GoldPrimary.copy(alpha = 0.85f))
                        .padding(1.dp)
                ) {
                    Image(
                        painter = painterResource(id = dessert.imageRes),
                        contentDescription = dessert.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(1.dp))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Título serif crema
                Text(
                    text = dessert.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    minLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Descripción en cursiva
                Text(
                    text = dessert.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Alérgenos + precio en euros
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dessert.allergens,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dessert.priceFormatted,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 15.sp,
                            color = CreamSerif
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                GoldHairlineDivider(alpha = 0.45f)
                Spacer(modifier = Modifier.height(8.dp))

                // Botón "Ver en tu mesa"
                SpringGoldButton(
                    text = "Ver en tu mesa",
                    icon = Icons.Rounded.ViewInAr,
                    onClick = onViewOnTable,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                )
            }
        }
    }
}
