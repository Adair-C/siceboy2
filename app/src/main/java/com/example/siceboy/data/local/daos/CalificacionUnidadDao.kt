package com.example.siceboy.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalificacionUnidadDao {

    @Query("SELECT * FROM calificaciones_unidades")
    fun getCalificacionesFlow(): Flow<List<CalificacionUnidadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalificaciones(calificaciones: List<CalificacionUnidadEntity>)

    @Query("DELETE FROM calificaciones_unidades")
    suspend fun clearCalificaciones()
}