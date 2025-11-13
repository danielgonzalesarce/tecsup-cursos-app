package com.tecsup.evaluacion06gonzales.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.evaluacion06gonzales.data.model.Curso
import com.tecsup.evaluacion06gonzales.data.repository.CursoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que maneja la lógica de negocio y el estado de la UI
 */
class CursoViewModel(
    private val repository: CursoRepository
) : ViewModel() {
    
    private val _cursos = MutableStateFlow<List<Curso>>(emptyList())
    val cursos: StateFlow<List<Curso>> = _cursos.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()
    
    init {
        cargarCursosLocales()
    }
    
    /**
     * Carga los cursos desde la base de datos local
     */
    private fun cargarCursosLocales() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val cursosLocales = repository.getCursosFromLocal()
                _cursos.value = cursosLocales
            } catch (e: Exception) {
                _mensaje.value = "Error al cargar cursos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Sincroniza los cursos: borra locales, descarga de API y guarda
     */
    fun sincronizarCursos() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _mensaje.value = null
                
                val result = repository.sincronizarCursos()
                
                if (result.isSuccess) {
                    // Recargar cursos locales actualizados
                    val cursosActualizados = repository.getCursosFromLocal()
                    _cursos.value = cursosActualizados
                    _mensaje.value = result.getOrNull() ?: "Sincronización exitosa"
                } else {
                    _mensaje.value = "Error al sincronizar: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Limpia el mensaje
     */
    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

