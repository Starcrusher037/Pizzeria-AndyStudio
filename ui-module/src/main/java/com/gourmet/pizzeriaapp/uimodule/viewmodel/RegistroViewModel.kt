package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.CuentaUsuario
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.NotificacionSistema
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Pizza
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import com.gourmet.pizzeriaapp.repository.ActividadRepository
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.InventarioRepository
import com.gourmet.pizzeriaapp.repository.NotificacionRepository
import com.gourmet.pizzeriaapp.repository.PedidoRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

enum class OrdenPedido(val etiqueta: String) {
    MAS_RECIENTES("Más recientes"),
    MAYOR_MONTO("Mayor monto"),
    POR_ESTADO("Por estado")
}

/**
 * ViewModel responsable del flujo de registro de clientes, carrito,
 * gestion CRUD de pedidos, logistica de repartidores y notificaciones automaticas.
 */
class RegistroViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val inventarioRepository: InventarioRepository,
    private val actividadRepository: ActividadRepository = RepositoryProvider.actividadRepository,
    private val notificacionRepository: NotificacionRepository = RepositoryProvider.notificacionRepository
) : ViewModel() {

    constructor(
        clienteRepository: ClienteRepository,
        pedidoRepository: PedidoRepository,
        inventarioRepository: InventarioRepository
    ) : this(
        clienteRepository = clienteRepository,
        pedidoRepository = pedidoRepository,
        inventarioRepository = inventarioRepository,
        actividadRepository = RepositoryProvider.actividadRepository,
        notificacionRepository = RepositoryProvider.notificacionRepository
    )

    constructor() : this(
        clienteRepository = RepositoryProvider.clienteRepository,
        pedidoRepository = RepositoryProvider.pedidoRepository,
        inventarioRepository = RepositoryProvider.inventarioRepository,
        actividadRepository = RepositoryProvider.actividadRepository,
        notificacionRepository = RepositoryProvider.notificacionRepository
    )

    val pedidos: StateFlow<List<Pedido>> = pedidoRepository.pedidos
    val clientesRegistrados: StateFlow<Set<Cliente>> = clienteRepository.clientes
    val notificaciones: StateFlow<List<NotificacionSistema>> = notificacionRepository.notificaciones
    val listaRepartidores: List<Repartidor>
        get() = pedidoRepository.obtenerRepartidores()

    var repartidoresRevision by mutableIntStateOf(0)
        private set

    var nombreCliente by mutableStateOf("")
    var telefonoCliente by mutableStateOf("")
    var emailCliente by mutableStateOf("")
    var direccionCliente by mutableStateOf("")
    var notasPedido by mutableStateOf("")
    var tipoEntrega by mutableStateOf("Domicilio")
    var preferenciasEntrega by mutableStateOf("")

    var busquedaPedido by mutableStateOf("")
    var filtroEstadoPedido by mutableStateOf("Todos")
    var ordenPedido by mutableStateOf(OrdenPedido.MAS_RECIENTES)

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

    fun agregarPizzaPersonalizada(
        pizza: PizzaCatalogo,
        tamanio: String,
        ingredientesExtra: List<String>,
        mensaje: String? = null
    ) {
        val base = pizza.toProducto(tamanio)
        val precioExtra = ingredientesExtra.size * 1500.0
        val nombreFinal = if (ingredientesExtra.isEmpty()) {
            base.nombre
        } else {
            "${base.nombre} + ${ingredientesExtra.joinToString(", ")}"
        }
        val productoFinal = Pizza(
            nombrePizza = nombreFinal,
            precioUnitario = base.precio + precioExtra,
            receta = (base.ingredientes + ingredientesExtra).distinct()
        )
        agregarProductoAlCarrito(
            producto = productoFinal,
            cantidad = 1,
            mensaje = mensaje ?: "$nombreFinal agregada al carrito."
        )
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
        preferenciasEntrega = ""
        tipoEntrega = "Domicilio"
    }

    fun limpiarFormularioCompleto() {
        nombreCliente = ""
        telefonoCliente = ""
        emailCliente = ""
        direccionCliente = ""
        limpiarCarrito()
    }

    fun cargarClienteEnFormulario(cliente: Cliente) {
        nombreCliente = cliente.nombre
        telefonoCliente = cliente.telefono ?: ""
        emailCliente = cliente.email ?: ""
        direccionCliente = cliente.direccion
        if (cliente.preferenciasCompra.isNotBlank() && preferenciasEntrega.isBlank()) {
            preferenciasEntrega = cliente.preferenciasCompra
        }
    }

    fun prellenarDesdeCuenta(cuenta: CuentaUsuario) {
        if (nombreCliente.isBlank()) nombreCliente = cuenta.nombre
        if (telefonoCliente.isBlank()) telefonoCliente = cuenta.telefono ?: ""
        if (emailCliente.isBlank()) emailCliente = cuenta.email
        if (direccionCliente.isBlank()) direccionCliente = cuenta.direccion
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
            fecha = LocalDate.now(),
            tipoEntrega = tipoEntrega,
            preferenciasEntrega = preferenciasEntrega.ifBlank { null }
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
        return try {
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
                direccion = valDireccion.getOrThrow(),
                preferenciasCompra = preferenciasEntrega.trim()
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
                fecha = LocalDate.now(),
                tipoEntrega = tipoEntrega,
                preferenciasEntrega = preferenciasEntrega.ifBlank { null }
            )

            val msgNotif = pedidoRepository.notificarCliente(pedidoCreado)
            val repartidor = pedidoRepository.asignarRepartidor(pedidoCreado)
            val msgRepartidor = if (repartidor != null) {
                "Repartidor sugerido: ${repartidor.nombre} (${repartidor.distanciaKm} km)"
            } else {
                "Sin repartidor disponible de momento"
            }

            pedidoRepository.guardarPedido(pedidoCreado)

            actividadRepository.registrarActividad(
                tipo = TipoActividad.PEDIDO,
                titulo = "Nuevo pedido #${pedidoCreado.idPedido} registrado",
                descripcion = "${nuevoCliente.nombre} solicitó ${pedidoCreado.productos.size} producto(s) ($tipoEntrega). Total: ${FormatoUtilidades.formatearCLP(pedidoCreado.calcularTotal(), true)}.",
                entidadTipo = "Pedido",
                entidadId = pedidoCreado.idPedido.toString(),
                usuarioResponsable = nuevoCliente.nombre,
                estado = EstadoActividad.REGISTRADA
            )

            notificacionRepository.emitirNotificacion(
                titulo = "Pedido #${pedidoCreado.idPedido} en preparación",
                mensaje = "Hola ${nuevoCliente.nombre}, recibimos tu pedido ($tipoEntrega). Pronto pasará al horno.",
                tipo = TipoNotificacion.ESTADO_PEDIDO,
                pedidoId = pedidoCreado.idPedido,
                destinatarioEmail = nuevoCliente.email
            )

            limpiarFormularioCompleto()

            mensajeNotificacion = "Pedido #${pedidoCreado.idPedido} registrado con exito.$avisoCliente. $msgRepartidor. $msgNotif"
            true
        } catch (e: Exception) {
            mensajeNotificacion = "Error inesperado al registrar pedido: ${e.message}"
            false
        }
    }

    fun cambiarEstadoPedido(pedido: Pedido, nuevoEstado: String) {
        pedidoRepository.actualizarEstadoPedido(pedido.idPedido, nuevoEstado)
        repartidoresRevision++

        actividadRepository.registrarActividad(
            tipo = TipoActividad.PEDIDO,
            titulo = "Pedido #${pedido.idPedido} -> $nuevoEstado",
            descripcion = "Se actualizó el estado del pedido de ${pedido.cliente.nombre} a '$nuevoEstado'.",
            entidadTipo = "Pedido",
            entidadId = pedido.idPedido.toString(),
            usuarioResponsable = "Personal / Reparto",
            estado = if (nuevoEstado == "Entregado" || nuevoEstado == "Listo" || nuevoEstado == "Cancelado") {
                EstadoActividad.COMPLETADA
            } else {
                EstadoActividad.EN_SEGUIMIENTO
            }
        )

        val tipoNotif = when {
            nuevoEstado.contains("Proximo", ignoreCase = true) ||
                nuevoEstado.contains("Próximo", ignoreCase = true) -> TipoNotificacion.PROXIMO_ENTREGA
            else -> TipoNotificacion.ESTADO_PEDIDO
        }

        val mensajeAlert = when (nuevoEstado) {
            "En camino" -> "Tu pedido #${pedido.idPedido} ya salió con el repartidor hacia ${pedido.cliente.direccion}."
            "Próximo a entregar", "Proximo a entregar" -> "¡Prepárate! Tu pedido #${pedido.idPedido} está próximo a llegar a tu dirección."
            "Entregado", "Listo" -> "¡Tu pedido #${pedido.idPedido} fue entregado! Buen provecho."
            "Cancelado" -> "Tu pedido #${pedido.idPedido} fue cancelado."
            else -> "El estado de tu pedido #${pedido.idPedido} cambió a: $nuevoEstado."
        }

        notificacionRepository.emitirNotificacion(
            titulo = "Pedido #${pedido.idPedido}: $nuevoEstado",
            mensaje = mensajeAlert,
            tipo = tipoNotif,
            pedidoId = pedido.idPedido,
            destinatarioEmail = pedido.cliente.email
        )
    }

    fun actualizarDetallesPedido(
        pedido: Pedido,
        nuevasNotas: String?,
        nuevoTipoEntrega: String,
        nuevasPreferenciasEntrega: String?
    ): Boolean {
        val ok = pedidoRepository.actualizarPedido(
            idPedido = pedido.idPedido,
            notas = nuevasNotas,
            tipoEntrega = nuevoTipoEntrega,
            preferenciasEntrega = nuevasPreferenciasEntrega
        )
        if (ok) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.PEDIDO,
                titulo = "Detalles actualizados en pedido #${pedido.idPedido}",
                descripcion = "Modalidad: $nuevoTipoEntrega | Preferencias: ${nuevasPreferenciasEntrega?.ifBlank { "Sin cambios" } ?: "Sin cambios"}.",
                entidadTipo = "Pedido",
                entidadId = pedido.idPedido.toString(),
                usuarioResponsable = "Personal Autorizado",
                estado = EstadoActividad.EN_SEGUIMIENTO
            )
            mensajeNotificacion = "Pedido #${pedido.idPedido} actualizado correctamente."
        } else {
            mensajeNotificacion = "No se pudo actualizar el pedido #${pedido.idPedido}."
        }
        return ok
    }

    fun eliminarPedido(pedido: Pedido): Boolean {
        val ok = pedidoRepository.eliminarPedido(pedido.idPedido)
        repartidoresRevision++
        if (ok) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.PEDIDO,
                titulo = "Pedido #${pedido.idPedido} eliminado",
                descripcion = "Se eliminó del sistema el pedido de ${pedido.cliente.nombre}.",
                entidadTipo = "Pedido",
                entidadId = pedido.idPedido.toString(),
                usuarioResponsable = "Personal Autorizado",
                estado = EstadoActividad.COMPLETADA
            )
            mensajeNotificacion = "Pedido #${pedido.idPedido} eliminado del sistema."
        } else {
            mensajeNotificacion = "No se encontró el pedido #${pedido.idPedido}."
        }
        return ok
    }

    fun asignarRepartidorAPedido(pedido: Pedido, idRepartidor: Int? = null): Repartidor? {
        val repartidor = pedidoRepository.asignarRepartidorAPedido(pedido.idPedido, idRepartidor)
        repartidoresRevision++
        if (repartidor != null) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.ENTREGA,
                titulo = "Repartidor asignado al pedido #${pedido.idPedido}",
                descripcion = "${repartidor.nombre} (${repartidor.distanciaKm} km) inició el despacho hacia ${pedido.cliente.direccion}.",
                entidadTipo = "Pedido",
                entidadId = pedido.idPedido.toString(),
                usuarioResponsable = repartidor.nombre,
                estado = EstadoActividad.EN_SEGUIMIENTO
            )
            notificacionRepository.emitirNotificacion(
                titulo = "Repartidor asignado - Pedido #${pedido.idPedido}",
                mensaje = "${repartidor.nombre} va en camino con tu pedido a ${pedido.cliente.direccion}.",
                tipo = TipoNotificacion.ESTADO_PEDIDO,
                pedidoId = pedido.idPedido,
                destinatarioEmail = pedido.cliente.email
            )
            mensajeNotificacion = "Pedido #${pedido.idPedido} asignado a ${repartidor.nombre} (En camino)."
        } else {
            mensajeNotificacion = "No hay repartidores disponibles en este momento."
        }
        return repartidor
    }

    fun entregarPedidoConRepartidor(pedido: Pedido) {
        val repartidor = pedido.repartidorAsignado
            ?: listaRepartidores.firstOrNull { it.disponible }
            ?: listaRepartidores.firstOrNull()
        if (repartidor != null) {
            val resultado = repartidor.entregarPedido(pedido)
            cambiarEstadoPedido(pedido, "Entregado")
            mensajeNotificacion = resultado
        } else {
            cambiarEstadoPedido(pedido, "Entregado")
            mensajeNotificacion = "Pedido #${pedido.idPedido} marcado como Entregado."
        }
    }

    fun filtrarYOrdenarPedidos(pedidosLista: List<Pedido>): List<Pedido> {
        val filtrados = pedidosLista.filter { pedido ->
            val coincideEstado = filtroEstadoPedido == "Todos" ||
                pedido.estadoPedido.equals(filtroEstadoPedido, ignoreCase = true)
            val coincideBusqueda = busquedaPedido.isBlank() ||
                pedido.idPedido.toString().contains(busquedaPedido.trim(), ignoreCase = true) ||
                pedido.cliente.nombre.contains(busquedaPedido.trim(), ignoreCase = true) ||
                pedido.cliente.direccion.contains(busquedaPedido.trim(), ignoreCase = true) ||
                pedido.productos.any { it.nombre.contains(busquedaPedido.trim(), ignoreCase = true) }
            coincideEstado && coincideBusqueda
        }
        return when (ordenPedido) {
            OrdenPedido.MAS_RECIENTES -> filtrados.sortedByDescending { it.idPedido }
            OrdenPedido.MAYOR_MONTO -> filtrados.sortedByDescending { it.calcularTotal() }
            OrdenPedido.POR_ESTADO -> filtrados.sortedBy { it.estadoPedido }
        }
    }

    fun enviarNotificacionPromocion(titulo: String, mensaje: String) {
        notificacionRepository.emitirNotificacion(
            titulo = titulo,
            mensaje = mensaje,
            tipo = TipoNotificacion.PROMOCION
        )
        actividadRepository.registrarActividad(
            tipo = TipoActividad.NOTIFICACION,
            titulo = "Promoción enviada: $titulo",
            descripcion = mensaje,
            entidadTipo = "Promocion",
            entidadId = titulo,
            usuarioResponsable = "Personal Autorizado",
            estado = EstadoActividad.COMPLETADA
        )
        mensajeNotificacion = "Notificación promocional enviada a todos los clientes."
    }

    fun marcarNotificacionLeida(idNotificacion: Int) {
        notificacionRepository.marcarComoLeida(idNotificacion)
    }

    fun marcarTodasNotificacionesLeidas() {
        notificacionRepository.marcarTodasComoLeidas()
    }

    fun reabastecerTodo() {
        inventarioRepository.reabastecerTodo(15)
        errorStockFaltante = null
        mensajeNotificacion = "Todos los ingredientes fueron reabastecidos con exito (+15 cada uno)."
    }
}
