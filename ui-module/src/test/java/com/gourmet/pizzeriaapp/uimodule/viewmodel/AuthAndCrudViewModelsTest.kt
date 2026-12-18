package com.gourmet.pizzeriaapp.uimodule.viewmodel

import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.repository.InMemoryActividadRepository
import com.gourmet.pizzeriaapp.repository.InMemoryAuthRepository
import com.gourmet.pizzeriaapp.repository.InMemoryClienteRepository
import com.gourmet.pizzeriaapp.repository.InMemoryNotificacionRepository
import com.gourmet.pizzeriaapp.utilidades.GestorRegistro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AuthAndCrudViewModelsTest {

    @Before
    fun limpiar() {
        GestorRegistro.limpiar()
    }

    @Test
    fun `authViewModel registra actividad en login exitoso, fallido y restablecimiento`() {
        val authRepo = InMemoryAuthRepository()
        val actRepo = InMemoryActividadRepository()
        val notifRepo = InMemoryNotificacionRepository()
        val vm = AuthViewModel(authRepo, actRepo, notifRepo)

        vm.emailLogin = "admin@pizzeria.com"
        vm.contrasenaLogin = "Incorrecta1"
        assertFalse(vm.iniciarSesion())
        assertNotNull(vm.errorLogin)

        vm.contrasenaLogin = "Pizza2026!"
        assertTrue(vm.iniciarSesion())
        assertNull(vm.errorLogin)
        assertNotNull(vm.usuarioActual.value)

        assertTrue(actRepo.actividades.value.any { it.titulo == "Inicio de sesión exitoso" })
        assertTrue(actRepo.actividades.value.any { it.titulo == "Intento fallido de inicio de sesión" })
    }

    @Test
    fun `clientesViewModel filtra, ordena, actualiza y elimina clientes`() {
        val clienteRepo = InMemoryClienteRepository()
        val actRepo = InMemoryActividadRepository()
        val vm = ClientesViewModel(
            clienteRepo,
            actRepo,
            CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        )

        assertTrue(vm.registrarCliente("Bárbara Soto", "Av. Ossa 120", "987654321", "barbara@test.cl", "Masa integral"))
        assertTrue(vm.registrarCliente("Andrés Muñoz", "Los Leones 45", "912345678", "andres@test.cl", "Sin cebolla"))

        vm.seleccionarOrden(OrdenCliente.NOMBRE_ASC)
        val ordenados = vm.clientesFiltrados.value
        assertEquals("Andrés Muñoz", ordenados.first().nombre)

        vm.actualizarBusqueda("integral")
        assertEquals(1, vm.clientesFiltrados.value.size)
        assertEquals("Bárbara Soto", vm.clientesFiltrados.value.first().nombre)

        val barbara = vm.clientesFiltrados.value.first()
        assertTrue(vm.eliminarCliente(barbara))
        assertTrue(vm.clientesFiltrados.value.isEmpty())
    }

    @Test
    fun `actividadesViewModel crea, actualiza, filtra y elimina registros`() {
        val actRepo = InMemoryActividadRepository()
        val vm = ActividadesViewModel(
            actRepo,
            CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        )

        assertFalse(vm.registrarActividad(TipoActividad.INTERACCION, "", "Desc", "Pedido", "105", "Admin", EstadoActividad.REGISTRADA))
        assertTrue(vm.registrarActividad(TipoActividad.INTERACCION, "Llamada seguimiento", "Confirmando dirección", "Pedido", "105", "Admin", EstadoActividad.REGISTRADA))

        vm.actualizarBusqueda("105")
        assertEquals(1, vm.actividadesFiltradas.value.size)
        val item = vm.actividadesFiltradas.value.first()

        assertTrue(vm.actualizarActividad(item.idActividad, "Llamada exitosa", "Dirección validada", EstadoActividad.COMPLETADA))
        assertEquals(EstadoActividad.COMPLETADA, vm.actividadesFiltradas.value.first().estado)

        assertTrue(vm.eliminarActividad(item.idActividad))
        assertTrue(vm.actividadesFiltradas.value.isEmpty())
    }
}
