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
}