package com.example.nuestraapp.utils

private val Correo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun correoValido(correo : String): Boolean{
    return Correo.matches(correo.trim())
}
private val Numero = Regex("^\\+56\\d{9}$")

fun validarNumero(numero: String): Boolean {
    return Numero.matches(numero.trim())
}
