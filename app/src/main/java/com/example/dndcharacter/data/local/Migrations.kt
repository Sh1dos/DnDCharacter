package com.example.dndcharacter.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE characters ADD COLUMN lastViewedAt INTEGER NOT NULL DEFAULT 0"
        )
    }
}


val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            "ALTER TABLE characters " +
                    "ADD COLUMN subraceId TEXT"
        )

        val bonusColumns = listOf(
            "racialStrengthBonus",
            "racialDexterityBonus",
            "racialConstitutionBonus",
            "racialIntelligenceBonus",
            "racialWisdomBonus",
            "racialCharismaBonus"
        )

        bonusColumns.forEach { column ->

            db.execSQL(
                "ALTER TABLE characters " +
                        "ADD COLUMN $column " +
                        "INTEGER NOT NULL DEFAULT 0"
            )
        }
    }
}
