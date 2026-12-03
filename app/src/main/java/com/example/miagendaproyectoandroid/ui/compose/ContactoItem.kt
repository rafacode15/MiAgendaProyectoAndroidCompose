package com.example.miagendaproyectoandroid.ui.compose

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.miagendaproyectoandroid.Contacto
import com.example.miagendaproyectoandroid.R
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactoItem(
    contacto: Contacto,
    onClick: (Contacto) -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (Contacto) -> Unit = {}
) {
    val etiquetaAbrir = stringResource(R.string.a11y_abrir_contacto)
    val etiquetaOpciones = stringResource(R.string.a11y_mas_opciones)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .combinedClickable(
                onClickLabel = etiquetaAbrir,
                onLongClickLabel = etiquetaOpciones,
                onClick = { onClick(contacto) },
                onLongClick = { onLongClick(contacto) }
            )
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contacto.nombre.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (contacto.favorito) "★ ${contacto.nombre}" else contacto.nombre,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = contacto.telefono,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = contacto.categoria,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactoItemPreview() {
    MiAgendaTheme {
        ContactoItem(
            contacto = Contacto("1", "Ana Pérez", "600 111 222", "ana@mail.com", "Amigos", true),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactoItemNombreLargoPreview() {
    MiAgendaTheme {
        ContactoItem(
            contacto = Contacto(
                "2",
                "Maria de los Angeles Fernandez de Cordoba y Alvarez de Toledo",
                "600 333 444"
            ),
            onClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFF141218,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ContactoItemOscuroPreview() {
    MiAgendaTheme(darkTheme = true) {
        ContactoItem(
            contacto = Contacto("1", "Ana Pérez", "600 111 222", categoria = "Trabajo"),
            onClick = {}
        )
    }
}