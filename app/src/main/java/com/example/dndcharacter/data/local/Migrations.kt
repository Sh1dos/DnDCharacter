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

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN extraLanguageIds TEXT")
        db.execSQL("ALTER TABLE characters ADD COLUMN dragonAncestryId TEXT")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN subclassId TEXT")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN fightingStyleId TEXT")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN classChoiceIds TEXT")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN skillIds TEXT")
        db.execSQL("ALTER TABLE characters ADD COLUMN featId TEXT")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN playState TEXT")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE characters ADD COLUMN journal TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE characters ADD COLUMN appliedActions TEXT NOT NULL DEFAULT ''")
    }
}
