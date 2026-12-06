package mx.edu.utez.albumplantas.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun EliminarPlantaDialog(
    onPlantaEliminada: () -> Unit,
    onDialogDismiss: () -> Unit
) {
    AlertDialog(
        icon = { },
        title = { Text("Eliminar planta") },
        text = { Text("¿Estás seguro de eliminar esta planta del álbum?") },
        confirmButton = {
            Button(onClick = { onPlantaEliminada() }) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            Button(onClick = { onDialogDismiss() }) {
                Text("Cancelar")
            }
        },
        onDismissRequest = { onDialogDismiss() }
    )
}
