package com.example.pizzeriaapp

import android.content.Intent
import android.database.Cursor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.android.ConectividadReceiver
import com.example.pizzeriaapp.android.EstadoAndroid
import com.example.pizzeriaapp.android.PedidosContentProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas reales que requieren AVD. Ejecutar :app:connectedDebugAndroidTest. */
@RunWith(AndroidJUnit4::class)
class ComponentesAndroidTest {
    @Test fun `content provider devuelve pedidos y columnas`() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val cursor: Cursor? = ctx.contentResolver.query(
            PedidosContentProvider.URI_PEDIDOS, null, null, null, null
        )
        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.count >= 1)
            assertTrue(it.getColumnIndex("cliente") >= 0)
            assertTrue(it.getColumnIndex("estado") >= 0)
        }
    }

    @Test fun `receiver responde al evento explicito del proyecto`() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(ctx, ConectividadReceiver::class.java)
            .setAction(ConectividadReceiver.ACTION_SINCRONIZAR)
        ConectividadReceiver().onReceive(ctx, intent)
        assertTrue(EstadoAndroid.ultimoEvento.value.contains("pedidos disponibles localmente"))
    }
}
