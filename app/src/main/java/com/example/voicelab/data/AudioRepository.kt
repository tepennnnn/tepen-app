package com.example.voicelab.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.voicelab.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class AudioRepository(private val context: Context) {

    private var apiService: ApiService? = null
    private var currentBaseUrl: String? = null
    private var currentApiKey: String? = null

    private fun getApiService(baseUrl: String, apiKey: String?): ApiService {
        if (apiService == null || (currentBaseUrl != baseUrl) || (currentApiKey != apiKey)) {
            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.BASIC
                }
            }

            val clientBuilder = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)

            if (!apiKey.isNullOrBlank()) {
                clientBuilder.addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("X-API-Key", apiKey)
                        .build()
                    chain.proceed(request)
                }
            }

            val client = clientBuilder.build()

            val retrofit = Retrofit.Builder()
                .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiService = retrofit.create(ApiService::class.java)
            currentBaseUrl = baseUrl
            currentApiKey = apiKey
        }
        return apiService!!
    }

    suspend fun generateTts(baseUrl: String, apiKey: String?, text: String, voice: String): Result<File> {
        return try {
            val service = getApiService(baseUrl, apiKey)
            val response = service.generateTts(TtsRequest(text, voice))
            handleResponse(response, "generated_audio.mp3")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateCloneTts(baseUrl: String, apiKey: String?, text: String, speakerId: String): Result<File> {
        return try {
            val service = getApiService(baseUrl, apiKey)
            val response = service.generateCloneTts(CloneTtsRequest(text, speakerId))
            handleResponse(response, "generated_audio.mp3")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateReel(
        baseUrl: String,
        apiKey: String?,
        script: String,
        mood: String,
        voice: String,
        rate: String,
        pitch: String,
        imageDescription: String? = null,
        googleFontCssUrl: String? = null,
    ): Result<File> {
        return try {
            val service = getApiService(baseUrl, apiKey)
            val response = service.generateReel(
                ReelRequest(
                    script = script,
                    mood = mood,
                    voice = voice,
                    rate = rate,
                    pitch = pitch,
                    imageDescription = imageDescription,
                    googleFontCssUrl = googleFontCssUrl,
                ),
            )
            handleResponse(response, "generated_reel.mp4")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listVoices(baseUrl: String, apiKey: String?): Result<List<String>> {
        return try {
            val service = getApiService(baseUrl, apiKey)
            val response = service.listVoices()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.voices)
                } else {
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                val errorText = try {
                    response.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                val message = buildString {
                    append("API Error: ${response.code()}")
                    if (!errorText.isNullOrBlank()) {
                        append(" - ")
                        append(errorText.take(500))
                    }
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun handleResponse(response: retrofit2.Response<okhttp3.ResponseBody>, fileName: String): Result<File> {
        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                val file = File(context.cacheDir, fileName)
                FileOutputStream(file).use { fos ->
                    fos.write(body.bytes())
                }
                Result.success(file)
            } else {
                Result.failure(Exception("Empty response body"))
            }
        } else {
            val errorText = try {
                response.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            val message = buildString {
                append("API Error: ${response.code()}")
                if (!errorText.isNullOrBlank()) {
                    append(" - ")
                    append(errorText.take(500))
                }
            }
            Result.failure(Exception(message))
        }
    }

    fun downloadFile(file: File, mimeType: String, prefix: String): Result<String> {
        return try {
            val extension = if (mimeType.contains("audio")) "mp3" else "mp4"
            val fileName = "${prefix}_${System.currentTimeMillis()}.$extension"
            val resolver = context.contentResolver

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                
                // Use MediaStore.Downloads for API 29+ to avoid "directory not allowed" errors
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                
                val uri = resolver.insert(collection, contentValues)
                uri?.let {
                    resolver.openOutputStream(it).use { outputStream ->
                        file.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream!!)
                        }
                    }
                    Result.success("File saved to Downloads")
                } ?: Result.failure(Exception("Failed to create MediaStore entry"))
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val destFile = File(downloadsDir, fileName)
                file.copyTo(destFile, overwrite = true)
                Result.success("File saved to Downloads")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
