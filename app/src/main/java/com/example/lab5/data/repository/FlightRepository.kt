package com.example.lab5.data.repository

import com.example.lab5.data.db.AirportDao
import com.example.lab5.data.db.FavoriteDao
import com.example.lab5.data.db.FavoriteFlight
import kotlinx.coroutines.flow.Flow

class FlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) {

    fun searchAirports(query: String) = airportDao.searchAirports(query)

    fun getDestinations(departureCode: String) = airportDao.getDestinations(departureCode)

    suspend fun getAirportByCode(iataCode: String) = airportDao.getAirportByCode(iataCode)

    fun getAllFavorites(): Flow<List<FavoriteFlight>> = favoriteDao.getAllFavorites()

    suspend fun isFavorite(departureCode: String, destinationCode: String): Boolean =
        favoriteDao.isFavorite(departureCode, destinationCode) > 0

    suspend fun addFavorite(departureCode: String, destinationCode: String) =
        favoriteDao.insert(FavoriteFlight(departureCode = departureCode, destinationCode = destinationCode))

    suspend fun removeFavorite(departureCode: String, destinationCode: String) =
        favoriteDao.delete(departureCode, destinationCode)
}
