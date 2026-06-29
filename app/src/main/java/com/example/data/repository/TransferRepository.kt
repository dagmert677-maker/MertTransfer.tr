package com.example.data.repository

import com.example.data.local.TransferDatabase
import com.example.data.model.InitialData
import com.example.data.model.NotificationEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.RumorEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TransferRepository(private val db: TransferDatabase) {
    val players: Flow<List<PlayerEntity>> = db.playerDao().getAllPlayers()
    val rumors: Flow<List<RumorEntity>> = db.rumorDao().getAllRumors()
    val favorites: Flow<List<PlayerEntity>> = db.playerDao().getFavoritePlayers()
    val notifications: Flow<List<NotificationEntity>> = db.notificationDao().getAllNotifications()

    suspend fun checkAndInitializeData() {
        val currentPlayers = db.playerDao().getAllPlayers().first()
        if (currentPlayers.isEmpty()) {
            db.playerDao().insertPlayers(InitialData.players)
            db.rumorDao().insertRumors(InitialData.rumors)
            
            // Add a welcome notification
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "MertTransfer.tr'ye Hoş Geldiniz!",
                    message = "Futbol transfer piyasasının kalbi burada atıyor. Söylentileri oylayabilir, favorilerinizi ekleyebilir ve AI Transfer Analistimizi kullanabilirsiniz."
                )
            )
            
            // Add another realistic notification for initial favoriting demo
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "Yıldız Oyuncu Takibi",
                    message = "Victor Osimhen ve Arda Güler transfer söylentileri şu anda piyasayı kasıp kavuruyor! Detaylar için Söylentiler sekmesine göz atın."
                )
            )
        }
    }

    suspend fun toggleFavorite(player: PlayerEntity) {
        val newFavState = !player.isFavorite
        db.playerDao().updatePlayerFavorite(player.id, newFavState)
        
        // When favoriting, generate an automated real-time notification update!
        val title = if (newFavState) "Favori Eklendi: ${player.name}" else "Favori Çıkarıldı: ${player.name}"
        val message = if (newFavState) {
            "${player.name} artık takibinizde! Bu oyuncuyla ilgili transfer söylentileri ve piyasa değeri güncellemeleri anında size bildirilecek."
        } else {
            "${player.name} favori listenizden çıkarıldı. Artık bu oyuncu için bildirim almayacaksınız."
        }
        
        db.notificationDao().insertNotification(
            NotificationEntity(
                title = title,
                message = message
            )
        )
    }

    suspend fun upvoteRumor(rumorId: String) {
        val currentRumors = db.rumorDao().getAllRumors().first()
        val rumor = currentRumors.find { it.id == rumorId }
        if (rumor != null) {
            db.rumorDao().updateVotes(rumorId, rumor.upvotes + 1, rumor.downvotes)
        }
    }

    suspend fun downvoteRumor(rumorId: String) {
        val currentRumors = db.rumorDao().getAllRumors().first()
        val rumor = currentRumors.find { it.id == rumorId }
        if (rumor != null) {
            db.rumorDao().updateVotes(rumorId, rumor.upvotes, rumor.downvotes + 1)
        }
    }

    suspend fun clearNotifications() {
        db.notificationDao().clearAllNotifications()
    }

    suspend fun markNotificationsAsRead() {
        db.notificationDao().markAllAsRead()
    }

    fun getRumorsByPlayer(playerId: String): Flow<List<RumorEntity>> {
        return db.rumorDao().getRumorsByPlayerId(playerId)
    }

    suspend fun addCustomNotification(title: String, message: String) {
        db.notificationDao().insertNotification(
            NotificationEntity(title = title, message = message)
        )
    }

    suspend fun addCustomRumor(rumor: RumorEntity) {
        db.rumorDao().insertRumors(listOf(rumor))
    }
}
