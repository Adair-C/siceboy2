package com.example.siceboy.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.siceboy.data.local.pojos.AlumnoPerfil

@Dao
interface AlumnoDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertPerfil(perfil: AlumnoPerfil)

    @Query("SELECT * FROM perfil_alumno LIMIT 1")
    suspend fun getPerfilLocal(): AlumnoPerfil?

    @Query("DELETE FROM perfil_alumno")
    suspend fun clearPerfil()
}