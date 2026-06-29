package com.example.data.local

import androidx.room.*
import com.example.data.model.PlayerEntity
import com.example.data.model.RumorEntity
import com.example.data.model.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY marketValueAmount DESC")
    fun getAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE id = :id")
    fun getPlayerById(id: String): Flow<PlayerEntity?>

    @Query("SELECT * FROM players WHERE isFavorite = 1 ORDER BY marketValueAmount DESC")
    fun getFavoritePlayers(): Flow<List<PlayerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Query("UPDATE players SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updatePlayerFavorite(id: String, isFavorite: Boolean)

    @Update
    suspend fun updatePlayer(player: PlayerEntity)
}

@Dao
interface RumorDao {
    @Query("SELECT * FROM rumors ORDER BY isHot DESC, likelihood DESC")
    fun getAllRumors(): Flow<List<RumorEntity>>

    @Query("SELECT * FROM rumors WHERE playerId = :playerId")
    fun getRumorsByPlayerId(playerId: String): Flow<List<RumorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRumors(rumors: List<RumorEntity>)

    @Query("UPDATE rumors SET upvotes = :upvotes, downvotes = :downvotes WHERE id = :id")
    suspend fun updateVotes(id: String, upvotes: Int, downvotes: Int)

    @Update
    suspend fun updateRumor(rumor: RumorEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

@Database(
    entities = [PlayerEntity::class, RumorEntity::class, NotificationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TransferDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun rumorDao(): RumorDao
    abstract fun notificationDao(): NotificationDao
}
