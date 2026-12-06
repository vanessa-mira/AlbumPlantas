package mx.edu.utez.albumplantas.data.repository

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import mx.edu.utez.albumplantas.data.model.Planta
import java.util.UUID

object PlantaRepository {
    // Singleton: una sola instancia para toda la app
    val database = Firebase.database
    val plantasRef = database.getReference("plantas")

    // TIEMPO REAL: en lugar de .get() (que lee una sola vez),
    // addValueEventListener se queda escuchando. Cada vez que alguien
    // agrega o elimina una planta (desde cualquier celular), Firebase
    // vuelve a mandar la lista completa y se actualiza la pantalla.
    fun obtenerPlantas(resultado: (List<Planta>) -> Unit) {
        plantasRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = mutableListOf<Planta>()
                for (hijo in snapshot.children) {
                    val planta = Planta(
                        hijo.key.toString(),
                        hijo.child("nombre").value.toString(),
                        hijo.child("descripcion").value.toString(),
                        hijo.child("foto").value.toString(),
                        hijo.child("fecha").value.toString().toLongOrNull() ?: 0L,
                        // ?. por si hay plantas viejas que no tienen autor
                        hijo.child("autor").value?.toString() ?: ""
                    )
                    lista.add(planta)
                }
                // Las más nuevas primero
                resultado(lista.sortedByDescending { it.fecha })
            }

            override fun onCancelled(error: DatabaseError) {
                // Se llama si Firebase niega el acceso (por ejemplo, reglas cerradas)
                resultado(listOf())
            }
        })
    }

    fun crearPlanta(planta: Planta, alTerminar: () -> Unit) {
        val id = UUID.randomUUID().toString()
        val datos = mapOf(
            "nombre" to planta.nombre,
            "descripcion" to planta.descripcion,
            "foto" to planta.foto,
            "fecha" to planta.fecha,
            "autor" to planta.autor
        )
        plantasRef.child(id).setValue(datos)
            .addOnSuccessListener {
                alTerminar()
            }
    }

    fun eliminarPlanta(id: String, alTerminar: () -> Unit) {
        plantasRef.child(id).removeValue()
            .addOnSuccessListener {
                alTerminar()
            }
    }
}
