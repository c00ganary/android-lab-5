package com.example.lab5.ui.search

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R

class SuggestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tvIata: TextView = itemView.findViewById(R.id.tvSuggestionIata)
    val tvName: TextView = itemView.findViewById(R.id.tvSuggestionName)
}
