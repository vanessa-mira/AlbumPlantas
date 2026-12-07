package mx.edu.utez.albumplantas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import mx.edu.utez.albumplantas.data.DataStoreManager
import mx.edu.utez.albumplantas.ui.components.EliminarPlantaDialog
import mx.edu.utez.albumplantas.ui.components.PlantaCard
import mx.edu.utez.albumplantas.ui.viewmodel.PlantaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    viewModel: PlantaViewModel,
    onAgregar: () -> Unit,           // va a la pantalla "agregar"
    onVerPlanta: (String) -> Unit,   // va a "detalle/{id}"
    onCerrarSesion: () -> Unit       // regresa al "login"
) {
    val contexto = LocalContext.current
    val dataStore = remember { DataStoreManager(contexto) }
    val scope = rememberCoroutineScope()

    // La lista que se muestra ya viene filtrada por el buscador
    val plantasMostradas = viewModel.plantasFiltradas()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { onAgregar() }) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = "Agregar planta"
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Álbum de plantas 🌿")
                        Text("Hola, ${viewModel.usuario}", fontSize = 13.sp)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            // Borra el nombre guardado y regresa al login
                            dataStore.saveUserLoger("")
                            viewModel.usuario = ""
                            onCerrarSesion()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
        ) {
            // ---------- BUSCADOR ----------
            OutlinedTextField(
                value = viewModel.busqueda,
                onValueChange = { viewModel.busqueda = it },  // filtra mientras escribes
                label = { Text("Buscar planta") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "") },
                trailingIcon = {
                    // La X solo aparece si hay algo escrito
                    if (viewModel.busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.busqueda = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.cargando) {
                    // Mientras llega la primera respuesta del servidor
                    CircularProgressIndicator()
                } else if (viewModel.sinConexion && viewModel.plantas.isEmpty()) {
                    // No se pudo llegar al servidor Spring Boot
                    Text(
                        "No se pudo conectar con el servidor.\nRevisa que Spring Boot esté corriendo y que estés en el mismo WiFi.",
                        textAlign = TextAlign.Center
                    )
                } else if (viewModel.plantas.isEmpty()) {
                    Text(
                        "Todavía no hay plantas.\nToca el botón de la cámara para agregar la primera.",
                        textAlign = TextAlign.Center
                    )
                } else if (plantasMostradas.isEmpty()) {
                    // Sí hay plantas, pero ninguna coincide con la búsqueda
                    Text(
                        "No se encontró ninguna planta con \"${viewModel.busqueda}\"",
                        textAlign = TextAlign.Center
                    )
                } else {
                    // Lista de plantas, una debajo de otra
                    LazyColumn(
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = plantasMostradas,
                            key = { planta -> planta.id.toString() }
                        ) { planta ->
                            PlantaCard(
                                planta,
                                { id -> onVerPlanta(id) },
                                { id ->
                                    viewModel.idEliminar = id
                                    viewModel.deleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (viewModel.deleteDialog) {
        EliminarPlantaDialog(
            {
                viewModel.eliminarPlanta(viewModel.idEliminar)
                viewModel.deleteDialog = false
            },
            { viewModel.deleteDialog = false }
        )
    }
}
