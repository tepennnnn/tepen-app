package com.example.voicelab.data

import com.google.gson.annotations.SerializedName
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class TtsRequest(val text: String, val voice: String)
data class CloneTtsRequest(val text: String, @SerializedName("speaker_id") val speakerId: String)
data class ReelRequest(
    val script: String,
    val mood: String,
    val voice: String,
    val rate: String = "-10%",
    val pitch: String = "-5Hz",
    @SerializedName("image_description") val imageDescription: String? = null,
    @SerializedName("google_font_css_url") val googleFontCssUrl: String? = null,
)

data class VoicesResponse(val voices: List<String>)

interface ApiService {
    @POST("tts")
    suspend fun generateTts(@Body request: TtsRequest): Response<ResponseBody>

    @POST("clone-tts")
    suspend fun generateCloneTts(@Body request: CloneTtsRequest): Response<ResponseBody>

    @POST("reel")
    suspend fun generateReel(@Body request: ReelRequest): Response<ResponseBody>

    @GET("voices")
    suspend fun listVoices(): Response<VoicesResponse>
}
