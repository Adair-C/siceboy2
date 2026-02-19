package com.example.siceboy.data.local.pojos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carga_academica")
data class CargaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sem: Int,
    val clave: String,
    val materia: String,
    val docente: String,
    val creditos: Int,

    val lunes: String = "",
    val martes: String = "",
    val miercoles: String = "",
    val jueves: String = "",
    val viernes: String = "",
    val sabado: String = ""
)