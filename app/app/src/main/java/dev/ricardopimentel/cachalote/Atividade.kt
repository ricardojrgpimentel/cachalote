package dev.ricardopimentel.cachalote

import org.json.JSONArray
import org.json.JSONObject

private const val LIMITE_DETALHE_FERRAMENTA = 4000

private fun cortarDetalhe(texto: String): String {
    val t = texto.trim()
    return if (t.length > LIMITE_DETALHE_FERRAMENTA) t.take(LIMITE_DETALHE_FERRAMENTA) + "…" else t
}

/**
 * O que a ferramenta recebeu para mostrar no cartão aberto: o comando quando existe (é o caso do
 * `bash`), senão os argumentos em JSON legível.
 */
fun formatarEntradaDaFerramenta(raw: Any?): String {
    if (raw == null || raw == JSONObject.NULL) return ""
    if (raw is JSONObject) {
        for (chave in listOf("command", "cmd", "code", "script", "path", "file_path")) {
            val valor = raw.opt(chave)
            if (valor is String && valor.isNotBlank()) return cortarDetalhe(valor)
        }
        return cortarDetalhe(raw.toString(2))
    }
    if (raw is JSONArray) return cortarDetalhe(raw.toString(2))
    return cortarDetalhe(raw.toString())
}

/** O texto devolvido por uma ferramenta no `tool_call_update` do ACP. */
fun textoDaSaidaDaFerramenta(content: JSONArray?): String {
    if (content == null) return ""
    val partes = ArrayList<String>()
    for (i in 0 until content.length()) {
        val item = content.optJSONObject(i) ?: continue
        val bloco = item.optJSONObject("content") ?: item
        val texto = bloco.optString("text")
        if (texto.isNotBlank()) partes.add(texto)
    }
    return cortarDetalhe(partes.joinToString("\n"))
}

/**
 * Estado de uma chamada de ferramenta, já resolvido para o que o ecrã mostra.
 *
 * A regra vive aqui (e não no composable) para o agrupamento da actividade e os testes usarem
 * exactamente a mesma decisão.
 */
enum class EstadoDaFerramenta { CONCLUIDA, FALHADA, A_CORRER }

fun estadoDaFerramenta(line: ChatLine): EstadoDaFerramenta {
    val estado = line.estado.orEmpty()
    return when {
        estado.startsWith("completed") -> EstadoDaFerramenta.CONCLUIDA
        estado.startsWith("failed") -> EstadoDaFerramenta.FALHADA
        // Linhas antigas (retomadas de uma sessão gravada antes de o estado ser campo próprio):
        // só se sabe se acabaram. Sem isto ficavam eternamente «a correr».
        estado.isBlank() && line.done -> EstadoDaFerramenta.CONCLUIDA
        else -> EstadoDaFerramenta.A_CORRER
    }
}

/**
 * Uma **actividade** do agente: as ferramentas e os pensamentos seguidos entre duas linhas de
 * conversa (mensagem do dono, resposta do agente, erro ou nota do sistema).
 *
 * Num turno real há dezenas de chamadas `bash` à espera de aparecerem uma por uma; o bloco junta-as
 * num só cartão fechado que abre na lista completa, e cada ferramenta abre por sua vez os detalhes.
 */
data class BlocoDeAtividade(
    val id: String,
    val linhas: List<ChatLine>,
) {
    val ferramentas: List<ChatLine> get() = linhas.filter { it.role == "tool" }
    val pensamentos: List<ChatLine> get() = linhas.filter { it.role == "thought" }
    val temActiva: Boolean get() = ferramentas.any { estadoDaFerramenta(it) == EstadoDaFerramenta.A_CORRER }
    val temFalha: Boolean get() = ferramentas.any { estadoDaFerramenta(it) == EstadoDaFerramenta.FALHADA }
    val todasConcluidas: Boolean
        get() = ferramentas.isNotEmpty() && ferramentas.all { estadoDaFerramenta(it) == EstadoDaFerramenta.CONCLUIDA }
}

/** Uma entrada do transcript já agrupada para a lista da conversa. */
sealed interface ItemDoTranscript {
    data class Simples(val indice: Int, val line: ChatLine) : ItemDoTranscript
    data class Atividade(val bloco: BlocoDeAtividade) : ItemDoTranscript
}

/** Uma entrada **achatada** para o `LazyColumn`: o grupo aberto vira cabeçalho + filhos virtuais. */
sealed interface EntradaDaLista {
    val chave: String

    data class Simples(val indice: Int, val line: ChatLine) : EntradaDaLista {
        override val chave: String get() = "l-$indice"
    }

    data class CabecalhoDeAtividade(val bloco: BlocoDeAtividade, val aberto: Boolean) : EntradaDaLista {
        override val chave: String get() = "a-${bloco.id}"
    }

    data class FilhoDeAtividade(val blocoId: String, val indice: Int, val line: ChatLine) : EntradaDaLista {
        override val chave: String get() = "a-$blocoId-f-$indice"
    }
}

/**
 * Achata os grupos abertos em itens próprios do `LazyColumn`.
 *
 * Sem isto, um grupo aberto com dezenas de ferramentas vivia dentro de **um** item do
 * `LazyColumn`: todas as linhas e saídas eram compostas e medidas de uma vez, mesmo as que
 * estavam fora do ecrã. Assim o `LazyColumn` só compõe as linhas visíveis.
 */
fun achatarConversa(
    itens: List<ItemDoTranscript>,
    estaAberto: (BlocoDeAtividade) -> Boolean,
): List<EntradaDaLista> {
    val saida = ArrayList<EntradaDaLista>()
    itens.forEach { item ->
        when (item) {
            is ItemDoTranscript.Simples -> saida.add(EntradaDaLista.Simples(item.indice, item.line))
            is ItemDoTranscript.Atividade -> {
                val bloco = item.bloco
                val aberto = estaAberto(bloco)
                saida.add(EntradaDaLista.CabecalhoDeAtividade(bloco, aberto))
                if (aberto) {
                    bloco.linhas.forEachIndexed { i, line ->
                        saida.add(EntradaDaLista.FilhoDeAtividade(bloco.id, i, line))
                    }
                }
            }
        }
    }
    return saida
}

/**
 * Agrupa cada sequência de ferramentas/pensamentos num [BlocoDeAtividade].
 *
 * Só se agrupam as sequências que têm pelo menos uma ferramenta: um bloco só de pensamentos fica
 * como estava (cada pensamento abre directamente, sem um segundo nível de toque). O [indice] das
 * linhas simples continua a ser o índice no transcript, que é o que o «Tentar novamente» usa.
 */
fun agruparAtividade(linhas: List<ChatLine>): List<ItemDoTranscript> {
    val saida = ArrayList<ItemDoTranscript>()
    var i = 0
    while (i < linhas.size) {
        val line = linhas[i]
        val deActividade = line.role == "tool" || line.role == "thought"
        if (!deActividade) {
            saida.add(ItemDoTranscript.Simples(i, line))
            i++
            continue
        }
        val inicio = i
        while (i < linhas.size && (linhas[i].role == "tool" || linhas[i].role == "thought")) i++
        val blocoLinhas = linhas.subList(inicio, i).toList()
        if (blocoLinhas.none { it.role == "tool" }) {
            blocoLinhas.forEachIndexed { j, l -> saida.add(ItemDoTranscript.Simples(inicio + j, l)) }
        } else {
            // A chave tem de ser estável enquanto o turno cresce: o `toolId` da primeira ferramenta
            // não muda quando chegam mais pedaços de pensamento ou mais ferramentas ao bloco.
            val primeiroToolId = blocoLinhas.firstOrNull { it.role == "tool" }?.toolId
            val id = "at-$inicio-${primeiroToolId ?: blocoLinhas.size}"
            saida.add(ItemDoTranscript.Atividade(BlocoDeAtividade(id, blocoLinhas)))
        }
    }
    return saida
}
