package com.example.foody.UTILS.DataBase

import android.content.ContentValues
import android.content.Context

class RecetaDAO(private val context: Context) {

    private val dbHelper = RecetasDatabaseHelper(context)

    fun insertar(
        nombre: String,
        ingredientes: List<String>,
        descripcion: String,
        pasos: List<String>
    ): Long {
        return dbHelper.insertarReceta(nombre, ingredientes, descripcion, pasos)
    }


    fun eliminarPorNombre(nombre: String): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            RecetasDatabaseHelper.TABLE_RECETAS,
            "${RecetasDatabaseHelper.COLUMN_NOMBRE} = ?",
            arrayOf(nombre)
        )
    }

    fun actualizarRecetaPorNombre(
        nombreOriginal: String,
        nuevoNombre: String,
        nuevaReceta: String,
        nuevosIngredientes: String,
        nuevaDescripcion: String
    ): Int {
        val db = dbHelper.writableDatabase
        val valores = ContentValues().apply {
            put(RecetasDatabaseHelper.COLUMN_NOMBRE, nuevoNombre)
            //put(RecetasDatabaseHelper.COLUMN_RECETA, nuevaReceta)
            put(RecetasDatabaseHelper.COLUMN_INGREDIENTES, nuevosIngredientes)
            put(RecetasDatabaseHelper.COLUMN_DESCRIPCION, nuevaDescripcion)
        }
        return db.update(
            RecetasDatabaseHelper.TABLE_RECETAS,
            valores,
            "${RecetasDatabaseHelper.COLUMN_NOMBRE} = ?",
            arrayOf(nombreOriginal)
        )
    }

    fun buscarPorNombre(nombre: String): List<Map<String, String>> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            RecetasDatabaseHelper.TABLE_RECETAS,
            null,
            "${RecetasDatabaseHelper.COLUMN_NOMBRE} = ?",
            arrayOf(nombre),
            null,
            null,
            null
        )

        val recetas = mutableListOf<Map<String, String>>()
        while (cursor.moveToNext()) {
            val receta = mapOf(
                "id" to cursor.getInt(cursor.getColumnIndexOrThrow(RecetasDatabaseHelper.COLUMN_ID)).toString(),
                "nombre" to cursor.getString(cursor.getColumnIndexOrThrow(RecetasDatabaseHelper.COLUMN_NOMBRE)),
                //"receta" to cursor.getString(cursor.getColumnIndexOrThrow(RecetasDatabaseHelper.COLUMN_RECETA)),
                "ingredientes" to cursor.getString(cursor.getColumnIndexOrThrow(RecetasDatabaseHelper.COLUMN_INGREDIENTES)),
                "descripcion" to cursor.getString(cursor.getColumnIndexOrThrow(RecetasDatabaseHelper.COLUMN_DESCRIPCION))
            )
            recetas.add(receta)
        }
        cursor.close()
        return recetas
    }

    fun borrarBaseDeDatos(context: Context): Boolean {
        return context.deleteDatabase("recetas.db")
    }

}