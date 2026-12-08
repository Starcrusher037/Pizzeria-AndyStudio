package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.InventarioRepository
import com.gourmet.pizzeriaapp.repository.PedidoRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

/**
 * ViewModel responsable del flujo de registro de clientes, carrito y gestion de pedidos.
 */
class RegistroViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val inventarioRepository: InventarioRepository
) : ViewModel() {

    constructor() : this(
        clienteRepository = RepositoryProvider.clienteRepository,
        pedidoRepository = RepositoryProvider.pedidoRepository,
        inventarioRepository = RepositoryProvider.inventarioRepository
    )

    val pedidos: StateFlow<List<Pedido>> = pedidoRepository.pedidos
    val listaRepartidores: List<Repartidor> = pedidoRepository.obtenerRepartidores()

    var nombreCliente by mutableStateOf("")
    var telefonoCliente by mutableStateOf("")
    var emailCliente by mutableStateOf("")
    var direccionCliente by mutableStateOf("")
    var notasPedido by mutableStateOf("")

    val productosEnCarrito = mutableStateListOf<Producto>()

    var mensajeNotificacion by mutableStateOf<String?>(null)
    var errorStockFaltante by mutableStateOf<List<String>?>(null)

    fun agregarProductoAlCarrito(producto: Producto, cantidad: Int = 1, mensaje: String? = null) {
        if (cantidad in 1..100) {
            repeat(cantidad) {
                productosEnCarrito.add(producto)
            }
            if (mensaje != null) {
                mensajeNotificacion = mensaje
            }
        }
    }

    fun removerProductoDelCarrito(producto: Producto) {
        val index = productosEnCarrito.indexOf(producto)
        if (index >= 0) {
            productosEnCarrito.removeAt(index)
        }
    }

    fun limpiarCarrito() {
        productosEnCarrito.clear()
        notasPedido = ""
    }

    fun limpiarFormularioCompleto() {
        nombreCliente = ""
        telefonoCliente = ""
        emailCliente = ""
        direccionCliente = ""
        limpiarCarrito()
    }

    fun formatearTelefonoCliente() {
        telefonoCliente = FormatoUtilidades.formatearTelefono(telefonoCliente)
    }

    fun notificar(mensaje: String) {
        mensajeNotificacion = mensaje
    }

    fun consumirNotificacion() {
        mensajeNotificacion = null
    }

    fun limpiarErrorStock() {
        errorStockFaltante = null
    }

    fun obtenerPedidoPreview(): Pedido? {
        if (productosEnCarrito.isEmpty()) return null
        val clienteTemp = Cliente(
            nombre = if (nombreCliente.isBlank()) "Cliente" else nombreCliente,
            telefono = telefonoCliente.ifBlank { null },
            email = emailCliente.ifBlank { null },
            direccion = if (direccionCliente.isBlank()) "Local" else direccionCliente
        )
        return Pedido(
            idPedido = 0,
            cliente = clienteTemp,
            productos = productosEnCarrito.toList(),
            estadoInicial = "En preparacion",
            notas = notasPedido.ifBlank { null },
            fecha = LocalDate.now()
        )
    }

    fun combinarPedidoConAdicion(productosAdicionales: List<Producto>, notasAdicionales: String?) {
        val pedidoActual = obtenerPedidoPreview() ?: return
        val pedidoAdicional = Pedido(
            idPedido = pedidoRepository.generarSiguienteId(),
            cliente = pedidoActual.cliente,
            productos = productosAdicionales,
            estadoInicial = "En preparacion",
            notas = notasAdicionales,
            fecha = LocalDate.now()
        )

        val combinado = pedidoActual + pedidoAdicional
        productosEnCarrito.clear()
        productosEnCarrito.addAll(combinado.productos)
        notasPedido = combinado.notas ?: ""
        mensajeNotificacion = "Pedidos combinados con '+' exitosamente. Total de productos: ${combinado.productos.size}"
    }

    fun confirmarPedido(): Boolean {
        val valNombre = ValidadorEntrada.validarNombre(nombreCliente)
        if (valNombre.isFailure) {
            mensajeNotificacion = "Error en nombre: ${valNombre.exceptionOrNull()?.message}"
            return false
        }

        val valDireccion = ValidadorEntrada.validarDireccion(direccionCliente)
        if (valDireccion.isFailure) {
            mensajeNotificacion = "Error en direccion: ${valDireccion.exceptionOrNull()?.message}"
            return false
        }

        val valTel = ValidadorEntrada.validarTelefono(telefonoCliente)
        if (valTel.isFailure) {
            mensajeNotificacion = "Error en telefono: ${valTel.exceptionOrNull()?.message}"
            return false
        }

        val valEmail = ValidadorEntrada.validarEmail(emailCliente)
        if (valEmail.isFailure) {
            mensajeNotificacion = "Error en email: ${valEmail.exceptionOrNull()?.message}"
            return false
        }

        if (productosEnCarrito.isEmpty()) {
            mensajeNotificacion = "Debe agregar al menos un producto al pedido."
            return false
        }

        val nuevoCliente = Cliente(
            nombre = valNombre.getOrThrow(),
            telefono = valTel.getOrNull(),
            email = valEmail.getOrNull(),
            direccion = valDireccion.getOrThrow()
        )

        val esClienteNuevo = clienteRepository.registrarCliente(nuevoCliente)
        val avisoCliente = if (!esClienteNuevo) " (Cliente recurrente)" else " (Nuevo cliente)"

        val (disponible, faltantes) = inventarioRepository.verificarDisponibilidad(productosEnCarrito)
        if (!disponible) {
            errorStockFaltante = faltantes
            mensajeNotificacion = "No hay stock suficiente para procesar el pedido."
            return false
        }

        inventarioRepository.descontarIngredientes(productosEnCarrito)

        val pedidoCreado = Pedido(
            idPedido = pedidoRepository.generarSiguienteId(),
            cliente = nuevoCliente,
            productos = productosEnCarrito.toList(),
            estadoInicial = "En preparacion",
            notas = notasPedido.ifBlank { null },
            fecha = LocalDate.now()
        )

        val msgNotif = pedidoRepository.notificarCliente(pedidoCreado)
        val repartidor = pedidoRepository.asignarRepartidor(pedidoCreado)
        val msgRepartidor = if (repartidor != null) {
            "Repartidor: ${repartidor.nombre} (${repartidor.distanciaKm} km)"
        } else {
            "Sin repartidor asignado de momento"
        }

        pedidoRepository.guardarPedido(pedidoCreado)
        limpiarFormularioCompleto()

        mensajeNotificacion = "Pedido #${pedidoCreado.idPedido} registrado con exito.$avisoCliente. $msgRepartidor. $msgNotif"
        return true
    }

    fun cambiarEstadoPedido(pedido: Pedido, nuevoEstado: String) {
        pedidoRepository.actualizarEstadoPedido(pedido.idPedido, nuevoEstado)
    }

    fun entregarPedidoConRepartidor(pedido: Pedido) {
        val repartidor = listaRepartidores.firstOrNull { it.disponible } ?: listaRepartidores.firstOrNull()
        if (repartidor != null) {
            val resultado = repartidor.entregarPedido(pedido)
            cambiarEstadoPedido(pedido, "Listo")
            mensajeNotificacion = resultado
        } else {
            cambiarEstadoPedido(pedido, "Listo")
            mensajeNotificacion = "Pedido #${pedido.idPedido} marcado como Listo."
        }
    }

    fun reabastecerTodo() {
        inventarioRepository.reabastecerTodo(15)
        errorStockFaltante = null
        mensajeNotificacion = "Todos los ingredientes fueron reabastecidos con exito (+15 cada uno)."
    }
}
