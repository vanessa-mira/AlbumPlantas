package mx.edu.utez.albumplantas.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.first
import mx.edu.utez.albumplantas.data.DataStoreManager
import mx.edu.utez.albumplantas.ui.screens.AgregarPlantaScreen
import mx.edu.utez.albumplantas.ui.screens.AlbumScreen
import mx.edu.utez.albumplantas.ui.screens.DetallePlantaScreen
import mx.edu.utez.albumplantas.ui.screens.LoginScreen
import mx.edu.utez.albumplantas.ui.viewmodel.PlantaViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val dataStore = remember { DataStoreManager(contexto) }

    // Un solo ViewModel compartido por todas las pantallas
    val viewModel: PlantaViewModel = viewModel()

    // Pantalla de inicio: se decide UNA vez al abrir la app
    var inicio by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        // first() lee el valor guardado una sola vez
        val usuarioGuardado = dataStore.userLogged.first()
        viewModel.usuario = usuarioGuardado
        // Si ya había un nombre guardado, entra directo al álbum
        inicio = if (usuarioGuardado.isBlank()) "login" else "album"
    }

    if (inicio == null) {
        // Mientras se lee el DataStore (es muy rápido)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = inicio!!
    ) {
        // ----------- LOGIN -----------
        composable("login") {
            LoginScreen(viewModel, {
                navController.navigate("album") {
                    // Quita el login del historial: con "atrás" ya no se regresa a él
                    popUpTo("login") { inclusive = true }
                }
            })
        }

        // ----------- ÁLBUM -----------
        composable("album") {
            AlbumScreen(
                viewModel,
                { navController.navigate("agregar") },
                { id -> navController.navigate("detalle/$id") },
                {
                    // Cerrar sesión: regresa al login y borra el álbum del historial
                    navController.navigate("login") {
                        popUpTo("album") { inclusive = true }
                    }
                }
            )
        }

        // ----------- AGREGAR -----------
        composable("agregar") {
            AgregarPlantaScreen(viewModel, { navController.popBackStack() })
        }

        // ----------- DETALLE -----------
        composable(
            "detalle/{id}",
            arguments = listOf(navArgument("id", { type = NavType.StringType }))
        ) {
            val id = it.arguments?.getString("id").orEmpty()
            DetallePlantaScreen(viewModel, id, { navController.popBackStack() })
        }
    }
}
