package com.example.siceboy.provider

import android.net.Uri
import android.provider.BaseColumns

object SiceboyProviderContract {

    const val AUTHORITY = "com.example.siceboy.provider"

    private val BASE_CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY")

    const val PATH_CARGA = "carga"
    const val PATH_KARDEX = "kardex"

    object Carga : BaseColumns {
        const val TABLE_NAME = "carga_academica"

        const val ID = "id"
        const val SEM = "sem"
        const val CLAVE = "clave"
        const val MATERIA = "materia"
        const val DOCENTE = "docente"
        const val CREDITOS = "creditos"
        const val LUNES = "lunes"
        const val MARTES = "martes"
        const val MIERCOLES = "miercoles"
        const val JUEVES = "jueves"
        const val VIERNES = "viernes"
        const val SABADO = "sabado"

        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon()
            .appendPath(PATH_CARGA)
            .build()

        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_CARGA"
        const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_CARGA"
    }

    object Kardex : BaseColumns {
        const val TABLE_NAME = "kardex"

        const val ID = "id"
        const val CLAVE = "clave"
        const val MATERIA = "materia"
        const val CALIFICACION = "calificacion"
        const val ACREDITACION = "acreditacion"
        const val SEMESTRE = "semestre"

        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon()
            .appendPath(PATH_KARDEX)
            .build()

        const val CONTENT_TYPE = "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_KARDEX"
        const val CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_KARDEX"
    }
}