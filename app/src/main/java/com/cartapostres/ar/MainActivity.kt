package com.cartapostres.ar

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cartapostres.ar.model.DessertCatalog
import com.cartapostres.ar.ui.ar.DessertArScreen
import com.cartapostres.ar.ui.menu.MenuScreen
import com.cartapostres.ar.ui.onboarding.OnboardingScreen
import com.cartapostres.ar.ui.theme.CartaPostresTheme
import com.cartapostres.ar.ui.theme.MatteBlack

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val matteBlackArgb = MatteBlack.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(matteBlackArgb),
            navigationBarStyle = SystemBarStyle.dark(matteBlackArgb)
        )

        setContent {
            CartaPostresTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MatteBlack
                ) {
                    CartaPostresApp()
                }
            }
        }
    }
}

private object Routes {
    const val ONBOARDING = "onboarding"
    const val MENU = "menu"
    const val AR_VIEWER = "ar/{dessertId}"

    fun arViewer(dessertId: String): String = "ar/$dessertId"
}

private const val PREFS_NAME = "carta_postres_prefs"
private const val KEY_ONBOARDING_DONE = "onboarding_done"

@Composable
private fun CartaPostresApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val startDestination = remember {
        if (prefs.getBoolean(KEY_ONBOARDING_DONE, false)) Routes.MENU else Routes.ONBOARDING
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onContinue = {
                    prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
                    navController.navigate(Routes.MENU) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MENU) {
            MenuScreen(
                desserts = DessertCatalog.items,
                onViewOnTable = { dessert ->
                    navController.navigate(Routes.arViewer(dessert.id))
                },
                onShowOnboarding = {
                    navController.navigate(Routes.ONBOARDING)
                }
            )
        }

        composable(
            route = Routes.AR_VIEWER,
            arguments = listOf(navArgument("dessertId") { type = NavType.StringType })
        ) { backStackEntry ->
            val dessertId = backStackEntry.arguments?.getString("dessertId").orEmpty()
            val dessert = DessertCatalog.findById(dessertId) ?: DessertCatalog.items.first()
            DessertArScreen(
                dessert = dessert,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
