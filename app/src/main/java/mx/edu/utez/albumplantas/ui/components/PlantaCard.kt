package mx.edu.utez.albumplantas.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utez.albumplantas.data.model.Planta
import mx.edu.utez.albumplantas.utils.base64ABitmap

@Composable
fun PlantaCard(planta: Planta, alVer: (String) -> Unit, alEliminar: (String) -> Unit) {
    // remember: convierte el texto a imagen una sola vez, no cada vez que se redibuja
    val imagen = remember(planta.foto) { base64ABitmap(planta.foto) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alVer(planta.id.toString()) },
        colors = CardDefaults.cardColors(containerColor = Color(232, 245, 233))
    ) {
        Column {
            if (imagen != null) {
                Image(
                    bitmap = imagen.asImageBitmap(),
                    contentDescription = planta.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(200, 230, 201)),
                    contentAlignment = Alignment.Center
                ) { Text("Sin foto") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text(
                        text = planta.nombre,
                        color = Color(27, 94, 32),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (planta.autor.isNotBlank()) {
                        Text(
                            text = "por ${planta.autor}",
                            color = Color(27, 94, 32),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = { alEliminar(planta.id.toString()) }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar",
                        tint = Color(198, 40, 40)
                    )
                }
            }
        }
    }
}
