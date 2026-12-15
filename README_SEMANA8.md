# PizzeriaApp – Semana 8

**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201)  
**Actividad:** Evaluación Sumativa 3 – Aplicando Android UI

## Descripción del proyecto

PizzeriaApp es una aplicación Android desarrollada en Kotlin que permite gestionar clientes, productos y pedidos de una pizzería.

El proyecto se desarrolló progresivamente durante el curso, incorporando nuevas funcionalidades y mejoras en su organización e interfaz.

## Funcionalidades principales

- Registro de clientes con validación de datos.
- Registro y listado de pedidos.
- Cálculo de precios, descuentos e IVA.
- Actualización de pedidos: Pendiente, En camino y Entregado.
- Cancelación de pedidos pendientes.
- Seguimiento de repartidores y notificaciones.
- Consulta de pedidos mediante Content Provider.
- Detección de cambios de conexión Wi-Fi mediante Broadcast Receiver.
- Compartir información de pedidos con otras aplicaciones mediante Intents.

## Tecnologías utilizadas

- Kotlin y Android Studio.
- Jetpack Compose y Material Design 3.
- Gradle para la gestión del proyecto.
- Arquitectura MVVM, ViewModel y StateFlow.
- Activities, Services, Content Provider y Broadcast Receiver.
- Pruebas automatizadas con JUnit.

## Organización del proyecto

El proyecto está dividido en tres módulos:

- **app:** pantallas, ViewModels y componentes Android.
- **datos:** modelos, repositorio y lógica de negocio.
- **utilidades:** validaciones y funciones auxiliares.

Se aplicaron los principios SOLID y KISS. Además, se mejoró la inyección de dependencias mediante los constructores de los ViewModels, siguiendo las recomendaciones del profesor.

## Ejecución y pruebas

Abrir el proyecto en Android Studio, sincronizar Gradle y utilizar un emulador Android.

Para compilar y ejecutar las pruebas:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat :datos:test :utilidades:test
```

La compilación y las pruebas unitarias finalizaron correctamente. También se comprobó el funcionamiento de las principales pantallas y componentes en el emulador.

## Evidencias

La carpeta `Evidencias_S8` contiene capturas del funcionamiento de la aplicación, incluyendo la pantalla principal, los pedidos, las notificaciones, el seguimiento de repartidores y el uso de Intents.

**Nota:** Los registros se almacenan temporalmente en memoria. El servicio de notificaciones es de corta duración y la detección de Wi-Fi funciona mientras la pantalla correspondiente está activa.

## Conclusión

Durante la Semana 8 se integraron los principales componentes de Android, manteniendo la arquitectura MVVM desarrollada anteriormente y mejorando la interfaz y las funcionalidades de la pizzería.
