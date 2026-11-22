package com.example.nuestraapp

import com.example.nuestraapp.network.MercadoPagoClient
import com.example.nuestraapp.network.MpBackUrls
import com.example.nuestraapp.network.MpItem
import com.example.nuestraapp.network.MpPayer
import com.example.nuestraapp.network.MpPreferenceRequest
import com.example.nuestraapp.network.MpPreferenceResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkMercadoPagoTest {

    @Test
    fun mpItemYBackUrlsConfiguranValoresPorDefectoParaChile() {
        val item = MpItem(
            title = "Pollo asado - La Casa JoJo",
            quantity = 2,
            unit_price = 4800
        )
        assertEquals("CLP", item.currency_id)
        assertEquals(2, item.quantity)
        assertEquals(4800, item.unit_price)

        val urls = MpBackUrls()
        assertEquals("casajojo://pago/exitoso", urls.success)
        assertEquals("casajojo://pago/fallido", urls.failure)
        assertEquals("casajojo://pago/pendiente", urls.pending)
    }

    @Test
    fun mpPreferenceRequestYResponseConstruyenPayloadCompleto() {
        val item = MpItem(title = "Cerdo mongol", quantity = 1, unit_price = 4600)
        val payer = MpPayer(email = "cliente@lacasajojo.cl")
        val request = MpPreferenceRequest(
            items = listOf(item),
            external_reference = "PEDIDO-105",
            payer = payer
        )

        assertEquals(1, request.items.size)
        assertEquals("PEDIDO-105", request.external_reference)
        assertEquals("cliente@lacasajojo.cl", request.payer?.email)
        assertEquals("approved", request.auto_return)
        assertEquals("casajojo://pago/exitoso", request.back_urls.success)

        val response = MpPreferenceResponse(
            id = "pref_12345",
            init_point = "https://www.mercadopago.cl/checkout/v1/redirect?pref_id=pref_12345",
            sandbox_init_point = "https://sandbox.mercadopago.cl/checkout/v1/redirect?pref_id=pref_12345"
        )
        assertEquals("pref_12345", response.id)
        assertTrue(response.init_point.startsWith("https://"))
        assertTrue(response.sandbox_init_point.contains("sandbox"))
    }

    @Test
    fun mercadoPagoClientInicializaRetrofitYTokenBearer() {
        assertTrue(MercadoPagoClient.ACCESS_TOKEN.startsWith("Bearer "))
        val servicio = MercadoPagoClient.api
        assertNotNull(servicio)
    }
}