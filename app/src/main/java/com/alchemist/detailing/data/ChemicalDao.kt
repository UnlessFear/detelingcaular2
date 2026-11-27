package com.alchemist.detailing.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChemicalDao {
    @Query("SELECT * FROM chemicals ORDER BY category, brand, name")
    fun observeAll(): Flow<List<ChemicalEntity>>

    @Query("SELECT * FROM chemicals WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChemicalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChemicalEntity): Long

    @Update
    suspend fun update(entity: ChemicalEntity)

    @Delete
    suspend fun delete(entity: ChemicalEntity)

    @Query("UPDATE chemicals SET remainingMl = :remaining WHERE id = :id")
    suspend fun updateRemaining(id: Long, remaining: Double)

    @Query("SELECT COUNT(*) FROM chemicals")
    suspend fun count(): Int
}
