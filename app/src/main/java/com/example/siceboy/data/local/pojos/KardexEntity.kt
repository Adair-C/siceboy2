package com.example.siceboy.data.local.pojos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kardex")
data class KardexEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clave: String,
    val materia: String,
    val calificacion: Int,
    val acreditacion: String,
    val semestre: Int
)