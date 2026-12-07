package mx.edu.utez.albumplantas.data.repository

import mx.edu.utez.albumplantas.data.model.Planta
import mx.edu.utez.albumplantas.data.network.RetrofitClient

// Igual que PhotoRepository de Retrofit4D2: manda a llamar la conexión
object PlantaRepository {
    private val api = RetrofitClient.apiService

    suspend fun getPlantas(): List<Planta> {
        return api.getPlantas()
    }

    suspend fun savePlanta(planta: Planta): Planta {
        return api.savePlanta(planta)
    }

    suspend fun deletePlanta(id: Long): Boolean {
        return api.deletePlanta(id)
    }
}
