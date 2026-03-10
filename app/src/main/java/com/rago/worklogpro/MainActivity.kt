package com.rago.worklogpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.rago.worklogpro.ui.screens.auth.AuthScreen
import com.rago.worklogpro.ui.screens.auth.SplashScreen
import com.rago.worklogpro.ui.screens.main.MainScreen
import com.rago.worklogpro.ui.theme.WorkLogProTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable
object Splash : NavKey

@Serializable
object Auth : NavKey

@Serializable
object Home : NavKey

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkLogProTheme {
                val backStack = rememberNavBackStack(Splash)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavDisplay(
                        modifier = Modifier.padding(innerPadding),
                        backStack = backStack,
                        entryProvider = entryProvider {
                            entry<Splash> {
                                SplashScreen(
                                    viewModel = hiltViewModel(),
                                    onNavigateToAuth = {
                                        backStack.clear()
                                        backStack.add(Auth)
                                    },
                                    onNavigateToHome = {
                                        backStack.clear()
                                        backStack.add(Home)
                                    }
                                )
                            }
                            entry<Auth> {
                                AuthScreen(
                                    viewModel = hiltViewModel(),
                                    onNavigateToHome = {
                                        backStack.clear()
                                        backStack.add(Home)
                                    }
                                )
                            }
                            entry<Home> {
                                MainScreen(
                                    viewModel = hiltViewModel(),
                                    onNavigateToAuth = {
                                        backStack.clear()
                                        backStack.add(Auth)
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
