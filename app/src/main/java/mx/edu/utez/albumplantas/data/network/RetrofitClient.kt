package mx.edu.utez.albumplantas.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient { // singleton: una sola conexión para toda la app
    // ⚠️ CAMBIA ESTA IP por la de la computadora donde corre Spring Boot
    // (en Windows: abre CMD y escribe ipconfig -> "Dirección IPv4")
    // Debe terminar en /
    private const val BASE_URL =
        "http://192.168.100.7:8080/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ApiService::class.java)
    }
}
