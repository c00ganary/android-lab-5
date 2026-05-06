package com.example.lab5.ui.search

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R
import com.example.lab5.data.db.FlightDatabase
import com.example.lab5.data.repository.FlightRepository
import com.example.lab5.data.repository.SearchPreferences
import com.example.lab5.domain.SearchUiState
import com.example.lab5.ui.favorites.FavoriteAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: SearchViewModel by viewModels {
        val db = FlightDatabase.getInstance(this)
        val repository = FlightRepository(db.airportDao(), db.favoriteDao())
        val prefs = SearchPreferences(this)
        SearchViewModel.Factory(repository, prefs)
    }

    private lateinit var etSearch: EditText
    private lateinit var btnClear: ImageButton
    private lateinit var rvSuggestions: RecyclerView
    private lateinit var rvResults: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var tvSectionTitle: TextView

    private val suggestionAdapter = SuggestionAdapter { airport ->
        viewModel.onAirportSelected(airport)
        hideKeyboard()
    }

    private val flightAdapter = FlightAdapter { flight ->
        viewModel.toggleFavorite(
            flight.departureAirport.iataCode,
            flight.arrivalAirport.iataCode,
            flight.isFavorite
        )
    }

    private val favoriteAdapter = FavoriteAdapter { fav ->
        viewModel.removeFavorite(fav.departureCode, fav.destinationCode)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        etSearch = findViewById(R.id.etSearch)
        btnClear = findViewById(R.id.btnClear)
        rvSuggestions = findViewById(R.id.rvSuggestions)
        rvResults = findViewById(R.id.rvResults)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        tvSectionTitle = findViewById(R.id.tvSectionTitle)

        rvSuggestions.layoutManager = LinearLayoutManager(this)
        rvSuggestions.adapter = suggestionAdapter

        rvResults.layoutManager = LinearLayoutManager(this)

        etSearch.addTextChangedListener { text ->
            btnClear.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
            viewModel.onQueryChanged(text?.toString() ?: "")
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else false
        }

        btnClear.setOnClickListener {
            etSearch.setText("")
            hideKeyboard()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.query.collect { q ->
                        if (etSearch.text.toString() != q) {
                            etSearch.setText(q)
                            etSearch.setSelection(q.length)
                        }
                    }
                }
                launch {
                    viewModel.uiState.collect { state ->
                        renderState(state)
                    }
                }
            }
        }
    }

    private fun renderState(state: SearchUiState) {
        rvSuggestions.visibility = View.GONE
        rvResults.visibility = View.GONE
        tvEmptyState.visibility = View.GONE
        tvSectionTitle.visibility = View.GONE

        when (state) {
            is SearchUiState.Idle -> {
                tvEmptyState.text = getString(R.string.hint_enter_airport)
                tvEmptyState.visibility = View.VISIBLE
            }
            is SearchUiState.Loading -> {
                tvEmptyState.text = getString(R.string.loading)
                tvEmptyState.visibility = View.VISIBLE
            }
            is SearchUiState.Suggestions -> {
                suggestionAdapter.submitList(state.airports)
                rvSuggestions.visibility = View.VISIBLE
            }
            is SearchUiState.Results -> {
                tvSectionTitle.text = getString(R.string.flights_from, etSearch.text.toString())
                tvSectionTitle.visibility = View.VISIBLE
                rvResults.adapter = flightAdapter
                flightAdapter.submitList(state.flights)
                rvResults.visibility = View.VISIBLE
            }
            is SearchUiState.Favorites -> {
                if (state.favorites.isEmpty()) {
                    tvEmptyState.text = getString(R.string.no_favorites)
                    tvEmptyState.visibility = View.VISIBLE
                } else {
                    tvSectionTitle.text = getString(R.string.favorites_title)
                    tvSectionTitle.visibility = View.VISIBLE
                    rvResults.adapter = favoriteAdapter
                    favoriteAdapter.submitList(state.favorites)
                    rvResults.visibility = View.VISIBLE
                }
            }
            is SearchUiState.Error -> {
                tvEmptyState.text = state.message
                tvEmptyState.visibility = View.VISIBLE
            }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
    }
}
