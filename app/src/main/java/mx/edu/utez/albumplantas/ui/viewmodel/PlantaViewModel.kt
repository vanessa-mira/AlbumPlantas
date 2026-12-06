package mx.edu.utez.albumplantas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import mx.edu.utez.albumplantas.data.model.Planta
import mx.edu.utez.albumplantas.data.repository.PlantaRepository

class PlantaViewModel : ViewModel() {
    var plantas by mutableStateOf(listOf<Planta>())
    var cargando by mutableStateOf(true)
    var deleteDialog by mutableStateOf(false)
    var idEliminar by mutableStateOf("")

    // Nombre del usuario que inició sesión (viene del DataStore)
    var usuario by mutableStateOf("")

    // Lo que se escribe en el buscador
    var busqueda by mutableStateOf("")

    init {
        obtenerPlantas()
    }

    fun obtenerPlantas() {
        // Como el repositorio escucha en tiempo real, esta función
        // se ejecuta cada vez que cambia algo en Firebase
        PlantaRepository.obtenerPlantas { lista ->
            plantas = lista
            cargando = false
        }
    }

    // BUSCADOR: regresa solo las plantas cuyo nombre contiene lo que se escribió.
    // ignoreCase = true -> no importan mayúsculas/minúsculas ("cactus" encuentra "Cactus")
    fun plantasFiltradas(): List<Planta> {
        return plantas.filter { planta ->
            planta.nombre.contains(busqueda.trim(), ignoreCase = true)
        }
    }

    fun buscarPlanta(id: String): Planta? {
        return plantas.find { it.id == id }
    }

    fun crearPlanta(planta: Planta) {
        // No hace falta volver a pedir la lista: el listener la actualiza solo
        PlantaRepository.crearPlanta(planta) { }
    }

    fun eliminarPlanta(id: String) {
        PlantaRepository.eliminarPlanta(id) { }
    }
}
