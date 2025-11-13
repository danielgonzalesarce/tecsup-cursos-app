package com.tecsup.evaluacion06gonzales.di

import android.content.Context
import androidx.room.Room
import com.tecsup.evaluacion06gonzales.data.local.CursoDao
import com.tecsup.evaluacion06gonzales.data.local.CursoDatabase
import com.tecsup.evaluacion06gonzales.data.remote.CursoApiService
import com.tecsup.evaluacion06gonzales.data.remote.RetrofitClient
import com.tecsup.evaluacion06gonzales.data.repository.CursoRepository

/**
 * Módulo de inyección de dependencias simple
 */
object AppModule {
    
    private var database: CursoDatabase? = null
    private var repository: CursoRepository? = null
    
    fun getDatabase(context: Context): CursoDatabase {
        if (database == null) {
            database = CursoDatabase.getDatabase(context)
        }
        return database!!
    }
    
    fun getCursoDao(context: Context): CursoDao {
        return getDatabase(context).cursoDao()
    }
    
    fun getCursoApiService(): CursoApiService {
        return RetrofitClient.cursoApiService
    }
    
    fun getCursoRepository(context: Context): CursoRepository {
        if (repository == null) {
            repository = CursoRepository(
                cursoApiService = getCursoApiService(),
                cursoDao = getCursoDao(context)
            )
        }
        return repository!!
    }
}

