package mx.edu.utez.albumplantas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import mx.edu.utez.albumplantas.navigation.AppNavigation
import mx.edu.utez.albumplantas.ui.theme.AlbumPlantasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlbumPlantasTheme {
                AppNavigation()
            }
        }
    }
}
