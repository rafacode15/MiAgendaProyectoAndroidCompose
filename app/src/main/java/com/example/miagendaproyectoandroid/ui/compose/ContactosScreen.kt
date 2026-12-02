package com.example.miagendaproyectoandroid.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.miagendaproyectoandroid.Contacto
import com.example.miagendaproyectoandroid.ContactosViewModel
import com.example.miagendaproyectoandroid.R
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

sealed interface ContactosUiState {
    data object Loading : ContactosUiState
    data class Error(val mensaje: String) : ContactosUiState
    data class Success(
        val contactos: List<Contacto>,
        val total: Int = contactos.size,
        val porCategoria: Map<String, Int> = emptyMap()
    ) : ContactosUiState
}

/** Composable "conectado": el único de la lista que conoce el ViewModel. */
@Composable
fun ContactosRoute(
    viewModel: ContactosViewModel,
    onContactoClick: (Contacto) -> Unit,
    onEditar: (Contacto) -> Unit,
    onLlamar: (Contacto) -> Unit,
    onEliminar: (Contacto) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ContactosScreen(
        state = state,
        onContactoClick = onContactoClick,
        onEditar = onEditar,
        onLlamar = onLlamar,
        onEliminar = onEliminar,
        onReintentar = { viewModel.cargar() }
    )
}

/** Stateless: recibe el estado y lambdas, no sabe nada del ViewModel. */
@Composable
fun ContactosScreen(
    state: ContactosUiState,
    onContactoClick: (Contacto) -> Unit,
    modifier: Modifier = Modifier,
    onEditar: (Contacto) -> Unit = {},
    onLlamar: (Contacto) -> Unit = {},
    onEliminar: (Contacto) -> Unit = {},
    onReintentar: () -> Unit = {}
) {
    when (state) {
        ContactosUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is ContactosUiState.Error -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(state.mensaje, color = MaterialTheme.colorScheme.error)
            Button(onClick = onReintentar, modifier = Modifier.padding(top = 12.dp)) {
                Text(stringResource(R.string.btn_reintentar))
            }
        }

        is ContactosUiState.Success -> {
            if (state.contactos.isEmpty()) {
                Box(modifier.fillMaxSize(), Alignment.Center) {
                    Text(
                        text = stringResource(R.string.lista_vacia),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                LazyColumn(modifier.fillMaxSize()) {
                    items(state.contactos, key = { it.id }) { contacto ->
                        var menuAbierto by remember { mutableStateOf(false) }
                        Box {
                            ContactoItem(
                                contacto = contacto,
                                onClick = onContactoClick,
                                onLongClick = { menuAbierto = true }
                            )
                            DropdownMenu(
                                expanded = menuAbierto,
                                onDismissRequest = { menuAbierto = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_editar)) },
                                    onClick = { menuAbierto = false; onEditar(contacto) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_llamar)) },
                                    onClick = { menuAbierto = false; onLlamar(contacto) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_eliminar)) },
                                    onClick = { menuAbierto = false; onEliminar(contacto) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactosScreenPreview() {
    MiAgendaTheme {
        ContactosScreen(
            state = ContactosUiState.Success(
                listOf(
                    Contacto("1", "Ana Pérez", "600 111 222", categoria = "Amigos", favorito = true),
                    Contacto("2", "Luis Gómez", "600 333 444", categoria = "Trabajo"),
                    Contacto("3", "Marta Ruiz", "600 555 666")
                )
            ),
            onContactoClick = {}
        )
    }
}