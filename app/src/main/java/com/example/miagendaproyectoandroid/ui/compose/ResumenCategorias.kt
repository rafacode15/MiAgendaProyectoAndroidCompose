package com.example.miagendaproyectoandroid.ui.compose

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagendaproyectoandroid.R
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

/** Resumen por categoría que antes mostraba el TextView tvPorCategoria. */
@Composable
fun ResumenCategorias(porCategoria: Map<String, Int>, modifier: Modifier = Modifier) {
    if (porCategoria.isEmpty()) return
    val textos = porCategoria.map { (categoria, n) ->
        stringResource(R.string.contador_categoria, categoria, n)
    }
    Text(
        text = textos.joinToString("   "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun ResumenCategoriasPreview() {
    MiAgendaTheme { ResumenCategorias(mapOf("Amigos" to 2, "Trabajo" to 1)) }
}