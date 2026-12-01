package com.example.miagendaproyectoandroid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.miagendaproyectoandroid.ui.compose.ContactosUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ContactosViewModel(private val repositorio: AgendaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ContactosUiState>(ContactosUiState.Loading)
    val uiState: StateFlow<ContactosUiState> = _uiState.asStateFlow()

    private var contactos: List<Contacto> = emptyList()
    private var cargado = false
    private var texto = ""
    private var soloFavoritos = false
    private var orden = AjustesPrefs.ORDEN_NOMBRE
    private var peticion = 0

    fun cargar(texto: String = this.texto) {
        this.texto = texto.trim()
        val id = ++peticion
        if (_uiState.value !is ContactosUiState.Success) _uiState.value = ContactosUiState.Loading

        val ok: (List<Contacto>) -> Unit = { lista ->
            if (id == peticion) {
                contactos = lista
                cargado = true
                publicar()
            }
        }
        val error: (String) -> Unit = { mensaje ->
            if (id == peticion) _uiState.value = ContactosUiState.Error(mensaje)
        }

        if (this.texto.isEmpty()) {
            repositorio.obtenerTodos(ok, error)
        } else {
            repositorio.buscar(this.texto, ok, error)
        }
    }

    fun setSoloFavoritos(valor: Boolean) {
        soloFavoritos = valor
        publicar()
    }

    fun setOrden(valor: String) {
        orden = valor
        publicar()
    }

    fun eliminar(contacto: Contacto) {
        repositorio.eliminar(
            contacto.id,
            { cargar() },
            { mensaje -> _uiState.value = ContactosUiState.Error(mensaje) }
        )
    }

    private fun publicar() {
        if (!cargado) return
        val visibles = if (soloFavoritos) contactos.filter { it.favorito } else contactos
        val ordenados = if (orden == AjustesPrefs.ORDEN_CATEGORIA) {
            visibles.sortedWith(
                compareBy<Contacto>({ it.categoria.lowercase() }, { it.nombre.lowercase() })
            )
        } else {
            visibles.sortedBy { it.nombre.lowercase() }
        }
        _uiState.value = ContactosUiState.Success(
            contactos = ordenados,
            total = contactos.size,
            porCategoria = contactos.groupingBy { it.categoria }.eachCount().toSortedMap()
        )
    }

    class Factory(private val repositorio: AgendaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ContactosViewModel(repositorio) as T
    }
}