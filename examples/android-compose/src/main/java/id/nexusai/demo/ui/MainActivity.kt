package id.nexusai.demo.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.nexusai.demo.ui.screens.*
import id.nexusai.demo.ui.theme.NexusDarkBg
import id.nexusai.demo.ui.theme.NexusTheme
import id.nexusai.sdk.NexusResult
import id.nexusai.sdk.NexusVerification

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NexusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = NexusDarkBg
                ) {
                    NexusNavigation()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        NexusVerification.release()
    }
}

@Composable
private fun NexusNavigation() {
    val navController = rememberNavController()

    // Shared state for passing results between screens
    var lastLivenessResult by remember { mutableStateOf<LivenessResult?>(null) }
    var lastNexusResult by remember { mutableStateOf<NexusResult?>(null) }
    var lastScenario by remember { mutableStateOf("A") }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // ── HomeScreen ──
        composable("home") {
            HomeScreen(
                onScenarioSelected = { scenario ->
                    lastScenario = scenario
                    navController.navigate("scan/$scenario")
                },
                onInspectorClick = {
                    navController.navigate("inspector")
                }
            )
        }

        // ── ScanScreen (CameraX → JNI → Pipeline) ──
        composable(
            route = "scan/{scenario}",
            arguments = listOf(navArgument("scenario") { type = NavType.StringType })
        ) { backStackEntry ->
            val scenario = backStackEntry.arguments?.getString("scenario") ?: "A"

            ScanScreen(
                scenario = scenario,
                onBack = { navController.popBackStack() },
                onResult = { result ->
                    lastNexusResult = result
                    lastScenario = scenario

                    navController.navigate("defense-report") {
                        popUpTo("scan/$scenario") { inclusive = true }
                    }
                }
            )
        }

        // ── Defense Report (5-Gate Dashboard) ──
        composable("defense-report") {
            lastNexusResult?.let { result ->
                DefenseReportScreen(
                    result = result,
                    onBackToHome = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }

        // ── SDK Inspector ──
        composable("inspector") {
            InspectorScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ── Legacy Result Screen (kept for compatibility) ──
        composable("result") {
            lastLivenessResult?.let { result ->
                // ResultScreen expects LivenessResult, we will deprecate it later
            }
        }
    }
}
