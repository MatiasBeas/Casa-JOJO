package com.example.nuestraapp.data

import androidx.compose.runtime.mutableStateListOf
import com.example.nuestraapp.data.room.AppDataBase
import com.example.nuestraapp.data.room.UsuarioEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class Usuario(val email: String, val password : String, val numero : String, val nombre : String)

class AppState(private val db : AppDataBase) {
    val usuarios = mutableStateListOf<Usuario>()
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
    }


}