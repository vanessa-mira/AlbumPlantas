package mx.edu.utez.albumplantas.data.network

import mx.edu.utez.albumplantas.data.model.Planta
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Igual que en Retrofit4D2: cada función es una ruta del PlantaController de Spring Boot
interface ApiService {
    @GET("plantas")
    suspend fun getPlantas(): List<Planta>          // trae todas

    @POST("plantas")
    suspend fun savePlanta(@Body planta: Planta): Planta   // crea una

    @DELETE("plantas/{id}")
    suspend fun deletePlanta(@Path("id") id: Long): Boolean   // borra una
}
