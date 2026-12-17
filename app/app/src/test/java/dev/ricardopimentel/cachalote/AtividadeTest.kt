package dev.ricardopimentel.cachalote

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * O agrupamento da actividade do agente: dezenas de chamadas `bash` e pensamentos de um turno
 * ficam num bloco só, e as mensagens a sério continuam a separar blocos.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AtividadeTest {

    private fun thought(t: String) = ChatLine("thought", t)
    private fun tool(id: String, estado: String = "completed", done: Boolean = true, entrada: String = "", saida: String = "") =
        ChatLine("tool", "bash", toolId = id, done = done, estado = estado, entrada = entrada, saida = saida)

    @Test
    fun ferramentas_e_pensamentos_seguidos_ficam_num_so_bloco() {
        val linhas = listOf(
            ChatLine("user", "faz isto"),
            tool("c1"),
            thought("a pensar"),
            tool("c2"),
            tool("c3"),
            ChatLine("assistant", "pronto"),
        )
        val itens = agruparAtividade(linhas)
        assertEquals(3, itens.size)
        assertTrue(itens[0] is ItemDoTranscript.Simples)
        val bloco = (itens[1] as ItemDoTranscript.Atividade).bloco
        assertEquals(4, bloco.linhas.size)
        assertEquals(3, bloco.ferramentas.size)
        assertEquals(1, bloco.pensamentos.size)
        assertTrue(bloco.todasConcluidas)
        assertFalse(bloco.temActiva)
        assertFalse(bloco.temFalha)
        assertTrue(itens[2] is ItemDoTranscript.Simples)
    }

    @Test
    fun pensamentos_sozinhos_nao_ganham_um_segundo_dropdown() {
        val linhas = listOf(
            ChatLine("user", "olá"),
            thought("penso um"),
            thought("penso dois"),
            ChatLine("assistant", "olá"),
        )
        val itens = agruparAtividade(linhas)
        assertEquals(4, itens.size)
        assertTrue(itens.all { it is ItemDoTranscript.Simples })
    }

    @Test
    fun um_bloco_com_ferramenta_a_correr_ou_falhada_diz_isso() {
        val aCorrer = BlocoDeAtividade("x", listOf(tool("c1", estado = "in_progress", done = false)))
        assertTrue(aCorrer.temActiva)
        assertFalse(aCorrer.todasConcluidas)

        val falhada = BlocoDeAtividade("y", listOf(tool("c1", estado = "failed", done = true)))
        assertTrue(falhada.temFalha)
        assertFalse(falhada.temActiva)
        assertFalse(falhada.todasConcluidas)

        // Linhas antigas sem `estado` mas com `done`: contam como concluídas.
        val antiga = ChatLine("tool", "bash", toolId = "old", done = true, estado = null)
        assertEquals(EstadoDaFerramenta.CONCLUIDA, estadoDaFerramenta(antiga))
    }

    @Test
    fun a_entrada_do_bash_e_o_comando_e_o_resto_e_json_legivel() {
        assertEquals(
            "id -u",
            formatarEntradaDaFerramenta(JSONObject().put("command", "id -u").put("description", "quem sou")),
        )
        val json = formatarEntradaDaFerramenta(JSONObject().put("x", 1))
        assertTrue(json.contains("\"x\""))
        assertEquals("", formatarEntradaDaFerramenta(null))
        assertEquals("texto em bruto", formatarEntradaDaFerramenta("texto em bruto"))
    }

    @Test
    fun a_saida_junta_os_blocos_de_texto_do_acp() {
        val content = JSONArray()
            .put(JSONObject().put("type", "content").put("content", JSONObject().put("type", "text").put("text", "primeira")))
            .put(JSONObject().put("type", "content").put("content", JSONObject().put("type", "text").put("text", "segunda")))
        assertEquals("primeira\nsegunda", textoDaSaidaDaFerramenta(content))
        assertEquals("", textoDaSaidaDaFerramenta(null))
    }
}
