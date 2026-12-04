package com.example.miagendaproyectoandroid
import com.example.miagendaproyectoandroid.ui.compose.ContactosUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
internal class RepositorioFalso(var contactos: List<Contacto>) : AgendaRepository {
    var fallar = false

    override fun obtenerTodos(onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        if (fallar) onError("fallo") else onOk(contactos)
    }

    override fun buscar(texto: String, onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        onOk(contactos.filter { it.nombre.contains(texto, ignoreCase = true) })
    }

    override fun obtenerPorId(id: String, onOk: (Contacto?) -> Unit, onError: (String) -> Unit) {
        onOk(contactos.firstOrNull { it.id == id })
    }

    override fun guardar(contacto: Contacto, onOk: () -> Unit, onError: (String) -> Unit) {
        onOk()
    }

    override fun eliminar(id: String, onOk: () -> Unit, onError: (String) -> Unit) {
        contactos = contactos.filter { it.id != id }
        onOk()
    }
}

class ContactosViewModelTest {

    private val ana = Contacto("1", "Ana", "600111222", categoria = "Amigos", favorito = true)
    private val luis = Contacto("2", "Luis", "600333444", categoria = "Trabajo")
    private val beto = Contacto("3", "Beto", "600555666", categoria = "Amigos")

    private fun viewModel(repo: RepositorioFalso) = ContactosViewModel(repo)

    @Test
    fun cargar_publicaContactosOrdenadosPorNombre() {
        val vm = viewModel(RepositorioFalso(listOf(luis, ana, beto)))
        vm.cargar()
        val estado = vm.uiState.value as ContactosUiState.Success
        assertEquals(listOf(ana, beto, luis), estado.contactos)
    }

    @Test
    fun soloFavoritos_filtraPeroMantieneElTotal() {
        val vm = viewModel(RepositorioFalso(listOf(luis, ana, beto)))
        vm.cargar()
        vm.setSoloFavoritos(true)
        val estado = vm.uiState.value as ContactosUiState.Success
        assertEquals(listOf(ana), estado.contactos)
        assertEquals(3, estado.total)
    }

    @Test
    fun errorDelRepositorio_publicaEstadoError() {
        val repo = RepositorioFalso(emptyList()).also { it.fallar = true }
        val vm = viewModel(repo)
        vm.cargar()
        assertTrue(vm.uiState.value is ContactosUiState.Error)
    }

    @Test
    fun eliminar_recargaLaLista() {
        val vm = viewModel(RepositorioFalso(listOf(ana, luis)))
        vm.cargar()
        vm.eliminar(ana)
        val estado = vm.uiState.value as ContactosUiState.Success
        assertEquals(listOf(luis), estado.contactos)
    }
}