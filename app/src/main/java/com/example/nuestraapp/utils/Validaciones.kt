package com.example.nuestraapp.utils
import android.util.Patterns
import java.time.LocalTime
private val Correo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9]+\\.[A-Za-z]{2,}$")

fun puedeHacerPedido(horaActual: LocalTime = LocalTime.now()): Boolean {
    val horaLimite = LocalTime.of(16, 0) // 4:00 PM
    return horaActual.isBefore(horaLimite)
}

fun correoValido(correo : String): Boolean{
    return Correo.matches(correo.trim())
}
private val Numero = Regex("^\\+56\\d{9}$")

fun validarNumero(numero: String): Boolean {
    return Numero.matches(numero.trim())
}
fun correoExiste(correo : String): Boolean{
    return Patterns.EMAIL_ADDRESS
        .matcher(correo)
        .matches()
}


