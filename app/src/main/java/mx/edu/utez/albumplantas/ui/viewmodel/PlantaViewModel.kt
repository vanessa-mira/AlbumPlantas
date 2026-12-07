package mx.edu.utez.albumplantas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.edu.utez.albumplantas.data.model.Planta
import mx.edu.utez.albumplantas.data.repository.PlantaRepository

class PlantaViewModel : ViewModel() {
    var plantas by mutableStateOf(listOf<Planta>())
    var cargando by mutableStateOf(true)
    var sinConexion by mutableStateOf(false)   // true si no se pudo llegar al servidor
    var deleteDialog by mutableStateOf(false)
    var idEliminar by mutableStateOf("")

    // Nombre del usuario que inició sesión (viene del DataStore)
    var usuario by mutableStateOf("")

    // Lo que se escribe en el buscador
    var busqueda by mutableStateOf("")

    init {
        // TIEMPO REAL: Spring Boot no avisa solo cuando algo cambia,
        // así que la app le pregunta al servidor cada 3 segundos.
        viewModelScope.launch {
            while (true) {
                obtenerPlantas()
                delay(3000)   // espera 3 segundos y vuelve a preguntar
            }
        }
    }

    suspend fun obtenerPlantas() {
        // try/catch: si la compu del servidor está apagada o no hay WiFi,
        // la app NO se cierra, solo muestra un aviso
        try {
            plantas = PlantaRepository.getPlantas()
            sinConexion = false
        } catch (e: Exception) {
            sinConexion = true
        }
        cargando = false
    }

    // BUSCADOR: regresa solo las plantas cuyo nombre contiene lo que se escribió.
    // ignoreCase = true -> no importan mayúsculas/minúsculas ("cactus" encuentra "Cactus")
    fun plantasFiltradas(): List<Planta> {
        return plantas.filter { planta ->
            planta.nombre.contains(busqueda.trim(), ignoreCase = true)
        }
    }

    fun buscarPlanta(id: String): Planta? {
        return plantas.find { it.id.toString() == id }
    }

    fun crearPlanta(planta: Planta) {
        viewModelScope.launch {
            try {
                PlantaRepository.savePlanta(planta)
                obtenerPlantas()   // recarga de una vez para verla sin esperar
            } catch (e: Exception) {
                sinConexion = true
            }
        }
    }

    fun eliminarPlanta(id: String) {
        viewModelScope.launch {
            try {
                PlantaRepository.deletePlanta(id.toLong())
                obtenerPlantas()
            } catch (e: Exception) {
                sinConexion = true
            }
        }
    }
}
