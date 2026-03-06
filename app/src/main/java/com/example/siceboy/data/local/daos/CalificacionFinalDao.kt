package com.example.siceboy.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siceboy.data.local.pojos.CalificacionFinalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalificacionFinalDao {

    @Query("SELECT * FROM calificaciones_finales ORDER BY materia ASC")
    fun getFinalesFlow(): Flow<List<CalificacionFinalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinales(calificaciones: List<CalificacionFinalEntity>)

    @Query("DELETE FROM calificaciones_finales")
    suspend fun clearFinales()
}