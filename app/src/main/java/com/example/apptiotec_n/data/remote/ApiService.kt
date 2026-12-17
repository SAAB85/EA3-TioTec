package com.example.apptiotec_n.data.remote

import com.example.apptiotec_n.data.model.Consejo
import retrofit2.http.GET

// API externa con Retrofit
interface ApiService {

    // Consumo de la API externa: GET /posts
    @GET("posts")
    suspend fun obtenerConsejos(): List<Consejo>
}
