package com.example.nuestraapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST


data class MpItem(
    val title: String,
    val quantity: Int,
    val currency_id: String = "CLP",
    val unit_price: Int
)

data class MpPayer(
    val email: String
)

data class MpBackUrls(
    val success: String = "casajojo://pago/exitoso",
    val failure: String = "casajojo://pago/fallido",
    val pending: String = "casajojo://pago/pendiente"
)

data class MpPreferenceRequest(
    val items: List<MpItem>,
    val external_reference: String,
    val payer: MpPayer? = null,
    val back_urls: MpBackUrls = MpBackUrls(),
    val auto_return: String = "approved"
)

data class MpPreferenceResponse(
    val id: String,
    val init_point: String,
    val sandbox_init_point: String
)


interface MercadoPagoService {
    @POST("checkout/preferences")
    suspend fun crearPreferencia(
        @Header("Authorization") bearerToken: String,
        @Body request: MpPreferenceRequest
    ): MpPreferenceResponse
}



object MercadoPagoClient {
    const val ACCESS_TOKEN = "Bearer APP_USR-7409228408336878-112117-73d8167542075082920d041069193d76-3866767256"

    val api: MercadoPagoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.mercadopago.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MercadoPagoService::class.java)
    }
}