package ui.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.juggerml_ia_generativa.ui.screens.HomeScreen
import ui.screens.MatchsScreen
import com.example.juggerml_ia_generativa.ui.screens.EnfrentamientosScreen
import com.example.juggerml_ia_generativa.ui.theme.JuggerML_IA_GENERATIVATheme
import com.google.firebase.auth.FirebaseAuth
import ui.screens.*
import ui.viewmodel.EnfrentamientosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    // Inicializamos el controlador de navegación (NavController) para gestionar las pantallas
    var navController = rememberNavController()

    // Obtenemos la entrada actual en la pila de navegación para saber en qué ruta estamos
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determinamos dinámicamente el título de la barra superior (TopBar) según la ruta actual
    var tituloVentana = if (currentRoute == Screen.Login.route) Screen.Login.title
    else if (currentRoute == Screen.Register.route) Screen.Register.title
    else if (currentRoute == Screen.Home.route) Screen.Home.title
    else if (currentRoute == Screen.MatchsScreen.route) Screen.MatchsScreen.title // 👈 2. Condición añadida para MatchsScreen
    else Screen.Settings.title

    // Comprobación de sesión activa: si el usuario ya está logueado en Firebase,
    // la app arranca directamente en el Home; si no, va a la pantalla de Login.
    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    JuggerML_IA_GENERATIVATheme() {
            // Contenedor de navegación (NavHost) que define las rutas y transiciones entre pantallas
            NavHost(
                startDestination = startDestination,
                navController = navController
            ) {
                // Ruta de Inicio de Sesión (Login)
                composable(Screen.Login.route) {
                    LoginScreen(onLoginSuccess = {
                        // Si el login es exitoso, navegamos al Home y borramos el Login del historial (popUpTo)
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                        }
                    }, onRegisterNewAccount = {
                        // Si pulsa registrarse, vamos a la pantalla de Registro limpiando el Login
                        navController.navigate(Screen.Register.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    })
                }

                // Ruta de Registro de cuenta nueva
                composable(Screen.Register.route) {
                    //Si nos registramos con éxito, nos desplazamos a la pantalla de Login para iniciar sesión
                    RegisterScreen(onRegisterSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) {
                                inclusive = true
                            }
                        }
                        //Si el register no es válido, nos desplazamos a la pantalla de login sin crear cuenta
                    }, onRegisterFailed = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Register.route) {
                                inclusive = true
                            }
                        }
                    }, onRegisterOut = {
                        navController.navigate(Screen.Login.route){
                            popUpTo(Screen.Register.route) {
                                inclusive = true}
                        }
                    })
                }

                // Ruta principal (Home) de la app
                composable(Screen.Home.route) {
                    HomeScreen(onLogout = {
                        // Al cerrar sesión, limpiamos la pila, volvemos al Login y cerramos sesión en Firebase
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = true
                            }
                        }
                        FirebaseAuth.getInstance().signOut()
                    }, onSettings = {
                        // Navegamos a la pantalla de ajustes
                        navController.navigate(Screen.Settings.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = true
                            }
                        }
                    }, onNavigateToEnfrentamientos = {
                        navController.navigate(Screen.Enfrentamientos.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = true
                            }
                        }
                    })
                }

                // Ruta de Ajustes (Settings)
                composable(Screen.Settings.route) {
                    //Si pulsamos en salir de ajustes, volvemos a la pantalla de Home
                    SettingsScreen(onSettingsOut = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Settings.route) {
                                inclusive = true
                            }
                        }
                    })
                }

                // Ruta de Enfrentamientos (listado de partidos/duelos)
                composable(Screen.Enfrentamientos.route) {
                    EnfrentamientosScreen(
                        onCreateMatch = {
                            navController.navigate(Screen.MatchsScreen.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        },
                        onSettings = {
                            navController.navigate(Screen.Settings.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Ruta de Crear Partido (debe seguir registrada en el NavHost)
                composable(Screen.MatchsScreen.route) {
                    MatchsScreen(
                        onBack = {
                            navController.navigate(Screen.Enfrentamientos.route) {
                                popUpTo(Screen.MatchsScreen.route) { inclusive = true }
                            }
                        },
                        onMatchCreated = { _ ->
                            navController.navigate(Screen.Enfrentamientos.route) {
                                popUpTo(Screen.MatchsScreen.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Enfrentamientos.route) {
                    val enfrentamientosViewModel: EnfrentamientosViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                    val enfrentamientosState by enfrentamientosViewModel.uiState.collectAsState()

                    EnfrentamientosScreen(
                        enfrentamientos = enfrentamientosState.items,
                        onCreateMatch = {
                            navController.navigate(Screen.MatchsScreen.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        },
                        onSettings = {
                            navController.navigate(Screen.Settings.route) {
                                popUpTo(Screen.Enfrentamientos.route) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
