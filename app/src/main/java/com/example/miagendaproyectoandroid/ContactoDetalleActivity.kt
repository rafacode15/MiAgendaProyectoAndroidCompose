package com.example.miagendaproyectoandroid

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.miagendaproyectoandroid.ui.compose.DetalleContactoScreen
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

class ContactoDetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
        private const val TAG = "ContactoDetalleActivity"
    }

    private lateinit var viewModel: DetalleViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_detalle)
        Log.d(TAG, "onCreate")

        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        viewModel = ViewModelProvider(
            this,
            DetalleViewModel.Factory(RepositoryProvider.get(this), id)
        ).get(DetalleViewModel::class.java)

        findViewById<ComposeView>(R.id.composeDetalle).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MiAgendaTheme {
                    val contacto by viewModel.contacto.collectAsStateWithLifecycle()
                    val error by viewModel.error.collectAsStateWithLifecycle()
                    val context = LocalContext.current

                    LaunchedEffect(error) {
                        error?.let {
                            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            viewModel.errorMostrado()
                        }
                    }

                    val actual = contacto
                    if (actual == null) {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        DetalleContactoScreen(
                            contacto = actual,
                            onGuardar = { viewModel.guardar(it) { finish() } },
                            onBorrar = { pedirEliminar(it) },
                            onVolver = { finish() },
                            onLlamar = { llamar(it.telefono) },
                            onEmail = { c -> c.email?.let { escribirCorreo(it) } },
                            onEditar = { editar(it) }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
        viewModel.cargar { finish() }   // se vuelve a leer por si se editó en el formulario
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private fun editar(contacto: Contacto) {
        val intent = Intent(this, ContactoFormActivity::class.java)
        intent.putExtra(ContactoFormActivity.EXTRA_ID, contacto.id)
        startActivity(intent)
    }

    private fun llamar(telefono: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun escribirCorreo(email: String) {
        try {
            startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun pedirEliminar(contacto: Contacto) {
        if (AjustesPrefs(this).confirmarBorrado) {
            AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_titulo)
                .setMessage(getString(R.string.confirmar_eliminar, contacto.nombre))
                .setPositiveButton(R.string.si) { _, _ -> viewModel.borrar(contacto) { finish() } }
                .setNegativeButton(R.string.no, null)
                .show()
        } else {
            viewModel.borrar(contacto) { finish() }
        }
    }
}