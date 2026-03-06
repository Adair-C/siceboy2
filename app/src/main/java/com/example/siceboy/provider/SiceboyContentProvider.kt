package com.example.siceboy.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import androidx.room.Room
import androidx.sqlite.db.SimpleSQLiteQuery
import com.example.siceboy.data.local.AppDatabase

class SiceboyContentProvider : ContentProvider() {

    private lateinit var db: AppDatabase

    companion object {
        private const val CARGA = 100
        private const val CARGA_ID = 101
        private const val KARDEX = 200
        private const val KARDEX_ID = 201

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(SiceboyProviderContract.AUTHORITY, "carga", CARGA)
            addURI(SiceboyProviderContract.AUTHORITY, "carga/#", CARGA_ID)
            addURI(SiceboyProviderContract.AUTHORITY, "kardex", KARDEX)
            addURI(SiceboyProviderContract.AUTHORITY, "kardex/#", KARDEX_ID)
        }
    }

    override fun onCreate(): Boolean {
        val ctx = context ?: return false

        db = Room.databaseBuilder(
            ctx.applicationContext,
            AppDatabase::class.java,
            "siceboy_db"
        )
            .fallbackToDestructiveMigration()
            .build()

        return true
    }

    override fun getType(uri: Uri): String {
        return when (uriMatcher.match(uri)) {
            CARGA -> SiceboyProviderContract.Carga.CONTENT_TYPE
            CARGA_ID -> SiceboyProviderContract.Carga.CONTENT_ITEM_TYPE
            KARDEX -> SiceboyProviderContract.Kardex.CONTENT_TYPE
            KARDEX_ID -> SiceboyProviderContract.Kardex.CONTENT_ITEM_TYPE
            else -> throw IllegalArgumentException("URI no soportada: $uri")
        }
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {

        val match = uriMatcher.match(uri)
        if (match == UriMatcher.NO_MATCH) {
            throw IllegalArgumentException("Unknown URL $uri")
        }

        val table = when (match) {
            CARGA, CARGA_ID -> SiceboyProviderContract.Carga.TABLE_NAME
            KARDEX, KARDEX_ID -> SiceboyProviderContract.Kardex.TABLE_NAME
            else -> throw IllegalArgumentException("Unknown URL $uri")
        }

        val whereParts = mutableListOf<String>()
        val args = mutableListOf<Any>()

        // Si es por ID
        if (match == CARGA_ID || match == KARDEX_ID) {
            whereParts += "id = ?"
            args += ContentUris.parseId(uri)
        }

        // Filtro adicional
        if (!selection.isNullOrBlank()) {
            whereParts += "($selection)"
            selectionArgs?.forEach { args += it }
        }

        val sql = buildString {
            append("SELECT ")
            append(if (projection.isNullOrEmpty()) "*" else projection.joinToString(", "))
            append(" FROM ")
            append(table)

            if (whereParts.isNotEmpty()) {
                append(" WHERE ")
                append(whereParts.joinToString(" AND "))
            }

            append(" ORDER BY ")
            append(sortOrder ?: defaultSort(match))
        }

        val cursor = db.query(SimpleSQLiteQuery(sql, args.toTypedArray()))
        context?.contentResolver?.let { cursor.setNotificationUri(it, uri) }

        return cursor
    }

    // 🔴 SOLO LECTURA
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        throw UnsupportedOperationException("Insert no soportado")
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("Update no soportado")
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("Delete no soportado")
    }

    private fun defaultSort(match: Int): String {
        return when (match) {
            CARGA, CARGA_ID -> "materia ASC"
            KARDEX, KARDEX_ID -> "semestre ASC, materia ASC"
            else -> ""
        }
    }
}