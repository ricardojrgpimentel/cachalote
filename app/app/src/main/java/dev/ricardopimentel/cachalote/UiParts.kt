package dev.ricardopimentel.cachalote

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pedaços de interface **sem estado próprio**: recebem dados e devolvem acções por lambda.
 *
 * Porque é que isto existe: os diálogos e cartões estavam colados ao `MainViewModel`, o que
 * obrigava a testá-los com toques cegos de `uiautomator` (e falhava por tudo e por nada). Assim
 * qualquer um deles se compõe num teste com dados inventados e sem aparelho a responder. Ver
 * knowledge 114.
 */

/**
 * Consumo de contexto, discreto, no cabeçalho. Não desenha nada enquanto o motor não tiver dito
 * nada (`uso == null`) — nas primeiras trocas de mensagens é normal não haver números.
 */
@Composable
fun ConsumoDeContexto(uso: Uso?) {
    MedidorDeContexto(uso, largura = 48.dp)
}

/**
 * O consumo de contexto como **medidor**: `ctx 1%` e uma barra fina — não dois números grandes.
 *
 * Vive aqui porque é usado nos dois cabeçalhos (a lista de conversas e a conversa aberta) e, antes,
 * cada um deles inventava a sua forma: a lista mostrava `contexto: 8 875 / 1 000 000 · 1%` e a
 * conversa repetia-o na linha técnica e outra vez na telemetria. Os números exatos ficam no Resumo,
 * que é onde alguém os vai ler (S10+, 2026-11-04).
 */
@Composable
fun MedidorDeContexto(uso: Uso?, largura: androidx.compose.ui.unit.Dp = 34.dp) {
    if (uso == null || uso.limite <= 0) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(R.string.contexto_curto, uso.percentagem),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = Mono,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .width(largura)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((uso.percentagem / 100f).coerceIn(0f, 1f))
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
        }
    }
}

/**
 * O tema da app, num só sítio.
 *
 * Existe por um motivo concreto: o ecrã do «Modo completo» ([`WebModeActivity`]) usava
 * `MaterialTheme { }` sem esquema nenhum — o que dá o esquema **claro**, com texto quase preto,
 * sobre o fundo de janela escuro do `Theme.Cachalote`. O resultado era preto sobre preto e um ecrã
 * aparentemente vazio (medido no S10+ em 2026-10-15). Com o tema num só sítio, isso não volta a
 * acontecer sem se notar.
 */
@Composable
fun CachaloteTema(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = cachaloteColors, typography = cachaloteTypography, content = content)
}

/**
 * Fila de tarefas: uma **tira**, como o design a pede — não um cartão.
 *
 * O desenho do Stitch ([`design/ecras/conversa-sessao.png`]) mostra-a como *«a compact task-queue
 * strip»*, **só quando tem tarefas**, numa linha: o glifo, o título, a contagem e os dois botões.
 * A versão anterior era um cartão com um parágrafo de dica (que repetia o que o campo de escrita
 * já diz logo abaixo) e uma linha de botões própria — 194 dp com uma tarefa, sempre à vista.
 *
 * Quem decide se a tira aparece é o ecrã da conversa (ver `ConversaScreen`): com a fila vazia e o
 * campo de escrita vazio não há nada para mostrar.
 *
 * Tudo por dados + lambdas (nada de ViewModel) para se poder testar sem aparelho.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilaCard(
    tarefas: List<Tarefa>,
    aCorrer: Boolean,
    enabled: Boolean,
    onJuntar: () -> Unit,
    onCorrer: () -> Unit,
    onParar: () -> Unit,
    onRemover: (String) -> Unit,
    onLimpar: () -> Unit,
) {
    val pendentes = tarefas.filter { it.estado == Tarefa.PENDENTE }
    val concluidas = tarefas.size - pendentes.size
    val removerDesc = stringResource(R.string.fila_remover)
    // A tira do desenho: de ponta a ponta, surface-container-low entre dois filetes — não um cartão.
    val filete = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .drawBehind {
                drawLine(filete, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                drawLine(filete, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Duas disposições, escolhidas pela largura:
            //   · larga (≥ 400dp) — tudo numa linha, com os rótulos dos botões a quebrar em duas
            //     linhas dentro de um botão estreito, como no desenho («Juntar à» / «fila»);
            //   · estreita (< 400dp) — o título numa linha e os botões noutra, com a largura
            //     natural: sem isso os rótulos quebravam em três linhas e a tira ficava mais alta
            //     do que o cartão que veio substituir (medido no S10+ a 360 dp em 2026-10-15).
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val estreito = maxWidth < 400.dp
                val titulo: @Composable () -> Unit = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            stringResource(R.string.fila_titulo),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                        Text(
                            if (pendentes.isEmpty()) stringResource(R.string.fila_vazia)
                            else stringResource(R.string.fila_quantas, pendentes.size),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                        if (aCorrer) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        }
                    }
                }
                // Os botões do desenho: pequenos, numa linha — «Juntar à fila» contornado e «▶ Correr
                // a fila» teal cheio. Os do Material quebravam o rótulo em duas linhas.
                val botoes: @Composable () -> Unit = {
                    BotaoDeFila(stringResource(R.string.fila_juntar), cheio = false, enabled = enabled, onClick = onJuntar)
                    if (aCorrer) {
                        BotaoDeFila(stringResource(R.string.fila_parar), cheio = false, enabled = true, onClick = onParar)
                    } else {
                        BotaoDeFila(
                            stringResource(R.string.fila_correr),
                            cheio = true,
                            enabled = enabled && pendentes.isNotEmpty(),
                            onClick = onCorrer,
                        )
                    }
                }
                if (estreito) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        titulo()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { botoes() }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { titulo() }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { botoes() }
                    }
                }
            }
            // Só as que ainda não correram (as concluídas desaparecem com "Limpar concluídas").
            // Mostram-se no máximo quatro: uma fila de vinte não pode comer a conversa toda.
            pendentes.take(4).forEachIndexed { i, t ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${i + 1}. ${t.texto}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    // Ícone e não texto: o `✕` num `TextButton` tinha 40 dp de altura mínima e
                    // era ele que mandava no tamanho da linha. O rótulo vai no `Icon`, que é onde
                    // o leitor de ecrã o lê (antes anunciava só «✕»).
                    IconButton(
                        onClick = { onRemover(t.id) },
                        enabled = enabled,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = removerDesc,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            if (pendentes.size > 4) {
                Text(
                    stringResource(R.string.fila_e_mais, pendentes.size - 4),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // "Limpar concluídas" só existe quando há concluídas — no desenho não está na tira,
            // e não vale uma linha permanente por uma acção que quase nunca é preciso.
            if (concluidas > 0) {
                TextButton(
                    onClick = onLimpar,
                    enabled = enabled,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) { Text(stringResource(R.string.fila_limpar), style = MaterialTheme.typography.labelSmall) }
            }
        }
    }
}

/** Um botão da tira da fila, como no desenho: 11 sp em mono, cantos de 8 dp, cheio ou contornado. */
@Composable
private fun BotaoDeFila(texto: String, cheio: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(8.dp)
    val alfa = if (enabled) 1f else 0.4f
    Row(
        modifier = Modifier
            .clip(forma)
            .background(
                (if (cheio) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                    .copy(alpha = alfa),
            )
            .then(if (cheio) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, forma))
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val cor = (if (cheio) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface).copy(alpha = alfa)
        if (cheio) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = cor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.size(4.dp))
        }
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 11.sp,
            fontWeight = if (cheio) FontWeight.SemiBold else FontWeight.Normal,
            color = cor,
            maxLines = 1,
        )
    }
}

/**
 * Uma linha da lista de autorizações: ícone, nome, o que faz, e o interruptor.
 *
 * Era só o nome do motor cru à esquerda e um interruptor à direita («notify», «vscreen_frame»…):
 * quem nunca viu isto não sabe o que está a autorizar. O design explica cada uma com um rótulo
 * curto e uma frase — é o que se faz aqui (o autor notou-o no passo 6 do assistente, S10+,
 * 2026-10-16). As capacidades de ecrã virtual agrupam-se numa só linha, porque para o utilizador
 * são uma coisa só: «Ecrã virtual».
 */
private class DescricaoDeCapacidade(
    val icone: ImageVector,
    val nome: Int,
    val grupo: Int?,      // o rótulo do design («sistema», «visão»…); null = sem grupo
    val texto: Int,
)

private val CAPACIDADES: Map<String, DescricaoDeCapacidade> = mapOf(
    "notify" to DescricaoDeCapacidade(Icons.Filled.Notifications, R.string.cap_notify, R.string.cap_grupo_sistema, R.string.cap_notify_texto),
    "screen" to DescricaoDeCapacidade(Icons.Filled.Visibility, R.string.cap_screen, R.string.cap_grupo_visao, R.string.cap_screen_texto),
    "tap" to DescricaoDeCapacidade(Icons.Filled.TouchApp, R.string.cap_tap, null, R.string.cap_tap_texto),
    "type" to DescricaoDeCapacidade(Icons.Filled.Keyboard, R.string.cap_type, R.string.cap_grupo_escrita, R.string.cap_type_texto),
    "key" to DescricaoDeCapacidade(Icons.Filled.ArrowBack, R.string.cap_key, R.string.cap_grupo_teclas, R.string.cap_key_texto),
    "screenshot" to DescricaoDeCapacidade(Icons.Filled.PhotoCamera, R.string.cap_screenshot, R.string.cap_grupo_captura, R.string.cap_screenshot_texto),
    "vscreen_start" to DescricaoDeCapacidade(Icons.Filled.PhoneAndroid, R.string.cap_vscreen, R.string.cap_grupo_display, R.string.cap_vscreen_texto),
)

/** O grupo do ecrã virtual é uma linha só: as quatro capacidades são uma coisa para o utilizador. */
private val GRUPO_VSCREEN = listOf("vscreen_start", "vscreen_status", "vscreen_frame", "vscreen_stop")

@Composable
fun CapabilityToggles(
    nomes: List<String>,
    autorizadas: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit,
    onPrecisaNotificacoes: () -> Unit = {},
) {
    val doEcrãVirtual = nomes.filter { it in GRUPO_VSCREEN }
    val linhas = ArrayList<Pair<String, List<String>>>()
    nomes.forEach { cap ->
        if (cap in GRUPO_VSCREEN) {
            if (doEcrãVirtual.first() == cap) linhas.add(cap to doEcrãVirtual)
        } else {
            linhas.add(cap to listOf(cap))
        }
    }
    Column {
        linhas.forEach { (principal, grupo) ->
            val d = CAPACIDADES[principal]
            // A linha do ecrã virtual vale o que valerem as quatro (ligar liga todas).
            val ligado = grupo.all { autorizadas[it] == true }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(principal, !ligado) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    d?.icone ?: Icons.Filled.Tune,
                    contentDescription = null,
                    tint = if (ligado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(d?.nome ?: R.string.cap_desconhecida),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        d?.grupo?.let {
                            Text(
                                stringResource(it),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        stringResource(d?.texto ?: R.string.cap_desconhecida_texto),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = ligado,
                    onCheckedChange = { novo ->
                        grupo.forEach { onToggle(it, novo) }
                        if (novo && principal == "notify") onPrecisaNotificacoes()
                    },
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/**
 * Botões do ecrã virtual e o interruptor da pré-visualização ao vivo.
 *
 * A forma é a do desenho (uma grelha de 2×2: Iniciar/Fotograma em cima, Parar/Ao vivo em baixo),
 * com o principal cheio, o «Parar» na cor do erro e o «Ao vivo» dentro de um cartão com o
 * interruptor — antes eram quatro controlos soltos numa linha, e não parecia um painel.
 * Continua sem estado próprio, para os testes de JVM o poderem compor com dados inventados.
 */
@Composable
fun VscreenControls(
    rodando: Boolean,
    aoVivo: Boolean,
    enabled: Boolean,
    onStart: () -> Unit,
    onRefresh: () -> Unit,
    onStop: () -> Unit,
    onAoVivo: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStart, enabled = enabled, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.iniciar))
            }
            OutlinedButton(onClick = onRefresh, enabled = enabled, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.ver_fotograma))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onStop,
                enabled = enabled,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.parar))
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.ao_vivo), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    // Só faz sentido ligar "ao vivo" com o ecrã virtual a correr.
                    Switch(checked = aoVivo, onCheckedChange = onAoVivo, enabled = rodando)
                }
            }
        }
    }
}

/**
 * O **painel de autorização** do design: o agente pede para correr uma ferramenta fora das áreas
 * permitidas e é aqui que o dono decide.
 *
 * Está separado do `ModalBottomSheet` (que fica no `MainActivity`) precisamente para se poder
 * compor num teste de JVM com um pedido inventado: era a última peça do design sem verificação
 * automática, porque o painel só aparecia com um turno real do modelo — e um turno real precisa de
 * rede e de chave. Ver STATUS §67.
 *
 * `onDecidir(null)` é o «recusar o turno»; com um id, é a opção escolhida (a primeira vem
 * selecionada, como no desenho).
 */
@Composable
fun PainelDeAutorizacao(
    requestId: Int,
    titulo: String,
    detalhe: String,
    opcoes: List<Pair<String, String>>,
    rodape: String,
    onDecidir: (String?) -> Unit,
) {
    var escolhida by remember(requestId) { mutableStateOf(opcoes.firstOrNull()?.first) }
    val foraDoSandbox = detalhe.contains("sandbox", ignoreCase = true) ||
        titulo.contains("sandbox", ignoreCase = true)

    // O cabeçalho e as decisões ficam fixos. Só o meio (o comando, o detalhe, a explicação e as
    // opções) rola: um pedido com uma mensagem enorme empurrava os botões para fora do ecrã e não
    // havia como os alcançar. `weight(1f, fill = false)` deixa o meio ocupar o que sobrar sem
    // esticar o painel quando o conteúdo é curto.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text(
                stringResource(R.string.dialogo_autorizacao),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onDecidir(null) }) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.recusar_turno))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (foraDoSandbox) {
                Chip(stringResource(R.string.autorizacao_fora_sandbox), cor = MaterialTheme.colorScheme.error)
            }

            Etiqueta(stringResource(R.string.autorizacao_agente_quer))
            Text(titulo, fontFamily = Mono, style = MaterialTheme.typography.bodyMedium)

            if (detalhe.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                ) {
                    Text(
                        detalhe,
                        fontFamily = Mono,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            Text(
                stringResource(R.string.autorizacao_explicacao),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            opcoes.forEach { (id, nome) ->
                val sel = id == escolhida
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { escolhida = id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (sel) "\u25C9" else "\u25CB",
                            color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(
                            nome,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Button(
            onClick = { onDecidir(escolhida) },
            enabled = escolhida != null,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.autorizacao_confirmar)) }

        TextButton(onClick = { onDecidir(null) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.recusar_turno))
        }

        Text(
            rodape,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = Mono,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * O cabeçalho de uma **actividade** do agente: as dezenas de chamadas `bash` e os pensamentos de
 * um turno ficam resumidos numa linha, em vez de encherem a conversa de cartões iguais. O estado
 * aberto/fechado vive na lista da conversa, para os filhos abertos poderem ser itens próprios do
 * `LazyColumn` (só as linhas visíveis são compostas e medidas).
 */
@Composable
fun CabecalhoDeAtividade(
    bloco: BlocoDeAtividade,
    aberto: Boolean,
    onToggle: () -> Unit,
) {
    val ferramentas = bloco.ferramentas
    val pensamentos = bloco.pensamentos

    val nomes = ferramentas.map { it.text.trim() }.filter { it.isNotBlank() }.distinct()
    val titulo = when {
        ferramentas.isNotEmpty() && nomes.size == 1 ->
            nomes.first() + " · " + pluralStringResource(
                R.plurals.atividade_ferramentas,
                ferramentas.size,
                ferramentas.size,
            )
        ferramentas.isNotEmpty() ->
            pluralStringResource(R.plurals.atividade_ferramentas, ferramentas.size, ferramentas.size)
        else ->
            pluralStringResource(R.plurals.atividade_pensamentos, pensamentos.size, pensamentos.size)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (bloco.temActiva) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                if (ferramentas.isNotEmpty()) Icons.Filled.Terminal else Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (ferramentas.isNotEmpty() && pensamentos.isNotEmpty()) {
                    Text(
                        pluralStringResource(
                            R.plurals.atividade_pensamentos,
                            pensamentos.size,
                            pensamentos.size,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (ferramentas.isNotEmpty()) {
                when {
                    bloco.temActiva -> ChipDeEstado(
                        stringResource(R.string.ferramenta_a_correr),
                        MaterialTheme.colorScheme.primaryContainer,
                        ponto = true,
                    )
                    bloco.temFalha -> ChipDeEstado(
                        stringResource(R.string.ferramenta_falhada),
                        MaterialTheme.colorScheme.error,
                    )
                    bloco.todasConcluidas -> ChipDeEstado(
                        stringResource(R.string.ferramenta_concluida),
                        MaterialTheme.colorScheme.primaryContainer,
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            Icon(
                if (aberto) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = stringResource(if (aberto) R.string.esconder else R.string.mostrar),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** O cartão de uma ferramenta: nome em monospace, chip do estado, e os detalhes a pedido. */
@Composable
fun CartaoFerramenta(line: ChatLine) {
    val estado = estadoDaFerramenta(line)
    val texto: String
    val cor: Color
    when (estado) {
        EstadoDaFerramenta.CONCLUIDA -> {
            texto = stringResource(R.string.ferramenta_concluida)
            cor = MaterialTheme.colorScheme.primaryContainer
        }
        EstadoDaFerramenta.FALHADA -> {
            texto = stringResource(R.string.ferramenta_falhada)
            cor = MaterialTheme.colorScheme.error
        }
        EstadoDaFerramenta.A_CORRER -> {
            texto = stringResource(R.string.ferramenta_a_correr)
            cor = MaterialTheme.colorScheme.primaryContainer
        }
    }
    val temDetalhe = line.entrada.isNotBlank() || line.saida.isNotBlank()
    var aberto by rememberSaveable(line.toolId ?: line.text.take(40)) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (estado == EstadoDaFerramenta.A_CORRER) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (temDetalhe) Modifier.clickable { aberto = !aberto } else Modifier)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.Terminal,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    line.text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                ChipDeEstado(texto, cor, ponto = estado == EstadoDaFerramenta.A_CORRER)
                if (temDetalhe) {
                    Spacer(Modifier.size(6.dp))
                    Icon(
                        if (aberto) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = stringResource(if (aberto) R.string.esconder else R.string.mostrar),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (aberto && temDetalhe) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (line.entrada.isNotBlank()) {
                        Etiqueta(stringResource(R.string.ferramenta_entrada))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainer),
                        ) {
                            Text(
                                line.entrada,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = Mono,
                                modifier = Modifier
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                            )
                        }
                    }
                    if (line.saida.isNotBlank()) {
                        Etiqueta(stringResource(R.string.ferramenta_saida))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainer),
                        ) {
                            Text(
                                line.saida,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = Mono,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .heightIn(max = 220.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * O que o agente pensou, **fechado por omissão**.
 *
 * O ícone (estrela) e o chevron já dizem que aquilo abre e fecha; a frase «Ver o que ele pensou»
 * era ruído ao lado deles (notado no S10+ em 2026-12-17). Fica só o rótulo e o chevron.
 */
@Composable
fun BlocoDePensamento(texto: String) {
    var aberto by rememberSaveable(texto.take(40)) { mutableStateOf(false) }
    // O bloco de raciocínio do desenho: um acordeão num fundo um pouco mais fundo que a superfície
    // (`#101923`), com o rótulo em teal mono e o texto em itálico por baixo de um filete.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FundoDoRaciocinio)
            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { aberto = !aberto }
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                stringResource(R.string.pensamento),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.weight(1f),
            )
            Icon(
                if (aberto) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = stringResource(
                    if (aberto) R.string.pensamento_esconder else R.string.pensamento_ver,
                ),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        if (aberto) {
            HorizontalDivider(
                modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f),
            )
            Text(
                texto,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** O fundo do bloco de raciocínio no desenho (`#101923`): entre a surface e o container-low. */
val FundoDoRaciocinio = Color(0xFF101923)

/**
 * O chip de estado de uma ferramenta, como no desenho: pílula com fundo e contorno da cor a meia
 * transparência, texto em minúsculas e, quando está a correr, um ponto à frente.
 */
@Composable
fun ChipDeEstado(texto: String, cor: Color, ponto: Boolean = false) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(cor.copy(alpha = if (ponto) 0.15f else 0.1f))
            .border(1.dp, cor.copy(alpha = if (ponto) 0.4f else 0.3f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (ponto) Box(Modifier.size(6.dp).clip(CircleShape).background(cor))
        Text(texto.lowercase(), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = cor, maxLines = 1)
    }
}

/**
 * O **modo YOLO**: aprovar automaticamente os pedidos de autorização do motor.
 *
 * Ligar é uma decisão de segurança, por isso não basta o interruptor: o primeiro toque abre uma
 * confirmação que diz o que passa a correr sem pergunta. Desligar é imediato.
 */
@Composable
fun CartaoModoYolo(
    ligado: Boolean,
    onLigar: () -> Unit,
    onDesligar: () -> Unit,
) {
    var confirmar by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.dp,
            if (ligado) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (ligado) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    stringResource(R.string.yolo_titulo),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = ligado,
                    onCheckedChange = { novo -> if (novo) confirmar = true else onDesligar() },
                )
            }
            Text(
                stringResource(R.string.yolo_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (ligado) {
                Text(
                    stringResource(R.string.yolo_ligado),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text(stringResource(R.string.yolo_ligar_titulo)) },
            text = { Text(stringResource(R.string.yolo_ligar_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = false
                    onLigar()
                }) { Text(stringResource(R.string.yolo_ligar_confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }
}

/**
 * Uma linha da lista de conversas, já resolvida para o que o ecrã mostra.
 *
 * A `previa` só existe para a sessão que está aberta — é a única cujo texto a app tem (as outras
 * vivem no motor, e o `session/list` não devolve conteúdo; ver knowledge 97). Para essas, a linha
 * mostra o identificador curto em vez de inventar um resumo.
 */
data class ItemConversa(
    val id: String,
    val titulo: String,
    val previa: String,
    val quando: String,
    val activa: Boolean,
    val falhou: Boolean,
)

/**
 * A busca da lista de conversas: sem distinguir maiúsculas **nem acentos** — «correcao» encontra
 * «correção», que é como se escreve depressa no telefone. A ideia veio dos filtros do desenho
 * (`Todas / Activas / Fechadas`), que não serviam: a app não tem sessões «fechadas» e todas as da
 * lista são do mesmo motor, por isso um filtro que não filtra nada foi trocado por um que serve
 * (`STATUS` §82).
 */
fun conversaCorresponde(c: ItemConversa, termo: String): Boolean {
    val busca = semAcentos(termo.trim())
    return busca.isEmpty() || semAcentos(c.titulo + " " + c.previa).contains(busca)
}

/** Minúsculas e sem marcas de acento (NFD + remoção das marcas). */
fun semAcentos(texto: String): String =
    java.text.Normalizer.normalize(texto.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")

/**
 * A **lista de conversas** — o ecrã da aba «Conversa», como a lista de chats do WhatsApp: uma
 * linha por sessão, o botão «Nova» a pairar em baixo à direita, e o estado vazio quando ainda não
 * há nada. Tocar numa linha entra na conversa (é quem chama que decide o que isso significa).
 *
 * Sem estado próprio: recebe os itens já resolvidos e devolve as acções por lambda (ver knowledge
 * 114 — é o que permite testá-la na JVM, sem aparelho).
 */
@Composable
fun ListaDeConversas(
    conversas: List<ItemConversa>,
    onAbrir: (String) -> Unit,
    onNova: () -> Unit,
    onApagar: (String) -> Unit = {},
) {
    var busca by rememberSaveable { mutableStateOf("") }
    // Os filtros do desenho (Todas / Activas / Fechadas): 0, 1, 2.
    var filtro by rememberSaveable { mutableStateOf(0) }
    val filtradas = remember(conversas, busca, filtro) {
        conversas
            .filter { when (filtro) { 1 -> it.activa; 2 -> !it.activa; else -> true } }
            .filter { busca.isBlank() || conversaCorresponde(it, busca) }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        if (conversas.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    Icons.Filled.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    stringResource(R.string.conversa_vazia_titulo),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(R.string.conversa_vazia_texto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.size(4.dp))
                Button(onClick = onNova) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.conversa_nova_longa))
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // A barra de filtros do desenho: pílulas à esquerda, a contagem em mono à direita.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(R.string.filtro_todas, R.string.filtro_activas, R.string.filtro_fechadas)
                        .forEachIndexed { i, r -> PilulaDeFiltro(stringResource(r), filtro == i) { filtro = i } }
                    Spacer(Modifier.weight(1f))
                    Text(
                        when {
                            busca.isNotBlank() || filtro != 0 ->
                                stringResource(R.string.conversa_contagem_filtro, filtradas.size, conversas.size)
                            conversas.size == 1 -> stringResource(R.string.conversa_contagem_uma)
                            else -> stringResource(R.string.conversa_contagem, conversas.size)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f))
                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    placeholder = { Text(stringResource(R.string.conversa_buscar), style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (busca.isNotEmpty()) {
                            IconButton(onClick = { busca = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.conversa_buscar_limpar), modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    textStyle = MaterialTheme.typography.bodySmall,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        focusedBorderColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(48.dp),
                )
                if (filtradas.isEmpty()) {
                    Text(
                        stringResource(R.string.conversa_sem_resultado, busca),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    items(filtradas, key = { it.id }) { c ->
                        LinhaDeConversa(c, onAbrir, onApagar)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    }
                }
            }
        }

        // Com a lista vazia há o botão centrado logo acima; dois convites para a mesma coisa é
        // ruído (e o FAB fica por cima do texto do estado vazio).
        if (conversas.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = onNova,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.nova_sessao))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.conversa_nova), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Uma linha da lista: iniciais, título, prévia, quando e o estado — com o realce da activa.
 *
 * **Apagar** é um deslize para a esquerda que descobre um fundo vermelho com o caixote: a acção
 * aparece no gesto, não numa legenda. Antes havia um «Toca sem largar numa conversa para a apagar»
 * por cima da lista — texto que só existia para explicar a disposição (e que ninguém lê duas vezes).
 * O toque longo continua a funcionar (é o gesto que já estava na memória de quem usa a app) e os dois
 * caminhos vão dar ao **mesmo** diálogo de confirmação, em `MainActivity`.
 */
@OptIn(ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun LinhaDeConversa(c: ItemConversa, onAbrir: (String) -> Unit, onApagar: (String) -> Unit = {}) {
    val destaque = MaterialTheme.colorScheme.primaryContainer
    val deslizar = androidx.compose.material3.rememberSwipeToDismissBoxState()
    // Volta ao lugar assim que dispara: quem apaga confirma no diálogo, não fica com a linha
    // pendurada à espera. Sem este `reset` a lista ficava com um buraco até ao `recompose`.
    androidx.compose.runtime.LaunchedEffect(deslizar.currentValue) {
        if (deslizar.currentValue != androidx.compose.material3.SwipeToDismissBoxValue.Settled) {
            onApagar(c.id)
            deslizar.reset()
        }
    }
    androidx.compose.material3.SwipeToDismissBox(
        state = deslizar,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.apagar),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onAbrir(c.id) },
                onLongClick = { onApagar(c.id) },
            )
            // **Opaco**, nunca transparente: esta linha é o *conteúdo* do `SwipeToDismissBox` e o
            // fundo vermelho do deslize vive por trás dela. Transparente, a lista inteira ficava
            // vermelha (visto no S10+ a 2026-11-04 — todas as linhas, não só a que se arrastava).
            // (a activa: surface-container-high a 60% sobre a surface, já composto — tem de ser opaco)
            .background(
                if (c.activa) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                    .compositeOver(MaterialTheme.colorScheme.surface)
                else MaterialTheme.colorScheme.surface,
            )
            // A barra de acento da linha activa, como a linha seleccionada do WhatsApp.
            .drawBehind {
                if (c.activa) drawRect(color = destaque, size = Size(3.5.dp.toPx(), size.height))
            }
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // O avatar do desenho: círculo de 40dp com as iniciais em mono; a activa em teal translúcido.
        val corDoAvatar = when {
            c.falhou -> MaterialTheme.colorScheme.error
            c.activa -> destaque
            else -> null
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(corDoAvatar?.copy(alpha = 0.15f) ?: MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    1.dp,
                    corDoAvatar?.copy(alpha = 0.4f) ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                iniciais(c.titulo),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (c.activa) FontWeight.Bold else FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = corDoAvatar ?: MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                c.titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                c.previa,
                style = MaterialTheme.typography.bodySmall,
                color = if (c.activa) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                c.quando,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = Mono,
                color = if (c.activa) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
            )
            when {
                c.falhou -> Chip(stringResource(R.string.sessao_estado_falhou), cor = MaterialTheme.colorScheme.error)
                // «ACTIVA» é um selo cheio (teal com texto escuro), não um contorno.
                c.activa -> Text(
                    stringResource(R.string.sessao_estado_activa).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(destaque)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
    }
}

/** Uma pílula da barra de filtros: cheia (teal) quando escolhida, contornada quando não. */
@Composable
private fun PilulaDeFiltro(texto: String, escolhida: Boolean, onClick: () -> Unit) {
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (escolhida) FontWeight.SemiBold else FontWeight.Medium,
        color = if (escolhida) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (escolhida) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
            .then(
                if (escolhida) Modifier
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), CircleShape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (escolhida) 14.dp else 12.dp, vertical = 4.dp),
    )
}

/**
 * As duas primeiras letras da **primeira palavra** do título, para o avatar da lista — é o que o
 * desenho mostra («corre o comando…» → `CO`). Nunca devolve vazio.
 */
internal fun iniciais(titulo: String): String {
    val primeira = titulo.trim().split(Regex("\\s+")).firstOrNull { it.isNotBlank() } ?: return "?"
    return primeira.take(2).uppercase()
}

/**
 * Uma linha do menu dos Ajustes, como as das **Definições do Android**: 72dp de altura, o ícone
 * dentro de um círculo tonal de 40dp, o título com a linha de apoio por baixo, um chevron fino à
 * direita e o toque em toda a linha (com ripple).
 *
 * Antes era um `TextButton` com um ícone solto e pouco padding: as linhas ficavam finas e
 * encostadas umas às outras, e não se pareciam com nada do sistema — foi o autor que o notou
 * («o design não é igual aos menus do Android, são muito finos»).
 */
@Composable
fun LinhaDeAjuste(
    titulo: String,
    detalhe: String? = null,
    icone: ImageVector? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icone != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                titulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!detalhe.isNullOrBlank()) {
                Spacer(Modifier.size(2.dp))
                // Uma linha, cortada com reticências, como no desenho do Stitch (que se segue à
                // letra desde 2026-12-18). Antes eram duas: as linhas cresciam e o menu deixava de
                // ter o ritmo de 72 dp das Definições do Android.
                Text(
                    detalhe,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.size(8.dp))
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp),
        )
    }
}

/** A separação entre linhas do menu, recuada até onde começa o texto (não passa sob o ícone). */
@Composable
fun DivisoriaDeAjuste(recuo: Dp = 72.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = recuo),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
    )
}

/** Corpo do diálogo das licenças: a lista ou o texto integral da escolhida. */
@Composable
fun LicensesBody(
    licencas: List<Licenca>,
    aberta: Licenca?,
    onAbrir: (Licenca) -> Unit,
) {
    if (aberta == null) {
        LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
            itemsIndexed(licencas) { _, lic ->
                TextButton(onClick = { onAbrir(lic) }) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(lic.nome, fontWeight = FontWeight.SemiBold)
                        Text(
                            lic.licenca,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        return
    }
    Column {
        Text(aberta.nome, fontWeight = FontWeight.SemiBold)
        Text(
            aberta.licenca + " · " + aberta.url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(modifier = Modifier.padding(top = 8.dp).heightIn(max = 420.dp)) {
            item {
                Text(
                    aberta.texto,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = Mono,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Peças do design (Stitch): micro-etiquetas, chips, barras e linhas de tabela. Ficam aqui para o
// Resumo, os Ajustes e a Chave falarem a mesma língua visual — era o que faltava da auditoria de
// 2026-10-14 (o tema estava aplicado, os ecrãs não).

/** Âmbar de aviso do design (`#f59e0b` no Resumo do Stitch) — o Material 3 não tem este papel. */
val Aviso = Color(0xFFF59E0B)

/** Micro-etiqueta em maiúsculas com tracking — o rótulo do design («RESUMO DA APP»). */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier, cor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        texto.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = cor,
        letterSpacing = 1.sp,
    )
}

/** Pill pequeno com contorno subtil — o «ON-DEVICE» / «HTTPS ONLY» do design. */
@Composable
fun Chip(texto: String, cor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 1.sp,
        color = cor,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** Barra fina de progresso, 0..100 (o consumo de contexto do design). */
@Composable
fun BarraDeProgresso(percentagem: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(percentagem.coerceIn(0, 100) / 100f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
        )
    }
}

/** Linha rótulo/valor: rótulo discreto à esquerda, valor em monospace à direita. */
@Composable
fun LinhaValor(rotulo: String, valor: String, cor: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            rotulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            valor,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = Mono,
            color = cor ?: Color.Unspecified,
        )
    }
}

/** Linha de verificação: ✓ / ⚠ / ✕, o texto e (quando há) o valor técnico em monospace. */
@Composable
fun LinhaVerificacao(texto: String, estado: String, valor: String = "") {
    val cor = when (estado) {
        "ok" -> MaterialTheme.colorScheme.primaryContainer
        "aviso" -> Aviso
        else -> MaterialTheme.colorScheme.error
    }
    // Compacta, como a lista do desenho: o ícone pequeno, o texto em mono e o valor à direita.
    val icone = when (estado) {
        "ok" -> Icons.Filled.CheckCircle
        "aviso" -> Icons.Filled.Warning
        else -> Icons.Filled.Cancel
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icone, contentDescription = estado, tint = cor, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (valor.isNotBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                valor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = if (estado == "ok") MaterialTheme.colorScheme.onSurface else cor,
                maxLines = 1,
            )
        }
    }
}


/**
 * O que dizer enquanto o agente trabalha, a partir da ferramenta que está a correr.
 *
 * Deliberadamente **não** é uma lista de palavras bonitas ao acaso: se o agente está a correr um
 * `bash`, dizer «A procurar» seria mentira. O que roda é o que não se sabe — quando não há
 * ferramenta nenhuma a correr, o agente está a pensar, e aí qualquer uma das frases serve. Devolve
 * `null` para uma ferramenta desconhecida, e quem chama cai na frase genérica.
 */
internal fun recursoDaFerramenta(nome: String): Int? {
    val n = nome.lowercase()
    return when {
        n.contains("bash") || n.contains("shell") -> R.string.trabalho_comando
        n.contains("vscreen") -> R.string.trabalho_ecra_virtual
        n.contains("notify") -> R.string.trabalho_notificar
        n.contains("see") -> R.string.trabalho_ver
        n.contains("screenshot") -> R.string.trabalho_ver
        n.contains("tap") -> R.string.trabalho_tocar
        n.contains("type") -> R.string.trabalho_escrever
        n.contains("key") -> R.string.trabalho_tecla
        n.contains("screen") -> R.string.trabalho_ler_ecra
        n.contains("grep") || n.contains("glob") || n.contains("search") || n.contains("find") ->
            R.string.trabalho_procurar
        n.contains("read") || n.contains("write") || n.contains("edit") || n.contains("patch") ->
            R.string.trabalho_ficheiros
        else -> null
    }
}

/**
 * Texto em markdown, para as mensagens do agente.
 *
 * Só o **agente** passa por aqui: o que o dono escreve mostra-se como ele o escreveu (se escrever
 * `**x**` quer mesmo os asteriscos). Os erros também ficam em texto — são mensagens técnicas, não
 * prosa formatada.
 */
@Composable
fun TextoComMarkdown(texto: String, cor: Color = Color.Unspecified) {
    // A análise do markdown faz-se uma vez por texto, não em cada recomposição: ao rolar uma
    // conversa grande, as bolhas que voltam à composição não voltam a partir o texto todo.
    val blocos = remember(texto) { analisarMarkdownEmCache(texto) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocos.forEach { bloco ->
            when (bloco) {
                is Bloco.Paragrafo -> Text(
                    spansParaTexto(bloco.spans),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cor,
                )
                is Bloco.Titulo -> Text(
                    spansParaTexto(bloco.spans),
                    style = when (bloco.nivel) {
                        1 -> MaterialTheme.typography.titleMedium
                        2 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.bodyMedium
                    },
                    fontWeight = FontWeight.SemiBold,
                    color = cor,
                    modifier = Modifier.padding(top = 2.dp),
                )
                is Bloco.ItemDeLista -> Row(
                    modifier = Modifier.padding(start = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        bloco.marcador,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        spansParaTexto(bloco.spans),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cor,
                    )
                }
                is Bloco.Citacao -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // A barra da citação, como no desenho.
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .heightIn(min = 18.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Text(
                        spansParaTexto(bloco.spans),
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                is Bloco.Codigo -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(
                        bloco.linhas.joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        softWrap = false,
                    )
                }
                is Bloco.Tabela -> TabelaDeMarkdown(bloco.linhas, cor)
                Bloco.Separador -> HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

/** Uma tabela do markdown: o cabeçalho a bold, um separador, e as linhas por baixo. */
@Composable
private fun TabelaDeMarkdown(linhas: List<List<String>>, cor: Color) {
    if (linhas.isEmpty()) return
    val analisadas = remember(linhas) { linhas.map { r -> r.map { analisarInline(it) } } }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        linhas.forEachIndexed { i, celulas ->
            if (i == 1) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                celulas.forEachIndexed { j, _ ->
                    Text(
                        spansParaTexto(analisadas[i][j]),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (i == 0) cor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Junta os pedaços de uma linha num texto com a ênfase de cada um (memorizado por pedaços). */
@Composable
private fun spansParaTexto(spans: List<Span>): AnnotatedString {
    val mono = Mono
    return remember(spans) {
        buildAnnotatedString {
            spans.forEach { s ->
                withStyle(
                    SpanStyle(
                        fontWeight = if (s.negrito) FontWeight.Bold else null,
                        fontStyle = if (s.italico) FontStyle.Italic else null,
                        fontFamily = if (s.codigo) mono else null,
                    ),
                ) { append(s.texto) }
            }
        }
    }
}

/**
 * O cartão que instala o motor **no telefone**, sem computador.
 *
 * Aparece quando o motor ainda não está instalado — o caso de quem acabou de instalar a app. Diz o
 * que vai acontecer (quanto pesa, quanto demora) antes de acontecer, e mostra progresso a sério
 * enquanto acontece: são ~540 MB, e um botão que parece pendurado é pior do que não existir.
 */
@Composable
fun CartaoInstalarMotor(
    shizuku: Boolean,
    fracao: Float?,
    passo: String,
    podeInstalar: Boolean,
    onInstalar: () -> Unit,
    onAutorizarShizuku: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    Icons.Filled.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    stringResource(R.string.instalar_titulo),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                stringResource(if (shizuku) R.string.instalar_texto_shizuku else R.string.instalar_texto_root),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (fracao == null) {
                if (shizuku && !podeInstalar) {
                    // Sem autorização do Shizuku não há instalação: ele é quem escreve no destino.
                    Button(onClick = onAutorizarShizuku, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.shizuku_autorizar))
                    }
                }
                Button(
                    onClick = onInstalar,
                    enabled = podeInstalar,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.instalar_botao)) }
                Text(
                    stringResource(R.string.instalar_espaco),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LinearProgressIndicator(
                    progress = { fracao },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "$passo  ·  ${(fracao * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = Mono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.instalar_nao_sair),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * O Magisk **recusou** o root e não volta a perguntar.
 *
 * O diálogo do Magisk tem contagem decrescente: sem toque, o pedido fica negado (`policy=1`) e é
 * guardado. A app mostrava o código de saída do `su` («su saiu com 13: Permission denied») e mais
 * nada — quem escolheu root ficava sem saber que o problema é uma definição do Magisk (READINESS,
 * P0). Este cartão diz onde está o interruptor e leva lá.
 *
 * [onAbrir] é nulo quando não se encontrou a app do Magisk (pacote escondido): nesse caso o texto
 * diz para a abrir à mão, em vez de mostrar um botão que não faz nada.
 */
@Composable
fun AvisoMagiskRecusou(onAbrir: (() -> Unit)?, onTentar: () -> Unit, podeTentar: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.magisk_recusou_titulo),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.error,
            )
            Text(stringResource(R.string.magisk_recusou_texto), style = MaterialTheme.typography.bodySmall)
            if (onAbrir != null) {
                Button(onClick = onAbrir, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.magisk_abrir))
                }
            } else {
                Text(
                    stringResource(R.string.magisk_sem_app),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = onTentar, enabled = podeTentar, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.magisk_tentar))
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Blocos do ecrã do motor (Ajustes → Motor). Cada bloco tem um título, uma frase a dizer o que é,
// e as acções **dentro** dele com uma linha a explicar o que vão fazer — é a linguagem visual que
// faltava ali, onde havia uma fila de botões soltos (`STATUS` §83).

/** Um bloco: título em micro-etiqueta, uma frase de contexto e o conteúdo. */
@Composable
fun Bloco(titulo: String, nota: String? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Etiqueta(titulo)
            if (nota != null) {
                Text(
                    nota,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            conteudo()
        }
    }
}

/**
 * Uma acção: o que faz (e uma frase a explicá-lo) à esquerda, o botão à direita.
 *
 * Assim cada botão tem contexto no sítio onde está — o problema do «Atualizar» e do «Desligar»
 * sozinhos era não se saber o que atualizavam nem o que desligavam.
 */
@Composable
fun Acao(
    rotulo: String,
    nota: String,
    botao: String,
    enabled: Boolean = true,
    destaque: Boolean = false,
    perigo: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(rotulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                nota,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (destaque) {
            Button(onClick = onClick, enabled = enabled) { Text(botao) }
        } else {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                colors = if (perigo) {
                    ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.outlinedButtonColors()
                },
            ) { Text(botao) }
        }
    }
}
