package com.tecsup.evaluacion06gonzales.data.repository

import com.tecsup.evaluacion06gonzales.data.local.CursoDao
import com.tecsup.evaluacion06gonzales.data.local.CursoEntity
import com.tecsup.evaluacion06gonzales.data.mapper.CursoMapper
import com.tecsup.evaluacion06gonzales.data.model.Curso
import com.tecsup.evaluacion06gonzales.data.remote.CursoApiService

/**
 * Repository que maneja la lógica de datos (API y Room)
 */
class CursoRepository(
    private val cursoApiService: CursoApiService,
    private val cursoDao: CursoDao
) {
    
    /**
     * Obtiene cursos desde la API
     */
    suspend fun getCursosFromApi(): Result<List<Curso>> {
        return try {
            val cursos = cursoApiService.getCursos()
            Result.success(cursos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Obtiene cursos desde la base de datos local
     */
    suspend fun getCursosFromLocal(): List<Curso> {
        val entities = cursoDao.getAll()
        return CursoMapper.toCursoList(entities)
    }
    
    /**
     * Guarda cursos en la base de datos local
     */
    suspend fun saveCursos(cursos: List<Curso>) {
        val entities = CursoMapper.toEntityList(cursos)
        cursoDao.insertAll(entities)
    }
    
    /**
     * Elimina todos los cursos de la base de datos local
     */
    suspend fun deleteAllCursos() {
        cursoDao.deleteAll()
    }
    
    /**
     * Sincroniza datos: elimina locales, descarga de API y guarda localmente
     */
    suspend fun sincronizarCursos(): Result<String> {
        return try {
            // Eliminar datos locales
            deleteAllCursos()
            
            // Descargar desde API
            val cursosResult = getCursosFromApi()
            
            if (cursosResult.isSuccess) {
                val cursos = cursosResult.getOrNull() ?: emptyList()
                // Guardar en Room
                saveCursos(cursos)
                Result.success("Se sincronizaron ${cursos.size} cursos correctamente")
            } else {
                Result.failure(cursosResult.exceptionOrNull() ?: Exception("Error desconocido"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

