package dev.ricardopimentel.cachalote

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import org.json.JSONObject

/**
 * **Resumo** — o estado das coisas num só sítio: o consumo de contexto desta sessão, o
 * diagnóstico da cadeia toda e a fila de tarefas, sem ir ao terminal.
 *
 * O diagnóstico vem do próprio `cachalote doctor`: a ponte corre-o e devolve estruturado
 * (`cachalote.doctor`). Quem manda é ele — aqui só se mostra, para não haver duas listas de
 * verificações a divergir.
 *
 * A forma (micro-etiquetas, número grande em monospace com barra, tabela de verificações com
 * visto e a fila em cartão) segue o ecrã «Resumo» desenhado no Stitch a 2026-10-14 com as três
 * abas da app — [`design/ecras/resumo-3abas.png`](../../../../../../design/ecras/resumo-3abas.png).
 */
@Composable
fun ResumoScreen(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val versao = androidx.compose.runtime.remember {
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull()
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // O sub-cabeçalho do desenho: «▣ RESUMO DA APP» e a versão num selo à direita.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            Icon(
                Icons.Filled.Terminal,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Etiqueta(stringResource(R.string.resumo_titulo), Modifier.weight(1f))
            if (versao != null) {
                Text(
                    "v$versao",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        CartaoConsumo(vm)
        CartaoTurnos(vm)
        CartaoDiagnostico(vm)
        CartaoFila(vm)
    }
}

/**
 * Os últimos turnos desta conversa: passos, ferramentas e duração.
 *
 * É a telemetria que o desenho pedia («Em directo · 2/6 · … · 3s») e que o motor **não envia** pelo
 * ACP — estes números são lidos do registo da sessão (ver [`Turno`] e `STATUS` §82). Fica no Resumo,
 * onde se olha para o consumo, e o último turno aparece também na linha da conversa.
 */
@Composable
private fun CartaoTurnos(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val turnos = vm.turnos
    Cartao(
        stringResource(R.string.resumo_turnos),
        Icons.Filled.Timer,
        direita = { if (turnos.isNotEmpty()) SeloTeal("${turnos.size}") },
    ) {
        if (turnos.isEmpty()) {
            Text(
                stringResource(R.string.resumo_turnos_vazio),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            // O mais recente primeiro: é o que interessa depois de um turno.
            turnos.asReversed().forEach { t ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.telemetria_turno_label, t.numero),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(78.dp),
                    )
                    Text(
                        t.linha(ctx),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        modifier = Modifier.weight(1f),
                    )
                    if (t.concluido == false) Chip(t.razao ?: "?")
                }
            }
            Text(
                stringResource(R.string.resumo_turnos_nota),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Cartão do desenho: surface-container-low, contorno subtil, e um cabeçalho com o ícone num
 * quadrado tonal, o título em Space Grotesk e (opcional) algo à direita, separado por um filete.
 */
@Composable
private fun Cartao(
    titulo: String,
    icone: ImageVector,
    direita: @Composable () -> Unit = {},
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                direita()
            }
            HorizontalDivider(
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
            )
            conteudo()
        }
    }
}

/** O selo teal à direita do título («1% do contexto»). */
@Composable
private fun SeloTeal(texto: String) {
    val teal = MaterialTheme.colorScheme.primaryContainer
    Text(
        texto,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = teal,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(teal.copy(alpha = 0.15f))
            .border(1.dp, teal.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Linha chave–valor da tabela de telemetria do desenho: mono, numa faixa tonal arredondada. */
@Composable
private fun LinhaDeTabela(rotulo: String, valor: String, cor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            rotulo,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            valor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = cor,
            maxLines = 1,
        )
    }
}

// ------------------------------------------------------------------------------- consumo
@Composable
private fun CartaoConsumo(vm: MainViewModel) {
    val uso = vm.uso
    Cartao(
        stringResource(R.string.resumo_consumo),
        Icons.Filled.Memory,
        direita = { if (uso != null && uso.limite > 0) SeloTeal(stringResource(R.string.resumo_pct_contexto, uso.percentagem)) },
    ) {

        if (uso == null) {
            Text(
                stringResource(R.string.resumo_sem_numeros),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            // «1 234 / 200 000 tokens»: o usado a cheio, o limite e a unidade discretos.
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    append(Uso.milhares(uso.usado))
                    pushStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                        ),
                    )
                    if (uso.limite > 0) append(" / ${Uso.milhares(uso.limite)}")
                    append(" " + stringResource(R.string.resumo_tokens))
                    pop()
                },
                style = MaterialTheme.typography.labelLarge,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (uso.limite > 0) BarraDeProgresso(uso.percentagem)
            Spacer(Modifier.height(4.dp))
        }

        LinhaDeTabela(
            stringResource(R.string.rotulo_sessao),
            vm.sessionId?.take(8) ?: stringResource(R.string.nenhuma),
            cor = MaterialTheme.colorScheme.primary,
        )
        LinhaDeTabela(stringResource(R.string.rotulo_modelo), vm.configOptions.firstOrNull { it.id == "model" }?.currentLabel ?: "?")
        LinhaDeTabela(
            stringResource(R.string.rotulo_esforco),
            vm.configOptions.firstOrNull { it.id == "reasoning_effort" }?.currentLabel ?: "?",
            cor = MaterialTheme.colorScheme.primaryContainer,
        )
        LinhaDeTabela(
            stringResource(R.string.rotulo_fila),
            stringResource(R.string.resumo_por_fazer, vm.tarefas.count { it.estado == Tarefa.PENDENTE }),
        )
        LinhaDeTabela(
            stringResource(R.string.rotulo_imagens),
            vm.transcript.count { it.role == "user" && it.text.contains("[imagem") }.toString(),
        )
    }
}

// ------------------------------------------------------------------------------- diagnóstico
@Composable
private fun CartaoDiagnostico(vm: MainViewModel) {
    Cartao(
        stringResource(R.string.resumo_diagnostico),
        Icons.Filled.FactCheck,
        direita = {
            // O «⟳ Verificar» do desenho: pequeno, contornado a teal — não um botão Material.
            val teal = MaterialTheme.colorScheme.primaryContainer
            val activo = !vm.busy
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, teal.copy(alpha = if (activo) 0.4f else 0.15f), RoundedCornerShape(6.dp))
                    .clickable(enabled = activo) { vm.refreshDoctor() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, tint = teal.copy(alpha = if (activo) 1f else 0.4f), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    stringResource(R.string.verificar),
                    style = MaterialTheme.typography.labelSmall,
                    color = teal.copy(alpha = if (activo) 1f else 0.4f),
                )
            }
        },
    ) {

        val d = vm.doctor
        when {
            vm.embeddedMode -> Text(
                stringResource(R.string.resumo_embutido),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            d == null -> Text(
                stringResource(R.string.resumo_nao_verificado),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            else -> {
                val problemas = d.optInt("problemas", 0)
                val avisos = d.optInt("avisos", 0)
                // O título é composto pela app (e não pelo texto do daemon): o daemon escreve em
                // português e trazia «1 problema(s) e 4 aviso(s)» — o sufixo «(s)» à mostra e a
                // mesma contagem repetida na linha de baixo (visto no S10+ em 2026-10-15).
                val titulo = when {
                    problemas == 0 && avisos == 0 -> stringResource(R.string.resumo_tudo_bem)
                    problemas == 0 -> stringResource(
                        R.string.resumo_sem_problemas,
                        pluralStringResource(R.plurals.resumo_avisos, avisos, avisos),
                    )
                    avisos == 0 -> pluralStringResource(R.plurals.resumo_problemas, problemas, problemas)
                    else -> stringResource(
                        R.string.resumo_com_ambos,
                        pluralStringResource(R.plurals.resumo_problemas, problemas, problemas),
                        pluralStringResource(R.plurals.resumo_avisos, avisos, avisos),
                    )
                }
                Text(
                    titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (problemas == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.error,
                )
                Text(
                    stringResource(R.string.resumo_base, d.optString("base")),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = Mono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val secoes = d.optJSONArray("secoes")
                if (secoes != null) {
                    for (i in 0 until secoes.length()) {
                        val sec = secoes.optJSONObject(i) ?: continue
                        val itens = sec.optJSONArray("itens") ?: continue
                        if (itens.length() == 0) continue
                        Etiqueta(sec.optString("titulo"), Modifier.padding(top = 6.dp))
                        for (j in 0 until itens.length()) {
                            val item = itens.optJSONObject(j) ?: continue
                            LinhaVerificacaoDeItem(item)
                        }
                    }
                    Text(
                        stringResource(R.string.resumo_verde, secoes.length()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Uma linha do doctor. O texto vem com o valor colado («versão do kernel: 0.2.0-rc.2»); quando há
 * um «: » separa-se o valor para a coluna da direita, em monospace, como no design.
 */
@Composable
private fun LinhaVerificacaoDeItem(item: JSONObject) {
    val texto = item.optString("texto")
    val corte = texto.lastIndexOf(": ")
    if (corte > 0) {
        LinhaVerificacao(texto.substring(0, corte), item.optString("estado"), texto.substring(corte + 2))
    } else {
        LinhaVerificacao(texto, item.optString("estado"))
    }
}

// ------------------------------------------------------------------------------- fila
@Composable
private fun CartaoFila(vm: MainViewModel) {
    val pendentes = vm.tarefas.count { it.estado == Tarefa.PENDENTE }
    Cartao(
        stringResource(R.string.fila_titulo),
        Icons.Filled.FormatListBulleted,
        direita = {
            Text(
                if (pendentes == 0) stringResource(R.string.fila_vazia) else stringResource(R.string.fila_quantas, pendentes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    ) {
        if (vm.tarefas.isEmpty()) {
            Text(
                stringResource(R.string.fila_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            vm.tarefas.take(8).forEach { t ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t.texto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Chip(
                        when (t.estado) {
                            Tarefa.FEITA -> stringResource(R.string.fila_feita)
                            Tarefa.FALHADA -> stringResource(R.string.fila_falhada)
                            else -> stringResource(R.string.fila_pendente)
                        },
                        cor = if (t.estado == Tarefa.PENDENTE) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primaryContainer,
                    )
                }
            }
        }
    }
}
