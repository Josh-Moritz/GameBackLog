package com.example.gamebacklog.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface SteamApi {
    @GET("games/{steamId}")
    suspend fun getOwnedGames(
        @Path("steamId") steamId: String
    ): SteamResponse
}

object SteamClient {

    private const val BASE_URL =
        "http://127.0.0.1:5000/"

    val api: SteamApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(SteamApi::class.java)
    }
}