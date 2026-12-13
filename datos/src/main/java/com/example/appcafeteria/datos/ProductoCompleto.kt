package com.example.appcafeteria.datos

import androidx.room.Embedded
import androidx.room.Relation

/** Un producto con su categoría y sus extras, leídos de las tres tablas. */
data class ProductoCompleto(
    @Embedded val producto: Producto,             // las columnas del producto

    @Relation(parentColumn = "categoriaId", entityColumn = "id")
    val categoria: Categoria,                     // la categoría cuyo id = producto.categoriaId

    @Relation(parentColumn = "id", entityColumn = "productoId")
    val extras: List<Extra>                       // los extras cuyo productoId = producto.id
)