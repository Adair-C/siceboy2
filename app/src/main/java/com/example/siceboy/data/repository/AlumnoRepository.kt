package com.example.siceboy.data.repository

import com.example.siceboy.data.local.daos.AlumnoDao
import com.example.siceboy.data.local.daos.CalificacionFinalDao
import com.example.siceboy.data.local.daos.CalificacionUnidadDao
import com.example.siceboy.data.local.daos.CargaDao
import com.example.siceboy.data.local.daos.KardexDao
import com.example.siceboy.data.local.pojos.AlumnoPerfil
import com.example.siceboy.data.local.pojos.CalificacionFinalEntity
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity
import com.example.siceboy.data.local.pojos.CargaEntity
import com.example.siceboy.data.local.pojos.KardexEntity
import kotlinx.coroutines.flow.Flow

class AlumnoRepository(
    private val alumnoDao: AlumnoDao,
    private val kardexDao: KardexDao,
    private val cargaDao: CargaDao,
    private val califUnidadDao: CalificacionUnidadDao,
    private val califFinalDao: CalificacionFinalDao
) {

    fun getPerfil(): Flow<AlumnoPerfil?> {
        return alumnoDao.getPerfilFlow()
    }

    fun getKardex(): Flow<List<KardexEntity>> {
        return kardexDao.getKardexFlow()
    }

    fun getCargaAcademica(): Flow<List<CargaEntity>> {
        return cargaDao.getCargaFlow()
    }

    fun getCalificacionesUnidades(): Flow<List<CalificacionUnidadEntity>> {
        return califUnidadDao.getCalificacionesFlow()
    }

    fun getCalificacionesFinales(): Flow<List<CalificacionFinalEntity>> {
        return califFinalDao.getFinalesFlow()
    }

    suspend fun logout() {
        alumnoDao.clearPerfil()
        kardexDao.clearKardex()
        cargaDao.clearCarga()
        califUnidadDao.clearCalificaciones()
        califFinalDao.clearFinales()
    }
}