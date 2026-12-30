package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 3,
    exportSchema = false
)
abstract class InkDreamsDatabase : RoomDatabase() {
    abstract fun dao(): InkDreamsDao

    companion object {
        @Volatile
        private var INSTANCE: InkDreamsDatabase? = null

        fun getInstance(context: Context): InkDreamsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InkDreamsDatabase::class.java,
                    "ink_and_dreams_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
