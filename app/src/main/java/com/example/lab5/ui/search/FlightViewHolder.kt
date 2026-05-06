package com.example.lab5.ui.search

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R

class FlightViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tvDepartureIata: TextView = itemView.findViewById(R.id.tvDepartureIata)
    val tvDepartureName: TextView = itemView.findViewById(R.id.tvDepartureName)
    val tvArrivalIata: TextView = itemView.findViewById(R.id.tvArrivalIata)
    val tvArrivalName: TextView = itemView.findViewById(R.id.tvArrivalName)
    val btnFavorite: ImageButton = itemView.findViewById(R.id.btnFavorite)
}
