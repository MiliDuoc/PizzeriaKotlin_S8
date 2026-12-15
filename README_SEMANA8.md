# PizzeriaApp — Semana 8 · Sumativa 3: Aplicando Android UI

**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201)  
**Proyecto base:** `PizzeriaApp_S7` (módulos `app`, `datos`, `utilidades`)  
**Lenguaje y tecnologías:** Kotlin, Jetpack Compose, Material 3, Gradle, StateFlow, MVVM.

## 1. Objetivos alcanzados en código

1. **Activity:** `MainActivity`, `PedidosActivity` y `RepartidoresActivity` para responsabilidades distintas. Inicio → Pedidos y Repartidores utiliza **Intent explícito**.
2. **Service:** `ServicioNotificacionPedido` notifica un estado verdadero de un pedido (`En camino` / `Entregado`) mediante un servicio en primer plano breve (`shortService`). Al navegar fuera de la aplicación, el servicio permanece activo durante un máximo de 30 segundos, salvo que el sistema lo termine. Se solicita `POST_NOTIFICATIONS` en Android 13+ para permitir ver la notificación.
3. **Content Provider:** `PedidosContentProvider`, lectura externa bajo `content://com.example.pizzeriaapp.pedidos/pedidos`, protegido mediante `com.example.pizzeriaapp.permission.LEER_PEDIDOS`. Es **solo lectura** y no expone teléfonos. Una app externa debe declarar `uses-permission` para acceder; la app propia dispone de una prueba con `ContentResolver`.
4. **Broadcast Receiver:** `ConectividadReceiver` procesa cambios de Wi-Fi entregados mediante `IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION)` registrado mientras las actividades están activas. También atiende el broadcast explícito propio `ACCION_SINCRONIZAR` para poder diagnosticar su ejecución. **No existe servidor de sincronización**: se consulta únicamente el conjunto de pedidos local.
5. **Jetpack Compose + Material Theme 3:** `Image` con logotipo vectorial, `Column`, `Row`, `Box`, tarjetas, formularios, `OutlinedTextField`, botones y lista dinámica `LazyColumn`.
6. **Intents:** explícitos entre las Activities; implícito `ACTION_SEND` para compartir el resumen de un pedido; filtro `ACTION_VIEW` con URI `pizzeriaapp://pedido/confirmacion?pedido=1`.
7. **Negocio:** registrar clientes/pedidos, validaciones, resumen, descuento e IVA 19%, historial, transición pendiente → en camino → entregado, cancelar únicamente pedidos pendientes.

## 2. Mejora solicitada por el profesor después de Semana 7

- **DIP:** los tres ViewModels reciben `RepositorioPizzeria` mediante sus constructores, sin consultar directamente el singleton `Dependencias` desde su lógica. Una `Factory` conecta cada ViewModel con el repositorio compartido.
- **SRP/KISS:** modelos y reglas de negocio en `datos`; validación y formato en `utilidades`; interfaz en `ui/pantallas`; integración con Android en `android` y Activities.
- **Pruebas automatizadas:** casos JUnit para repositorio (estados, validaciones, descuento, IVA y StateFlow), pruebas unitarias para validaciones y pruebas instrumentadas del Provider y Receiver.
- **Tiempos de espera:** se eliminaron los `delay()` ficticios en la lectura del resumen, carga de catálogo y alta de registros. El plazo del servicio (30 segundos) es el tiempo de permanencia del aviso, no un procesamiento simulado.

## 3. Estructura de proyecto

```text
app/src/main/
  AndroidManifest.xml
  java/com/example/pizzeriaapp/
    MainActivity.kt
    PedidosActivity.kt
    RepartidoresActivity.kt
    android/
      ConectividadReceiver.kt
      EstadoAndroid.kt
      PedidosContentProvider.kt
      ServicioNotificacionPedido.kt
    di/Dependencias.kt
    viewmodel/{MainViewModel,RegistroViewModel,ConsultaViewModel}.kt
    ui/{componentes,navegacion,pantallas,theme}/
  res/drawable/logo_pizzeria.xml
app/src/androidTest/.../ComponentesAndroidTest.kt
datos/src/main/kotlin/.../{datos,modelo}/
datos/src/test/kotlin/.../PizzeriaRepositorioTest.kt
utilidades/src/main/kotlin/.../Validaciones.kt
utilidades/src/test/kotlin/.../ValidacionesTest.kt
```

## 4. Abrir, compilar y ejecutar

1. Descomprimir el ZIP en `C:\Users\Milfernandez\AndroidStudioProjects\PizzeriaApp_S8`.
2. Abrir esa carpeta en Android Studio (`File → Open`). Esperar sincronización Gradle.
3. Elegir el emulador `Medium Phone API 37.0`.
4. Desde la terminal PowerShell, dentro del proyecto:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat :datos:test :utilidades:test
.\gradlew.bat installDebug
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -n com.example.pizzeriaapp/.MainActivity
```

Para correr pruebas instrumentadas (necesita emulador encendido):

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

**Importante:** la compilación completa Android y las pruebas instrumentadas deben ejecutarse en Android Studio; el entorno usado para generar el ZIP no dispone del Android SDK. Se verificó por separado la compilación de las clases JVM de negocio y una prueba funcional manual del flujo de pedidos.

## 5. Pruebas manuales recomendadas (registrar resultados reales)

| ID | Acción | Resultado esperado |
|---|---|---|
| P01 | Iniciar app | Logo, resumen con 1 cliente/1 pedido y botones Pedidos/Repartidores. |
| P02 | Añadir cliente `Pedro Soto` / `987654321` | Resumen: 2 clientes, último Pedro Soto. |
| P03 | Introducir teléfono con 8 dígitos | Error visual; registro deshabilitado. |
| P04 | Registrar pedido de 2 pizzas | Pedido nuevo visible en `LazyColumn`, total con IVA. |
| P05 | Introducir cantidad 0 o 101 | Confirmación deshabilitada. |
| P06 | Presionar `Enviar` | Estado `En camino` y notificación; cambiar de app para comprobar que persiste un breve intervalo. |
| P07 | Presionar `Entregar` | Estado `Entregado` y notificación de entrega. |
| P08 | Cancelar pedido pendiente | Estado `Cancelado`; no permite volver a enviarlo. |
| P09 | Compartir pedido | Aparece selector del Intent `ACTION_SEND`. |
| P10 | En Repartidores, consultar Provider | Texto `Content Provider funcionando: N pedidos disponibles`. |
| P11 | En Repartidores, comprobar conexión | Texto del evento recibido con conectividad y cantidad local. |
| P12 | Activar/desactivar Wi-Fi desde el emulador con Repartidores abierto | Receiver registra evento real del sistema. |
| P13 | Navegar por Activities con botón Volver | No se bloquea la app; datos de la sesión conservados. |
| P14 | Cambiar orientación y revisar tamaños | Layouts legibles y elementos accesibles mediante scroll. |
| P15 | Probar filtro de deep link | Aparece un mensaje que identifica el pedido del enlace. |

Para probar P15 desde PowerShell:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/confirmacion?pedido=1"
```

## 6. Evidencias reales exigidas para la entrega

En `Evidencias_S8/` guardar capturas **tomadas en el emulador o Android Studio**:

1. `01_Inicio.png` — UI Material 3 con logotipo y controles.
2. `02_Pedidos_LazyColumn.png` — registro y listado de pedidos, con estados y botones.
3. `03_Notificacion_Service.png` — panel de notificaciones con aviso real después de Enviar/Entregar.
4. `04_Repartidores_Receiver_Provider.png` — pantalla con mensajes de ambos componentes.
5. `05_Intent_Compartir.png` — selector de aplicaciones de `ACTION_SEND`.
6. `06_Estructura_AndroidStudio.png` — packages `android`, `viewmodel`, `ui` y módulos Gradle.
7. `07_Pruebas.png` — ventana `Run` de las pruebas de Gradle/JUnit (si se completan).

Se incluye `capturar_evidencias_S8.ps1` para las capturas del emulador y `empaquetar_entrega_S8.ps1` para preparar el ZIP. Ver `Evidencias_S8/LEEME.md`.

## 7. Limitaciones declaradas

- El repositorio guarda datos **solo en memoria**, por lo que al terminar el proceso puede reiniciarse el ejemplo. Esto era el alcance de las semanas anteriores; no equivale a persistencia en Room ni a sincronización externa.
- El `BroadcastReceiver` reacciona a Wi-Fi del sistema mientras una Activity está activa, porque en versiones recientes de Android se restringe la recepción de ciertos broadcasts implícitos por manifest. El receiver explícito propio sí se declara en el manifest.
- `shortService` es intencionalmente breve; un servicio de reparto permanente necesitaría otro diseño y permisos apropiados.
- En Android 13+ debe concederse permiso de notificaciones para visualizar el aviso fuera de la app.

## 8. Fuentes de requisitos

- Instrucciones específicas: *PMY2201 Exp3 S8, forma B*.
- Pauta sumativa: 25 pt componentes, 25 pt UI, 20 pt Intents, 20 pt pruebas, 10 pt documentación.
- Guía de aprendizaje: *Aplicando Android UI y conceptos adicionales*.
