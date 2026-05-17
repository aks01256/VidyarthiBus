package com.chethan.vidyarthibus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.chethan.vidyarthibus.ui.screens.AlternativeTransportScreen
import com.chethan.vidyarthibus.ui.screens.BusCrowdDetailScreen
import com.chethan.vidyarthibus.ui.screens.RouteListScreen
import com.chethan.vidyarthibus.ui.theme.VidyarthiBusTheme
import com.chethan.vidyarthibus.ui.viewmodel.RouteViewModel
import kotlinx.serialization.Serializable
import com.google.firebase.FirebaseApp

@Serializable
sealed interface VidyarthiNavKey : NavKey

@Serializable
data object RouteListKey : VidyarthiNavKey

@Serializable
data class BusCrowdDetailKey(val routeId: String) : VidyarthiNavKey

@Serializable
data object AlternativeTransportKey : VidyarthiNavKey

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            VidyarthiBusTheme {
                val backStack = rememberNavBackStack(RouteListKey)
                
                val windowAdaptiveInfo = currentWindowAdaptiveInfo()
                val directive = remember(windowAdaptiveInfo) {
                    calculatePaneScaffoldDirective(windowAdaptiveInfo)
                        .copy(horizontalPartitionSpacerSize = 0.dp)
                }
                val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

                NavDisplay(
                    backStack = backStack,
                    onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                    modifier = Modifier.fillMaxSize(),
                    sceneStrategy = listDetailStrategy,
                    entryProvider = entryProvider {
                        entry<RouteListKey>(
                            metadata = ListDetailSceneStrategy.listPane(
                                detailPlaceholder = {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        Text("Select a bus route to see crowd status")
                                    }
                                }
                            )
                        ) {
                            val routeViewModel: RouteViewModel = viewModel()
                            RouteListScreen(
                                viewModel = routeViewModel,
                                onRouteSelected = { routeId ->
                                    backStack.add(BusCrowdDetailKey(routeId))
                                }
                            )
                        }
                        entry<BusCrowdDetailKey>(
                            metadata = ListDetailSceneStrategy.detailPane()
                        ) { key ->
                            val routeViewModel: RouteViewModel = viewModel()
                            BusCrowdDetailScreen(
                                routeId = key.routeId,
                                viewModel = routeViewModel,
                                onBack = { backStack.removeLastOrNull() },
                                onFindAlternatives = { backStack.add(AlternativeTransportKey) }
                            )
                        }
                        entry<AlternativeTransportKey>(
                            metadata = ListDetailSceneStrategy.extraPane()
                        ) {
                            AlternativeTransportScreen()
                        }
                    }
                )
            }
        }
    }
}
