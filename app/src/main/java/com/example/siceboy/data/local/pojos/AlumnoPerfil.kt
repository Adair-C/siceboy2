package com.example.siceboy.data.local.pojos

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "perfil_alumno")
data class AlumnoPerfil(
    @PrimaryKey val matricula: String,
    val nombre: String,
    val carrera: String,
    val especialidad: String,
    val semActual: Int,
    val estatus: String,
    val lineamiento: Int,
    val modEducativo: Int,
    val cdtosAcumulados: Int,
    val cdtosActuales: Int,
    val inscrito: Boolean,
    val adeudo: Boolean,
    val adeudoDescripcion: String,
    val urlFoto: String,
    val fechaReins: String
)