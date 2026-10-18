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

data class Usuario(val email: String, val password : String, val numero : String, val nombre : String)
data class Plato(val nombre: String, val precio: Int, val agotado: Boolean = false)

data class Seleccion(val plato: String, val agregados: List<String>, val ensalada: String?)

data class Pedido(
    val id: Int, val cliente: String, val plato: String, val detalle: String,
    val cantidad: Int, val hora: String, val notas: String, val pago: String,
    val total: Int, val estado: String = "Recibido", val pagado: Boolean = false
)

class AppState(private val db : AppDataBase) {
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

    // El pedido se arma solo a medida que eliges en el menú
    val seleccion: Seleccion?
        get() = platoElegido?.let { Seleccion(it, agregadosElegidos.toList(), ensaladaElegida) }

    fun limpiarSeleccion() {
        platoElegido = null
        agregadosElegidos.clear()
        ensaladaElegida = null
    }
    val pedidos = mutableStateListOf<Pedido>()
    var pedidoActivo by mutableStateOf<Pedido?>(null)

    fun confirmarPedido(cantidad: Int, hora: String, notas: String, pago: String) {
        val sel = seleccion ?: return
        val precio = platos.first { it.nombre == sel.plato }.precio
        val detalle = (if (sel.agregados.isEmpty()) "Sin agregados" else sel.agregados.joinToString(", ")) +
                " · " + (sel.ensalada ?: "Sin ensalada")
        val pedido = Pedido(
            id = pedidos.size + 1, cliente = usuarioActual?.nombre ?: "",
            plato = sel.plato, detalle = detalle, cantidad = cantidad,
            hora = hora, notas = notas, pago = pago, total = precio * cantidad
        )
        pedidos.add(pedido)
        pedidoActivo = pedido
        limpiarSeleccion()
    }

    var usuarioActual : Usuario? = null

    // El usuario puede ver el menu disponible al inciar sesion
    private set
    private val scope= CoroutineScope(Dispatchers.IO)
    fun cargarDatos(){
        scope.launch{
            val usuariosdb = db.usuarioDao().obtenerTodos()
            usuarios.clear()
            usuarios.addAll(usuariosdb.map { Usuario(it.correo,it.contraseña,it.numero,it.nombre) })

        }
    }

    fun registrarUsuario(correo : String, contraseña : String, numero: String, nombre: String) : Boolean{
        if (usuarios.any{it.email == correo}) return false
        usuarios.add(Usuario(correo,contraseña,numero,nombre))
        scope.launch {
            db.usuarioDao().insertar(UsuarioEntity(correo,contraseña,numero,nombre))
        }
        return true
    }

    fun login(correo: String,contraseña: String) : Boolean{
        val user =
            usuarios.find { it.email == correo && it.password== contraseña }?: return false
            usuarioActual = user
            return true
    }

    fun logOut(){
        usuarioActual = null
        limpiarSeleccion()
    }


}