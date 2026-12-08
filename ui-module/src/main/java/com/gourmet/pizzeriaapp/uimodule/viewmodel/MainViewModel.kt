package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.PedidoRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado observable de la pantalla de inicio con el resumen del sistema.
 */
data class ResumenEstado(
    val totalClientes: Int = 0,
    val totalPedidos: Int = 0,
    val ultimoCliente: String? = null,
    val cargando: Boolean = true,
    val mensajeProgreso: String = "Cargando datos desde el sistema..."
)

/**
 * ViewModel de la pantalla principal de inicio.
 * Gestiona la obtencion y actualizacion reactiva del resumen de clientes y pedidos.
 */
class MainViewModel(
    private val clienteRepository: ClienteRepository,
    private val pedidoRepository: PedidoRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    cargarAlIniciar: Boolean = true
) : ViewModel() {

    constructor() : this(
        clienteRepository = RepositoryProvider.clienteRepository,
        pedidoRepository = RepositoryProvider.pedidoRepository
    )

    private val _resumen = MutableStateFlow(ResumenEstado())
    val resumen: StateFlow<ResumenEstado> = _resumen.asStateFlow()

    init {
        viewModelScope.launch(dispatcher) {
            combine(
                clienteRepository.clientes,
                pedidoRepository.pedidos
            ) { clientes, pedidos ->
                Triple(clientes.size, pedidos.size, clientes.lastOrNull()?.nombre)
            }.collect { (totalCli, totalPed, ultimo) ->
                if (!_resumen.value.cargando) {
                    _resumen.update {
                        it.copy(
                            totalClientes = totalCli,
                            totalPedidos = totalPed,
                            ultimoCliente = ultimo
                        )
                    }
                }
            }
        }
        if (cargarAlIniciar) {
            actualizarResumen(conSimulacionCarga = true)
        }
    }

    fun actualizarResumen(conSimulacionCarga: Boolean = false) {
        viewModelScope.launch(dispatcher) {
            if (conSimulacionCarga) {
                _resumen.update {
                    it.copy(
                        cargando = true,
                        mensajeProgreso = "Cargando datos desde el sistema..."
                    )
                }
                delay(1800)
                _resumen.update {
                    it.copy(mensajeProgreso = "Generando resumen de clientes y pedidos...")
                }
                delay(1700)
            }

            val clientes = clienteRepository.obtenerClientes()
            val pedidos = pedidoRepository.obtenerPedidos()

            _resumen.update {
                it.copy(
                    totalClientes = clientes.size,
                    totalPedidos = pedidos.size,
                    ultimoCliente = clientes.lastOrNull()?.nombre,
                    cargando = false,
                    mensajeProgreso = ""
                )
            }
        }
    }
}
