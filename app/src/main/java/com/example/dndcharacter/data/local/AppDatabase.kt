package com.example.dndcharacter.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.dndcharacter.data.local.dao.CharacterDao
import com.example.dndcharacter.data.local.entity.CharacterEntity

@Database(
    entities = [CharacterEntity::class],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun characterDao(): CharacterDao
}
