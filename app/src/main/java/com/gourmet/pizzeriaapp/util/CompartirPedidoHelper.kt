package com.gourmet.pizzeriaapp.util

import android.content.Context
import android.content.Intent
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades

/**
 * Utilidad para construir Intents implicitos de comparticion de pedidos.
 */
object CompartirPedidoHelper {

    fun crearIntentCompartir(pedido: Pedido): Intent {
        val resumenProductos = pedido.productos.joinToString(", ") { it.nombre }
        val texto = buildString {
            append("Pedido #${pedido.idPedido} - Pizzería Gourmet\n")
            append("Cliente: ${pedido.cliente.nombre}\n")
            append("Dirección: ${pedido.cliente.direccion}\n")
            append("Estado: ${pedido.estadoPedido}\n")
            append("Productos: $resumenProductos\n")
            append("Total: ${FormatoUtilidades.formatearCLP(pedido.calcularTotal(), incluirMoneda = true)}")
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.idPedido} - Pizzería Gourmet")
            putExtra(Intent.EXTRA_TEXT, texto)
        }
    }

    fun compartir(context: Context, pedido: Pedido) {
        val intent = crearIntentCompartir(pedido)
        context.startActivity(Intent.createChooser(intent, "Compartir pedido #${pedido.idPedido}"))
    }
}
