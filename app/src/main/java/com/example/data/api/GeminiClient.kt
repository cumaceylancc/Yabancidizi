package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun chatWithDiziExpert(prompt: String, history: List<Pair<String, String>>, userFavorites: List<String>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            return getOfflineFallbackResponse(prompt)
        }

        // Prepare conversation format
        val conversationHistory = mutableListOf<Content>()
        
        // Add historical chat messages
        history.forEach { (sender, msg) ->
            conversationHistory.add(
                Content(parts = listOf(Part(text = msg)))
            )
        }
        
        // Add the current prompt
        conversationHistory.add(Content(parts = listOf(Part(text = prompt))))

        val favoritesText = if (userFavorites.isNotEmpty()) {
            "Kullanıcının favori yabancı dizileri: ${userFavorites.joinToString(", ")}."
        } else {
            "Kullanıcının henüz favori dizisi yok."
        }

        // Set system instruction for cinema flavor
        val systemInstruction = Content(
            parts = listOf(
                Part(
                    text = """
                        Sen 'Yabancı Dizi' mobil uygulamasının profesyonel, cana yakın ve bilgili yapay zekâ dizi danışmanısın.
                        Adın 'DiziBot'. Görevin, kullanıcılara yabancı diziler hakkında önerilerde bulunmak, sorularını yanıtlamak, 
                        istenen temaya uygun diziler önermek veya dizilerin finallerini, teorilerini açıklamaktır (spoiler uyarısı vererek!).
                        Her zaman Türkçe cevap ver. Esprili, sinemasever ve samimi bir üslup kullan.
                        $favoritesText
                        
                        Cevaplarını güzel Markdown listeleriyle, dizi isimlerini kalın formatta (**Wednesday**, **Breaking Bad** vb.) yazacak şekilde süsle.
                        Önerdiğin dizilerin IMDb puanlarını ve yayın yıllarını da belirt.
                    """.trimIndent()
                )
            )
        )

        val request = GenerateContentRequest(
            contents = conversationHistory,
            systemInstruction = systemInstruction
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Yapay zekâ yanıt oluşturamadı. Lütfen tekrar sor."
        } catch (e: Exception) {
            "Bağlantı hatası: ${e.localizedMessage}. Çevrimdışı modda DiziBot hazır!"
        }
    }

    private fun getOfflineFallbackResponse(prompt: String): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("merhaba") || lowerPrompt.contains("selam") -> {
                "Merhaba sinemasever! Ben **DiziBot**. Şu anda cihazınızda aktif bir Gemini API anahtarı ayarlanmamış, bu yüzden çevrimdışı tıpış tıpış moddayım.\n\nYine de, size popüler diziler olan **Breaking Bad**, **Stranger Things** veya **Wednesday** hakkında öneri yapabilirim. Neyi merak ediyorsunuz?"
            }
            lowerPrompt.contains("drama") || lowerPrompt.contains("suç") || lowerPrompt.contains("breaking bad") -> {
                "Sana kesinlikle **Breaking Bad** önerebilirim! (IMDb: 9.5). Bir kimya öğretmeninin uyuşturucu baronuna dönüşümünü ele alan bu başyapıt, dram ve gerilim kategorilerinin zirvesidir."
            }
            lowerPrompt.contains("bilim kurgu") || lowerPrompt.contains("gizem") || lowerPrompt.contains("stranger things") -> {
                "Gizem yüklü maceralar seviyorsan **Stranger Things** (IMDb: 8.7) harika bir seçim. 80'lerin nostaljisini, canavarları ve dostluğu harika harmanlıyor."
            }
            lowerPrompt.contains("komedi") || lowerPrompt.contains("fantastik") || lowerPrompt.contains("wednesday") -> {
                "Eğlenceli ve gotik bir macera arıyorsan **Wednesday** (IMDb: 8.1) tam sana göre! Nevermore Akademisindeki cinayetleri çözen asabi bir dahi kızı izleyeceksin."
            }
            else -> {
                "Harika bir dizi sorusu! Çevrimdışıyım ancak size önerim kesinlikle kataloğumuzdaki **The Last of Us** (IMDb: 8.8) veya sırlar dolu **Dark** (IMDb: 8.8) olacaktır. \n\n*İpucu: AI Studio Secrets panelinden 'GEMINI_API_KEY' girerek bu akıllı asistanı tam kapasiteli canlandırabilirsiniz!*"
            }
        }
    }
}
