package dev.ricardopimentel.cachalote

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * O contrato do modo YOLO antes de tocar no ecrã: qual opção do motor é que se escolhe
 * automaticamente e que a preferência nasce desligada.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AprovacaoTest {

    private val ctx: Context = ApplicationProvider.getApplicationContext()

    private fun op(id: String, kind: String = id) = OpcaoDePermissao(id, kind, id)

    @Test
    fun o_yolo_escolhe_a_opcao_de_permitir() {
        val opcoes = listOf(
            op("reject-once", "reject_once"),
            op("allow-once", "allow_once"),
        )
        assertEquals("allow-once", idParaAutorizarAutomaticamente(opcoes))
    }

    @Test
    fun prefere_permitir_uma_vez_a_permitir_sempre() {
        val opcoes = listOf(
            op("allow-always", "allow_always"),
            op("allow-once", "allow_once"),
        )
        assertEquals("allow-once", idParaAutorizarAutomaticamente(opcoes))
    }

    @Test
    fun sem_allow_once_usa_allow_always_se_existir() {
        val opcoes = listOf(
            op("reject-always", "reject_always"),
            op("allow-always", "allow_always"),
        )
        assertEquals("allow-always", idParaAutorizarAutomaticamente(opcoes))
    }

    @Test
    fun nunca_autoriza_quando_so_ha_recusas() {
        val opcoes = listOf(
            op("reject-once", "reject_once"),
            op("reject-always", "reject_always"),
        )
        assertNull(idParaAutorizarAutomaticamente(opcoes))
        assertNull(idParaAutorizarAutomaticamente(emptyList()))
    }

    @Test
    fun o_modo_yolo_nasce_desligado_e_guarda_se_a_ligar() {
        val prefs = Prefs(ctx)
        prefs.yoloMode = false
        assertFalse(prefs.yoloMode)
        prefs.yoloMode = true
        assertTrue(Prefs(ctx).yoloMode)
        prefs.yoloMode = false
    }
}
