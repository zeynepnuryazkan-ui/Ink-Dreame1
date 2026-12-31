package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalAccountEntity::class,
        ActiveSessionEntity::class,
        PlayerProfileEntity::class,
        ManuscriptEntity::class,
        PlayerPresenceEntity::class,
        ChatMessageEntity::class,
        SocialEventEntity::class,
        ShowcaseBookEntity::class,
        HomeFurnitureEntity::class,
        HomeWallEntity::class,
        SimRelationshipEntity::class,
        InventoryItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class InkDreamsDatabase : RoomDatabase() {
    abstract fun dao(): InkDreamsDao

    companion object {
        @Volatile
        private var INSTANCE: InkDreamsDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN contractYears INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN edition INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN revisionRequired INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN revisionNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN signingEventDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN pendingRoyalty INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): InkDreamsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InkDreamsDatabase::class.java,
                    "ink_and_dreams_local.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
