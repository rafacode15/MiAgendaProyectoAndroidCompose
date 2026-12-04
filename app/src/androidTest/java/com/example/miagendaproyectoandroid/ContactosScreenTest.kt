package com.example.miagendaproyectoandroid
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.miagendaproyectoandroid.ui.compose.ContactosScreen
import com.example.miagendaproyectoandroid.ui.compose.ContactosUiState
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
class ContactosScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ana = Contacto(id = "1", nombre = "Ana Pérez", telefono = "600111222")

    @Test
    fun conContactos_muestraNombres() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(listOf(ana)),
                    onContactoClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Ana Pérez").assertIsDisplayed()
    }

    @Test
    fun listaVacia_muestraMensaje() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(emptyList()),
                    onContactoClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Aún no tienes contactos").assertIsDisplayed()
    }

    @Test
    fun clicEnContacto_invocaCallback() {
        var recibido: Contacto? = null
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(listOf(ana)),
                    onContactoClick = { recibido = it }
                )
            }
        }
        composeRule.onNodeWithText("Ana Pérez").performClick()
        assertEquals(ana, recibido)
    }
}