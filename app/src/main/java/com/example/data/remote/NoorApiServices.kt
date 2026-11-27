package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranSurahResponse(
    val code: Int,
    val status: String,
    val data: AlQuranSurahData?
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahData(
    val number: Int,
    val name: String,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1,
    val hizbQuarter: Int = 1
)

@JsonClass(generateAdapter = true)
data class AlQuranSearchResponse(
    val code: Int,
    val status: String,
    val data: AlQuranSearchData?
)

@JsonClass(generateAdapter = true)
data class AlQuranSearchData(
    val count: Int = 0,
    val matches: List<AlQuranSearchMatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranSearchMatchDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: AlQuranMatchSurahDto
)

@JsonClass(generateAdapter = true)
data class AlQuranMatchSurahDto(
    val number: Int,
    val name: String
)

interface AlQuranApiService {
    @GET("surah/{surahNumber}/{edition}")
    suspend fun getSurahEdition(
        @Path("surahNumber") surahNumber: Int,
        @Path("edition") edition: String
    ): AlQuranSurahResponse

    @GET("search/{keyword}/all/quran-simple-clean")
    suspend fun searchQuran(
        @Path("keyword") keyword: String
    ): AlQuranSearchResponse
}

@JsonClass(generateAdapter = true)
data class AlAdhanTimingsResponse(
    val code: Int,
    val data: AlAdhanData?
)

@JsonClass(generateAdapter = true)
data class AlAdhanData(
    val timings: AlAdhanTimings
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    @Json(name = "Fajr") val fajr: String,
    @Json(name = "Sunrise") val sunrise: String,
    @Json(name = "Dhuhr") val dhuhr: String,
    @Json(name = "Asr") val asr: String,
    @Json(name = "Maghrib") val maghrib: String,
    @Json(name = "Isha") val isha: String
)

interface AlAdhanApiService {
    @GET("timings")
    suspend fun getTimings(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int
    ): AlAdhanTimingsResponse
}

object NoorNetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val quranApi: AlQuranApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    val alAdhanApi: AlAdhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlAdhanApiService::class.java)
    }
}
