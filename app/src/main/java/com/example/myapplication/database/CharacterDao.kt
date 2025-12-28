package com.example.myapplication.database;


import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.entities.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters")
    fun getAllCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters ORDER BY page DESC LIMIT 1")
    fun getLastPageCharacter(): CharacterEntity?

    @Query("SELECT * FROM characters")
    fun getAll(): List<CharacterEntity>


    @Query("SELECT * FROM characters WHERE name = :name")
    suspend fun getCharacterByName(name: String): CharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: CharacterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(characters: List<CharacterEntity>)

    @Delete
    suspend fun delete(user: CharacterEntity)

    @Query("DELETE FROM characters")
    suspend fun deleteAllCharacters()

    @Update
    suspend fun update(user: CharacterEntity)
}