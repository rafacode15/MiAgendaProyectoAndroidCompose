package com.example.miagendaproyectoandroid

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.miagendaproyectoandroid.ui.compose.CabeceraAgenda
import com.example.miagendaproyectoandroid.ui.compose.ContactosRoute
import com.example.miagendaproyectoandroid.ui.compose.ContactosUiState
import com.example.miagendaproyectoandroid.ui.compose.ResumenCategorias
import com.example.miagendaproyectoandroid.ui.theme.MiAgendaTheme

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        private const val KEY_FAVORITOS = "solo_favoritos"
    }

    private lateinit var viewModel: ContactosViewModel
    private lateinit var etBuscar: EditText
    private lateinit var btnBuscar: Button
    private lateinit var swFavoritos: SwitchCompat
    private lateinit var btnAnadir: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.d(TAG, "onCreate")

        viewModel = ViewModelProvider(
            this,
            ContactosViewModel.Factory(RepositoryProvider.get(this))
        ).get(ContactosViewModel::class.java)

        etBuscar = findViewById(R.id.etBuscar)
        btnBuscar = findViewById(R.id.btnBuscar)
        swFavoritos = findViewById(R.id.swFavoritos)
        btnAnadir = findViewById(R.id.btnAnadir)

        // Cabecera (Paso 3): Compose dentro de la pantalla de Views (interop)
        findViewById<ComposeView>(R.id.composeHeader).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MiAgendaTheme {
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    val ok = state as? ContactosUiState.Success
                    Column {
                        CabeceraAgenda(total = ok?.total ?: 0)
                        ResumenCategorias(porCategoria = ok?.porCategoria ?: emptyMap())
                    }
                }
            }
        }

        // Lista (Paso 5): LazyColumn en lugar de RecyclerView
        findViewById<ComposeView>(R.id.composeList).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MiAgendaTheme {
                    ContactosRoute(
                        viewModel = viewModel,
                        onContactoClick = { abrirDetalle(it) },
                        onEditar = { editar(it) },
                        onLlamar = { llamar(it.telefono) },
                        onEliminar = { pedirEliminar(it) }
                    )
                }
            }
        }

        swFavoritos.isChecked = savedInstanceState?.getBoolean(KEY_FAVORITOS) ?: false
        viewModel.setSoloFavoritos(swFavoritos.isChecked)
        swFavoritos.setOnCheckedChangeListener { _, marcado -> viewModel.setSoloFavoritos(marcado) }

        etBuscar.doAfterTextChanged { viewModel.cargar(it?.toString().orEmpty()) }
        btnBuscar.setOnClickListener { viewModel.cargar(etBuscar.text.toString()) }
        btnAnadir.setOnClickListener {
            startActivity(Intent(this, ContactoFormActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
        viewModel.setOrden(AjustesPrefs(this).orden)
        viewModel.cargar(etBuscar.text.toString())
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

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_FAVORITOS, swFavoritos.isChecked)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_ordenar_nombre -> cambiarOrden(AjustesPrefs.ORDEN_NOMBRE)
            R.id.menu_ordenar_categoria -> cambiarOrden(AjustesPrefs.ORDEN_CATEGORIA)
            R.id.menu_ajustes -> startActivity(Intent(this, AjustesActivity::class.java))
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun cambiarOrden(orden: String) {
        AjustesPrefs(this).orden = orden
        viewModel.setOrden(orden)
    }

    private fun abrirDetalle(contacto: Contacto) {
        val intent = Intent(this, ContactoDetalleActivity::class.java)
        intent.putExtra(ContactoDetalleActivity.EXTRA_ID, contacto.id)
        startActivity(intent)
    }

    private fun editar(contacto: Contacto) {
        val intent = Intent(this, ContactoFormActivity::class.java)
        intent.putExtra(ContactoFormActivity.EXTRA_ID, contacto.id)
        startActivity(intent)
    }

    private fun pedirEliminar(contacto: Contacto) {
        if (AjustesPrefs(this).confirmarBorrado) {
            AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_titulo)
                .setMessage(getString(R.string.confirmar_eliminar, contacto.nombre))
                .setPositiveButton(R.string.si) { _, _ -> viewModel.eliminar(contacto) }
                .setNegativeButton(R.string.no, null)
                .show()
        } else {
            viewModel.eliminar(contacto)
        }
    }

    private fun llamar(telefono: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }
}