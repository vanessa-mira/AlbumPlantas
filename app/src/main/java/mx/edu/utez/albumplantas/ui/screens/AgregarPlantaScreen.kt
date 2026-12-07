package mx.edu.utez.albumplantas.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import mx.edu.utez.albumplantas.data.model.Planta
import mx.edu.utez.albumplantas.ui.viewmodel.PlantaViewModel
import mx.edu.utez.albumplantas.utils.bitmapABase64
import mx.edu.utez.albumplantas.utils.createFileUri
import mx.edu.utez.albumplantas.utils.loadScaledBitmapFromUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPlantaScreen(
    viewModel: PlantaViewModel,
    onRegresar: () -> Unit
) {
    val contexto = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var miniatura by remember { mutableStateOf<Bitmap?>(null) }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var permisoNegado by remember { mutableStateOf(false) }

    // ¿Ya se dio el permiso de cámara?
    var concedido by remember {
        mutableStateOf(
            ActivityCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Contrato para tomar la foto (sensor: cámara)
    val camaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { result ->
        if (result && fotoUri != null) {
            // 800x800 máximo: suficiente para verse bien y que pese poco al enviarla
            miniatura = loadScaledBitmapFromUri(contexto, fotoUri!!, 800, 800)
        }
    }

    fun tomarFoto() {
        val uri = createFileUri(contexto)
        fotoUri = uri
        camaraLauncher.launch(uri)
    }

    // Contrato para pedir el permiso
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result ->
        concedido = result
        permisoNegado = !result
        if (result) tomarFoto()   // si lo acepta, abre la cámara de una vez
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva planta") },
                navigationIcon = {
                    IconButton(onClick = { onRegresar() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Vista previa de la foto
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(232, 245, 233)),
                contentAlignment = Alignment.Center
            ) {
                miniatura?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Foto de la planta",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: Text("Aún no has tomado la foto", color = Color.DarkGray, textAlign = TextAlign.Center)

            }

            OutlinedButton(
                onClick = {
                    if (concedido) tomarFoto()
                    else permisoLauncher.launch(Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.AddAPhoto, contentDescription = "")
                Spacer(Modifier.width(8.dp))
                Text(if (miniatura == null) "Tomar foto" else "Tomar otra foto")
            }

            if (permisoNegado) {
                Text(
                    "Para tomar la foto necesitas dar permiso de cámara.",
                    color = Color(198, 40, 40)
                )
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la planta") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción o cuidados") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    viewModel.crearPlanta(
                        Planta(
                            null,   // el id lo pone MySQL
                            nombre.trim(),
                            descripcion.trim(),
                            bitmapABase64(miniatura!!),
                            System.currentTimeMillis(),
                            viewModel.usuario   // quién la sube
                        )
                    )
                    onRegresar()
                },
                // Solo se puede guardar si hay nombre y foto
                enabled = nombre.isNotBlank() && miniatura != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar en el álbum")
            }
        }
    }
}
