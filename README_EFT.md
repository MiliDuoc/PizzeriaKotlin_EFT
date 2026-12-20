# PizzeriaApp — Evaluación Final Transversal (EFT)

**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201) · Duoc UC  
**Tecnologías:** Kotlin, Android Studio, Jetpack Compose, Material 3, MVVM, StateFlow, Gradle  
**Origen:** Continuación del proyecto PizzeriaApp de las Semanas 4 a 8.

## ¿Qué hace la aplicación?

Es un prototipo **local y académico** para una pizzería. El personal puede crear una cuenta protegida, ingresar, recuperar la contraseña, mantener clientes, administrar pedidos y repartidores, consultar el historial y emitir avisos al cambiar un estado. Los clientes pueden consultar sus pedidos **en este mismo dispositivo** con teléfono y código de seguimiento, sin entrar a la administración.

## Funcionalidades

- **Acceso y recuperación:** cuenta de administrador creada en la primera apertura; contraseña derivada con PBKDF2-HMAC-SHA256 y sal aleatoria; recuperación mediante un código de un solo uso por cambio de clave (el código se rota al recuperar); bloqueo temporal tras 5 intentos de contraseña incorrecta. No hay contraseñas predeterminadas.
- **Clientes (CRUD):** registro, búsqueda, ordenamiento, actualización y eliminación; nombre, teléfono, dirección y preferencias. No permite borrar un cliente con pedidos vinculados.
- **Pedidos (CRUD):** cliente, pizza, tamaño, ingredientes base, extras, cantidad, dirección/retiro, total e IVA; creación, edición, cancelación, eliminación, búsqueda y filtrado por estado.
- **Estados:** Pendiente → En preparación → En camino → Entregado. Si corresponde despacho a domicilio, requiere asignar repartidor antes de enviarlo.
- **Repartidores:** asignación de Pedro, Ana o Luis. Los cambios se reflejan inmediatamente mediante `StateFlow` (dentro del dispositivo, sin backend remoto).
- **Historial:** registra altas, modificaciones, eliminaciones, asignaciones y cambios de estado con fecha; permite buscar y filtrar por categoría.
- **Notificaciones locales automáticas:** alerta al poner un pedido En camino o Entregado, y promoción al registrar más de tres pizzas. La demostración no incorpora notificaciones push remotas a dispositivos de clientes.
- **Consulta del cliente:** teléfono de nueve dígitos y código aleatorio de seguimiento permiten consultar estados e historial vinculado.
- **Android nativo:** `Activity`, `Service`, `ContentProvider` interno, `BroadcastReceiver`, supervisión de red, Intents explícitos e implícitos; transiciones Fade In/Out.

## Arquitectura

| Módulo/carpeta | Responsabilidad |
|---|---|
| `datos/` | Modelos, repositorio, lógica de negocio, eventos y `StateFlow` |
| `utilidades/` | Validaciones y formato monetario |
| `app/auth/` | Autenticación local y recuperación |
| `app/di/` | Inyección del repositorio y persistencia local |
| `app/viewmodel/` | Estados y eventos de presentación (MVVM) |
| `app/ui/pantallas/` | Pantallas y formularios Compose |
| `app/ui/componentes/` | Elementos visuales reutilizables |
| `app/android/services/` | Notificaciones automáticas |
| `app/android/receivers/` | Broadcast de conectividad |
| `app/android/providers/` | Consulta interna de pedidos |
| `app/android/state/` | Estado observable de conectividad |

Se separan responsabilidades (SOLID/SRP/DIP) y se privilegian interacciones sencillas (KISS). Los ViewModels reciben el repositorio mediante constructor y `Factory`.

## Cómo ejecutar

1. Extraer el proyecto y abrir **la carpeta que contiene `settings.gradle.kts`** desde Android Studio.
2. Tener instalado Android SDK y un emulador (probado anteriormente con **Medium Phone API 37.0**). Si Gradle no encuentra el SDK, crear un archivo `local.properties` con `sdk.dir=C:/Users/USUARIO/AppData/Local/Android/Sdk` o ejecutar el script de entrega.
3. En la terminal del proyecto:

   ```powershell
   .\gradlew.bat assembleDebug
   .\gradlew.bat :datos:test :utilidades:test
   .\gradlew.bat installDebug
   ```

4. En la primera ejecución, crear un usuario de administración con contraseña de al menos 8 caracteres (letras y números). **Guardar el código de recuperación mostrado una sola vez**; luego iniciar sesión.
5. Dar permiso a las notificaciones cuando Android lo solicite; navegar por Clientes, Pedidos, Repartidores e Historial.
6. Obtener el APK desde `app/build/outputs/apk/debug/app-debug.apk` o ejecutar `preparar_entrega_EFT.ps1` para crear un ZIP que contenga el APK.

## Pruebas sugeridas

1. Fallar inicio de sesión con clave equivocada, luego ingresar correctamente.
2. Recuperar contraseña con el código (mostrar solo el flujo en el video, **no revelar contraseñas reales ni códigos reutilizables**).
3. Crear cliente; buscar, editar y eliminar un cliente que no tenga pedidos.
4. Crear pedido con 4 pizzas, seleccionar tamaño e indicaciones, comprobar el descuento y el aviso promocional.
5. Editar el pedido; marcar En preparación, asignar repartidor y enviar; confirmar notificación de En camino y marcar Entregado.
6. Filtrar pedidos por estado y buscar en el historial por categoría.
7. Cerrar sesión; entrar a Consulta del cliente con teléfono y código de seguimiento, ver estado e historial.
8. Intentar teléfono inválido, pedido inexistente y cambio de estado no permitido.
9. Compartir pedido con un Intent implícito; consultar ContentProvider; verificar notificación y evento de red; observar Fade In/Out.

**Pruebas técnicas:** la lógica de negocio se verificó separadamente mediante el compilador Kotlin; la compilación Android y las pruebas Gradle del proyecto EFT deben realizarse en un equipo con el SDK instalado. Las capturas y el video deben obtenerse de una ejecución real.

## Protección de datos y alcance

- Las credenciales no aparecen en el código ni se almacenan en texto plano; la recuperación exige un código aleatorio guardado por el usuario.
- El `ContentProvider` no se exporta a otras aplicaciones y la gestión exige sesión de personal.
- Se desactiva la copia de seguridad Android de esta aplicación de demostración.
- Los datos de pedidos se guardan mediante almacenamiento privado **no cifrado** del dispositivo. **No utilizar datos personales reales** ni considerar este prototipo un servicio productivo; para producción se requiere backend seguro, base de datos y notificaciones remotas.

## Entrega (EFT — Semana 9)

La pauta exige: **código fuente + APK funcional en ZIP/RAR**, y **presentación en video de 5 a 10 minutos grabada a través de Kaltura**, demostrando login (éxito y error), recuperación, CRUD, historial, notificaciones, UI, animaciones y validaciones. El video se envía según las instrucciones del AVA. Ver `GUION_VIDEO_EFT.docx`.

El archivo `preparar_entrega_EFT.ps1` compila, ejecuta las pruebas y genera el ZIP final que contiene el APK. La carpeta `Evidencias_EFT` debe completarse con capturas reales si se desean incluir en el ZIP.
