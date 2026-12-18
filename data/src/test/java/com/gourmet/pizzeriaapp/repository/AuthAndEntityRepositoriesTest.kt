package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Pizza
import com.gourmet.pizzeriaapp.model.RolUsuario
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import com.gourmet.pizzeriaapp.utilidades.GestorRegistro
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AuthAndEntityRepositoriesTest {

    @Before
    fun limpiarGestor() {
        GestorRegistro.limpiar()
    }

    @Test
    fun `authRepository permite login exitoso, bloquea tras intentos fallidos y restablece contrasena`() {
        val authRepo = InMemoryAuthRepository()

        // Intento exitoso con personal autorizado
        val ok = authRepo.iniciarSesion("admin@pizzeria.com", "Pizza2026!")
        assertTrue(ok.isSuccess)
        assertEquals(RolUsuario.PERSONAL, authRepo.usuarioActual.value?.rol)
        authRepo.cerrarSesion()
        assertNull(authRepo.usuarioActual.value)

        // Intentos fallidos hasta bloquear
        repeat(InMemoryAuthRepository.MAX_INTENTOS_FALLIDOS) {
            val fallo = authRepo.iniciarSesion("admin@pizzeria.com", "ClaveMala1")
            assertTrue(fallo.isFailure)
        }
        val bloqueado = authRepo.iniciarSesion("admin@pizzeria.com", "Pizza2026!")
        assertTrue(bloqueado.isFailure)

        // Recuperar y restablecer contrasena desbloquea la cuenta
        val codigoRes = authRepo.solicitarCodigoRecuperacion("admin@pizzeria.com")
        assertTrue(codigoRes.isSuccess)
        val codigo = codigoRes.getOrThrow()

        val codigoInvalido = authRepo.restablecerContrasena("admin@pizzeria.com", "000000", "Nueva123")
        assertTrue(codigoInvalido.isFailure)

        val resetOk = authRepo.restablecerContrasena("admin@pizzeria.com", codigo, "Nueva2026")
        assertTrue(resetOk.isSuccess)

        val loginNuevo = authRepo.iniciarSesion("admin@pizzeria.com", "Nueva2026")
        assertTrue(loginNuevo.isSuccess)
    }

    @Test
    fun `clienteRepository permite crear, actualizar y eliminar clientes`() {
        val repo = InMemoryClienteRepository()
        val totalInicial = repo.obtenerTotalClientes()

        val nuevo = Cliente("Diego Rojas", "+56911112222", "diego@correo.cl", "Av. Italia 500", "Sin aceitunas")
        assertTrue(repo.registrarCliente(nuevo))
        assertEquals(totalInicial + 1, repo.obtenerTotalClientes())

        val actualizado = Cliente("Diego Rojas M.", "+56911112222", "diego@correo.cl", "Av. Italia 800", "Masa delgada")
        assertTrue(repo.actualizarCliente(nuevo, actualizado))
        assertTrue(repo.obtenerClientes().any { it.nombre == "Diego Rojas M." && it.preferenciasCompra == "Masa delgada" })

        assertTrue(repo.eliminarCliente(actualizado))
        assertEquals(totalInicial, repo.obtenerTotalClientes())
    }

    @Test
    fun `pedidoRepository asigna repartidor, libera al entregar, actualiza detalles y elimina`() {
        val repo = InMemoryPedidoRepository()
        val cliente = Cliente("Sofía Lara", "+56922223333", "sofia@correo.cl", "Calle Norte 45")
        val id = repo.generarSiguienteId()
        val pedido = Pedido(
            idPedido = id,
            cliente = cliente,
            productos = listOf(Pizza("Margarita (Mediana)", 9990.0, listOf("Masa", "Mozzarella"))),
            tipoEntrega = "Domicilio",
            preferenciasEntrega = "Timbre 2"
        )
        repo.guardarPedido(pedido)

        val repartidor = repo.asignarRepartidorAPedido(id, 1)
        assertNotNull(repartidor)
        assertFalse(repartidor!!.disponible)
        val enCamino = repo.obtenerPedidos().find { it.idPedido == id }
        assertEquals("En camino", enCamino?.estadoPedido)

        assertTrue(repo.actualizarPedido(id, "Bien horneada", "Entrega sin contacto", "Dejar en conserjería"))
        val editado = repo.obtenerPedidos().find { it.idPedido == id }
        assertEquals("Entrega sin contacto", editado?.tipoEntrega)
        assertEquals("Dejar en conserjería", editado?.preferenciasEntrega)

        repo.actualizarEstadoPedido(id, "Entregado")
        assertTrue(repartidor.disponible)

        assertTrue(repo.eliminarPedido(id))
        assertNull(repo.obtenerPedidos().find { it.idPedido == id })
    }

    @Test
    fun `actividadYNotificacionRepositories soportan CRUD y marcado de lectura`() {
        val actRepo = InMemoryActividadRepository()
        val notifRepo = InMemoryNotificacionRepository()

        val creada = actRepo.registrarActividad(
            tipo = TipoActividad.INTERACCION,
            titulo = "Llamada de confirmación",
            descripcion = "Cliente confirmó horario de entrega",
            entidadTipo = "Pedido",
            entidadId = "102",
            usuarioResponsable = "Admin",
            estado = EstadoActividad.REGISTRADA
        )
        assertEquals(1, actRepo.obtenerPorEntidad("Pedido", "102").size)
        assertTrue(actRepo.actualizarActividad(creada.idActividad, "Llamada completada", "Horario confirmado", EstadoActividad.COMPLETADA))
        assertTrue(actRepo.eliminarActividad(creada.idActividad))

        val notif = notifRepo.emitirNotificacion("Promo Test", "2x1", TipoNotificacion.PROMOCION)
        assertFalse(notif.leida)
        notifRepo.marcarComoLeida(notif.idNotificacion)
        assertTrue(notifRepo.notificaciones.value.first { it.idNotificacion == notif.idNotificacion }.leida)
    }
}
