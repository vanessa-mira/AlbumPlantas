package mx.edu.utez.albumplantas.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.util.UUID

// Igual que en el proyecto de la cámara: crea el archivo donde la cámara guarda la foto
fun createFileUri(contexto: Context): Uri {
    val uuid = UUID.randomUUID().toString()
    val name = "planta_${uuid}"

    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/")
        }
    }
    val uri = contexto.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    )
    return uri!!
}

// Igual que en el proyecto de la cámara: carga la foto más pequeña para no gastar memoria.
// Se agregó corregirRotacion porque en muchos celulares la foto sale acostada.
fun loadScaledBitmapFromUri(context: Context, uri: Uri, maxWidth: Int, maxHeight: Int): Bitmap {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri).use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    }

    // Calcular el factor de escalado
    var scale = 1
    while (options.outWidth / scale > maxWidth || options.outHeight / scale > maxHeight) {
        scale *= 2
    }

    // Cargar Bitmap escalado
    val finalOptions = BitmapFactory.Options().apply { inSampleSize = scale }
    val bitmap = context.contentResolver.openInputStream(uri).use { stream ->
        BitmapFactory.decodeStream(stream, null, finalOptions)!!
    }
    return corregirRotacion(context, uri, bitmap)
}

// La cámara guarda la orientación en los datos EXIF de la foto; aquí se gira si hace falta
fun corregirRotacion(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
    val orientacion = context.contentResolver.openInputStream(uri)?.use { stream ->
        ExifInterface(stream).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
    } ?: ExifInterface.ORIENTATION_NORMAL

    val grados = when (orientacion) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> return bitmap
    }
    val matriz = Matrix().apply { postRotate(grados) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
}

// Convierte la foto a texto para poder guardarla en Firebase Realtime Database
fun bitmapABase64(bitmap: Bitmap): String {
    val salida = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, salida) // 70 = calidad (pesa menos)
    return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
}

// Convierte el texto que viene de Firebase otra vez en imagen
fun base64ABitmap(texto: String): Bitmap? {
    return try {
        val bytes = Base64.decode(texto, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }
}
