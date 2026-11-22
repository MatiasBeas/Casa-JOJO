package com.example.nuestraapp

import com.example.nuestraapp.data.AgregadoItem
import com.example.nuestraapp.data.FotoGaleria
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.data.Plato
import com.example.nuestraapp.data.Seleccion
import com.example.nuestraapp.data.Usuario
import com.example.nuestraapp.data.fechaChileOffset
import com.example.nuestraapp.data.room.PedidoEntity
import com.example.nuestraapp.data.room.UsuarioEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataModelosTest {

    @Test
    fun platoDetectaStockAgotadoCorrectamente() {
        val disponible = Plato(nombre = "Pollo asado", precio = 4800, stock = 5)
        val sinStock = Plato(nombre = "Filete de pollo", precio = 4600, stock = 0)
        val stockNegativo = Plato(nombre = "Cerdo mongol", precio = 4600, stock = -1)

        assertFalse(disponible.agotado)
        assertTrue(sinStock.agotado)
        assertTrue(stockNegativo.agotado)
        assertEquals(4800, disponible.precio)
    }

    @Test
    fun pedidoYEntidadesRoomConservanSusValoresPorDefecto() {
        val pedido = Pedido(
            id = 101,
            cliente = "Matías",
            plato = "Pollo asado",
            cantidad = 2,
            detalle = "Arroz normal · Mix de ensaladas",
            notas = "Sin sal",
            pago = "Mercado Pago",
            hora = "13:30",
            total = 9600
        )

        assertEquals("Recibido", pedido.estado)
        assertFalse(pedido.pagado)
        assertFalse(pedido.visto)
        assertFalse(pedido.notificadoListo)
        assertEquals(fechaChileOffset(0), pedido.fecha)

        val entity = PedidoEntity(
            id = pedido.id,
            cliente = pedido.cliente,
            plato = pedido.plato,
            cantidad = pedido.cantidad,
            detalle = pedido.detalle,
            notas = pedido.notas,
            pago = pedido.pago,
            hora = pedido.hora,
            total = pedido.total,
            estado = pedido.estado,
            pagado = pedido.pagado,
            visto = pedido.visto,
            notificadoListo = pedido.notificadoListo
        )
        assertEquals(9600, entity.total)
        assertEquals("Pollo asado", entity.plato)
    }

    @Test
    fun usuarioYUsuarioEntityConfiguranProveedorYDatos() {
        val usuario = Usuario(
            email = "cliente@lacasajojo.cl",
            password = "clave123",
            numero = "+56912345678",
            nombre = "Cliente JoJo"
        )
        assertEquals("local", usuario.proveedor)

        val usuarioEntity = UsuarioEntity(
            correo = usuario.email,
            contraseña = usuario.password,
            numero = usuario.numero,
            nombre = usuario.nombre
        )
        assertEquals("cliente@lacasajojo.cl", usuarioEntity.correo)
        assertEquals("Cliente JoJo", usuarioEntity.nombre)
    }

    @Test
    fun seleccionAgregadoYGaleriaFuncionanCorrectamente() {
        val agregado = AgregadoItem(nombre = "Puré (natural)")
        assertTrue(agregado.disponible)

        val seleccion = Seleccion(
            plato = "Carne al jugo",
            agregados = listOf("Puré (natural)", "Arroz normal"),
            ensalada = null
        )
        assertEquals(2, seleccion.agregados.size)
        assertNull(seleccion.ensalada)

        val foto = FotoGaleria(
            id = "foto_1",
            titulo = "Menú del día",
            imagenBase64 = "base64data"
        )
        assertFalse(foto.esDelDia)
        assertEquals("foto_1", foto.id)
    }

    @Test
    fun fechaChileOffsetFormateaFechasConDesplazamiento() {
        val hoy = fechaChileOffset(0)
        val manana = fechaChileOffset(1)
        val ayer = fechaChileOffset(-1)

        assertTrue(hoy.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertTrue(manana != hoy)
        assertTrue(ayer != hoy)
    }
}