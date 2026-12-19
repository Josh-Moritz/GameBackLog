package com.example.gamebacklog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamebacklog.data.Game
import com.example.gamebacklog.data.GameDatabase
import com.example.gamebacklog.repository.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class GameViewModel(application: Application) :
    AndroidViewModel(application) {

    private val _isImporting = MutableStateFlow(false)
    val isImporting = _isImporting.asStateFlow()

    private val _importMessage =
        MutableStateFlow<String?>(null)

    val importMessage = _importMessage.asStateFlow()
    private val repository = GameRepository(
        GameDatabase.getDatabase(application).gameDao()
    )

    val games = repository.allGames.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addGame(game: Game) {
        viewModelScope.launch {
            repository.addGame(game)
        }
    }

    fun updateGame(game: Game) {
        viewModelScope.launch {
            repository.updateGame(game)
        }
    }

    fun deleteGame(game: Game) {
        viewModelScope.launch {
            repository.deleteGame(game)
        }
    }

    fun importSteamLibrary(steamId: String) {

        if (_isImporting.value) return

        if (steamId.length != 17 ||
            !steamId.all { it.isDigit() }
        ) {
            _importMessage.value = "Invalid SteamID64."
            return
        }

        viewModelScope.launch {

            _isImporting.value = true
            _importMessage.value = null

            try {

                val count = repository.importSteamGames(
                    steamId
                )

                _importMessage.value =
                    if (count == 0) {
                        "No new games to import."
                    } else {
                        "Successfully imported $count games."
                    }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                _importMessage.value = when (e.code()) {
                    403 -> "Steam library unavailable. " +
                            "Check your privacy settings."

                    400 -> "Invalid SteamID64."

                    else -> "Server error: ${e.code()}"
                }

            } catch (e: Exception) {

                android.util.Log.e("SteamImport", "Import failed", e)

                _importMessage.value =
                    "${e.javaClass.simpleName}: ${e.message}"

            } finally {

                _isImporting.value = false
            }
        }
    }

    fun clearImportMessage() {
        _importMessage.value = null
    }

}