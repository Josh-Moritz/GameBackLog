package com.example.gamebacklog.repository

import com.example.gamebacklog.data.Game
import com.example.gamebacklog.data.GameDao
import com.example.gamebacklog.network.SteamClient

class GameRepository(private val gameDao: GameDao) {

    val allGames = gameDao.getAllGames()

    suspend fun addGame(game: Game) {
        gameDao.insertGame(game)
    }

    suspend fun updateGame(game: Game) {
        gameDao.updateGame(game)
    }

    suspend fun deleteGame(game: Game) {
        gameDao.deleteGame(game)
    }

    suspend fun getGameById(id: Int): Game? {
        return gameDao.getGameById(id)
    }

    suspend fun getSteamGame(appId: Int): Game? {
        return gameDao.getSteamGame(appId)
    }

    suspend fun importSteamGames(
        steamId: String
    ): Int {

        val response = SteamClient.api
            .getOwnedGames(steamId)

        val steamGames = response.response.games
            ?: emptyList()

        var importedCount = 0

        for (steamGame in steamGames) {

            val existingGame = gameDao.getSteamGame(
                steamGame.appid
            )

            if (existingGame == null) {

                val newGame = Game(
                    title = steamGame.name
                        ?: "Steam Game ${steamGame.appid}",

                    platform = "PC",

                    status = "Backlog",

                    hours = steamGame.playtime_forever / 60,

                    steamAppId = steamGame.appid,

                    coverUrl =
                        "https://cdn.cloudflare.steamstatic.com/" +
                                "steam/apps/${steamGame.appid}/header.jpg"
                )

                val insertedId = gameDao.insertGame(newGame)

                if (insertedId != -1L) {
                    importedCount++
                }
            }
        }

        return importedCount
    }
}