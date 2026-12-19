package com.example.gamebacklog.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "games",
    indices = [Index(value = ["steamAppId"], unique = true)]
)
data class Game(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val platform: String,
    val status: String = "Backlog",
    val hours: Int = 0,
    val steamAppId: Int? = null,
    val coverUrl: String? = null,
    val genre: String = "",
    val notes: String = "",
    val rating: Int = 0
)