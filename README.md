# Pizzería Gourmet

Aplicación Android multi-módulo desarrollada en **Kotlin** y **Jetpack Compose** para la gestión integral de una pizzería gourmet: autenticación por roles, catálogo de productos, carrito y creación de pedidos, seguimiento automático en segundo plano, despacho de repartidores, administración de clientes, inventario, bitácora de actividades y notificaciones.

## Estructura del proyecto

El proyecto sigue una arquitectura modular con separación de responsabilidades y patrón **MVVM**:

```text
Pizzeria-AndyStudio/
├── app/                          # Módulo principal de la aplicación Android
│   └── src/main/java/com/gourmet/pizzeriaapp/
│       ├── PizzeriaApplication.kt          # Inicialización global (BroadcastReceiver Wi-Fi y NetworkCallback)
│       ├── MainActivity.kt                 # Punto de entrada y navegación principal
│       ├── PedidosActivity.kt              # Gestión de pedidos y deep link (pizzeria://confirmacion)
│       ├── NuevoPedidoActivity.kt          # Catálogo y formulario de nuevo pedido
│       ├── RepartidoresActivity.kt         # Gestión de flota de repartidores y despachos
│       ├── ClientesActivity.kt             # Administración CRUD de clientes
│       ├── ActividadesActivity.kt          # Bitácora de actividades del sistema
│       ├── service/
│       │   └── PedidoNotificacionService.kt # Foreground Service de seguimiento y notificaciones
│       ├── receiver/
│       │   └── WifiSyncBroadcastReceiver.kt # Escucha global de conectividad Wi-Fi y sincronización
│       ├── provider/
│       │   └── PedidoContentProvider.kt     # Content Provider de pedidos (permiso signature)
│       └── util/
│           └── CompartirPedidoHelper.kt     # Intent implícito para compartir pedidos
├── ui-module/                    # Capa de presentación (Jetpack Compose + Material 3)
│   └── src/main/java/com/gourmet/pizzeriaapp/uimodule/
│       ├── PizzeriaMainScreen.kt           # Contenedor principal y navegación entre pestañas
│       ├── components/                     # TopBar, BottomNavBar, carrito y panel de notificaciones
│       ├── screens/                        # Pantallas (Inicio, Pedidos, Repartidores, Clientes, Promos, Sucursales, Actividades, Auth, etc.)
│       ├── theme/                          # Colores, tipografía y tema Material 3
│       └── viewmodel/                      # ViewModels MVVM (Auth, Main, Registro, Consulta, Clientes, Actividades)
├── data/                         # Capa de dominio y datos
│   └── src/main/java/com/gourmet/pizzeriaapp/
│       ├── model/                          # Entidades (Pedido, Pizza, Producto, Cliente, Repartidor, CuentaUsuario, etc.)
│       ├── repository/                     # Contratos, implementaciones en memoria y RepositoryProvider
│       └── service/                        # Servicios de dominio (PedidoService, InventarioService, CatalogoProductos)
├── utilities/                    # Utilidades compartidas
│   └── src/main/java/com/gourmet/pizzeriaapp/
│       ├── util/ValidadorEntrada.kt        # Validaciones de formularios
│       └── utilidades/                     # Formateo CLP/teléfono, promociones por fecha y utilidades generales
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

## Tecnologías

- **Lenguaje:** Kotlin `2.2.10`
- **Build System:** Gradle `9.6.0` / Android Gradle Plugin `9.5.1`
- **SDK:** `minSdk = 26` · `compileSdk = 37` · `targetSdk = 37` · Java `11`
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended
- **Imágenes:** Coil Compose `2.7.0`
- **Arquitectura y estado:** AndroidX Lifecycle `2.11.0` (`ViewModel`, `LiveData`, `Runtime KTX`), `StateFlow`
- **Asincronía:** Kotlinx Coroutines `1.10.2`
- **Core Android:** AndroidX Core KTX `1.19.1`, Activity Compose `1.13.0`
- **Componentes Android:** `Service` (Foreground `dataSync`), `BroadcastReceiver`, `ContentProvider`, `Intent` explícitos e implícitos (`ACTION_SEND`, `ACTION_VIEW` deep link)
- **Pruebas:** JUnit `4.13.2`, AndroidX Test JUnit `1.3.0`, Espresso Core `3.7.0`, Compose UI Test JUnit 4

## Uso de la aplicación

### 1. Inicio de sesión y roles

La aplicación incluye cuentas precargadas para probar los distintos roles:

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Personal / Admin | `admin@pizzeria.com` | `Pizza2026!` |
| Repartidor | `carlos@pizzeria.com` | `Reparto2026!` |
| Cliente | `cliente@pizzeria.com` | `Cliente2026!` |

También permite registrar nuevas cuentas y gestionar la recuperación de contraseña desde la pantalla de autenticación.

### 2. Navegación principal

- **Inicio:** Banner promocional, accesos directos a las Activities dedicadas (para personal/repartidores), estado de sincronización Wi-Fi, resumen general y menú destacado.
- **Nuevo Pedido:** Exploración del catálogo por categoría, personalización de pizzas y agregado al carrito (`CartCheckoutSheet`).
- **Pedidos:** Búsqueda, filtros por estado y ordenamiento. Muestra el pedido activo principal con línea de tiempo, otros pedidos activos con acciones (**Repartidor**, **Cancelar**, **Actualizar**, **Compartir**) y el historial dinámico de **Pedidos anteriores** con opción de volver a pedir.
- **Promos:** Promociones vigentes aplicables al pedido.
- **Sucursales:** Información de sucursales disponibles.

### 3. Activities y componentes del sistema

- **`PedidosActivity`:** Gestión y seguimiento de pedidos; soporta apertura mediante enlace externo (`pizzeria://confirmacion?pedidoId=<ID>`).
- **`RepartidoresActivity`:** Panel dedicado a métricas de flota, despacho de entregas activas, búsqueda, filtrado por disponibilidad y ordenamiento por cercanía o nombre.
- **`NuevoPedidoActivity`:** Flujo independiente de catálogo y confirmación de pedido.
- **`ClientesActivity`:** CRUD, búsqueda y acceso al historial por cliente.
- **`ActividadesActivity`:** Bitácora de eventos y cambios del sistema.
- **`PedidoNotificacionService`:** Servicio en primer plano que realiza seguimiento en segundo plano de cada pedido activo, avanza estados periódicamente (cada 15 s por defecto), actualiza el repositorio y emite notificaciones del sistema con acción para detener el seguimiento.
- **`WifiSyncBroadcastReceiver`:** Registrado a nivel de `PizzeriaApplication` junto con `ConnectivityManager.NetworkCallback`. Mantiene actualizado el estado de Wi-Fi y sincronización en todas las pantallas mediante `StateFlow`.
- **`PedidoContentProvider`:** Expone los pedidos en `content://com.gourmet.pizzeriaapp.provider/pedidos` y `/pedidos/#`, protegido con el permiso `com.gourmet.pizzeriaapp.permission.READ_PEDIDOS` (`protectionLevel="signature"`).

## Comandos de ejecución y pruebas (PowerShell)

Ejecuta los siguientes comandos desde la raíz del proyecto (`Pizzeria-AndyStudio`).

### Compilación y ejecución de la aplicación

```powershell
# Compilar el APK de depuración
.\gradlew.bat assembleDebug

# Instalar el APK en un emulador o dispositivo conectado
.\gradlew.bat installDebug

# Verificar dispositivos o emuladores conectados
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices

# Listar emuladores (AVD) disponibles e iniciar uno si es necesario
$emulator = "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe"
& $emulator -list-avds
& $emulator -avd Medium_Phone_API_37.0

# Iniciar la aplicación en el emulador o dispositivo
& $adb shell am start -n com.gourmet.pizzeriaapp/.MainActivity
```

### Pruebas unitarias

```powershell
# Ejecutar todas las pruebas unitarias de los 4 módulos
.\gradlew.bat :app:testDebugUnitTest :data:testDebugUnitTest :ui-module:testDebugUnitTest :utilities:testDebugUnitTest --rerun

# Ejecutar pruebas unitarias de un módulo específico
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :data:testDebugUnitTest
.\gradlew.bat :ui-module:testDebugUnitTest
.\gradlew.bat :utilities:testDebugUnitTest

# Compilar APK debug y ejecutar todas las pruebas unitarias
.\gradlew.bat :app:testDebugUnitTest :data:testDebugUnitTest :ui-module:testDebugUnitTest :utilities:testDebugUnitTest assembleDebug --rerun --no-daemon
```

Los reportes HTML de pruebas unitarias se generan en:

- `app\build\reports\tests\testDebugUnitTest\index.html`
- `data\build\reports\tests\testDebugUnitTest\index.html`
- `ui-module\build\reports\tests\testDebugUnitTest\index.html`
- `utilities\build\reports\tests\testDebugUnitTest\index.html`

### Pruebas instrumentadas

Requieren un emulador o dispositivo Android conectado:

```powershell
# Compilar las pruebas instrumentadas
.\gradlew.bat :app:compileDebugAndroidTestKotlin

# Ejecutar las pruebas instrumentadas
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Verificación de componentes Android vía ADB

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

# Abrir enlace externo (deep link) hacia PedidosActivity
& $adb shell am start -a android.intent.action.VIEW -d "pizzeria://confirmacion?pedidoId=102"

# Enviar broadcast de sincronización de pedidos
& $adb shell am broadcast -a com.gourmet.pizzeriaapp.ACTION_SYNC_PEDIDOS -p com.gourmet.pizzeriaapp --es extra_mensaje "Sync verificada"

# Consultar el Content Provider (requiere firma coincidente)
& $adb shell content query --uri content://com.gourmet.pizzeriaapp.provider/pedidos

# Rotar pantalla a horizontal y volver a vertical
& $adb shell settings put system accelerometer_rotation 0
& $adb shell settings put system user_rotation 1
& $adb exec-out screencap -p > captura_horizontal.png
& $adb shell settings put system user_rotation 0
```

## Resumen de pruebas unitarias

Última ejecución completa: **79 pruebas, 0 fallos, 0 errores**.

| Módulo | Suite | Pruebas | Fallos | Errores | Tiempo (s) |
| --- | --- | ---: | ---: | ---: | ---: |
| `app` | `com.gourmet.pizzeriaapp.ExampleUnitTest` | 1 | 0 | 0 | 0.033 |
| `app` | `com.gourmet.pizzeriaapp.PedidoNotificacionServiceTest` | 4 | 0 | 0 | 0.065 |
| `data` | `com.gourmet.pizzeriaapp.model.PedidoTest` | 19 | 0 | 0 | 0.189 |
| `data` | `com.gourmet.pizzeriaapp.repository.AuthAndEntityRepositoriesTest` | 4 | 0 | 0 | 0.099 |
| `data` | `com.gourmet.pizzeriaapp.service.InventarioServiceTest` | 9 | 0 | 0 | 0.021 |
| `ui-module` | `com.gourmet.pizzeriaapp.uimodule.viewmodel.AuthAndCrudViewModelsTest` | 3 | 0 | 0 | 0.460 |
| `ui-module` | `com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModelTest` | 2 | 0 | 0 | 0.022 |
| `ui-module` | `com.gourmet.pizzeriaapp.uimodule.viewmodel.MainViewModelTest` | 1 | 0 | 0 | 0.034 |
| `ui-module` | `com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModelTest` | 2 | 0 | 0 | 0.103 |
| `utilities` | `com.gourmet.pizzeriaapp.util.ValidadorEntradaTest` | 18 | 0 | 0 | 0.067 |
| `utilities` | `com.gourmet.pizzeriaapp.utilidades.ValidadorUtilidadesTest` | 16 | 0 | 0 | 0.009 |
| **Total** | | **79** | **0** | **0** | |

## Mejoras conocidas

- **Filtrado por usuario en pedidos (rol cliente):** actualmente `PedidosFigmaScreen` y `RegistroViewModel.filtrarYOrdenarPedidos()` muestran todos los pedidos en memoria sin filtrar por `cliente.email`, por lo que un cliente autenticado también puede ver pedidos activos y anteriores de otros usuarios. Se plantea filtrar por el correo de la sesión actual cuando el usuario no sea personal/admin (y aplicar el mismo criterio en `NotificacionesSheet` usando `destinatarioEmail` y en los chips de clientes frecuentes de `CartCheckoutSheet`).
- **Sugerencia de repartidor al crear pedidos:** `RegistroViewModel.confirmarPedido()` llama a `PedidoService.asignarRepartidor()`, que únicamente sugiere al repartidor más cercano en el mensaje de confirmación sin asignarlo ni marcarlo como ocupado; la asignación real es manual mediante `asignarRepartidorAPedido()`. Como mejora, se puede omitir dicha sugerencia cuando crea el pedido un administrador o cuando la modalidad sea `Retiro en local`, y mostrar el repartidor asignado también en `PedidoListaCard`.
