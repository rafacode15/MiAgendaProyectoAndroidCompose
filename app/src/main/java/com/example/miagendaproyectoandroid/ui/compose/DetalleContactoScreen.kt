package com.example.miagendaproyectoandroid.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagendaproyectoandroid.Contacto
import com.example.miagendaproyectoandroid.R
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

/**
 * Detalle del contacto. Stateless respecto al ViewModel: recibe el contacto y lambdas.
 * Los campos editables guardan su texto con rememberSaveable (sobreviven al giro).
 * La clave es el propio contacto: si se recarga con datos distintos, los campos se reinician.
 */
@Composable
fun DetalleContactoScreen(
    contacto: Contacto,
    onGuardar: (Contacto) -> Unit,
    onBorrar: (Contacto) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    onLlamar: (Contacto) -> Unit = {},
    onEmail: (Contacto) -> Unit = {},
    onEditar: (Contacto) -> Unit = {}
) {
    var nombre by rememberSaveable(contacto) { mutableStateOf(contacto.nombre) }
    var telefono by rememberSaveable(contacto) { mutableStateOf(contacto.telefono) }
    var email by rememberSaveable(contacto) { mutableStateOf(contacto.email.orEmpty()) }

    val nombreValido = nombre.isNotBlank()
    val telefonoValido = telefono.length == 9 && telefono.all { it.isDigit() }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text(stringResource(R.string.hint_nombre)) },
                singleLine = true,
                isError = !nombreValido,
                supportingText = {
                    if (!nombreValido) Text(stringResource(R.string.error_nombre_vacio))
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text(stringResource(R.string.hint_telefono)) },
                singleLine = true,
                isError = !telefonoValido,
                supportingText = {
                    if (!telefonoValido) Text(stringResource(R.string.error_telefono))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.hint_email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.det_categoria, contacto.categoria))
            Text(
                stringResource(
                    R.string.det_favorito,
                    stringResource(if (contacto.favorito) R.string.si else R.string.no)
                )
            )
            Text(stringResource(R.string.det_notas, contacto.notas ?: stringResource(R.string.sin_dato)))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onGuardar(
                            contacto.copy(
                                nombre = nombre.trim(),
                                telefono = telefono.trim(),
                                email = email.trim().ifEmpty { null }
                            )
                        )
                    },
                    enabled = nombreValido && telefonoValido,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.btn_guardar)) }
                OutlinedButton(
                    onClick = { onBorrar(contacto) },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.btn_eliminar)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onLlamar(contacto) },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.btn_llamar)) }
                OutlinedButton(
                    onClick = { onEmail(contacto) },
                    enabled = contacto.email != null,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.btn_email)) }
            }
            OutlinedButton(
                onClick = { onEditar(contacto) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.btn_editar)) }
            TextButton(
                onClick = onVolver,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) { Text(stringResource(R.string.btn_volver)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleContactoPreview() {
    MiAgendaTheme {
        DetalleContactoScreen(
            contacto = Contacto("1", "Ana Pérez", "600111222", "ana@mail.com", "Amigos", true, "Compañera de clase"),
            onGuardar = {},
            onBorrar = {},
            onVolver = {}
        )
    }
}