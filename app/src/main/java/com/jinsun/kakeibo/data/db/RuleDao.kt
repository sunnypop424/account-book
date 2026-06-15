package com.jinsun.kakeibo.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.jinsun.kakeibo.data.model.RuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {

    @Insert
    suspend fun insert(rule: RuleEntity)

    @Delete
    suspend fun delete(rule: RuleEntity)

    @Query("SELECT * FROM rules ORDER BY priority DESC, LENGTH(keyword) DESC")
    fun observeAll(): Flow<List<RuleEntity>>

    @Query("SELECT * FROM rules ORDER BY priority DESC, LENGTH(keyword) DESC")
    suspend fun getAll(): List<RuleEntity>

    @Query("SELECT COUNT(*) FROM rules")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM rules WHERE keyword = :keyword")
    suspend fun countByKeyword(keyword: String): Int
}
