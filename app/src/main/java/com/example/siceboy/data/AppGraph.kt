package com.example.siceboy.data

import android.content.Context
import androidx.room.Room
import com.example.siceboy.data.local.AppDatabase
import com.example.siceboy.data.remote.NetworkClient
import com.example.siceboy.data.repository.AlumnoRepository
import com.example.siceboy.data.repository.SicenetRepository

object AppGraph {

    lateinit var db: AppDatabase
        private set

    lateinit var remoteRepo: SicenetRepository
        private set

    lateinit var alumnoRepository: AlumnoRepository
        private set

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "siceboy_db"
        )
            .fallbackToDestructiveMigration()
            .build()

        remoteRepo = SicenetRepository(NetworkClient.api)

        alumnoRepository = AlumnoRepository(
            alumnoDao = db.alumnoDao(),
            kardexDao = db.kardexDao(),
            cargaDao = db.cargaDao(),
            califUnidadDao = db.calificacionUnidadDao(),
            califFinalDao = db.calificacionFinalDao()
        )
    }
}