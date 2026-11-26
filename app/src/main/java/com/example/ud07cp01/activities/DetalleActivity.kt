package com.example.ud07cp01.activities

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud07cp01.Pelicula
import com.example.ud07cp01.R
import com.example.ud07cp01.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private var pelicula: Pelicula? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val peliculaActual = intent.getSerializableExtra("pelicula", Pelicula::class.java) ?: return
        pelicula = peliculaActual

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = peliculaActual.titulo

        binding.tvDetalle.text = peliculaActual.titulo
        binding.ivPeliculaElegida.setImageResource(peliculaActual.imagen)
        binding.tvAnio.text = getString(R.string.detalle_anio, peliculaActual.anio)
        binding.tvDuracion.text = getString(R.string.detalle_duracion, peliculaActual.duracion)
        binding.tvPais.text = getString(R.string.detalle_pais, peliculaActual.pais)
        binding.tvDescripcion.text = getString(R.string.detalle_descripcion, peliculaActual.descripcion)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                devolverResultado(peliculaActual)
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            devolverResultado(pelicula)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun devolverResultado(pelicula: Pelicula?) {
        if (pelicula == null) {
            finish()
            return
        }
        setResult(RESULT_OK)
        finish()
    }
}

