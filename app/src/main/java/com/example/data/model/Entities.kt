package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val position: String,
    val currentClub: String,
    val nationality: String,
    val marketValue: String, // e.g. "€110M"
    val marketValueAmount: Double, // numerical for sorting (e.g., 110.0)
    val goals: Int,
    val assists: Int,
    val matchesPlayed: Int,
    val contractUntil: String, // e.g. "2027"
    val rating: Double, // e.g. 8.9
    val clubColorHex: String, // for UI branding
    val isFavorite: Boolean = false
)

@Entity(tableName = "rumors")
data class RumorEntity(
    @PrimaryKey val id: String,
    val playerName: String,
    val playerId: String,
    val fromClub: String,
    val toClub: String,
    val estimatedFee: String,
    val likelihood: Int, // percentage 0-100
    val description: String,
    val source: String,
    val upvotes: Int = 0,
    val downvotes: Int = 0,
    val dateStr: String, // e.g. "Bugün, 14:30"
    val isHot: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

object InitialData {
    val players = listOf(
        PlayerEntity(
            id = "p1",
            name = "Victor Osimhen",
            age = 27,
            position = "Santrafor",
            currentClub = "Galatasaray",
            nationality = "Nijerya",
            marketValue = "€110.00m",
            marketValueAmount = 110.0,
            goals = 18,
            assists = 5,
            matchesPlayed = 22,
            contractUntil = "2026",
            rating = 9.0,
            clubColorHex = "#E65100" // GS Amber Orange
        ),
        PlayerEntity(
            id = "p2",
            name = "Mauro Icardi",
            age = 33,
            position = "Santrafor",
            currentClub = "Galatasaray",
            nationality = "Arjantin",
            marketValue = "€15.00m",
            marketValueAmount = 15.0,
            goals = 16,
            assists = 6,
            matchesPlayed = 25,
            contractUntil = "2026",
            rating = 8.8,
            clubColorHex = "#E65100"
        ),
        PlayerEntity(
            id = "p3",
            name = "Edin Dzeko",
            age = 40,
            position = "Santrafor",
            currentClub = "Fenerbahçe",
            nationality = "Bosna Hersek",
            marketValue = "€3.50m",
            marketValueAmount = 3.5,
            goals = 14,
            assists = 4,
            matchesPlayed = 24,
            contractUntil = "2025",
            rating = 8.2,
            clubColorHex = "#0D47A1" // FB Navy Blue
        ),
        PlayerEntity(
            id = "p4",
            name = "Sebastian Szymański",
            age = 27,
            position = "On Numara",
            currentClub = "Fenerbahçe",
            nationality = "Polonya",
            marketValue = "€19.00m",
            marketValueAmount = 19.0,
            goals = 8,
            assists = 12,
            matchesPlayed = 28,
            contractUntil = "2027",
            rating = 8.4,
            clubColorHex = "#0D47A1"
        ),
        PlayerEntity(
            id = "p5",
            name = "Gedson Fernandes",
            age = 27,
            position = "Merkez Orta Saha",
            currentClub = "Beşiktaş",
            nationality = "Portekiz",
            marketValue = "€17.00m",
            marketValueAmount = 17.0,
            goals = 6,
            assists = 8,
            matchesPlayed = 26,
            contractUntil = "2027",
            rating = 8.5,
            clubColorHex = "#212121" // BJK Black
        ),
        PlayerEntity(
            id = "p6",
            name = "Rafa Silva",
            age = 33,
            position = "On Numara",
            currentClub = "Beşiktaş",
            nationality = "Portekiz",
            marketValue = "€14.00m",
            marketValueAmount = 14.0,
            goals = 12,
            assists = 10,
            matchesPlayed = 27,
            contractUntil = "2026",
            rating = 8.7,
            clubColorHex = "#212121"
        ),
        PlayerEntity(
            id = "p7",
            name = "Barış Alper Yılmaz",
            age = 26,
            position = "Sağ Kanat",
            currentClub = "Galatasaray",
            nationality = "Türkiye",
            marketValue = "€21.00m",
            marketValueAmount = 21.0,
            goals = 9,
            assists = 7,
            matchesPlayed = 30,
            contractUntil = "2027",
            rating = 8.6,
            clubColorHex = "#E65100"
        ),
        PlayerEntity(
            id = "p8",
            name = "Arda Güler",
            age = 21,
            position = "On Numara",
            currentClub = "Real Madrid",
            nationality = "Türkiye",
            marketValue = "€45.00m",
            marketValueAmount = 45.0,
            goals = 6,
            assists = 4,
            matchesPlayed = 15,
            contractUntil = "2029",
            rating = 8.9,
            clubColorHex = "#757575" // Madrid Gray/White
        ),
        PlayerEntity(
            id = "p9",
            name = "Erling Haaland",
            age = 25,
            position = "Santrafor",
            currentClub = "Manchester City",
            nationality = "Norveç",
            marketValue = "€200.00m",
            marketValueAmount = 200.0,
            goals = 36,
            assists = 6,
            matchesPlayed = 34,
            contractUntil = "2027",
            rating = 9.4,
            clubColorHex = "#00B0FF" // City Light Blue
        ),
        PlayerEntity(
            id = "p10",
            name = "Kylian Mbappé",
            age = 27,
            position = "Sol Kanat",
            currentClub = "Real Madrid",
            nationality = "Fransa",
            marketValue = "€180.00m",
            marketValueAmount = 180.0,
            goals = 28,
            assists = 8,
            matchesPlayed = 32,
            contractUntil = "2029",
            rating = 9.3,
            clubColorHex = "#757575"
        )
    )

    val rumors = listOf(
        RumorEntity(
            id = "r1",
            playerName = "Victor Osimhen",
            playerId = "p1",
            fromClub = "Galatasaray",
            toClub = "Chelsea",
            estimatedFee = "€75.00m",
            likelihood = 85,
            description = "Chelsea, Osimhen transferini bitirmek için Napoli ve Galatasaray ile son pazarlıkları yürütüyor. Oyuncu Londra'ya gitmeye oldukça sıcak bakıyor.",
            source = "Fabrizio Romano",
            upvotes = 342,
            downvotes = 12,
            dateStr = "Bugün, 14:30",
            isHot = true
        ),
        RumorEntity(
            id = "r2",
            playerName = "Arda Güler",
            playerId = "p8",
            fromClub = "Real Madrid",
            toClub = "Bayer Leverkusen",
            estimatedFee = "Kiralık",
            likelihood = 65,
            description = "Xabi Alonso, Arda Güler'i kadrosunda görmek istiyor. Real Madrid yönetimi, oyuncunun gelişim göstermesi için kiralama formülünü değerlendiriyor.",
            source = "Sky Sports",
            upvotes = 211,
            downvotes = 24,
            dateStr = "Bugün, 11:15",
            isHot = true
        ),
        RumorEntity(
            id = "r3",
            playerName = "Barış Alper Yılmaz",
            playerId = "p7",
            fromClub = "Galatasaray",
            toClub = "Arsenal",
            estimatedFee = "€35.00m",
            likelihood = 50,
            description = "Arsenal gözlemcileri Barış Alper'i son lig maçlarında canlı izledi. Arteta'nın fiziksel gücü ve çalışkanlığı sebebiyle oyuncuyu rotasyona dahil etmek istediği belirtiliyor.",
            source = "The Athletic",
            upvotes = 180,
            downvotes = 15,
            dateStr = "Dün, 18:45",
            isHot = false
        ),
        RumorEntity(
            id = "r4",
            playerName = "Mauro Icardi",
            playerId = "p2",
            fromClub = "Galatasaray",
            toClub = "River Plate",
            estimatedFee = "€12.00m",
            likelihood = 35,
            description = "Arjantin basınında çıkan iddialara göre Icardi, ailevi nedenlerden dolayı ülkesine dönmeyi planlıyor. Ancak Galatasaray yönetimi oyuncuyu elden çıkarmayı düşünmüyor.",
            source = "Ole",
            upvotes = 95,
            downvotes = 140,
            dateStr = "Dün, 12:00",
            isHot = false
        ),
        RumorEntity(
            id = "r5",
            playerName = "Erling Haaland",
            playerId = "p9",
            fromClub = "Manchester City",
            toClub = "Barcelona",
            estimatedFee = "€175.00m",
            likelihood = 20,
            description = "Laporta'nın gelecek seçimler öncesinde büyük bir transfer hamlesi olarak Haaland'ı düşündüğü öne sürüldü. Katalan ekibinin finansal durumu bu transferi zorlaştırıyor.",
            source = "Mundo Deportivo",
            upvotes = 78,
            downvotes = 190,
            dateStr = "2 gün önce",
            isHot = false
        )
    )
}
