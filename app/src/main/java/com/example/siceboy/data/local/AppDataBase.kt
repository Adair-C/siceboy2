package com.example.siceboy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.siceboy.data.local.daos.*
import com.example.siceboy.data.local.pojos.*

@Database(
    entities = [
        AlumnoPerfil::class,
        KardexEntity::class,
        CargaEntity::class,
        CalificacionUnidadEntity::class,
        CalificacionFinalEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alumnoDao(): AlumnoDao
    abstract fun kardexDao(): KardexDao
    abstract fun cargaDao(): CargaDao
    abstract fun calificacionUnidadDao(): CalificacionUnidadDao
    abstract fun calificacionFinalDao(): CalificacionFinalDao
}
