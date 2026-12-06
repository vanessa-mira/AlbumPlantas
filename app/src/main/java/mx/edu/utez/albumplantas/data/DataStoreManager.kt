package mx.edu.utez.albumplantas.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Igual que en Navegacion4D: un DataStore llamado "settings" pegado a Context
val Context.dataStore by preferencesDataStore(name = "settings")

class DataStoreManager(private val context: Context) {

    companion object {
        // Llave con la que se guarda el nombre del usuario
        val USER_LOGGED = stringPreferencesKey("user_logged")
    }

    // Guarda el nombre (para cerrar sesión se guarda "")
    suspend fun saveUserLoger(user: String) {
        context.dataStore.edit {
            it[USER_LOGGED] = user
        }
    }

    // Lee el nombre guardado; si no hay, regresa ""
    val userLogged: Flow<String> = context.dataStore.data.map {
        it[USER_LOGGED] ?: ""
    }
}
