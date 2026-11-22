package com.example.nuestraapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

object ImagenUtils {

    fun uriABase64Comprimido(context: Context, uri: Uri, maxAncho: Int = 800, calidad: Int = 75): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return null

            val escalado = if (original.width > maxAncho) {
                val ratio = maxAncho.toFloat() / original.width.toFloat()
                val nuevoAlto = (original.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(original, maxAncho, nuevoAlto, true)
            } else {
                original
            }

            val salida = ByteArrayOutputStream()
            escalado.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            if (escalado != original) escalado.recycle()
            original.recycle()

            Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            null
        }
    }

    fun base64AImageBitmap(base64: String): ImageBitmap? {
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}