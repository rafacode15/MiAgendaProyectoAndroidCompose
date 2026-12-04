package com.example.miagendaproyectoandroid.ui.compose

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagendaproyectoandroid.R
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

@Composable
fun CabeceraAgenda(total: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.contador_contactos, total),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
            .padding(16.dp)
            .semantics { heading() }
    )
}

@Preview(showBackground = true)
@Composable
private fun CabeceraAgendaPreview() {
    MiAgendaTheme { CabeceraAgenda(total = 3) }
}