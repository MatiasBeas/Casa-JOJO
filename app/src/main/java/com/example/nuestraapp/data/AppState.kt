package com.example.nuestraapp.data

import androidx.compose.runtime.mutableStateListOf
import com.example.nuestraapp.data.room.AppDataBase
import com.example.nuestraapp.data.room.UsuarioEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.example.nuestraapp.data.room.PedidoEntity
import android.content.SharedPreferences

// Agregamos el campo 'proveedor' ("local" o "google") con valor por defecto "local"
data class Usuario(
    val email: String,
    val password : String,
    val numero : String,
    val nombre : String,
    val proveedor: String = "local"
)

data class Plato(val nombre: String, val precio: Int, val agotado: Boolean = false)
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
    val notificadoListo: Boolean = false
)

class AppState(private val db : AppDataBase, private val prefs: SharedPreferences) {

    var cargando by mutableStateOf(true)
        private set
    val usuarios = mutableStateListOf<Usuario>()

    val platos = mutableStateListOf(
        Plato("Guatitas a la jardinera", 4600),
        Plato("Cerdo mongol", 4600),
        Plato("Filete de pollo", 4600, agotado = true),
        Plato("Tortilla de porotos verdes", 4600),
        Plato("Pollo asado", 4800),
        Plato("Carne al jugo", 4800)
    )

    val agregados = listOf(
        "Puré (natural)", "Arroz normal", "Arroz integral",
        "Verduras salteadas", "Fideos blancos", "Fideos al pesto"
    )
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

    val pedidoActivo: Pedido?
        get() = pedidos.lastOrNull { it.cliente == usuarioActual?.nombre && it.estado != "Entregado" }

    fun confirmarPedido(cantidad: Int, hora: String, notas: String, pago: String) {
        val sel = seleccion ?: return
        val precio = platos.first { it.nombre == sel.plato }.precio
        val detalle = (if (sel.agregados.isEmpty()) "Sin agregados" else sel.agregados.joinToString(", ")) +
                " · " + (sel.ensalada ?: "Sin ensalada")
        val pedido = Pedido(
            id = (pedidos.maxOfOrNull { it.id } ?: 100) + 1, cliente = usuarioActual?.nombre ?: "",
            plato = sel.plato, detalle = detalle, cantidad = cantidad,
            hora = hora, notas = notas, pago = pago, total = precio * cantidad
        )
        pedidos.add(pedido)
        guardarPedido(pedido)
        limpiarSeleccion()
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
                    it.id, it.cliente, it.plato, it.cantidad, it.detalle, it.notas,
                    it.pago, it.hora, it.total, it.estado, it.pagado, it.visto, it.notificadoListo
                )
            })

            val agotados = prefs.getStringSet("agotados", null)
            if (agotados != null) {
                platos.indices.forEach { i ->
                    platos[i] = platos[i].copy(agotado = platos[i].nombre in agotados)
                }
            }

            // Cargar sesión persistente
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

            cargando = false
        }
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
    }

    fun registrarUsuario(correo : String, contraseña : String, numero: String, nombre: String) : Boolean {
        if (usuarios.any{it.email == correo}) return false
        val nuevo = Usuario(correo, contraseña, numero, nombre, "local")
        usuarios.add(nuevo)
        scope.launch {
            db.usuarioDao().insertar(UsuarioEntity(correo, contraseña, numero, nombre))
        }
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

    // NUEVA FUNCIÓN: Registra / Inicia sesión proveniente de Google Sign-In
    fun loginConGoogle(nombre: String, correo: String): Boolean {
        val esAdmin = (correo == CORREO_OPERADOR)
        val nombreFinal = if (esAdmin) "Operador" else nombre
        val numeroGuardado = prefs.getString("sesion_numero_google", "") ?: ""

        val usuarioGoogle = Usuario(
            email = correo,
            password = "",
            numero = numeroGuardado,
            nombre = nombreFinal,
            proveedor = "google"
        )

        usuarioActual = usuarioGoogle

        prefs.edit()
            .putString("sesion", correo)
            .putString("sesion_proveedor", "google")
            .putString("sesion_nombre_google", nombreFinal)
            .apply()

        return true
    }

    fun actualizarPerfil(nombre: String, numero: String): Boolean {
        val actual = usuarioActual ?: return false
        if (esOperador) return false
        val nuevo = actual.copy(nombre = nombre, numero = numero)

        // Si es un usuario local, actualizamos la lista local y Room
        if (actual.proveedor == "local") {
            val i = usuarios.indexOfFirst { it.email == actual.email }
            if (i != -1) usuarios[i] = nuevo

            scope.launch {
                db.usuarioDao().actualizar(
                    UsuarioEntity(nuevo.email, nuevo.password, nuevo.numero, nuevo.nombre)
                )
            }
        } else {
            // Si es usuario de Google, guardamos su nombre y teléfono actualizado en SharedPreferences
            prefs.edit()
                .putString("sesion_nombre_google", nombre)
                .putString("sesion_numero_google", numero)
                .apply()
        }

        // Actualizamos el pedido activo con el nuevo nombre de cliente
        pedidos.forEachIndexed { idx, p ->
            if (p.cliente == actual.nombre) {
                pedidos[idx] = p.copy(cliente = nombre)
                guardarPedido(pedidos[idx])
            }
        }

        usuarioActual = nuevo
        return true
    }

    fun logOut(){
        usuarioActual = null
        limpiarSeleccion()
        prefs.edit()
            .remove("sesion")
            .remove("sesion_proveedor")
            .remove("sesion_nombre_google")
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
            pedidos[i] = pedidos[i].copy(estado = estado)
            guardarPedido(pedidos[i])
        }
    }

    fun cambiarPago(id: Int, pagado: Boolean) {
        val i = pedidos.indexOfFirst { it.id == id }
        if (i != -1) {
            pedidos[i] = pedidos[i].copy(pagado = pagado)
            guardarPedido(pedidos[i])
        }
    }

    fun alternarAgotado(nombre: String) {
        val i = platos.indexOfFirst { it.nombre == nombre }
        if (i != -1) {
            val nuevo = platos[i].copy(agotado = !platos[i].agotado)
            platos[i] = nuevo
            if (nuevo.agotado && platoElegido == nombre) platoElegido = null
            prefs.edit()
                .putStringSet("agotados", platos.filter { it.agotado }.map { it.nombre }.toSet())
                .apply()
        }
    }

    suspend fun validarCorreoRecuperacion(correo: String): Boolean {
        return db.usuarioDao().correoRegistrado(correo.trim())
    }

    suspend fun cambiarContraseña(
        correo: String,
        nuevaContraseña: String
    ): Boolean {
        val correoLimpio = correo.trim()

        val filasActualizadas = db.usuarioDao().cambiarContraseña(
            correo = correoLimpio,
            nuevaContraseña = nuevaContraseña
        )

        if (filasActualizadas > 0) {
            val indice = usuarios.indexOfFirst { it.email == correoLimpio }
            if (indice != -1) {
                usuarios[indice] = usuarios[indice].copy(password = nuevaContraseña)
            }
            return true
        }
        return false
    }
}