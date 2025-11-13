package com.tecsup.evaluacion06gonzales.data.mapper

import com.tecsup.evaluacion06gonzales.data.model.Curso
import com.tecsup.evaluacion06gonzales.data.local.CursoEntity

/**
 * Mapper para convertir entre Curso (API) y CursoEntity (Room)
 */
object CursoMapper {
    fun toEntity(curso: Curso): CursoEntity {
        return CursoEntity(
            id = curso.id,
            nombre = curso.nombre,
            docente = curso.docente,
            creditos = curso.creditos,
            ciclo = curso.ciclo
        )
    }
    
    fun toEntityList(cursos: List<Curso>): List<CursoEntity> {
        return cursos.map { toEntity(it) }
    }
    
    fun toCurso(entity: CursoEntity): Curso {
        return Curso(
            id = entity.id,
            nombre = entity.nombre,
            docente = entity.docente,
            creditos = entity.creditos,
            ciclo = entity.ciclo
        )
    }
    
    fun toCursoList(entities: List<CursoEntity>): List<Curso> {
        return entities.map { toCurso(it) }
    }
}

