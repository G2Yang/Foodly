package com.example.foody.UTILS.DataBase

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RecetasDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "recetas.db"
        private const val DATABASE_VERSION = 2 // ¡Actualizado para reflejar el cambio!

        const val TABLE_RECETAS = "Recetas"
        const val COLUMN_ID = "id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_INGREDIENTES = "ingredientes"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_PASOS = "pasos"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_RECETAS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_INGREDIENTES TEXT,
                $COLUMN_DESCRIPCION TEXT,
                $COLUMN_PASOS TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECETAS")
        onCreate(db)
    }

    fun insertarReceta(
        nombre: String,
        ingredientes: List<String>,
        descripcion: String,
        pasos: List<String>
    ): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COLUMN_NOMBRE, nombre)
            put(COLUMN_INGREDIENTES, ingredientes.joinToString("|"))
            put(COLUMN_DESCRIPCION, descripcion)
            put(COLUMN_PASOS, pasos.joinToString("|"))
        }
        return db.insert(TABLE_RECETAS, null, valores)
    }
}