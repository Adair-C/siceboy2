package com.example.siceboy.data.local

import android.app.Application
import androidx.room.Room
import com.example.siceboy.data.remote.NetworkClient
import com.example.siceboy.data.repository.AlumnoRepository
import com.example.siceboy.data.repository.SicenetRepository

class SiceboyApp : Application() {

    // Inicialización de la Base de Datos con política de migración destructiva
    private val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "siceboy_db")
            .fallbackToDestructiveMigration() // Esto elimina el error de integridad al cambiar la versión
            .build()
    }

    // Repositorio centralizado que inyecta los DAOs necesarios
    val repository by lazy {
        val remote = SicenetRepository(NetworkClient.api)
        AlumnoRepository(
            remoteRepo = remote,
            localDao = database.alumnoDao(),
            kardexDao = database.kardexDao(),
            cargaDao = database.cargaDao(),
            califUnidadDao = database.calificacionUnidadDao(),
            califFinalDao = database.calificacionFinalDao()
        )
    }
}