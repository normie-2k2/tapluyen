package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WorkoutEntity::class, WorkoutLogEntity::class],
    version = 5,
    exportSchema = false
)
abstract class NhipTapDatabase : RoomDatabase() {
    abstract fun fitnessDao(): FitnessDao

    companion object {
        @Volatile
        private var INSTANCE: NhipTapDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN sets INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE workouts ADD COLUMN muscleGroupsSerialized TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN reps INTEGER NOT NULL DEFAULT 12")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN totalReps INTEGER NOT NULL DEFAULT 36")
                db.execSQL("ALTER TABLE workouts ADD COLUMN betweenWorkoutRestSeconds INTEGER NOT NULL DEFAULT 60")
                db.execSQL("UPDATE workouts SET totalReps = CASE WHEN reps * sets > 0 THEN reps * sets ELSE 36 END")
            }
        }

        fun getInstance(context: Context): NhipTapDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NhipTapDatabase::class.java,
                    "nhiptap_local.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
