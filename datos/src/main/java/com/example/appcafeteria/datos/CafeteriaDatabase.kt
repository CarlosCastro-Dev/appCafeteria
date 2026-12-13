package com.example.appcafeteria.datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Categoria::class, Producto::class, Extra::class],
    version = 1,              // súbela si cambias las tablas (o desinstala la app)
    exportSchema = false
)
abstract class CafeteriaDatabase : RoomDatabase() {

    abstract fun categoriaDao(): CategoriaDao
    abstract fun productoDao(): ProductoDao
    abstract fun extraDao(): ExtraDao

    companion object {
        /** Abre (o crea) la base de datos cafeteria.db de la app. */
        fun crear(context: Context): CafeteriaDatabase =
            Room.databaseBuilder(context.applicationContext,
                CafeteriaDatabase::class.java, "cafeteria.db")
                .addCallback(object : RoomDatabase.Callback() {
                    // Solo la primera vez, al crear el fichero: las categorías
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        for (nombre in listOf("Bebidas calientes", "Bebidas frías", "Comida", "Postres")) {
                            db.execSQL("INSERT INTO categorias (nombre) VALUES (?)", arrayOf(nombre))
                        }
                    }
                })
                .build()
    }
}