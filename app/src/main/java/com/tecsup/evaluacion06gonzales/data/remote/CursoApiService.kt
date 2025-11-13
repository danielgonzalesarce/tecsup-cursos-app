package com.tecsup.evaluacion06gonzales.data.remote

import com.tecsup.evaluacion06gonzales.data.model.Curso
import retrofit2.http.GET

/**
 * Interfaz del servicio API con Retrofit
 */
interface CursoApiService {
    @GET("cursos")
    suspend fun getCursos(): List<Curso>
}

