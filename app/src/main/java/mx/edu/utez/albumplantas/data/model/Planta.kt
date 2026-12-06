package mx.edu.utez.albumplantas.data.model

data class Planta (
    var id: String,
    var nombre: String,
    var descripcion: String,
    var foto: String,
    var fecha: Long,
    var autor: String
)
