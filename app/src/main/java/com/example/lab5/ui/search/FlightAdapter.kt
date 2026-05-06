package com.example.lab5.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.lab5.R
import com.example.lab5.domain.FlightItem

class FlightAdapter(
    private val onFavoriteClick: (FlightItem) -> Unit
) : ListAdapter<FlightItem, FlightViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_flight, parent, false)
        return FlightViewHolder(view)
    }

    override fun onBindViewHolder(holder: FlightViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvDepartureIata.text = item.departureAirport.iataCode
        holder.tvDepartureName.text = item.departureAirport.name
        holder.tvArrivalIata.text = item.arrivalAirport.iataCode
        holder.tvArrivalName.text = item.arrivalAirport.name
        holder.btnFavorite.setImageResource(
            if (item.isFavorite) R.drawable.ic_favorite_filled
            else R.drawable.ic_favorite_outline
        )
        holder.btnFavorite.setOnClickListener { onFavoriteClick(item) }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FlightItem>() {
            override fun areItemsTheSame(a: FlightItem, b: FlightItem) =
                a.departureAirport.iataCode == b.departureAirport.iataCode &&
                a.arrivalAirport.iataCode == b.arrivalAirport.iataCode
            override fun areContentsTheSame(a: FlightItem, b: FlightItem) = a == b
        }
    }
}
