package com.example.siceboy.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siceboy.data.local.pojos.CargaEntity

@Dao
interface CargaDao {
    @Query("SELECT * FROM carga_academica")
    suspend fun getCargaLocal(): List<CargaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCarga(materias: List<CargaEntity>)

    @Query("DELETE FROM carga_academica")
    suspend fun clearCarga()
}