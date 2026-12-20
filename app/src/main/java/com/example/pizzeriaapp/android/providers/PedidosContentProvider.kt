package com.example.pizzeriaapp.android.providers

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.modelo.Pedido

/** Provider de solo lectura: sin números de teléfono ni edición externa. */
class PedidosContentProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        context?.let(Dependencias::inicializar)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        check(Dependencias.autenticador.autenticado.value) { "Acceso al Provider requiere sesión autorizada." }
        val match = matcher.match(uri)
        require(match == COLECCION || match == ITEM) { "URI de pedidos no admitida: $uri" }
        val campos = projection?.toList() ?: COLUMNAS.toList()
        require(campos.all { it in COLUMNAS }) { "Columna no permitida." }
        val pedidoId = if (match == ITEM) uri.lastPathSegment?.toIntOrNull() else null
        val lista = Dependencias.repositorio.consultarPedidos()
            .filter { pedidoId == null || it.id == pedidoId }
        return MatrixCursor(campos.toTypedArray()).apply {
            lista.forEach { pedido ->
                addRow(campos.map { campo -> valor(pedido, campo) }.toTypedArray())
            }
            context?.contentResolver?.let { setNotificationUri(it, uri) }
        }
    }

    private fun valor(p: Pedido, campo: String): Any = when (campo) {
        "_id" -> p.id
        "cliente" -> p.clienteNombre
        "producto" -> p.producto.nombre
        "cantidad" -> p.cantidad
        "estado" -> p.estado
        "total" -> p.calcularTotal().toLong()
        else -> error("Columna desconocida")
    }

    override fun getType(uri: Uri): String = when (matcher.match(uri)) {
        COLECCION -> "vnd.android.cursor.dir/vnd.com.example.pizzeriaapp.pedido"
        ITEM -> "vnd.android.cursor.item/vnd.com.example.pizzeriaapp.pedido"
        else -> throw IllegalArgumentException("URI no admitida")
    }
    override fun insert(uri: Uri, values: ContentValues?): Uri =
        throw UnsupportedOperationException("Provider de solo lectura")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Provider de solo lectura")
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Provider de solo lectura")

    companion object {
        const val AUTORIDAD = "com.example.pizzeriaapp.pedidos"
        val URI_PEDIDOS: Uri = Uri.parse("content://$AUTORIDAD/pedidos")
        val COLUMNAS = arrayOf("_id", "cliente", "producto", "cantidad", "estado", "total")
        private const val COLECCION = 1
        private const val ITEM = 2
        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTORIDAD, "pedidos", COLECCION)
            addURI(AUTORIDAD, "pedidos/#", ITEM)
        }
    }
}
