package com.example.siceboy.data.local.pojos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calificaciones_finales")
data class CalificacionFinalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val materia: String,
    val calificacion: Int,
    val acreditacion: String,
    val observaciones: String = ""
)