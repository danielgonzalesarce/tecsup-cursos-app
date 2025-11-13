package com.tecsup.evaluacion06gonzales.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * DAO (Data Access Object) para operaciones de base de datos
 */
@Dao
interface CursoDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cursos: List<CursoEntity>)
    
    @Query("SELECT * FROM cursos")
    suspend fun getAll(): List<CursoEntity>
    
    @Query("DELETE FROM cursos")
    suspend fun deleteAll()
}

