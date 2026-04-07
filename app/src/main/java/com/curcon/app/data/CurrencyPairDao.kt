package com.curcon.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyPairDao {
    @Query("SELECT * FROM currency_pairs ORDER BY id ASC")
    fun getAll(): Flow<List<CurrencyPair>>

    @Query("SELECT * FROM currency_pairs WHERE id = :id")
    suspend fun getById(id: Long): CurrencyPair?

    @Insert
    suspend fun insert(pair: CurrencyPair): Long

    @Update
    suspend fun update(pair: CurrencyPair)

    @Delete
    suspend fun delete(pair: CurrencyPair)
}
