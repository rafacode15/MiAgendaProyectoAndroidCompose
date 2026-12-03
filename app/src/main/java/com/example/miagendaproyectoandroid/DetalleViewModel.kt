package com.example.miagendaproyectoandroid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DetalleViewModel(
    private val repositorio: AgendaRepository,
    private val id: String
) : ViewModel() {

    private val _contacto = MutableStateFlow<Contacto?>(null)
    val contacto: StateFlow<Contacto?> = _contacto.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargar(onNoExiste: () -> Unit = {}) {
        repositorio.obtenerPorId(
            id,
            { c -> if (c == null) onNoExiste() else _contacto.value = c },
            { mensaje -> _error.value = mensaje }
        )
    }

    fun guardar(contacto: Contacto, onListo: () -> Unit) {
        repositorio.guardar(
            contacto,
            { onListo() },
            { mensaje -> _error.value = mensaje }
        )
    }

    fun borrar(contacto: Contacto, onListo: () -> Unit) {
        repositorio.eliminar(
            contacto.id,
            { onListo() },
            { mensaje -> _error.value = mensaje }
        )
    }

    fun errorMostrado() {
        _error.value = null
    }

    class Factory(
        private val repositorio: AgendaRepository,
        private val id: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DetalleViewModel(repositorio, id) as T
    }
}