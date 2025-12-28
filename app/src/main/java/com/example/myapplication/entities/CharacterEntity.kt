package com.example.myapplication.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters" )
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true)
    val uId: Long = 0,
    @ColumnInfo(name = "name")

    val name: String?,
    @ColumnInfo(name = "culture")
        val culture: String?,
    @ColumnInfo(name = "born")
        val born: String?,
    @ColumnInfo(name = "page")

    val page: Int
) {}