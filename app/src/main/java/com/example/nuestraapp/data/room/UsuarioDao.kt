package com.example.nuestraapp.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UsuarioDao{
    @Insert
    suspend fun insertar(usuario : UsuarioEntity)

    @Query("SELECT * FROM usuarios")
    suspend fun obtenerTodos(): List<UsuarioEntity>

    @Update
    suspend fun actualizar(usuario : UsuarioEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM usuarios WHERE correo = :correo)")
    suspend fun correoRegistrado(correo: String): Boolean


    @Query("UPDATE usuarios SET contraseña = :nuevaContraseña WHERE correo = :correo")
    suspend fun cambiarContraseña(
        correo: String,
        nuevaContraseña: String
    ): Int

}