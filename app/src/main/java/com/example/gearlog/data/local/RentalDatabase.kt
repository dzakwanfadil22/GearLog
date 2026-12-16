package com.example.gearlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RentalEntity::class, GearItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class RentalDatabase : RoomDatabase() {

    abstract fun rentalDao(): RentalDao
    abstract fun gearItemDao(): GearItemDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """CREATE TABLE IF NOT EXISTS `gear_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `dailyRate` INTEGER NOT NULL,
                        `stock` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `imageUri` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )""".trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE rentals ADD COLUMN gearItemId INTEGER")
                database.execSQL("ALTER TABLE rentals ADD COLUMN imageUri TEXT")
            }
        }

        @Volatile
        private var INSTANCE: RentalDatabase? = null

        fun getDatabase(context: Context): RentalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RentalDatabase::class.java,
                    "gearlog_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
