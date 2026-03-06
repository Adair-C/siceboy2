package com.example.siceboy.data.repository

import com.example.siceboy.data.local.pojos.AlumnoPerfil
import com.example.siceboy.data.local.pojos.CalificacionFinalEntity
import com.example.siceboy.data.local.pojos.CalificacionUnidadEntity
import com.example.siceboy.data.local.pojos.CargaEntity
import com.example.siceboy.data.local.pojos.KardexEntity
import com.example.siceboy.data.remote.SicenetApi
import com.example.siceboy.data.remote.buildCalificacionesFinalesSoapBody
import com.example.siceboy.data.remote.buildCalificacionesUnidadesSoapBody
import com.example.siceboy.data.remote.buildCargaAcademicaSoapBody
import com.example.siceboy.data.remote.buildKardexSoapBody
import com.example.siceboy.data.remote.buildLoginSoapBody
import com.example.siceboy.data.remote.buildPerfilSoapBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class SicenetRepository(
    private val api: SicenetApi
) {

    private val xmlMedia = "text/xml; charset=utf-8".toMediaType()

    suspend fun getPerfil(): Result<AlumnoPerfil> {
        val envelope = buildPerfilSoapBody()

        val body: RequestBody = envelope.toRequestBody(xmlMedia)

        val resp = api.callSoap(
            soapAction = "\"http://tempuri.org/getAlumnoAcademicoWithLineamiento\"",
            body = body
        )

        if (!resp.isSuccessful) {
            return Result.failure(Exception("HTTP ${resp.code()}: ${resp.errorBody()?.string().orEmpty()}"))
        }

        val xml = resp.body().orEmpty()

        val raw = SoapParser.extractTagValue(xml, "getAlumnoAcademicoWithLineamientoResult")
            ?: return Result.failure(Exception("No se encontró getAlumnoAcademicoWithLineamientoResult"))

        val jsonStr = SoapParser.unescapeXml(raw)

        return try {
            val obj = JSONObject(jsonStr)

            val perfil = AlumnoPerfil(
                fechaReins = obj.optString("fechaReins", ""),
                modEducativo = obj.optInt("modEducativo", 0),
                adeudo = obj.optBoolean("adeudo", false),
                urlFoto = obj.optString("urlFoto", ""),
                adeudoDescripcion = obj.optString("adeudoDescripcion", ""),
                inscrito = obj.optBoolean("inscrito", false),
                estatus = obj.optString("estatus", ""),
                semActual = obj.optInt("semActual", 0),
                cdtosAcumulados = obj.optInt("cdtosAcumulados", 0),
                cdtosActuales = obj.optInt("cdtosActuales", 0),
                especialidad = obj.optString("especialidad", ""),
                carrera = obj.optString("carrera", ""),
                lineamiento = obj.optInt("lineamiento", 0),
                nombre = obj.optString("nombre", ""),
                matricula = obj.optString("matricula", "")
            )

            Result.success(perfil)
        } catch (e: Exception) {
            Result.failure(Exception("Error parseando JSON perfil: ${e.message}\nRAW=$jsonStr"))
        }
    }

    suspend fun login(matricula: String, password: String, tipoUsuario: String): Result<Unit> {
        val envelope = buildLoginSoapBody(matricula, password, tipoUsuario)
        val body = envelope.toRequestBody(xmlMedia)

        return try {
            val resp = api.callSoap(
                soapAction = "\"http://tempuri.org/accesoLogin\"",
                body = body
            )

            val xml = resp.body() ?: ""
            android.util.Log.d("SICENET_DEBUG", "XML RECIBIDO: $xml")


            val raw = if (xml.contains("accesoLoginResult")) {
                // Buscamos lo que esté entre > y < justo después del nombre del tag
                xml.substringAfter("accesoLoginResult>").substringBefore("</")
            } else {
                SoapParser.extractTagValue(xml, "accesoLoginResult")
            }

            if (raw == null || raw.isBlank()) {
                return Result.failure(Exception("No se encontró el resultado de acceso en la respuesta."))
            }

            val jsonStr = SoapParser.unescapeXml(raw)
            val obj = JSONObject(jsonStr)

            if (obj.optBoolean("acceso", false)) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(obj.optString("estatus", "Credenciales incorrectas")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun getKardexRemoto(lineamiento: Int): Result<List<KardexEntity>> {
        val envelope = buildKardexSoapBody(lineamiento)
        val body = envelope.toRequestBody(xmlMedia)

        return try {
            val resp = api.callSoap(
                soapAction = "\"http://tempuri.org/getAllKardexConPromedioByAlumno\"",
                body = body
            )

            if (!resp.isSuccessful) {
                return Result.failure(Exception("Error HTTP ${resp.code()}"))
            }

            val xml = resp.body().orEmpty()

            val raw = SoapParser.extractTagValue(xml, "getAllKardexConPromedioByAlumnoResult")
                ?: xml.substringAfter("getAllKardexConPromedioByAlumnoResult>").substringBefore("</")

            val jsonStr = SoapParser.unescapeXml(raw)
            android.util.Log.d("DEBUG_SICE", "JSON RECIBIDO: $jsonStr")

            // 🔴 AQUÍ ESTABA EL ERROR: no es JSONArray directo
            val root = JSONObject(jsonStr)

            // obtenemos el array correcto
            val jsonArray = root.optJSONArray("lstKardex")
                ?: return Result.failure(Exception("No se encontró lstKardex en la respuesta"))

            val lista = mutableListOf<KardexEntity>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                lista.add(
                    KardexEntity(
                        clave = obj.optString("ClvMat", obj.optString("clvMat", "")),
                        materia = obj.optString("Materia", obj.optString("matName", "")),
                        calificacion = obj.optInt("Calif", obj.optInt("calif", 0)),
                        acreditacion = obj.optString("Acreditacion", obj.optString("acreditacion", "")),
                        semestre = obj.optInt("Semestre", obj.optInt("semestre", 0))
                    )
                )
            }

            Result.success(lista)

        } catch (e: Exception) {
            android.util.Log.e("DEBUG_SICE", "ERROR PARSEANDO KARDEX", e)
            Result.failure(e)
        }
    }

    suspend fun getCargaAcademicaRemoto(): Result<List<CargaEntity>> {
        val envelope = buildCargaAcademicaSoapBody()
        val body = envelope.toRequestBody(xmlMedia)

        return try {
            val resp = api.callSoap(
                soapAction = "\"http://tempuri.org/getCargaAcademicaByAlumno\"",
                body = body
            )

            if (!resp.isSuccessful) return Result.failure(Exception("Error HTTP ${resp.code()}"))

            val xml = resp.body().orEmpty()

            // Extraemos el contenido entre los tags de Result
            val raw = SoapParser.extractTagValue(xml, "getCargaAcademicaByAlumnoResult")
                ?: xml.substringAfter("getCargaAcademicaByAlumnoResult>").substringBefore("</")

            // El Logcat muestra que es un JSON, así que lo "limpiamos"
            val jsonStr = SoapParser.unescapeXml(raw)

            val jsonArray = JSONArray(jsonStr)
            val lista = mutableListOf<CargaEntity>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                lista.add(
                    CargaEntity(
                        // Según tu Logcat, los nombres son exactamente estos:
                        sem = 0, // El JSON no trae 'Sem' directamente, puedes dejarlo en 0 o buscarlo
                        clave = obj.optString("clvOficial", ""),
                        materia = obj.optString("Materia", ""),
                        docente = obj.optString("Docente", ""),
                        creditos = obj.optInt("CreditosMateria", 0),
                        lunes = obj.optString("Lunes", ""),
                        martes = obj.optString("Martes", ""),
                        miercoles = obj.optString("Miercoles", ""),
                        jueves = obj.optString("Jueves", ""),
                        viernes = obj.optString("Viernes", ""),
                        sabado = obj.optString("Sabado", "")
                    )
                )
            }

            android.util.Log.d("SICENET_DEBUG", "Carga procesada: ${lista.size} materias")
            Result.success(lista)
        } catch (e: Exception) {
            android.util.Log.e("SICENET_ERROR", "Error parseando JSON de Carga", e)
            Result.failure(e)
        }
    }

    suspend fun getCalificacionesUnidadesRemoto(): Result<List<CalificacionUnidadEntity>> {
        val envelope = buildCalificacionesUnidadesSoapBody()
        val body = envelope.toRequestBody(xmlMedia)

        return try {
            val resp = api.callSoap(
                soapAction = "\"http://tempuri.org/getCalifUnidadesByAlumno\"",
                body = body
            )
            if (!resp.isSuccessful) return Result.failure(Exception("Error HTTP ${resp.code()}"))

            val xml = resp.body().orEmpty()
            val raw = SoapParser.extractTagValue(xml, "getCalifUnidadesByAlumnoResult")
                ?: xml.substringAfter("getCalifUnidadesByAlumnoResult>").substringBefore("</")

            val jsonStr = SoapParser.unescapeXml(raw)
            val jsonArray = JSONArray(jsonStr)
            val lista = mutableListOf<CalificacionUnidadEntity>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                lista.add(CalificacionUnidadEntity(
                    materia = obj.optString("Materia", ""),
                    unidad1 = obj.optString("C1", ""),
                    unidad2 = obj.optString("C2", ""),
                    unidad3 = obj.optString("C3", ""),
                    unidad4 = obj.optString("C4", ""),
                    unidad5 = obj.optString("C5", ""),
                    unidad6 = obj.optString("C6", ""),
                    unidad7 = obj.optString("C7", ""),
                    promedio = obj.optString("Promedio", "")
                ))
            }
            Result.success(lista)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCalificacionesFinalesRemoto(modEducativo: Int): Result<List<CalificacionFinalEntity>> {
        val envelope = buildCalificacionesFinalesSoapBody(modEducativo)
        val body = envelope.toRequestBody(xmlMedia)

        return try {
            val resp = api.callSoap(
                soapAction = "\"http://tempuri.org/getAllCalifFinalByAlumnos\"",
                body = body
            )
            if (!resp.isSuccessful) return Result.failure(Exception("Error HTTP ${resp.code()}"))

            val xml = resp.body().orEmpty()
            val raw = SoapParser.extractTagValue(xml, "getAllCalifFinalByAlumnosResult")
                ?: xml.substringAfter("getAllCalifFinalByAlumnosResult>").substringBefore("</")

            val jsonStr = SoapParser.unescapeXml(raw)
            val jsonArray = JSONArray(jsonStr)
            val lista = mutableListOf<CalificacionFinalEntity>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                lista.add(CalificacionFinalEntity(
                    materia = obj.optString("Materia", ""),
                    calificacion = obj.optInt("Calif", 0),
                    acreditacion = obj.optString("Acred", ""),
                    observaciones = obj.optString("Observaciones", "")
                ))
            }
            Result.success(lista)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}