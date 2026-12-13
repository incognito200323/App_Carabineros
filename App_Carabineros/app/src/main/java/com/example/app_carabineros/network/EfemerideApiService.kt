package com.example.app_carabineros.network

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class WikipediaSummaryResponse(
    val title: String? = null,
    val extract: String? = null,
    val description: String? = null
)

interface EfemerideApiService {
    @GET("api/rest_v1/page/summary/{titulo}")
    suspend fun obtenerResumenTema(
        @Path("titulo") titulo: String
    ): Response<WikipediaSummaryResponse>
}

object EfemerideRetrofitClient {
    private const val BASE_URL = "https://es.wikipedia.org/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "EsfocarAcademicoApp/1.0 (Android; contacto@duocuc.cl)")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    val api: EfemerideApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EfemerideApiService::class.java)
    }
}