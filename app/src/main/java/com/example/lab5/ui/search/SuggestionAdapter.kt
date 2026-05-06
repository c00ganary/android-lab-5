package com.example.lab5.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.lab5.R
import com.example.lab5.data.db.Airport

class SuggestionAdapter(
    private val onClick: (Airport) -> Unit
) : ListAdapter<Airport, SuggestionViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_suggestion, parent, false)
        return SuggestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val airport = getItem(position)
        holder.tvIata.text = airport.iataCode
        holder.tvName.text = airport.name
        holder.itemView.setOnClickListener { onClick(airport) }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Airport>() {
            override fun areItemsTheSame(a: Airport, b: Airport) = a.id == b.id
            override fun areContentsTheSame(a: Airport, b: Airport) = a == b
        }
    }
}
