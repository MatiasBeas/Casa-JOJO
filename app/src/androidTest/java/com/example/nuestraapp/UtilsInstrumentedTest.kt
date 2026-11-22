package com.example.nuestraapp

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.nuestraapp.utils.ImagenUtils
import com.example.nuestraapp.utils.Notificaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class UtilsInstrumentedTest {

    @Test
    fun notificacionesCreaCanalYMuestraAvisoSinErrores() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        Notificaciones.crearCanal(context)
        Notificaciones.mostrar(
            context = context,
            id = 999,
            titulo = "Pedido listo",
            texto = "Tu pedido de La Casa JoJo está listo para retiro"
        )
        assertNotNull(context)
    }

    @Test
    fun imagenUtilsComprimeYDecodificaBase64Correctamente() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // 1. Creamos una imagen de prueba de 1200x600 para probar el escalado (> maxAncho 800)
        val bitmapOriginal = Bitmap.createBitmap(1200, 600, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(212, 175, 55)) // Color Dorado
        }
        val archivoTemp = File(context.cacheDir, "test_plato_jojo.png")
        FileOutputStream(archivoTemp).use { out ->
            bitmapOriginal.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmapOriginal.recycle()

        val uri = Uri.fromFile(archivoTemp)

        // 2. Probamos uriABase64Comprimido
        val base64 = ImagenUtils.uriABase64Comprimido(context, uri, maxAncho = 800, calidad = 80)
        assertNotNull(base64)
        assertTrue(base64!!.isNotEmpty())

        // 3. Probamos base64AImageBitmap con el resultado anterior
        val imageBitmap = ImagenUtils.base64AImageBitmap(base64)
        assertNotNull(imageBitmap)
        assertEquals(800, imageBitmap!!.width)
        assertEquals(400, imageBitmap.height)

        archivoTemp.delete()
    }

    @Test
    fun imagenUtilsManejaEntradasInvalidasSinCaerse() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val base64Invalido = ImagenUtils.uriABase64Comprimido(context, Uri.parse("file:///ruta/inexistente.jpg"))
        assertNull(base64Invalido)

        val bitmapInvalido = ImagenUtils.base64AImageBitmap("texto_no_es_base64_valido!!!")
        assertNull(bitmapInvalido)
    }
}