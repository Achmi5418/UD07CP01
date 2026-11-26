package com.example.ud07cp01.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ud07cp01.Pelicula
import com.example.ud07cp01.R
import com.example.ud07cp01.databinding.ActivityModificarBinding

class ModificarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityModificarBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityModificarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val pelicula = intent.getSerializableExtra("pelicula", Pelicula::class.java)
        if (pelicula == null) {
            finish()
            return
        }

        binding.ivPeliculaElegida.setImageResource(pelicula.imagen)
        binding.tvPelicula.setText(pelicula.titulo)
        binding.tvPelicula.setSelection(binding.tvPelicula.text?.length ?: 0)

        binding.btnCambiar.setOnClickListener {
            val nuevoTitulo = binding.tvPelicula.text?.toString()?.trim().orEmpty()
            if (nuevoTitulo.isEmpty()) {
                binding.tvPelicula.error = getString(R.string.titulo_requerido)
                return@setOnClickListener
            }
            val resultado = Intent().apply {
                putExtra("pelicula", pelicula.copy(titulo = nuevoTitulo))
            }
            setResult(RESULT_OK, resultado)
            finish()
        }

        binding.btnCancelar.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
