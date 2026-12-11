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

### Lo que hace la app para el Cliente:
- **Inicio de sesion obligatorio:** Para entrar a ver el menu hay que iniciar sesion si o si mediante **Firebase Authentication** (con cuenta de Google o correo), guardando los datos y el rol de cada usuario en **Firestore**.
- **Menu y Platos del dia (`MenuScreen`):** Muestra toda la carta del local y un carrusel arriba solo con los platos marcados como *plato del dia*. Tambien tiene un acceso directo a la galeria de fotos del local y botones para agregar comida al carrito validando que quede stock.
- **Carrito y control de horario (`PedidoScreen`):** Permite sumar o quitar platos antes de pagar y revisa la hora del dispositivo. Si pasan las **16:00 hrs**, muestra un aviso de que el local cerro y bloquea el boton de compra.
- **Pago con Mercado Pago:** Se conecta por **Retrofit y OkHttp** a la API de Mercado Pago para armar la preferencia de pago con los productos del carrito y abrir el checkout para pagar desde el celular.
- **Seguimiento e historial (`SeguimientoScreen`):** Muestra los pedidos anteriores del cliente y el estado en vivo de su orden actual (*Recibido*, *En preparacion*, *Listo para retiro* o *Entregado*) usando listeners en tiempo real de Firebase.
- **Notificaciones en el celular:** Cuando el administrador cambia el estado de un pedido en su telefono, la app del cliente detecta ese cambio en Firestore y lanza una notificacion local (`NotificationCompat`) avisando que su pedido avanzo.
- **Perfil (`CuentaScreen`):** Muestra los datos personales del usuario y tiene una alerta de confirmacion (`AlertDialog`) antes de cerrar sesion.

### Lo que hace la app para el Administrador:
- **Gestion de platos y stock (`AgregarPlatoScreen`):** Permite agregar platos nuevos, editar el stock disponible y activar o desactivar cuales aparecen como *Plato del dia* en el menu.
- **Galeria y camara (`GaleriaOperadorScreen`):** Deja sacar fotos directamente con la camara del telefono o subirlas desde la galeria para mostrarlas a los clientes y destacar fotos del dia.
- **Control de pedidos:** Muestra todos los pedidos que van llegando y permite cambiar su estado con un toque, actualizando la base de datos al instante.
- **Exportar a CSV:** Incluye un boton para descargar un archivo `.csv` con el historial de pedidos y ventas del local para abrirlo en Excel.

---

## 3. Video demostrativo

En este video (de menos de 2 minutos) se muestra el funcionamiento general de la app y como se realiza el pago completo usando la cuenta de prueba de Mercado Pago:

> **Enlace al video:** [Pegar aqui el link de YouTube o Google Drive]

---

## 4. Manual de usuario

### Instalacion y permisos
1. Descargar el archivo **`.apk` firmado** que esta subido en este repositorio e instalarlo en un telefono Android.
2. Aceptar los permisos de **Notificaciones**, **Camara** y **Galeria/Almacenamiento** cuando la aplicacion los pida para que funcionen todas las pantallas.

### Como usar la app como Cliente
1. **Entrar a la app:** Al abrir **Casa JOJO**, inicia sesion con tu cuenta de Google. Sin iniciar sesion no se puede pasar al menu.
2. **Elegir platos:** En la pantalla **Menu**, revisa los platos del dia en el carrusel de arriba o baja por la lista completa y toca el boton **`+`** para ir sumando productos al carrito.
3. **Revisar pedido y pagar:** Entra a la pestana **Pedido**, revisa las cantidades y el total a pagar (recuerda que solo deja pedir antes de las 16:00 hrs). Luego presiona **Pagar con Mercado Pago**.
4. **Iniciar sesion en Mercado Pago (Datos de prueba):** Como la app esta conectada al entorno de pruebas de Mercado Pago, cuando se abra la ventana de pago debes elegir iniciar sesion con cuenta de Mercado Pago e ingresar estas credenciales de prueba:
  - **User:** `TESTUSER6291937889113214852`
  - **Contraseña:** `fjNJeEVMoe`
5. **Confirmar el pago:** Una vez dentro con esa cuenta de prueba, selecciona el medio de pago disponible (dinero en cuenta o tarjeta de prueba) y confirma el pago. Al volver a la app, el pedido quedara guardado en Firebase.
6. **Ver estado del pedido:** Entra a la pestana **Seguimiento** para revisar tu historial y ver en tiempo real cuando tu pedido pase a estar listo para retiro (ademas te llegara una notificacion al celular).

### Como usar la app como Administrador
- **Acceso al panel administrativo:** Para entrar con perfil de operador/administrador, inicia sesion en la pantalla principal usando las siguientes credenciales registradas en Firebase:
  - **Correo:** operador@lacasajojo.cl
  - **Contraseña:** jojo2026
- **Agregar o editar platos:** Entra al panel de administracion, llena los datos del plato, su stock y marca el switch de **Plato del dia** si quieres que salga destacado arriba.
- **Subir fotos del local:** En la seccion de galeria del operador puedes usar **Tomar foto** (abre la camara) o elegir una imagen de tu telefono para publicarla.
- **Atender pedidos y descargar reportes:** En la vista de pedidos del administrador puedes ir cambiando el estado de cada orden segun avance en cocina, y presionar **Exportar CSV** cuando necesites bajar el respaldo de ventas.
