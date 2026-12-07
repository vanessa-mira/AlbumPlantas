package mx.edu.utez.albumplantas.data.model

// Los nombres tienen que ser IGUALES a los de la entidad Planta de Spring Boot
data class Planta (
    var id: Long?,       // null al crear: el id lo pone MySQL
    var nombre: String,
    var descripcion: String,
    var foto: String,    // la foto convertida a texto (Base64)
    var fecha: Long,     // la pone el servidor
    var autor: String    // quién la subió (el nombre del login)
)
