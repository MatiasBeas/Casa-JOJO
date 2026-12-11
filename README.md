# Casa JOJO - Aplicacion Movil de Pedidos y Gestion

**Asignatura:** Desarrollo de Aplicaciones Moviles (DSY1105)  
**Evaluacion:** Examen Transversal (ET)  
**Integrantes del equipo:**  
- Matias Beas 
- Carla Pizarro
- Luciano Vilches

---

## 1. Explicacion del caso planteado

Muchos locales de comida para llevar tienen problemas cuando reciben pedidos por mensajes o llamadas, ya que se pierde el control del stock diario y los clientes no saben en que estado va su pedido. Por otro lado, al administrador se le hace dificil actualizar los platos del dia o sacar un resumen de ventas rapido sin anotar todo a mano.

---

## 2. Explicacion de la solucion propuesta

**Casa JOJO** es una aplicacion nativa para Android hecha en **Kotlin** con **Jetpack Compose**, usando arquitectura **MVVM**, conectada a **Firebase** y a la pasarela de pagos de **Mercado Pago**.

La app conecta en tiempo real a los clientes con el administrador del local:

### Integracion con Google y Mercado Pago (Arquitectura Externa)
* **Autenticacion con Google y Firebase Auth:** Para entrar a la app el inicio de sesion es obligatorio. Implementamos el SDK de **Google Sign-In** vinculado a **Firebase Authentication**: cuando el usuario elige su cuenta de Google, la app obtiene un `idToken` de seguridad y lo intercambia mediante `GoogleAuthProvider` para validar su identidad en Firebase. Una vez autenticado, la app consulta o crea su documento en **Cloud Firestore** para cargar su perfil y verificar su rol (cliente o administrador) antes de darle paso a `MenuScreen`.
* **Pasarela de pagos con Mercado Pago:** Conectamos la aplicacion con la API REST de **Mercado Pago** utilizando **Retrofit** y **OkHttp**. Al presionar pagar, la app envia el detalle de los items del carrito (titulo, cantidad y precio unitario) hacia el endpoint `/checkout/preferences` autenticado con nuestro Access Token de prueba. Mercado Pago responde con un `init_point` (URL del checkout seguro) que la app abre para procesar el pago sin manejar datos sensibles de tarjetas directamente en el codigo.

### Lo que hace la app para el Cliente:
- **Inicio de sesion obligatorio:** Bloquea el acceso al catalogo hasta que el usuario inicie sesion con Google o correo/contrasena en Firebase Auth.
- **Menu y Platos del dia (`MenuScreen`):** Muestra toda la carta del local y un carrusel arriba solo con los platos marcados como *plato del dia*. Tambien tiene un acceso directo a la galeria de fotos del local y botones para agregar comida al carrito validando que quede stock.
- **Carrito y control de horario (`PedidoScreen`):** Permite sumar o quitar platos antes de pagar y revisa la hora del dispositivo. Si pasan las **16:00 hrs**, muestra un aviso de que el local cerro y bloquea el boton de compra.
- **Seguimiento e historial (`SeguimientoScreen`):** Muestra los pedidos anteriores del cliente y el estado en vivo de su orden actual (*Recibido*, *En preparacion*, *Listo para retiro* o *Entregado*) usando listeners en tiempo real (`SnapshotListener`) de Firebase.
- **Notificaciones en el celular:** Cuando el administrador cambia el estado de un pedido en su telefono, la app del cliente detecta ese cambio en Firestore y lanza una notificacion local (`NotificationCompat`) avisando que su pedido avanzo.
- **Perfil (`CuentaScreen`):** Muestra los datos personales del usuario y tiene una alerta de confirmacion (`AlertDialog`) antes de cerrar sesion.

### Lo que hace la app para el Administrador:
- **Gestion de platos y stock (`AgregarPlatoScreen`):** Permite agregar platos nuevos, editar el stock disponible y activar o desactivar cuales aparecen como *Plato del dia* en el menu.
- **Galeria y camara (`GaleriaOperadorScreen`):** Deja sacar fotos directamente con la camara del telefono o subirlas desde la galeria para mostrarlas a los clientes y destacar fotos del dia.
- **Control de pedidos:** Muestra todos los pedidos que van llegando y permite cambiar su estado con un toque, actualizando la base de datos al instante.
- **Exportar a CSV:** Incluye un boton para descargar un archivo `.csv` con el historial de pedidos y ventas del local para abrirlo en Excel.

---

## 3. Manual de usuario

### Instalacion y permisos
1. Descargar el archivo **`.apk` firmado** que esta subido en este repositorio e instalarlo en un telefono Android.
2. Aceptar los permisos de **Notificaciones**, **Camara** y **Galeria/Almacenamiento** cuando la aplicacion los pida para que funcionen todas las pantallas.

### Como usar la app como Cliente
1. **Entrar a la app:** Al abrir **Casa JOJO**, inicia sesion tocando el boton de **Google** (selecciona tu cuenta de Google en la ventana emergente del sistema) o usa un correo registrado. Sin iniciar sesion no se puede pasar al menu.
2. **Elegir platos:** En la pantalla **Menu**, revisa los platos del dia en el carrusel de arriba o baja por la lista completa y toca el boton **`+`** para ir sumando productos al carrito.
3. **Revisar pedido y pagar:** Entra a la pestana **Pedido**, revisa las cantidades y el total a pagar (recuerda que solo deja pedir antes de las 16:00 hrs). Luego presiona **Pagar con Mercado Pago**.
4. **Iniciar sesion en Mercado Pago (Datos de prueba):** Como la app esta conectada al entorno Sandbox de Mercado Pago, al abrirse la ventana de pago debes elegir la opcion de iniciar sesion con cuenta de Mercado Pago e ingresar estas credenciales de comprador de prueba:
   - **User:** `TESTUSER6291937889113214852`
   - **Contraseña:** `fjNJeEVMoe`
5. **Confirmar el pago:** Una vez dentro con la cuenta de prueba, selecciona el medio de pago disponible en la cuenta (saldo de prueba o tarjeta preguardada) y presiona **Pagar**. Cuando el pago sea aprobado, vuelve a **Casa JOJO** y la orden quedara registrada automaticamente en Firestore.
6. **Ver estado del pedido:** Entra a la pestana **Seguimiento** para revisar tu historial y ver en tiempo real cuando tu pedido pase a estar listo para retiro (ademas te llegara una notificacion al celular).

### Como usar la app como Administrador
- **Acceso al panel administrativo:** Para entrar con perfil de operador/administrador, inicia sesion en la pantalla principal usando las siguientes credenciales registradas en Firebase:
  - **Correo:** operador@lacasajojo.cl
  - **Contraseña:** jojo2026
- **Agregar o editar platos:** Entra al panel de administracion, llena los datos del plato, su stock y marca el switch de **Plato del dia** si quieres que salga destacado arriba.
- **Subir fotos del local:** En la seccion de galeria del operador puedes usar **Tomar foto** (abre la camara) o elegir una imagen de tu telefono para publicarla.
- **Atender pedidos y descargar reportes:** En la vista de pedidos del administrador puedes ir cambiando el estado de cada orden segun avance en cocina, y presionar **Exportar CSV** cuando necesites bajar el respaldo de ventas.
