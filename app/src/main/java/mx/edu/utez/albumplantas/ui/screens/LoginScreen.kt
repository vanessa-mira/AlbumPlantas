package mx.edu.utez.albumplantas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import mx.edu.utez.albumplantas.data.DataStoreManager
import mx.edu.utez.albumplantas.ui.viewmodel.PlantaViewModel

@Composable
fun LoginScreen(
    viewModel: PlantaViewModel,
    onLoginSucceeded: () -> Unit   // AppNavigation: ir al álbum
) {
    val contexto = LocalContext.current
    // remember: se crea una sola vez (igual que en Navegacion4D)
    val dataStore = remember { DataStoreManager(contexto) }
    // Para lanzar la corrutina, porque saveUserLoger es suspend
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌿", fontSize = 64.sp)
        Text("Álbum de plantas", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "Escribe tu nombre para que todos sepan quién subió cada planta",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Tu nombre") },
            singleLine = true,
            textStyle = TextStyle(color = Color(27, 94, 32)),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    // Primero guarda y DESPUÉS navega (igual que en clase)
                    dataStore.saveUserLoger(nombre.trim())
                    viewModel.usuario = nombre.trim()
                    onLoginSucceeded()
                }
            },
            // No deja entrar sin nombre
            enabled = nombre.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text("Entrar")
        }
    }
}
