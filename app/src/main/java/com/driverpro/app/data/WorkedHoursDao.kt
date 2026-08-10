package com.driverpro.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkedHoursDao {

    @Query(
        """
        SELECT * FROM worked_hours
        WHERE dateMillis = :dateMillis
        LIMIT 1
        """
    )
    fun observeDay(
        dateMillis: Long
    ): Flow<WorkedHours?>

    @Query(
        """
        SELECT * FROM worked_hours
        ORDER BY dateMillis DESC
        """
    )
    fun observeAll(): Flow<List<WorkedHours>>

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun upsert(
        workedHours: WorkedHours
    )

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertAll(
        workedHours: List<WorkedHours>
    )

    @Query(
        """
        DELETE FROM worked_hours
        WHERE dateMillis = :dateMillis
        """
    )
    suspend fun delete(
        dateMillis: Long
    )

    @Query(
        """
        SELECT * FROM worked_hours
        WHERE dateMillis = :dateMillis
        LIMIT 1
        """
    )
    suspend fun getDay(
        dateMillis: Long
    ): WorkedHours?

    @Query(
        """
        SELECT COALESCE(SUM(totalMinutes), 0)
        FROM worked_hours
        WHERE dateMillis >= :from
        AND dateMillis < :until
        """
    )
    suspend fun totalMinutesBetween(
        from: Long,
        until: Long
    ): Int

    @Query("DELETE FROM worked_hours")
    suspend fun deleteAll()
}