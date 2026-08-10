package com.driverpro.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow


@Dao
interface ProfileDao {

    @Query("SELECT * FROM driver_profile WHERE id = 1")
    fun observe(): Flow<DriverProfile?>

    @Upsert
    suspend fun upsert(profile: DriverProfile)

    @Query("DELETE FROM driver_profile")
    suspend fun deleteAll()
}


@Dao
interface GoalsDao {

    @Query("SELECT * FROM goals WHERE id = 1")
    fun observe(): Flow<Goals?>

    @Upsert
    suspend fun upsert(goals: Goals)

    @Query("DELETE FROM goals")
    suspend fun deleteAll()
}


@Dao
interface EarningDao {

    @Query(
        "SELECT * FROM earnings ORDER BY dateMillis DESC, hour DESC, minute DESC"
    )
    fun observeAll(): Flow<List<Earning>>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM earnings
            WHERE platform = :platform
            AND amount = :amount
            AND km = :km
            AND minutes = :minutes
            AND hour = :hour
            AND minute = :minute
        )
        """
    )
    suspend fun existsDuplicate(
        platform: String,
        amount: Double,
        km: Double,
        minutes: Int,
        hour: Int,
        minute: Int
    ): Boolean

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insert(
        earning: Earning
    )

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertAll(
        earnings: List<Earning>
    )

    @Delete
    suspend fun delete(
        earning: Earning
    )

    @Query("DELETE FROM earnings")
    suspend fun deleteAll()
}


@Dao
interface ExpenseDao {

    @Query(
        "SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC"
    )
    fun observeAll(): Flow<List<Expense>>

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insert(
        expense: Expense
    )

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertAll(
        expenses: List<Expense>
    )

    @Delete
    suspend fun delete(
        expense: Expense
    )

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}