package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.*
import com.gourmet.pizzeriaapp.service.CatalogoProductos
import com.gourmet.pizzeriaapp.utilidades.AnalizadorReflection
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import com.gourmet.pizzeriaapp.utilidades.GestorRegistro
import com.gourmet.pizzeriaapp.utilidades.PromocionFechaHelper
import com.gourmet.pizzeriaapp.utilidades.ValidadorUtilidades
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaboratorioScreen() {
    var pasoSeleccionado by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Laboratorio de Conceptos Tecnicos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Demostracion interactiva de los 5 pilares funcionales.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        item {
            val titulos = listOf(
                "Paso 1: Ranges & Regex",
                "Paso 2: Reflection",
                "Paso 3: Operadores",
                "Paso 4: Desestructuracion",
                "Paso 5: Duplicados"
            )
            PrimaryScrollableTabRow(
                selectedTabIndex = pasoSeleccionado - 1,
                edgePadding = 0.dp
            ) {
                titulos.forEachIndexed { index, titulo ->
                    Tab(
                        selected = (pasoSeleccionado == index + 1),
                        onClick = { pasoSeleccionado = index + 1 },
                        text = { Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        item {
            when (pasoSeleccionado) {
                1 -> SeccionPaso1RangesRegexLab()
                2 -> SeccionPaso2ReflectionLab()
                3 -> SeccionPaso3OperadoresLab()
                4 -> SeccionPaso4DesestructuracionLab()
                5 -> SeccionPaso5DuplicadosLab()
            }
        }
    }
}

@Composable
fun SeccionPaso1RangesRegexLab() {
    var emailPrueba by remember { mutableStateOf("cliente@pizzeria.cl") }
    var telefonoPrueba by remember { mutableStateOf("98765432") }
    var cantidadPrueba by remember { mutableStateOf("4") }

    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Paso 1: Ranges (Rangos) y Expresiones Regulares (Regex)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            val hoy = LocalDate.now()
            val enPeriodo = PromocionFechaHelper.estaEnPeriodoPromocional(hoy)
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("1. ClosedRange<LocalDate> (rangeTo '..' e 'in'):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Rango promocional: ${PromocionFechaHelper.PERIODO_PROMOCIONAL.start} .. ${PromocionFechaHelper.PERIODO_PROMOCIONAL.endInclusive}", fontSize = 12.sp)
                    Text("Fecha actual: $hoy", fontSize = 12.sp)
                    Text(
                        "Resultado 'hoy in PERIODO_PROMOCIONAL': ${if (enPeriodo) "VERDADERO (10% descuento)" else "FALSO"}",
                        color = if (enPeriodo) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("2. IntRange para cantidad (1..100):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = cantidadPrueba,
                        onValueChange = { cantidadPrueba = it },
                        label = { Text("Probar cantidad") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    val cantInt = cantidadPrueba.toIntOrNull()
                    val cantValida = cantInt != null && ValidadorUtilidades.validarCantidadEnRango(cantInt)
                    Text(
                        text = if (cantValida) "Cantidad $cantInt es valida en 1..100" else "Cantidad invalida (debe ser entero entre 1 y 100)",
                        color = if (cantValida) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("3. Regex Email (nombre@dominio.com):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = emailPrueba,
                        onValueChange = { emailPrueba = it },
                        label = { Text("Correo electronico") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    val emailValido = ValidadorUtilidades.validarEmail(emailPrueba)
                    Text(
                        text = if (emailValido) "Correo con formato valido" else "Formato invalido segun REGEX_EMAIL",
                        color = if (emailValido) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("4. Regex Formateador Telefonico (+XX (XXX) XXX-XXXX):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = telefonoPrueba,
                        onValueChange = { telefonoPrueba = it },
                        label = { Text("Numero telefonico") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    val formateado = FormatoUtilidades.formatearTelefono(telefonoPrueba)
                    Text(
                        text = "Formato uniforme generado: $formateado",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SeccionPaso2ReflectionLab() {
    val clases = listOf(
        "PizzaPromocional" to PizzaPromocional::class.java,
        "ComboFamiliar" to ComboFamiliar::class.java,
        "Pizza (Estandar)" to Pizza::class.java,
        "Cliente" to Cliente::class.java,
        "Pedido" to Pedido::class.java
    )
    var indexSeleccionado by remember { mutableIntStateOf(0) }
    val info = remember(indexSeleccionado) {
        AnalizadorReflection.obtenerInformacionClase(clases[indexSeleccionado].second)
    }

    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Paso 2: Anotaciones (@Promocionable) y Reflection",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text("Seleccione la clase para inspeccionar en tiempo de ejecucion:", fontSize = 12.sp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                clases.forEachIndexed { i, (nombre, _) ->
                    FilterChip(
                        selected = (indexSeleccionado == i),
                        onClick = { indexSeleccionado = i },
                        label = { Text(nombre, fontSize = 11.sp) }
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Entidad: ${info.nombreSimple} (${info.nombreCompleto})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    Text("Anotaciones detectadas (${info.anotaciones.size}):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    if (info.anotaciones.isEmpty()) {
                        Text("  (Sin anotaciones personalizadas a nivel de clase)", fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    } else {
                        info.anotaciones.forEach {
                            Text("  - $it", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }
                    }

                    Text("Propiedades y campos (${info.propiedades.size}):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    info.propiedades.take(8).forEach { (prop, tipo) ->
                        Text("  - $prop: $tipo", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    if (info.propiedades.size > 8) {
                        Text("  ... (${info.propiedades.size - 8} mas)", fontSize = 10.sp)
                    }

                    Text("Metodos declarados (${info.metodos.size}):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    info.metodos.take(6).forEach { (metodo, retorno) ->
                        Text("  - $metodo -> $retorno", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionPaso3OperadoresLab() {
    var resultadoCombinacion by remember { mutableStateOf<String?>(null) }
    var resultadoIgualdad by remember { mutableStateOf<String?>(null) }

    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Paso 3: Sobrecarga de Operadores ('+' y '==')",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("1. Sobrecarga del operador '+' (Pedido + Pedido):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Combina dos instancias de Pedido sumando productos, concatenando notas y recalculando totales.", fontSize = 12.sp)

                    Button(
                        onClick = {
                            val clienteA = Cliente("Carlos", "999111", "carlos@test.com", "Calle A 100")
                            val ped1 = Pedido(101, clienteA, listOf(CatalogoProductos.catalogo[0]), notas = "Sin picante")
                            val ped2 = Pedido(102, clienteA, listOf(CatalogoProductos.catalogo[5]), notas = "Bien fria")

                            val combinado = ped1 + ped2

                            resultadoCombinacion = """
                                Pedido 1: #${ped1.idPedido} (${ped1.productos.size} prod, notas: '${ped1.notas}')
                                Pedido 2: #${ped2.idPedido} (${ped2.productos.size} prod, notas: '${ped2.notas}')
                                --- EJECUTANDO 'ped1 + ped2' ---
                                Pedido Combinado: #${combinado.idPedido}
                                Total productos: ${combinado.productos.size}
                                Notas combinadas: '${combinado.notas}'
                                Total recalculado: ${"$"}${"%,.2f".format(combinado.calcularTotal())}
                            """.trimIndent()
                        }
                    ) {
                        Text("Ejecutar 'ped1 + ped2'")
                    }

                    if (resultadoCombinacion != null) {
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = resultadoCombinacion!!,
                                modifier = Modifier.padding(8.dp),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("2. Sobrecarga del operador '==' (equals() en Producto y Cliente):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Compara por atributos clave ignorando mayusculas y precio:", fontSize = 12.sp)

                    Button(
                        onClick = {
                            val p1 = Producto("Pizza Napolitana", 9490.0, categoria = "Pizza")
                            val p2 = Producto("PIZZA NAPOLITANA", 9990.0, categoria = "Pizza")
                            val sonIguales = (p1 == p2)

                            resultadoIgualdad = """
                                p1 = Producto("Pizza Napolitana", ${'$'}9490, cat="Pizza")
                                p2 = Producto("PIZZA NAPOLITANA", ${'$'}9990, cat="Pizza")
                                Evaluacion 'p1 == p2': $sonIguales
                                Razon: Coinciden en nombre y categoria (ignoreCase = true).
                            """.trimIndent()
                        }
                    ) {
                        Text("Evaluar 'p1 == p2'")
                    }

                    if (resultadoIgualdad != null) {
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = resultadoIgualdad!!,
                                modifier = Modifier.padding(8.dp),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionPaso4DesestructuracionLab() {
    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Paso 4: Declaraciones de Desestructuracion",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            val cliente = Cliente("Valeria Morales", "+56 (987) 123-4567", "valeria@gmail.com", "Av. Brasil 450")
            val (nom, correo, fono) = cliente

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("1. Desestructuracion en Cliente:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("val (nombre, email, telefono) = cliente", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Text("- nombre (component1): $nom", fontSize = 12.sp)
                    Text("- email (component2): $correo", fontSize = 12.sp)
                    Text("- telefono (component3): $fono", fontSize = 12.sp)
                }
            }

            val pedido = Pedido(105, cliente, listOf(CatalogoProductos.catalogo[0], CatalogoProductos.catalogo[1]))
            val (cli, prods, total) = pedido

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("2. Desestructuracion en Pedido:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("val (cliente, productos, total) = pedido", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    Text("- cliente (component1): ${cli.nombre}", fontSize = 12.sp)
                    Text("- productos (component2): ${prods.size} item(s)", fontSize = 12.sp)
                    Text("- total (component3): ${"$"}${"%,.2f".format(total)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            val match = Regex("^(\\d{2})(\\d{3})(\\d{3})(\\d{4})$").matchEntire("569876543210")
            if (match != null) {
                val (pais, area, prefijo, linea) = match.destructured
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("3. Desestructuracion en Regex Match:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("val (pais, area, prefijo, linea) = match.destructured", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text("- pais: +$pais | area: ($area) | prefijo: $prefijo | linea: $linea", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionPaso5DuplicadosLab() {
    var registroLog by remember { mutableStateOf<List<String>>(emptyList()) }

    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Paso 5: Evaluacion de Igualdad y Deteccion de Duplicados",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "GestorRegistro utiliza colecciones Set junto con sobreescritura coherente de equals() y hashCode() para garantizar que no existan entidades duplicadas.",
                fontSize = 12.sp
            )

            Button(
                onClick = {
                    val logs = mutableListOf<String>()
                    val c1 = Cliente("Lucia Gomez", "9876", "lucia@test.com", "Calle 1")
                    val c2 = Cliente("LUCIA GOMEZ", "5555", "lucia@test.com", "Calle Otra")

                    val reg1 = GestorRegistro.registrarCliente(c1)
                    logs.add("1. Registro c1 ('Lucia Gomez'): ${if (reg1) "EXITOSO (Nuevo)" else "DUPLICADO DETECTADO"}")

                    val reg2 = GestorRegistro.registrarCliente(c2)
                    logs.add("2. Registro c2 ('LUCIA GOMEZ'): ${if (reg2) "EXITOSO (Nuevo)" else "RECHAZADO (Duplicado por equals/hashCode)"}")

                    val p1 = Producto("Pizza Margarita", 8990.0, categoria = "Pizza")
                    val p2 = Producto("PIZZA MARGARITA", 9990.0, categoria = "Pizza")

                    val regP1 = GestorRegistro.registrarProducto(p1)
                    logs.add("3. Registro p1 ('Pizza Margarita'): ${if (regP1) "EXITOSO (Nuevo)" else "DUPLICADO DETECTADO"}")

                    val regP2 = GestorRegistro.registrarProducto(p2)
                    logs.add("4. Registro p2 ('PIZZA MARGARITA'): ${if (regP2) "EXITOSO (Nuevo)" else "RECHAZADO (Duplicado por equals/hashCode)"}")

                    registroLog = logs
                }
            ) {
                Text("Probar Deteccion de Duplicados en GestorRegistro")
            }

            if (registroLog.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        registroLog.forEach {
                            Text(text = it, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
