package com.example.ud07cp01

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ud07cp01.activities.DetalleActivity
import com.example.ud07cp01.activities.ModificarActivity
import com.example.ud07cp01.activities.PeliculaProvider
import com.example.ud07cp01.adapter.PeliculaAdapter
import com.example.ud07cp01.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val listaPeliculas: MutableList<Pelicula> = mutableListOf()
    private lateinit var adapter: PeliculaAdapter
    private lateinit var layoutManager: LinearLayoutManager

    private val detalleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val mensaje = result.data?.getStringExtra("mensaje")
            if (!mensaje.isNullOrEmpty()) display(mensaje)
        }
    }

    private val modificarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val peliculaModificada =
                result.data?.getSerializableExtra("pelicula", Pelicula::class.java)
            if (peliculaModificada != null) {
                val index = listaPeliculas.indexOfFirst { it.id == peliculaModificada.id }
                if (index != -1) {
                    listaPeliculas[index] = peliculaModificada
                    adapter.submitList(listaPeliculas.toList())
                    display(getString(R.string.pelicula_modificada))
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listaPeliculas.addAll(PeliculaProvider.cargarLista(this))

        layoutManager = LinearLayoutManager(this)
        binding.rvPeliculas.layoutManager = layoutManager
        binding.rvPeliculas.setHasFixedSize(true)
        binding.rvPeliculas.itemAnimator = DefaultItemAnimator()
        adapter = PeliculaAdapter(
            onClickListener = { pelicula -> onItemSelected(pelicula) },
            onLongClickListener = { view, pelicula -> mostrarMenuPelicula(view, pelicula) }
        )
        binding.rvPeliculas.adapter = adapter
        adapter.submitList(listaPeliculas.toList())

        setupSwipeRefresh()
    }

    private fun onItemSelected(pelicula: Pelicula) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra("pelicula", pelicula)
        detalleLauncher.launch(intent)
    }

    private fun mostrarMenuPelicula(view: View, pelicula: Pelicula) {
        val popup = PopupMenu(this, view)
        popup.menu.add(pelicula.titulo).isEnabled = false
        popup.menuInflater.inflate(R.menu.menu_pelicula, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.modificar -> {
                    abrirModificar(pelicula)
                    true
                }

                R.id.eliminar_pelicula -> {
                    eliminarPelicula(pelicula)
                    true
                }

                else -> false
            }
        }
        popup.show()
    }

    private fun abrirModificar(pelicula: Pelicula) {
        val intent = Intent(this, ModificarActivity::class.java)
        intent.putExtra("pelicula", pelicula)
        modificarLauncher.launch(intent)
    }

    private fun eliminarPelicula(pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_pelicula))
            .setMessage(getString(R.string.confirmar_eliminar_pelicula, pelicula.titulo))
            .setNeutralButton(getString(R.string.cerrar), null)
            .setPositiveButton(getString(R.string.aceptar)) { _, _ ->
                borrarPeliculaConfirmada(pelicula)
            }
            .create()
            .show()
    }

    private fun borrarPeliculaConfirmada(pelicula: Pelicula) {
        val index = listaPeliculas.indexOfFirst { it.id == pelicula.id }
        if (index == -1) return
        listaPeliculas.removeAt(index)
        adapter.submitList(listaPeliculas.toList())
        Snackbar.make(binding.root, getString(R.string.pelicula_eliminada), Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.deshacer)) {
                listaPeliculas.add(index, pelicula)
                adapter.submitList(listaPeliculas.toList())
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.delete -> {
                confirmarBorradoTotal()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmarBorradoTotal() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_todas_peliculas))
            .setMessage(getString(R.string.confirmar_eliminar_todas))
            .setNeutralButton(getString(R.string.cerrar), null)
            .setPositiveButton(getString(R.string.aceptar)) { _, _ -> limpiarConDeshacer() }
            .create()
            .show()
    }

    private fun limpiarConDeshacer() {
        val copia = listaPeliculas.toList()
        if (copia.isEmpty()) return
        listaPeliculas.clear()
        adapter.submitList(listaPeliculas.toList())
        Snackbar.make(
            binding.root,
            getString(R.string.todas_peliculas_eliminadas),
            Snackbar.LENGTH_LONG
        )
            .setAction(getString(R.string.deshacer)) {
                listaPeliculas.addAll(copia)
                adapter.submitList(listaPeliculas.toList())
            }
            .show()
    }

    private fun display(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_red_dark,
            android.R.color.holo_green_dark,
            android.R.color.holo_blue_dark
        )
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(android.R.color.white)
        binding.swipeRefresh.setOnRefreshListener {
            listaPeliculas.clear()
            listaPeliculas.addAll(PeliculaProvider.cargarLista(this@MainActivity))
            adapter.submitList(listaPeliculas.toList())
            binding.swipeRefresh.isRefreshing = false
        }
    }
}
