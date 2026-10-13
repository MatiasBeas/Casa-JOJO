package com.example.nuestraapp.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val correo : String,
    val contraseña : String,
    val numero : String,
    val nombre : String
)