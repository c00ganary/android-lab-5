package com.example.lab5.ui.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.lab5.R
import com.example.lab5.data.db.FavoriteFlight

class FavoriteAdapter(
    private val onRemove: (FavoriteFlight) -> Unit
) : ListAdapter<FavoriteFlight, FavoriteViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvDepartureCode.text = item.departureCode
        holder.tvDestinationCode.text = item.destinationCode
        holder.btnRemove.setOnClickListener { onRemove(item) }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FavoriteFlight>() {
            override fun areItemsTheSame(a: FavoriteFlight, b: FavoriteFlight) = a.id == b.id
            override fun areContentsTheSame(a: FavoriteFlight, b: FavoriteFlight) = a == b
        }
    }
}
