package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    @Query("SELECT * FROM workouts ORDER BY builtIn ASC, createdAtMillis DESC")
    fun observeAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun countWorkouts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkouts(items: List<WorkoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(item: WorkoutEntity): Long

    @Query("UPDATE workouts SET inPrivateLibrary = :inPrivate, inTodayPlan = CASE WHEN :inPrivate = 0 THEN 0 ELSE inTodayPlan END WHERE id = :id")
    suspend fun setInPrivateLibrary(id: Long, inPrivate: Boolean)

    @Query("UPDATE workouts SET inTodayPlan = :inToday WHERE id = :id")
    suspend fun setInTodayPlan(id: Long, inToday: Boolean)

    @Query("DELETE FROM workouts WHERE id = :id AND builtIn = 0")
    suspend fun deleteCustomWorkout(id: Long)

    @Query("SELECT * FROM workout_logs ORDER BY createdAtMillis DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLogById(id: Long)
}
