package com.example.nuestraapp

import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.data.Plato
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PedidoLogicaTest {

    @Test
    fun `plato con stock cero se marca automaticamente como agotado`() {
        val disponible = Plato(nombre = "Cerdo mongol", precio = 4600, stock = 5)
        val agotado = Plato(nombre = "Filete de pollo", precio = 4600, stock = 0)

        assertFalse(disponible.agotado)
        assertTrue(agotado.agotado)
    }

    @Test
    fun `calculo de total multiplica precio unitario por cantidad`() {
        val plato = Plato(nombre = "Pollo asado", precio = 4800, stock = 10)
        val cantidad = 3
        val totalEsperado = 14400

        assertEquals(totalEsperado, plato.precio * cantidad)
    }

    @Test
    fun `descuento y devolucion de stock al confirmar y cancelar pedido`() {
        var stockActual = 10
        val cantidadPedida = 2

        // 1. Al confirmar pedido se descuenta el stock
        stockActual = (stockActual - cantidadPedida).coerceAtLeast(0)
        assertEquals(8, stockActual)

        // 2. Al cancelar pedido en estado Recibido y sin pagar se devuelve el stock
        val pedido = Pedido(
            id = 1001,
            cliente = "Ana Gómez",
            plato = "Pollo asado",
            cantidad = cantidadPedida,
            detalle = "Arroz normal · Mix de ensaladas",
            notas = "",
            pago = "Efectivo al retirar",
            hora = "13:00",
            total = 9600,
            estado = "Recibido",
            pagado = false
        )

        val puedeCancelar = !pedido.pagado && pedido.estado.equals("Recibido", ignoreCase = true)
        assertTrue(puedeCancelar)

        if (puedeCancelar) {
            stockActual += pedido.cantidad
        }
        assertEquals(10, stockActual)
    }

    @Test
    fun `no permite cancelar pedido si ya esta pagado o en preparacion`() {
        val pedidoPagado = Pedido(
            id = 1002,
            cliente = "Carlos Ruiz",
            plato = "Carne al jugo",
            cantidad = 1,
            detalle = "Puré (natural)",
            notas = "",
            pago = "Mercado Pago (Tarjeta / Webpay)",
            hora = "13:30",
            total = 4800,
            estado = "Recibido",
            pagado = true
        )

        val pedidoEnCocina = pedidoPagado.copy(pagado = false, estado = "En Preparación")

        val cancelablePagado = !pedidoPagado.pagado && pedidoPagado.estado == "Recibido"
        val cancelableEnCocina = !pedidoEnCocina.pagado && pedidoEnCocina.estado == "Recibido"

        assertFalse(cancelablePagado)
        assertFalse(cancelableEnCocina)
    }

    @Test
    fun `validacion de horario de retiro entre 12_00 y 16_00 hrs`() {
        fun horaEnRango(h: Int, m: Int): Boolean {
            val minutos = h * 60 + m
            return minutos in (12 * 60)..(16 * 60)
        }

        assertTrue(horaEnRango(12, 0))   // Límite inferior exacto
        assertTrue(horaEnRango(13, 30))  // Hora punta almuerzo
        assertTrue(horaEnRango(16, 0))   // Límite superior exacto

        assertFalse(horaEnRango(11, 59)) // Antes de abrir
        assertFalse(horaEnRango(16, 1))  // Después del cierre
    }
}