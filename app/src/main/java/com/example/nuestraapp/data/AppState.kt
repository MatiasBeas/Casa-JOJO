package com.example.nuestraapp.data

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.nuestraapp.data.room.AppDataBase
import com.example.nuestraapp.data.room.PedidoEntity
import com.example.nuestraapp.data.room.UsuarioEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Usuario(
    val email: String,
    val password: String,
    val numero: String,
    val nombre: String,
    val proveedor: String = "local"
)

data class FotoGaleria(
    val id: String,
    val titulo: String,
    val imagenBase64: String,
    val esDelDia: Boolean = false
)

data class Plato(
    val nombre: String,
    val precio: Int,
    val stock: Int = 10
) {
    val agotado: Boolean get() = stock <= 0
}

data class AgregadoItem(
    val nombre: String,
    val disponible: Boolean = true
)

data class Seleccion(val plato: String, val agregados: List<String>, val ensalada: String?)

data class Pedido(
    val id: Int,
    val cliente: String,
    val plato: String,
    val cantidad: Int,
    val detalle: String,
    val notas: String,
    val pago: String,
    val hora: String,
    val total: Int,
    val estado: String = "Recibido",
    val pagado: Boolean = false,
    val visto: Boolean = false,
    val notificadoListo: Boolean = false,
    val telefono: String = "",
    val fecha: String = fechaChileOffset(0)
)

fun fechaChileOffset(diasOffset: Int = 0): String {
    val tz = TimeZone.getTimeZone("America/Santiago")
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
    val millis = System.currentTimeMillis() + diasOffset * 86_400_000L
    return sdf.format(Date(millis))
}

class AppState(private val db: AppDataBase, private val prefs: SharedPreferences) {

    private val firestore = FirebaseFirestore.getInstance()
    private var pedidosListener: ListenerRegistration? = null
    private var menuListener: ListenerRegistration? = null
    private var agregadosListener: ListenerRegistration? = null

    private var galeriaListener: ListenerRegistration? = null
    val galeria = mutableStateListOf<FotoGaleria>()

    var cargando by mutableStateOf(true)
        private set
    val usuarios = mutableStateListOf<Usuario>()

    private val platosBase = listOf(
        Plato("Guatitas a la jardinera", 4600, stock = 10),
        Plato("Cerdo mongol", 4600, stock = 10),
        Plato("Filete de pollo", 4600, stock = 0),
        Plato("Tortilla de porotos verdes", 4600, stock = 10),
        Plato("Pollo asado", 4800, stock = 10),
        Plato("Carne al jugo", 4800, stock = 10)
    )

    private val agregadosBase = listOf(
        "Puré (natural)", "Arroz normal", "Arroz integral",
        "Verduras salteadas", "Fideos blancos", "Fideos al pesto"
    )

    val platos = mutableStateListOf<Plato>().apply { addAll(platosBase) }

    val agregados = mutableStateListOf<AgregadoItem>().apply {
        addAll(agregadosBase.map { AgregadoItem(it, disponible = true) })
    }

    val ensaladas = listOf("Mix de ensaladas")

    var platoElegido by mutableStateOf<String?>(null)
    val agregadosElegidos = mutableStateListOf<String>()
    var ensaladaElegida by mutableStateOf<String?>(null)

    val seleccion: Seleccion?
        get() = platoElegido?.let { Seleccion(it, agregadosElegidos.toList(), ensaladaElegida) }

    fun limpiarSeleccion() {
        platoElegido = null
        agregadosElegidos.clear()
        ensaladaElegida = null
    }

    val pedidos = mutableStateListOf<Pedido>()

    // Pedidos en curso del cliente actual
    val pedidosActivosCliente: List<Pedido>
        get() = pedidos.filter {
            it.cliente == usuarioActual?.nombre &&
                    it.estado != "Entregado" &&
                    it.estado != "Archivado" &&
                    it.estado != "Cancelado"
        }.sortedBy { it.hora }

    // Pedidos ya entregados, archivados o cancelados del cliente actual
    val historialPedidosCliente: List<Pedido>
        get() = pedidos.filter {
            it.cliente == usuarioActual?.nombre &&
                    (it.estado == "Entregado" || it.estado == "Archivado" || it.estado == "Cancelado")
        }.sortedByDescending { it.id }

    // Cancela el pedido solo si no está pagado y aún no entra en preparación, devolviendo el stock
    fun cancelarPedido(idPedido: Int): Boolean {
        val index = pedidos.indexOfFirst { it.id == idPedido }
        if (index == -1) return false

        val pedido = pedidos[index]
        if (pedido.pagado || !pedido.estado.equals("Recibido", ignoreCase = true)) {
            return false
        }

        val pedidoCancelado = pedido.copy(estado = "Cancelado")
        pedidos[index] = pedidoCancelado
        guardarPedido(pedidoCancelado)

        val platoIndex = platos.indexOfFirst { it.nombre.equals(pedido.plato, ignoreCase = true) }
        if (platoIndex != -1) {
            val platoActual = platos[platoIndex]
            platos[platoIndex] = platoActual.copy(stock = platoActual.stock + pedido.cantidad)
            firestore.collection("menu").document(platoActual.nombre)
                .update("stock", FieldValue.increment(pedido.cantidad.toLong()))
        }

        return true
    }

    // Precarga el menú con un pedido anterior si el plato sigue disponible hoy
    fun repetirPedido(pedido: Pedido): Boolean {
        val platoHoy = platos.firstOrNull { it.nombre.equals(pedido.plato, ignoreCase = true) }
        if (platoHoy == null || platoHoy.agotado) return false

        limpiarSeleccion()
        platoElegido = platoHoy.nombre

        val disponibles = agregados.filter { it.disponible }.map { it.nombre }
        disponibles.forEach { nombreAgregado ->
            if (pedido.detalle.contains(nombreAgregado, ignoreCase = true) && agregadosElegidos.size < 2) {
                agregadosElegidos.add(nombreAgregado)
            }
        }
        if (pedido.detalle.contains("Mix de ensaladas", ignoreCase = true)) {
            ensaladaElegida = "Mix de ensaladas"
        }
        return true
    }

    fun confirmarPedido(cantidad: Int, hora: String, notas: String, pago: String): Int? {
        val sel = seleccion ?: return null
        val platoActual = platos.firstOrNull { it.nombre == sel.plato } ?: return null
        val detalle = (if (sel.agregados.isEmpty()) "Sin agregados" else sel.agregados.joinToString(", ")) +
                " · " + (sel.ensalada ?: "Sin ensalada")

        val idUnico = ((System.currentTimeMillis() % 900000) + 100000).toInt()
        val hoy = fechaChileOffset(0)

        val pedido = Pedido(
            id = idUnico,
            cliente = usuarioActual?.nombre ?: "",
            plato = sel.plato,
            detalle = detalle,
            cantidad = cantidad,
            hora = hora,
            notas = notas,
            pago = pago,
            total = platoActual.precio * cantidad,
            telefono = usuarioActual?.numero ?: "",
            fecha = hoy
        )
        pedidos.add(pedido)
        guardarPedido(pedido)
        actualizarStock(platoActual.nombre, platoActual.stock - cantidad)
        limpiarSeleccion()
        return idUnico
    }

    fun pedidosListosSinNotificar(nombreCliente: String): List<Pedido> {
        return pedidos.filter {
            it.cliente == nombreCliente &&
                    it.estado == "Listo para Retiro" &&
                    !it.notificadoListo
        }
    }

    fun marcarPedidoNotificadoListo(idPedido: Int) {
        val index = pedidos.indexOfFirst { it.id == idPedido }
        if (index != -1) {
            pedidos[index] = pedidos[index].copy(notificadoListo = true)
            guardarPedido(pedidos[index])
        }
    }

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set
    private val scope = CoroutineScope(Dispatchers.IO)

    fun cargarDatos() {
        scope.launch {
            val usuariosdb = db.usuarioDao().obtenerTodos()
            usuarios.clear()
            usuarios.addAll(usuariosdb.map { Usuario(it.correo, it.contraseña, it.numero, it.nombre, "local") })

            val pedidosdb = db.pedidoDao().obtenerTodos()
            pedidos.clear()
            pedidos.addAll(pedidosdb.map {
                Pedido(
                    id = it.id,
                    cliente = it.cliente,
                    plato = it.plato,
                    cantidad = it.cantidad,
                    detalle = it.detalle,
                    notas = it.notas,
                    pago = it.pago,
                    hora = it.hora,
                    total = it.total,
                    estado = it.estado,
                    pagado = it.pagado,
                    visto = it.visto,
                    notificadoListo = it.notificadoListo,
                    fecha = fechaChileOffset(0)
                )
            })

            val correoGuardado = prefs.getString("sesion", null)
            val proveedorGuardado = prefs.getString("sesion_proveedor", "local") ?: "local"

            if (correoGuardado == CORREO_OPERADOR) {
                usuarioActual = Usuario(CORREO_OPERADOR, CLAVE_OPERADOR, "", "Operador", "local")
            } else if (correoGuardado != null) {
                if (proveedorGuardado == "google") {
                    val nombreGoogle = prefs.getString("sesion_nombre_google", "Usuario Google") ?: "Usuario Google"
                    val numeroGoogle = prefs.getString("sesion_numero_google", "") ?: ""
                    usuarioActual = Usuario(
                        email = correoGuardado,
                        password = "",
                        numero = numeroGoogle,
                        nombre = nombreGoogle,
                        proveedor = "google"
                    )
                } else {
                    usuarioActual = usuarios.find { it.email == correoGuardado }
                }
            }

            iniciarEscuchaEnTiempoReal()
            cargando = false
        }
    }

    fun iniciarEscuchaEnTiempoReal() {
        pedidosListener?.remove()
        menuListener?.remove()
        agregadosListener?.remove()
        galeriaListener?.remove()

        pedidosListener = firestore.collection("pedidos")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val hoy = fechaChileOffset(0)
                val pedidosNube = snapshots.documents.mapNotNull { doc ->
                    val id = doc.getLong("id")?.toInt() ?: return@mapNotNull null
                    Pedido(
                        id = id,
                        cliente = doc.getString("cliente") ?: "",
                        plato = doc.getString("plato") ?: "",
                        cantidad = doc.getLong("cantidad")?.toInt() ?: 1,
                        detalle = doc.getString("detalle") ?: "",
                        notas = doc.getString("notas") ?: "",
                        pago = doc.getString("pago") ?: "",
                        hora = doc.getString("hora") ?: "",
                        total = doc.getLong("total")?.toInt() ?: 0,
                        estado = doc.getString("estado") ?: "Recibido",
                        pagado = doc.getBoolean("pagado") ?: false,
                        visto = doc.getBoolean("visto") ?: false,
                        notificadoListo = doc.getBoolean("notificadoListo") ?: false,
                        telefono = doc.getString("telefono") ?: "",
                        fecha = doc.getString("fecha")?.takeIf { it.isNotBlank() } ?: hoy
                    )
                }.sortedBy { it.id }

                pedidos.clear()
                pedidos.addAll(pedidosNube)

                scope.launch {
                    pedidosNube.forEach { p ->
                        db.pedidoDao().guardar(
                            PedidoEntity(
                                p.id, p.cliente, p.plato, p.cantidad, p.detalle, p.notas,
                                p.pago, p.hora, p.total, p.estado, p.pagado, p.visto, p.notificadoListo
                            )
                        )
                    }
                }
            }

        menuListener = firestore.collection("menu")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                if (snapshots.isEmpty && !snapshots.metadata.isFromCache && !prefs.getBoolean("menu_inicializado", false)) {
                    prefs.edit().putBoolean("menu_inicializado", true).apply()
                    platosBase.forEach { p ->
                        agregarPlato(p.nombre, p.precio, p.stock)
                    }
                    return@addSnapshotListener
                }

                val platosNube = snapshots.documents.mapNotNull { doc ->
                    val nombre = doc.getString("nombre") ?: return@mapNotNull null
                    val precio = doc.getLong("precio")?.toInt() ?: 0
                    val stock = doc.getLong("stock")?.toInt() ?: 0
                    Plato(nombre = nombre, precio = precio, stock = stock)
                }.sortedBy { it.nombre }

                if (platosNube.isNotEmpty() || !snapshots.metadata.isFromCache) {
                    platos.clear()
                    platos.addAll(platosNube)

                    if (platoElegido != null && platos.none { it.nombre == platoElegido && !it.agotado }) {
                        platoElegido = null
                    }
                }
            }

        agregadosListener = firestore.collection("agregados")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                if (snapshots.isEmpty && !snapshots.metadata.isFromCache && !prefs.getBoolean("agregados_inicializados", false)) {
                    prefs.edit().putBoolean("agregados_inicializados", true).apply()
                    agregadosBase.forEach { nombre ->
                        agregarAgregado(nombre)
                    }
                    return@addSnapshotListener
                }

                val agregadosNube = snapshots.documents.mapNotNull { doc ->
                    val nombre = doc.getString("nombre") ?: return@mapNotNull null
                    val disponible = doc.getBoolean("disponible") ?: true
                    AgregadoItem(nombre = nombre, disponible = disponible)
                }.sortedBy { it.nombre }

                if (agregadosNube.isNotEmpty() || !snapshots.metadata.isFromCache) {
                    agregados.clear()
                    agregados.addAll(agregadosNube)

                    val disponibles = agregadosNube.filter { it.disponible }.map { it.nombre }.toSet()
                    agregadosElegidos.removeAll { it !in disponibles }
                }
            }

        galeriaListener = firestore.collection("galeria")
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val fotosNube = snapshots.documents.mapNotNull { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val titulo = doc.getString("titulo") ?: ""
                    val base64 = doc.getString("imagenBase64") ?: return@mapNotNull null
                    val esDelDia = doc.getBoolean("esDelDia") ?: false
                    FotoGaleria(id = id, titulo = titulo, imagenBase64 = base64, esDelDia = esDelDia)
                }.sortedByDescending { it.id }

                galeria.clear()
                galeria.addAll(fotosNube)
            }
    }

    fun agregarPlato(nombre: String, precio: Int, stock: Int) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) return

        val stockFinal = stock.coerceAtLeast(0)
        val i = platos.indexOfFirst { it.nombre.equals(nombreLimpio, ignoreCase = true) }
        if (i != -1) {
            platos[i] = Plato(nombreLimpio, precio, stockFinal)
        } else {
            platos.add(Plato(nombreLimpio, precio, stockFinal))
        }

        val datos = hashMapOf(
            "nombre" to nombreLimpio,
            "precio" to precio,
            "stock" to stockFinal
        )
        firestore.collection("menu").document(nombreLimpio).set(datos)
    }

    fun eliminarPlato(nombre: String) {
        platos.removeAll { it.nombre == nombre }
        if (platoElegido == nombre) platoElegido = null
        firestore.collection("menu").document(nombre).delete()
    }

    fun actualizarStock(nombre: String, nuevoStock: Int) {
        val stockFinal = nuevoStock.coerceAtLeast(0)
        val i = platos.indexOfFirst { it.nombre == nombre }
        if (i != -1) {
            platos[i] = platos[i].copy(stock = stockFinal)
            if (stockFinal == 0 && platoElegido == nombre) platoElegido = null
        }
        firestore.collection("menu").document(nombre)
            .update("stock", stockFinal)
    }

    fun agregarAgregado(nombre: String) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) return

        val i = agregados.indexOfFirst { it.nombre.equals(nombreLimpio, ignoreCase = true) }
        if (i != -1) {
            agregados[i] = AgregadoItem(nombreLimpio, disponible = true)
        } else {
            agregados.add(AgregadoItem(nombreLimpio, disponible = true))
        }

        val datos = hashMapOf(
            "nombre" to nombreLimpio,
            "disponible" to true
        )
        firestore.collection("agregados").document(nombreLimpio).set(datos)
    }

    fun alternarAgregadoDisponible(nombre: String, disponible: Boolean) {
        val i = agregados.indexOfFirst { it.nombre == nombre }
        if (i != -1) {
            agregados[i] = agregados[i].copy(disponible = disponible)
            if (!disponible) agregadosElegidos.remove(nombre)
        }
        firestore.collection("agregados").document(nombre)
            .update("disponible", disponible)
    }

    fun eliminarAgregado(nombre: String) {
        agregados.removeAll { it.nombre == nombre }
        agregadosElegidos.remove(nombre)
        firestore.collection("agregados").document(nombre).delete()
    }

    private fun guardarPedido(p: Pedido) {
        scope.launch {
            db.pedidoDao().guardar(
                PedidoEntity(
                    p.id, p.cliente, p.plato, p.cantidad, p.detalle, p.notas,
                    p.pago, p.hora, p.total, p.estado, p.pagado, p.visto, p.notificadoListo
                )
            )
        }

        val datosPedido = hashMapOf(
            "id" to p.id,
            "cliente" to p.cliente,
            "telefono" to p.telefono,
            "plato" to p.plato,
            "cantidad" to p.cantidad,
            "detalle" to p.detalle,
            "notas" to p.notas,
            "pago" to p.pago,
            "hora" to p.hora,
            "total" to p.total,
            "estado" to p.estado,
            "pagado" to p.pagado,
            "visto" to p.visto,
            "notificadoListo" to p.notificadoListo,
            "fecha" to p.fecha
        )
        firestore.collection("pedidos").document(p.id.toString()).set(datosPedido, SetOptions.merge())
    }

    // Actualiza un resumen liviano en Firestore (cierres_diarios/{fecha}) como respaldo histórico
    fun sincronizarResumenCierreDiario(fecha: String) {
        val ventasDia = pedidos.filter {
            it.fecha == fecha && (it.estado == "Entregado" || it.estado == "Archivado")
        }
        val totalVendido = ventasDia.sumOf { it.total }
        val totalMercadoPago = ventasDia.filter { it.pago.contains("Mercado Pago", ignoreCase = true) }.sumOf { it.total }
        val totalEfectivo = totalVendido - totalMercadoPago
        val porcionesVendidas = ventasDia.sumOf { it.cantidad }
        val detallePlatos = ventasDia.groupBy { it.plato }
            .mapValues { (_, lista) -> lista.sumOf { it.cantidad } }

        val resumen = hashMapOf(
            "fecha" to fecha,
            "totalVendido" to totalVendido,
            "totalMercadoPago" to totalMercadoPago,
            "totalEfectivo" to totalEfectivo,
            "pedidosEntregados" to ventasDia.size,
            "porcionesVendidas" to porcionesVendidas,
            "detallePlatos" to detallePlatos,
            "ultimaActualizacion" to FieldValue.serverTimestamp()
        )
        firestore.collection("cierres_diarios").document(fecha).set(resumen, SetOptions.merge())
    }

    fun registrarUsuario(correo: String, contraseña: String, numero: String, nombre: String): Boolean {
        if (usuarios.any { it.email == correo }) return false
        val nuevo = Usuario(correo, contraseña, numero, nombre, "local")
        usuarios.add(nuevo)
        scope.launch {
            db.usuarioDao().insertar(UsuarioEntity(correo, contraseña, numero, nombre))
        }

        val datosUsuario = hashMapOf(
            "nombre" to nombre,
            "correo" to correo,
            "numero" to numero,
            "password" to contraseña,
            "proveedor" to "local",
            "esOperador" to false
        )
        firestore.collection("usuarios").document(correo).set(datosUsuario)

        return true
    }

    fun login(correo: String, contraseña: String): Boolean {
        if (correo == CORREO_OPERADOR && contraseña == CLAVE_OPERADOR) {
            usuarioActual = Usuario(correo, contraseña, "", "Operador", "local")
            prefs.edit()
                .putString("sesion", correo)
                .putString("sesion_proveedor", "local")
                .apply()
            return true
        }
        val user = usuarios.find { it.email == correo && it.password == contraseña } ?: return false
        usuarioActual = user
        prefs.edit()
            .putString("sesion", correo)
            .putString("sesion_proveedor", "local")
            .apply()
        return true
    }

    fun loginConGoogle(nombre: String, correo: String): Boolean {
        val esAdmin = (correo == CORREO_OPERADOR)
        val nombreFinal = if (esAdmin) "Operador" else nombre
        val numeroGuardado = prefs.getString("sesion_numero_google", "") ?: ""

        usuarioActual = Usuario(
            email = correo,
            password = "",
            numero = numeroGuardado,
            nombre = nombreFinal,
            proveedor = "google"
        )

        prefs.edit()
            .putString("sesion", correo)
            .putString("sesion_proveedor", "google")
            .putString("sesion_nombre_google", nombreFinal)
            .apply()

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            firestore.collection("usuarios").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val nombreNube = doc.getString("nombre")?.takeIf { it.isNotBlank() } ?: nombreFinal
                        val numeroNube = doc.getString("numero") ?: numeroGuardado

                        usuarioActual = Usuario(
                            email = correo,
                            password = "",
                            numero = numeroNube,
                            nombre = nombreNube,
                            proveedor = "google"
                        )
                        prefs.edit()
                            .putString("sesion_nombre_google", nombreNube)
                            .putString("sesion_numero_google", numeroNube)
                            .apply()
                    } else {
                        val datosNuevoUsuario = hashMapOf(
                            "uid" to uid,
                            "nombre" to nombreFinal,
                            "correo" to correo,
                            "numero" to numeroGuardado,
                            "proveedor" to "google",
                            "esOperador" to esAdmin
                        )
                        firestore.collection("usuarios").document(uid).set(datosNuevoUsuario)
                    }
                }
        }

        return true
    }

    fun actualizarPerfil(nombre: String, numero: String): Boolean {
        val actual = usuarioActual ?: return false
        if (esOperador) return false
        val nuevo = actual.copy(nombre = nombre, numero = numero)

        if (actual.proveedor == "local") {
            val i = usuarios.indexOfFirst { it.email == actual.email }
            if (i != -1) usuarios[i] = nuevo

            scope.launch {
                db.usuarioDao().actualizar(
                    UsuarioEntity(nuevo.email, nuevo.password, nuevo.numero, nuevo.nombre)
                )
            }

            val cambiosLocal = mapOf(
                "nombre" to nombre,
                "correo" to actual.email,
                "numero" to numero,
                "proveedor" to "local"
            )
            firestore.collection("usuarios").document(actual.email).set(cambiosLocal, SetOptions.merge())
        } else {
            prefs.edit()
                .putString("sesion_nombre_google", nombre)
                .putString("sesion_numero_google", numero)
                .apply()

            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                val cambiosGoogle = mapOf(
                    "nombre" to nombre,
                    "numero" to numero
                )
                firestore.collection("usuarios").document(uid).set(cambiosGoogle, SetOptions.merge())
            }
        }

        pedidos.forEachIndexed { idx, p ->
            if (p.cliente == actual.nombre) {
                pedidos[idx] = p.copy(cliente = nombre, telefono = numero)
                guardarPedido(pedidos[idx])
            }
        }

        usuarioActual = nuevo
        return true
    }

    fun logOut() {
        FirebaseAuth.getInstance().signOut()
        usuarioActual = null
        limpiarSeleccion()
        prefs.edit()
            .remove("sesion")
            .remove("sesion_proveedor")
            .remove("sesion_nombre_google")
            .remove("sesion_numero_google")
            .apply()
    }

    fun pedidosSinVer(): List<Pedido> = pedidos.filter { !it.visto }

    fun marcarPedidosVistos() {
        pedidos.forEachIndexed { i, p ->
            if (!p.visto) {
                pedidos[i] = p.copy(visto = true)
                guardarPedido(pedidos[i])
            }
        }
    }

    private val CORREO_OPERADOR = "operador@lacasajojo.cl"
    private val CLAVE_OPERADOR = "jojo2026"

    val esOperador: Boolean
        get() = usuarioActual?.email == CORREO_OPERADOR

    fun cambiarEstado(id: Int, estado: String) {
        val i = pedidos.indexOfFirst { it.id == id }
        if (i != -1) {
            val actualizado = pedidos[i].copy(estado = estado)
            pedidos[i] = actualizado
            guardarPedido(actualizado)
            if (estado == "Entregado" || estado == "Archivado") {
                sincronizarResumenCierreDiario(actualizado.fecha)
            }
        }
    }

    fun cambiarPago(id: Int, pagado: Boolean) {
        val i = pedidos.indexOfFirst { it.id == id }
        if (i != -1) {
            val actualizado = pedidos[i].copy(pagado = pagado)
            pedidos[i] = actualizado
            guardarPedido(actualizado)
            if (actualizado.estado == "Entregado" || actualizado.estado == "Archivado") {
                sincronizarResumenCierreDiario(actualizado.fecha)
            }
        }
    }

    suspend fun validarCorreoRecuperacion(correo: String): Boolean {
        val correoLimpio = correo.trim()
        if (correoLimpio.isEmpty() || correoLimpio == CORREO_OPERADOR) return false

        // 1. Revisamos primero en Room (base local)
        if (db.usuarioDao().correoRegistrado(correoLimpio)) return true

        // 2. Si no está en Room (ej. otro dispositivo), buscamos en Firestore
        return try {
            val doc = firestore.collection("usuarios").document(correoLimpio).get().await()
            if (doc.exists() && (doc.getString("proveedor") ?: "local") == "local") {
                val nombre = doc.getString("nombre") ?: "Usuario"
                val numero = doc.getString("numero") ?: ""
                val passwordNube = doc.getString("password") ?: ""

                // Cacheamos en Room para permitir el cambio de clave también offline
                db.usuarioDao().insertar(UsuarioEntity(correoLimpio, passwordNube, numero, nombre))
                if (usuarios.none { it.email == correoLimpio }) {
                    usuarios.add(Usuario(correoLimpio, passwordNube, numero, nombre, "local"))
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun cambiarContraseña(
        correo: String,
        nuevaContraseña: String
    ): Boolean {
        val correoLimpio = correo.trim()
        if (correoLimpio.isEmpty() || correoLimpio == CORREO_OPERADOR) return false

        val filasActualizadas = db.usuarioDao().cambiarContraseña(
            correo = correoLimpio,
            nuevaContraseña = nuevaContraseña
        )

        if (filasActualizadas > 0) {
            val indice = usuarios.indexOfFirst { it.email == correoLimpio }
            if (indice != -1) {
                usuarios[indice] = usuarios[indice].copy(password = nuevaContraseña)
            }
            if (usuarioActual?.email == correoLimpio) {
                usuarioActual = usuarioActual?.copy(password = nuevaContraseña)
            }

            // Respaldamos también en Firestore
            try {
                firestore.collection("usuarios").document(correoLimpio)
                    .set(mapOf("password" to nuevaContraseña), SetOptions.merge())
                    .await()
            } catch (_: Exception) {
                // Si no hay conexión, Room ya guardó el cambio localmente
            }
            return true
        }
        return false
    }

    fun agregarFotoGaleria(titulo: String, imagenBase64: String) {
        val id = System.currentTimeMillis().toString()
        val tituloLimpio = titulo.trim()
        val nueva = FotoGaleria(id = id, titulo = tituloLimpio, imagenBase64 = imagenBase64, esDelDia = true)
        galeria.add(0, nueva)

        val datos = hashMapOf(
            "id" to id,
            "titulo" to tituloLimpio,
            "imagenBase64" to imagenBase64,
            "esDelDia" to true
        )
        firestore.collection("galeria").document(id).set(datos)
    }

    fun agregarVariasFotosGaleria(tituloBase: String, imagenesBase64: List<String>) {
        val baseTime = System.currentTimeMillis()
        val tituloLimpio = tituloBase.trim()

        imagenesBase64.forEachIndexed { index, base64 ->
            val id = (baseTime + index).toString()
            val nueva = FotoGaleria(id = id, titulo = tituloLimpio, imagenBase64 = base64, esDelDia = true)
            galeria.add(0, nueva)

            val datos = hashMapOf(
                "id" to id,
                "titulo" to tituloLimpio,
                "imagenBase64" to base64,
                "esDelDia" to true
            )
            firestore.collection("galeria").document(id).set(datos)
        }
    }

    fun alternarFotoDelDia(id: String, nuevoEstado: Boolean) {
        val index = galeria.indexOfFirst { it.id == id }
        if (index != -1) {
            galeria[index] = galeria[index].copy(esDelDia = nuevoEstado)
        }
        firestore.collection("galeria").document(id).update("esDelDia", nuevoEstado)
    }

    fun eliminarFotoGaleria(id: String) {
        galeria.removeAll { it.id == id }
        firestore.collection("galeria").document(id).delete()
    }
}