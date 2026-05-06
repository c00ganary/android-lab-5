package com.example.lab5.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.db.Airport
import com.example.lab5.data.repository.FlightRepository
import com.example.lab5.data.repository.SearchPreferences
import com.example.lab5.domain.FlightItem
import com.example.lab5.domain.SearchUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: FlightRepository,
    private val prefs: SearchPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private var selectedDeparture: Airport? = null
    private var favoritesJob: Job? = null

    private var flightsJob: Job? = null
    private var isTogglingFavorite = false

    init {
        viewModelScope.launch {
            val saved = prefs.lastQuery.first()
            if (saved.isNotBlank()) {
                _query.value = saved
                val airport = repository.getAirportByCode(saved)
                if (airport != null) {
                    selectedDeparture = airport
                    loadFlights(airport)
                } else {
                    onQueryChanged(saved)
                }
            } else {
                observeFavorites()
            }
        }
    }

    fun onQueryChanged(text: String) {
        _query.value = text
        selectedDeparture = null
        favoritesJob?.cancel()
        flightsJob?.cancel()

        if (text.isBlank()) {
            viewModelScope.launch { prefs.saveQuery("") }
            observeFavorites()
            return
        }

        _uiState.value = SearchUiState.Loading
        repository.searchAirports(text)
            .catch { _uiState.value = SearchUiState.Error(it.message ?: "Error") }
            .onEach { airports ->
                _uiState.value = if (airports.isEmpty())
                    SearchUiState.Error("Аэропорты не найдены")
                else
                    SearchUiState.Suggestions(airports)
            }
            .launchIn(viewModelScope)
    }

    fun onAirportSelected(airport: Airport) {
        selectedDeparture = airport
        _query.value = airport.iataCode
        favoritesJob?.cancel()
        viewModelScope.launch { prefs.saveQuery(airport.iataCode) }
        loadFlights(airport)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadFlights(departure: Airport) {
        flightsJob?.cancel()
        _uiState.value = SearchUiState.Loading
        flightsJob = repository.getDestinations(departure.iataCode)
            .catch { _uiState.value = SearchUiState.Error(it.message ?: "Error") }
            .flatMapLatest { destinations ->
                kotlinx.coroutines.flow.flow {
                    val items = destinations.map { arrival ->
                        FlightItem(
                            departureAirport = departure,
                            arrivalAirport = arrival,
                            isFavorite = repository.isFavorite(departure.iataCode, arrival.iataCode)
                        )
                    }
                    emit(items)
                }
            }
            .onEach { flights ->
                _uiState.value = if (flights.isEmpty())
                    SearchUiState.Error("Рейсы не найдены")
                else
                    SearchUiState.Results(flights)
            }
            .launchIn(viewModelScope)
    }

    private fun observeFavorites() {
        favoritesJob = repository.getAllFavorites()
            .catch { _uiState.value = SearchUiState.Error(it.message ?: "Error") }
            .onEach { favs -> _uiState.value = SearchUiState.Favorites(favs) }
            .launchIn(viewModelScope)
    }

    fun toggleFavorite(departureCode: String, destinationCode: String, isFavorite: Boolean) {
        if (isTogglingFavorite) return
        isTogglingFavorite = true
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(departureCode, destinationCode)
            } else {
                repository.addFavorite(departureCode, destinationCode)
            }
            selectedDeparture?.let { loadFlights(it) }
            isTogglingFavorite = false
        }
    }

    fun removeFavorite(departureCode: String, destinationCode: String) {
        viewModelScope.launch {
            repository.removeFavorite(departureCode, destinationCode)
        }
    }

    class Factory(
        private val repository: FlightRepository,
        private val prefs: SearchPreferences
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(repository, prefs) as T
        }
    }
}
