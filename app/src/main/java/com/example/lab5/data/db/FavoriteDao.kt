package com.example.lab5.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite")
    fun getAllFavorites(): Flow<List<FavoriteFlight>>

    @Query("""
        SELECT COUNT(*) FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
    """)
    suspend fun isFavorite(departureCode: String, destinationCode: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteFlight)

    @Query("""
        DELETE FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
    """)
    suspend fun delete(departureCode: String, destinationCode: String)
}
