package com.example.nuestraapp.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PedidoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(pedido: PedidoEntity)

    @Query("SELECT * FROM pedidos ORDER BY id")
    suspend fun obtenerTodos(): List<PedidoEntity>
}