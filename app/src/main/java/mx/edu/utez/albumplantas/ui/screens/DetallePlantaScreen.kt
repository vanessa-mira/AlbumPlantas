package mx.edu.utez.albumplantas.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utez.albumplantas.ui.viewmodel.PlantaViewModel
import mx.edu.utez.albumplantas.utils.base64ABitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePlantaScreen(
    viewModel: PlantaViewModel,
    id: String,
    onRegresar: () -> Unit
) {
    // Se busca en la lista del ViewModel (que ya viene del servidor)
    val planta = viewModel.buscarPlanta(id)
    val imagen = remember(planta?.foto) { planta?.let { base64ABitmap(it.foto) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(planta?.nombre ?: "Planta") },
                navigationIcon = {
                    IconButton(onClick = { onRegresar() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) {
        if (planta == null) {
            // Por ejemplo, si alguien la borró desde otro celular
            Box(
                modifier = Modifier
                    .padding(it)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Esta planta ya no existe")
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(it)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                imagen?.let { foto ->
                    Image(
                        bitmap = foto.asImageBitmap(),
                        contentDescription = planta.nombre,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(planta.nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Agregada el " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            .format(Date(planta.fecha)) +
                                (if (planta.autor.isNotBlank()) " por ${planta.autor}" else ""),
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        if (planta.descripcion.isBlank()) "Sin descripción" else planta.descripcion,
                        fontSize = 17.sp
                    )
                }
            }
        }
    }
}
