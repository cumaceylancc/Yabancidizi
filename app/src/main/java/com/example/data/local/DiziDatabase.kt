package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Database
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watchlist_items")
data class WatchlistItem(
    @PrimaryKey val seriesId: String,
    val title: String,
    val posterUrl: String,
    val rating: Double,
    val year: Int,
    val genresString: String, // Comma separated list of genres
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "watched_episodes", primaryKeys = ["seriesId", "seasonNumber", "episodeNumber"])
data class WatchedEpisodeItem(
    val seriesId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist_items ORDER BY timestamp DESC")
    fun getAllWatchlist(): Flow<List<WatchlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(item: WatchlistItem)

    @Query("DELETE FROM watchlist_items WHERE seriesId = :seriesId")
    suspend fun deleteWatchlistById(seriesId: String)

    @Query("SELECT EXISTS(SELECT * FROM watchlist_items WHERE seriesId = :seriesId)")
    fun isFavorite(seriesId: String): Flow<Boolean>
}

@Dao
interface WatchedEpisodeDao {
    @Query("SELECT * FROM watched_episodes WHERE seriesId = :seriesId")
    fun getWatchedEpisodesForSeries(seriesId: String): Flow<List<WatchedEpisodeItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchedEpisode(item: WatchedEpisodeItem)

    @Query("DELETE FROM watched_episodes WHERE seriesId = :seriesId AND seasonNumber = :seasonNumber AND episodeNumber = :episodeNumber")
    suspend fun deleteWatchedEpisode(seriesId: String, seasonNumber: Int, episodeNumber: Int)

    @Query("SELECT EXISTS(SELECT * FROM watched_episodes WHERE seriesId = :seriesId AND seasonNumber = :seasonNumber AND episodeNumber = :episodeNumber)")
    fun isEpisodeWatched(seriesId: String, seasonNumber: Int, episodeNumber: Int): Flow<Boolean>

    @Query("SELECT * FROM watched_episodes")
    fun getAllWatched(): Flow<List<WatchedEpisodeItem>>
}

@Database(entities = [WatchlistItem::class, WatchedEpisodeItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchedEpisodeDao(): WatchedEpisodeDao
}
