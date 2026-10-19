package com.example.nuestraapp.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey val id: Int,
    val cliente: String,
    val plato: String,
    val cantidad: Int,
    val detalle: String,
    val notas: String,
    val pago: String,
    val hora: String,
    val total: Int,
    val estado: String,
    val pagado: Boolean,
    val visto: Boolean,
    val notificadoListo: Boolean
)