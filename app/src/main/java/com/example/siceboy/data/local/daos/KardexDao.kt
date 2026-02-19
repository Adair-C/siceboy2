package com.example.siceboy.data.local.daos

import androidx.room.*
import com.example.siceboy.data.local.pojos.KardexEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KardexDao {

    @Query("SELECT * FROM kardex ORDER BY semestre ASC")
    fun getKardexFlow(): Flow<List<KardexEntity>>

    @Query("SELECT * FROM kardex ORDER BY semestre ASC")
    suspend fun getKardexLocal(): List<KardexEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKardex(materias: List<KardexEntity>)

    @Query("DELETE FROM kardex")
    suspend fun clearKardex()
}