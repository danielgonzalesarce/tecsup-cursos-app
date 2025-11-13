package com.tecsup.evaluacion06gonzales.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Room para almacenar cursos localmente
 */
@Entity(tableName = "cursos")
data class CursoEntity(
    @PrimaryKey
    val id: Int,
    val nombre: String,
    val docente: String,
    val creditos: Int,
    val ciclo: String
)

