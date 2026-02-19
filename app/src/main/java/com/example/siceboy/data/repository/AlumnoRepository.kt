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
import com.example.siceboy.data.repository.SicenetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AlumnoRepository(
    private val remoteRepo: SicenetRepository,
    private val localDao: AlumnoDao,
    private val kardexDao: KardexDao,
    private val cargaDao: CargaDao,
    private val califUnidadDao: CalificacionUnidadDao,
    private val califFinalDao: CalificacionFinalDao
) {
    /**
     * Obtiene el perfil del alumno.
     * Emite primero el dato local (si existe) y luego intenta actualizar desde la red.
     */
    fun getPerfil(): Flow<Result<AlumnoPerfil>> = flow {
        // 1. Emitir lo que tengamos en la base de datos local de inmediato
        val cachedPerfil = localDao.getPerfilLocal()
        if (cachedPerfil != null) {
            emit(Result.success(cachedPerfil))
        }

        // 2. Ir a la red para obtener datos frescos
        remoteRepo.getPerfil().onSuccess { perfilRemoto ->
            // Guardar en la base de datos para la próxima vez (Offline ready!)
            localDao.insertPerfil(perfilRemoto)
            // Emitir el dato nuevo
            emit(Result.success(perfilRemoto))
        }.onFailure { error ->
            // Si falla la red y no teníamos nada en cache, emitimos el error
            if (cachedPerfil == null) {
                emit(Result.failure(error))
            }
        }
    }

    fun getKardex(lineamiento: Int): Flow<Result<List<KardexEntity>>> = flow {
        // 1. Emitir caché
        val cache = kardexDao.getKardexLocal()
        if (cache.isNotEmpty()) emit(Result.success(cache))

        // 2. Actualizar desde red
        remoteRepo.getKardexRemoto(lineamiento).onSuccess { listaRemota ->
            kardexDao.insertKardex(listaRemota) // Guardar en Room
            emit(Result.success(listaRemota))
        }.onFailure { error ->
            if (cache.isEmpty()) emit(Result.failure(error))
        }
    }

    fun getCargaAcademica(): Flow<Result<List<CargaEntity>>> = flow {
        val cache = cargaDao.getCargaLocal()
        if (cache.isNotEmpty()) emit(Result.success(cache))

        remoteRepo.getCargaAcademicaRemoto().onSuccess { remoto ->
            cargaDao.clearCarga()
            cargaDao.insertCarga(remoto)
            emit(Result.success(remoto))
        }.onFailure { if (cache.isEmpty()) emit(Result.failure(it)) }
    }

    fun getCalificacionesUnidades(): Flow<Result<List<CalificacionUnidadEntity>>> = flow {
        val cache = califUnidadDao.getCalificacionesLocal()
        if (cache.isNotEmpty()) emit(Result.success(cache))

        remoteRepo.getCalificacionesUnidadesRemoto().onSuccess { remoto ->
            califUnidadDao.clearCalificaciones()
            califUnidadDao.insertCalificaciones(remoto)
            emit(Result.success(remoto))
        }.onFailure { if (cache.isEmpty()) emit(Result.failure(it)) }
    }

    fun getCalificacionesFinales(modEducativo: Int): Flow<Result<List<CalificacionFinalEntity>>> = flow {
        val cache = califFinalDao.getFinalesLocal()
        if (cache.isNotEmpty()) emit(Result.success(cache))

        remoteRepo.getCalificacionesFinalesRemoto(modEducativo).onSuccess { remoto ->
            califFinalDao.clearFinales()
            califFinalDao.insertFinales(remoto)
            emit(Result.success(remoto))
        }.onFailure { if (cache.isEmpty()) emit(Result.failure(it)) }
    }
    /**
     * Limpia los datos al cerrar sesión
     */
    suspend fun logout() {
        localDao.clearPerfil()
        kardexDao.clearKardex()
        cargaDao.clearCarga()
        califUnidadDao.clearCalificaciones()
        califFinalDao.clearFinales()
    }

    suspend fun login(matricula: String, pass: String, tipo: String): Result<Unit> {
        // 1. Intentamos el login en el servidor (Remoto)
        val result = remoteRepo.login(matricula, pass, tipo)

        // 2. Si el login es exitoso, es buena práctica limpiar Room
        // por si antes había datos de otro alumno (otra matrícula)
        if (result.isSuccess) {
            localDao.clearPerfil()
            kardexDao.clearKardex()
            cargaDao.clearCarga()
            califUnidadDao.clearCalificaciones()
            califFinalDao.clearFinales()
        }

        return result
    }
}