package com.tecsup.evaluacion06gonzales.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de datos para la respuesta de la API
 */
data class Curso(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nombre")
    val nombre: String,
    @SerializedName("docente")
    val docente: String,
    @SerializedName("creditos")
    val creditos: Int,
    @SerializedName("ciclo")
    val ciclo: String
)

