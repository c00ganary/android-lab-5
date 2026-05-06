package com.example.lab5.domain

import com.example.lab5.data.db.Airport
import com.example.lab5.data.db.FavoriteFlight

data class FlightItem(
    val departureAirport: Airport,
    val arrivalAirport: Airport,
    val isFavorite: Boolean
)

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Suggestions(val airports: List<Airport>) : SearchUiState()
    data class Results(val flights: List<FlightItem>) : SearchUiState()
    data class Favorites(val favorites: List<FavoriteFlight>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}
