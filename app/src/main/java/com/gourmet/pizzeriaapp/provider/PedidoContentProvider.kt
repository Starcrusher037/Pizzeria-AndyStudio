package com.gourmet.pizzeriaapp.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.gourmet.pizzeriaapp.repository.RepositoryProvider

/**
 * Content Provider para compartir los pedidos registrados con aplicaciones externas
 * de gestion o exportacion mediante URI estandar.
 */
class PedidoContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.gourmet.pizzeriaapp.provider"
        const val PATH_PEDIDOS = "pedidos"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_PEDIDOS")

        private const val CODE_PEDIDOS = 1
        private const val CODE_PEDIDO_ID = 2

        val COLUMNAS = arrayOf(
            "id_pedido",
            "cliente_nombre",
            "cliente_email",
            "estado",
            "total",
            "fecha",
            "notas"
        )

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_PEDIDOS, CODE_PEDIDOS)
            addURI(AUTHORITY, "$PATH_PEDIDOS/#", CODE_PEDIDO_ID)
        }
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val pedidos = RepositoryProvider.pedidoRepository.obtenerPedidos()
        val filtrados = when (uriMatcher.match(uri)) {
            CODE_PEDIDOS -> pedidos
            CODE_PEDIDO_ID -> {
                val idBuscado = uri.lastPathSegment?.toIntOrNull()
                if (idBuscado != null) pedidos.filter { it.idPedido == idBuscado } else emptyList()
            }
            else -> throw IllegalArgumentException("URI desconocida: $uri")
        }

        val cursor = MatrixCursor(COLUMNAS)
        for (pedido in filtrados) {
            cursor.addRow(
                arrayOf<Any?>(
                    pedido.idPedido,
                    pedido.cliente.nombre,
                    pedido.cliente.email ?: "",
                    pedido.estadoPedido,
                    pedido.calcularTotal(),
                    pedido.fecha.toString(),
                    pedido.notas ?: ""
                )
            )
        }
        return cursor
    }

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        CODE_PEDIDOS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_PEDIDOS"
        CODE_PEDIDO_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_PEDIDOS"
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
