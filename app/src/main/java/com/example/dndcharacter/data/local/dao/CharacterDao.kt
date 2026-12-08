package com.example.dndcharacter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dndcharacter.data.local.entity.CharacterEntity
import com.example.dndcharacter.data.local.entity.CharacterUpdate
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {

    @Query("SELECT * FROM characters ORDER BY id DESC")
    fun getAllCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getCharacterById(id: Long): CharacterEntity?

    @Query(
        "UPDATE characters SET lastViewedAt = :timestamp WHERE id = :id"
    )
    suspend fun markAsViewed(id: Long, timestamp: Long)

    @Query(
        "SELECT * FROM characters WHERE lastViewedAt > 0 ORDER BY lastViewedAt DESC LIMIT 5"
    )
    fun getRecentlyViewed(): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: CharacterEntity): Long

    @Update(entity = CharacterEntity::class)
    suspend fun updateCharacter(character: CharacterUpdate)

    @Query("UPDATE characters SET currentHp = MAX(0, MIN(:maximum, :hp)), maxHp = :maximum, level = :level, experience = MAX(0, :xp), playState = :state WHERE id = :id")
    suspend fun updatePlay(id: Long, hp: Int, xp: Int, state: String, level: Int, maximum: Int)

    @Query("UPDATE characters SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("UPDATE characters SET journal = :text WHERE id = :id")
    suspend fun updateJournal(id: Long, text: String)

    @Query("UPDATE characters SET currentHp = :hp, maxHp = :maximum, level = :level, experience = :xp, playState = :state, appliedActions = :receipts WHERE id = :id")
    suspend fun applyAction(id: Long, hp: Int, maximum: Int, level: Int, xp: Int, state: String, receipts: String)

    @Delete
    suspend fun deleteCharacter(character: CharacterEntity)
}
