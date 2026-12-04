package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ComparisonDao {
    @Query("SELECT * FROM comparisons ORDER BY isCustom DESC, id ASC")
    fun observeAllComparisons(): Flow<List<ComparisonEntity>>

    @Query("SELECT * FROM comparisons WHERE id = :id LIMIT 1")
    fun observeComparisonById(id: Long): Flow<ComparisonEntity?>

    @Query("SELECT * FROM comparisons WHERE id = :id LIMIT 1")
    suspend fun getComparisonById(id: Long): ComparisonEntity?

    @Query("SELECT COUNT(*) FROM comparisons")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ComparisonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ComparisonEntity>)

    @Update
    suspend fun update(entity: ComparisonEntity)

    @Query("DELETE FROM comparisons WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM comparisons")
    suspend fun deleteAll()
}
