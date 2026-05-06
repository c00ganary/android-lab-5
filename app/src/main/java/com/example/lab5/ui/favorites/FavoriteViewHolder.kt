package com.example.lab5.ui.favorites

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R

class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tvDepartureCode: TextView = itemView.findViewById(R.id.tvFavDepartureCode)
    val tvDestinationCode: TextView = itemView.findViewById(R.id.tvFavDestinationCode)
    val btnRemove: ImageButton = itemView.findViewById(R.id.btnFavRemove)
}
