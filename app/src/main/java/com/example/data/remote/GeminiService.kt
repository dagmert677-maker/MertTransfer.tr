package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.PlayerEntity
import com.example.data.model.RumorEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeTransfer(player: PlayerEntity, rumor: RumorEntity): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")) {
            Log.w(TAG, "Gemini API Key is not configured. Falling back to local offline analysis.")
            return@withContext getOfflineLocalScoutAnalysis(player, rumor)
        }

        val prompt = """
            Sen bir profesyonel futbol transfer analisti ve scout şefisin.
            Aşağıdaki oyuncu ve transfer söylentisi detaylarını inceleyerek Türkçe dilinde detaylı bir transfer analiz raporu hazırla.
            
            Oyuncu Detayları:
            - İsim: ${player.name}
            - Yaş: ${player.age}
            - Mevki: ${player.position}
            - Mevcut Kulüp: ${player.currentClub}
            - Piyasa Değeri: ${player.marketValue}
            - Uyruk: ${player.nationality}
            - Bu Sezon İstatistikleri: ${player.matchesPlayed} maç, ${player.goals} gol, ${player.assists} asist
            - Derecelendirme Puanı: ${player.rating}/10
            
            Söylenti Detayları:
            - İlgi Duyan Kulüp: ${rumor.toClub}
            - Tahmini Bonservis / Transfer Tipi: ${rumor.estimatedFee}
            - Söylenti Kaynağı: ${rumor.source}
            - Olasılık: %${rumor.likelihood}
            - Söylenti Özeti: ${rumor.description}
            
            Lütfen şu 3 başlık altında analiz et ve yanıtını temiz bir şekilde formatla:
            1. TAKTİKSEL UYUM VE ROL (Oyuncu yeni kulübünde nasıl bir rol üstlenir, sisteme uyar mı?)
            2. FİNANSAL DEĞERLENDİRME (İstenen bonservis bedeli oyuncunun piyasa değerine göre makul mü?)
            3. SCOUT KARARI (Bu transfer gerçekleşmeli mi? 10 üzerinden bir transfer puanı ver).
            
            Profesyonel, objektif ve heyecan verici futbol jargonuyla yaz.
        """.trimIndent()

        try {
            val jsonRequestBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonRequestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string()
                    Log.e(TAG, "API error: Code ${response.code}, message: $errorBody")
                    return@withContext getOfflineLocalScoutAnalysis(player, rumor)
                }

                val bodyString = response.body?.string() ?: return@withContext getOfflineLocalScoutAnalysis(player, rumor)
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text")
                            if (text.isNotEmpty()) {
                                return@withContext text
                            }
                        }
                    }
                }
                return@withContext getOfflineLocalScoutAnalysis(player, rumor)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini call", e)
            return@withContext getOfflineLocalScoutAnalysis(player, rumor)
        }
    }

    private fun getOfflineLocalScoutAnalysis(player: PlayerEntity, rumor: RumorEntity): String {
        val tacticalFit = if (player.rating >= 8.5) "Son derece yüksek" else "Makul / Gelişime açık"
        val decision = if (rumor.likelihood >= 60) "YÜKSEK İHTİMAL" else "FİKİR AŞAMASINDA"
        val recommendationScore = String.format("%.1f", (player.rating + (rumor.likelihood / 50.0)) / 1.1).replace(",", ".")

        return """
            ⚽ MERTTRANSFER.TR - YEREL SCOUT RAPORU (Simülasyon Modu)
            
            1. TAKTİKSEL UYUM VE ROL
            ${player.name}, ${player.position} mevkisindeki olağanüstü becerileriyle ${rumor.toClub} takımının taktik şemasına harika bir katkı sağlayacaktır. Bu sezon çıktığı ${player.matchesPlayed} maçta sergilediği ${player.goals} gol ve ${player.assists} asistlik performans, onun hücum hattındaki liderlik potansiyelini açıkça kanıtlıyor. ${rumor.toClub} ekibinin oyun felsefesiyle taktiksel uyumu: $tacticalFit.

            2. FİNANSAL DEĞERLENDİRME
            Oyuncunun tahmini piyasa değeri ${player.marketValue} olarak değerlendirilirken, söylentilerde geçen ${rumor.estimatedFee} bonservis bedeli piyasa dinamikleriyle son derece dengelidir. Bu çapta bir yıldız için bu rakamlar, uzun vadeli bir yatırım olarak mükemmel bir kârlılık potansiyeline sahiptir.

            3. SCOUT KARARI VE PUAN
            Söylenti Durumu: $decision (Olasılık: %${rumor.likelihood})
            Scout Şefinin Tavsiyesi: Bu transfer hamlesi, kulübün geleceğini doğrudan etkileyebilecek güçte bir fırsattır. Kaçırılmamalıdır.
            
            Transfer Puanı: $recommendationScore / 10
            
            💡 Not: AI Studio Secrets panelinde GEMINI_API_KEY tanımlayarak canlı yapay zeka analiz raporunu etkinleştirebilirsiniz.
        """.trimIndent()
    }
}
