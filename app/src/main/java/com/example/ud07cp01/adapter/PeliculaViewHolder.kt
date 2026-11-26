package com.example.ud07cp01.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.ud07cp01.Pelicula
import com.example.ud07cp01.R
import com.example.ud07cp01.databinding.ItemPeliculaBinding

class PeliculaViewHolder(private val binding: ItemPeliculaBinding) : ViewHolder(binding.root) {

    fun render(
        pelicula: Pelicula,
        onClickListener: (Pelicula) -> Unit,
        onLongClickListener: (View, Pelicula) -> Unit,
    ) {
        binding.tvPeliculaTitulo.text = pelicula.titulo
        Glide.with(binding.ivPelicula.context)
            .load(pelicula.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_pelicula_placeholder)
            .error(R.drawable.ic_pelicula_error)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.ivPelicula)
        binding.root.setOnClickListener {
            onClickListener(pelicula)
        }
        binding.root.setOnLongClickListener {
            onLongClickListener(it, pelicula)
            true
        }
    }
}
