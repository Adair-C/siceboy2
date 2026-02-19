package com.example.siceboy.data.local.pojos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calificaciones_unidades")
data class CalificacionUnidadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val materia: String,
    val unidad1: String = "",
    val unidad2: String = "",
    val unidad3: String = "",
    val unidad4: String = "",
    val unidad5: String = "",
    val unidad6: String = "",
    val unidad7: String = "",
    val promedio: String = ""
)