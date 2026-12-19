package com.example.gamebacklog.network

data class SteamResponse(
    val response: SteamLibrary
)

data class SteamLibrary(
    val game_count: Int = 0,
    val games: List<SteamGame>? = null
)

data class SteamGame(
    val appid: Int,
    val name: String?,
    val playtime_forever: Int = 0
)