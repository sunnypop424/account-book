package com.jinsun.kakeibo.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.jinsun.kakeibo.data.model.RecurringEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringDao {

    @Insert
    suspend fun insert(item: RecurringEntity)

    @Delete
    suspend fun delete(item: RecurringEntity)

    @Query("SELECT * FROM recurring ORDER BY dayOfMonth ASC, name ASC")
    fun observeAll(): Flow<List<RecurringEntity>>

    @Query("SELECT * FROM recurring")
    suspend fun getAll(): List<RecurringEntity>
}
