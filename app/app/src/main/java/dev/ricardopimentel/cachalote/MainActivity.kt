package dev.ricardopimentel.cachalote

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        Notificacoes.appEmPrimeiroPlano = true
    }

    override fun onPause() {
        super.onPause()
        Notificacoes.appEmPrimeiroPlano = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Sem isto, o Compose desenha por baixo do teclado e o botão Enviar fica
        // inalcançável com o teclado aberto (apanhado em teste de UI).
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        // A permissão de notificações **não** se pede aqui: era o primeiro diálogo que aparecia a
        // quem instalava a app, antes de ela explicar para que serve, e a capacidade só se liga no
        // passo 6 do assistente (ou em Ajustes → Capacidades). Pede-se lá — ver
        // `MainViewModel.pedirNotificacoes`.
        // Serviço em primeiro plano: sem ele o Android pode matar a app a meio de um turno.
        CachaloteAgentService.start(this)
        setContent { CachaloteApp() }
    }
}

// O tema vive em Tema.kt, gerado do design (tools/design-to-compose.py).

@Composable
fun CachaloteApp() {
    val vm: MainViewModel = viewModel()
    // Resultado do diálogo de permissão do Shizuku (o vm só existe aqui dentro).
    DisposableEffect(Unit) {
        val listener = rikka.shizuku.Shizuku.OnRequestPermissionResultListener { _, grantResult ->
            vm.onShizukuPermissionResult(grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED)
        }
        runCatching { rikka.shizuku.Shizuku.addRequestPermissionResultListener(listener) }
        onDispose { runCatching { rikka.shizuku.Shizuku.removeRequestPermissionResultListener(listener) } }
    }
    CachaloteTema {
        Surface(modifier = Modifier.fillMaxSize()) {
            var tab by rememberSaveable { mutableStateOf(0) }
            LaunchedEffect(Unit) { vm.refreshStatus() }   // sem sondar root: ver MainViewModel

            // Uma conversa aberta ocupa o ecrã todo — **sem barra de abas e sem o cabeçalho da
            // app**, como um chat do WhatsApp: em cima só o voltar, o título e o estado; em baixo
            // só a barra de escrita. Voltar (seta ou gesto do sistema) regressa à lista.
            val emConversa = tab == 0 && vm.conversaAberta && vm.sessionId != null
            if (emConversa) {
                androidx.activity.compose.BackHandler { vm.fecharConversa() }
            }

            Scaffold(
                modifier = Modifier.imePadding(),
                bottomBar = {
                    // Durante o assistente não há barra: há um caminho a seguir, não abas.
                    if (vm.wizardConcluido && !emConversa) BarraDeAbas(tab) { tab = it }
                },
            ) { pad ->
                // A faixa de erro flutua **por cima** do ecrã (ver abaixo), e não como irmão que
                // empurra o conteúdo: enquanto estava à vista, o cabeçalho descia 228 px e todos os
                // alvos de toque se moviam com ele (medido no S10+ em 2026-10-15 — durante a
                // passagem toquei várias vezes no sítio errado por causa disso).
                Box(modifier = Modifier.padding(pad).fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Configuração inicial: o assistente ocupa o ecrã todo enquanto não estiver
                    // feita — e **só ele**. Antes era desenhado por cima do resto, que continuava
                    // composto por baixo: o `LaunchedEffect` da aba corria na mesma e a lista de
                    // conversas ia ao daemon, o que fazia correr o `su` e pedia root a quem acabava
                    // de instalar a app, antes do assistente (medido no S10+ em 2026-10-16: 2
                    // `su: request rejected` no arranque de uma instalação nova).
                    if (!vm.wizardConcluido) {
                        Assistente(vm) { vm.concluirWizard() }
                    } else {
                    if (!emConversa) Header(vm, busy = vm.busy, tab = tab)
                    vm.approval?.let { ap -> ApprovalDialog(vm, ap) }
                    vm.configPicker?.let { opt -> ConfigPickerDialog(vm, opt) }
                    if (vm.mostrarLicencas) LicencasSheet(vm)
                    LaunchedEffect(tab) {
                        // A lista de conversas é o ecrã da aba: recarrega-se sempre que se lá chega
                        // (o motor pode ter sessões novas — de outra app, de outro turno, do boot).
                        if (tab == 0) vm.refreshSessions()
                        if (tab == 1) vm.refreshDoctor()
                        if (tab == 2) vm.refreshCapabilities()
                    }
                    // Pedido de navegação vindo de outra secção (ex.: «Iniciar» do ecrã virtual sem
                    // autorização): muda de aba para os Ajustes, que abrem a secção pedida.
                    LaunchedEffect(vm.pedidoDeSecao) {
                        if (vm.pedidoDeSecao != null) tab = 2
                    }
                    when (tab) {
                        0 -> if (emConversa) ConversaScreen(vm) else ListaDeSessoes(vm)
                        1 -> ResumoScreen(vm)
                        else -> AjustesScreen(vm)
                    }
                    }
                }
                if (vm.error.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A1520)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                vm.error,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFC9D0),
                            )
                            TextButton(onClick = { vm.error = "" }) {
                                Text(stringResource(R.string.fechar), color = Color(0xFFFFC9D0))
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

/**
 * A barra de abas do desenho (design/ecras/ajustes-android.html): 64 dp sobre surface-container-low,
 * filete de cima, e a aba escolhida em teal com um fundo discreto à volta — não a pílula cheia do
 * `NavigationBar` do Material, que destoava do resto.
 */
@Composable
private fun BarraDeAbas(tab: Int, onTab: (Int) -> Unit) {
    val filete = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .drawBehind { drawLine(filete, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
            .navigationBarsPadding()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(
            Triple(Icons.Filled.Terminal, R.string.aba_conversa, 0),
            Triple(Icons.Filled.Analytics, R.string.aba_resumo, 1),
            Triple(Icons.Filled.Tune, R.string.aba_ajustes, 2),
        ).forEach { (icone, rotulo, i) ->
            val escolhida = tab == i
            val cor = if (escolhida) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (escolhida) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.Transparent)
                    .selectable(selected = escolhida, role = androidx.compose.ui.semantics.Role.Tab) { onTab(i) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(rotulo),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (escolhida) FontWeight.Medium else FontWeight.Normal,
                    color = cor,
                )
            }
        }
    }
}

@Composable
private fun Header(vm: MainViewModel, busy: Boolean, tab: Int) {
    // O cabeçalho segue o desenho do Stitch à letra (design/ecras/conversa-lista.html e
    // ajustes-android.html): na lista de conversas o título é a aba («Conversa») com o medidor de
    // contexto; no Resumo e nos Ajustes é a marca, compacta, com o estado do motor numa pílula. Antes
    // era o mesmo bloco grande em todas as abas — comia ~15% do ecrã e repetia-se.
    val estado = FalhasDeLigacao.estadoDoMotor(vm.connected, vm.falhasDeLigacao)
    val corDoEstado = when (estado) {
        FalhasDeLigacao.EstadoDoMotor.LIGADO -> MaterialTheme.colorScheme.primaryContainer
        FalhasDeLigacao.EstadoDoMotor.A_LIGAR -> Aviso
        FalhasDeLigacao.EstadoDoMotor.DESLIGADO -> MaterialTheme.colorScheme.error
    }
    val palavraDoEstado = when (estado) {
        FalhasDeLigacao.EstadoDoMotor.LIGADO -> stringResource(R.string.motor_estado_ligado)
        FalhasDeLigacao.EstadoDoMotor.A_LIGAR -> stringResource(R.string.motor_estado_a_ligar)
        FalhasDeLigacao.EstadoDoMotor.DESLIGADO -> stringResource(R.string.motor_estado_desligado)
    }
    val modo = when (vm.modeKind) {
        DaemonController.Mode.DAEMON -> "root"
        DaemonController.Mode.SHIZUKU -> "Shizuku"
        else -> null
    }
    val linha = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(linha, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            },
    ) {
        if (tab == 0) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // A descrição é o nome da app: o título visível é a aba («Conversa»), e assim o
                    // leitor de ecrã (e os ensaios e2e, que esperam por «Cachalote») sabem onde estão.
                    Icon(
                        Icons.Filled.Memory,
                        contentDescription = stringResource(R.string.app_name),
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.aba_conversa),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    vm.uso?.takeIf { it.limite > 0 }?.let { uso ->
                        EtiquetaDeCabecalho(uso.numeros())
                        Spacer(Modifier.width(6.dp))
                    }
                    if (vm.yoloMode) {
                        ChipDeModo("YOLO", MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                    }
                    modo?.let { ChipDeModo(it) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ponto(corDoEstado, 8)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            append(stringResource(R.string.motor_no_telefone))
                            append(" · ")
                            withStyle(androidx.compose.ui.text.SpanStyle(color = corDoEstado, fontWeight = FontWeight.Medium)) {
                                append(palavraDoEstado)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    if (busy) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                }
                // Medidor de contexto do desenho: 2 dp, de ponta a ponta.
                vm.uso?.takeIf { it.limite > 0 }?.let { uso ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((uso.percentagem / 100f).coerceIn(0.01f, 1f))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    // A marca do design (cachalote facetado): o mesmo vector de design/logo/marca.svg.
                    Icon(
                        painter = painterResource(R.drawable.ic_marca),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.width(24.dp).height(12.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    maxLines = 1,
                )
                Spacer(Modifier.width(8.dp))
                EtiquetaDeCabecalho("on-device", MaterialTheme.colorScheme.primaryContainer)
                // A pílula do estado: «● motor ligado». Enquanto a app trabalha, o ponto dá lugar a
                // um indicador do mesmo tamanho — fora da pílula empurrava o chip do modo para «R».
                // A pílula ocupa o espaço que sobra e encolhe (reticências) antes dos chips: em
                // inglês «DSH engine connected» não cabia e o chip ROOT ficava reduzido a «R».
                Box(Modifier.weight(1f).padding(start = 8.dp), contentAlignment = Alignment.CenterEnd) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (busy) CircularProgressIndicator(
                            modifier = Modifier.size(8.dp),
                            strokeWidth = 1.5.dp,
                            color = corDoEstado,
                        ) else Ponto(corDoEstado, 8)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.motor_curto, palavraDoEstado),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (vm.yoloMode) {
                    Spacer(Modifier.width(6.dp))
                    ChipDeModo("YOLO", MaterialTheme.colorScheme.error, redondo = true)
                }
                modo?.let {
                    Spacer(Modifier.width(6.dp))
                    ChipDeModo(it, redondo = true)
                }
            }
        }
    }
}

/** O mostrador monospace do cabeçalho («6 290 / 1 000 000 · 1%», «ON-DEVICE»). */
@Composable
private fun EtiquetaDeCabecalho(texto: String, cor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = cor,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** O chip do modo de execução («ROOT»): teal, a meio-tom, com contorno teal suave. */
@Composable
private fun ChipDeModo(texto: String, cor: Color = MaterialTheme.colorScheme.primaryContainer, redondo: Boolean = false) {
    val forma = if (redondo) CircleShape else RoundedCornerShape(4.dp)
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = cor,
        maxLines = 1,
        modifier = Modifier
            .clip(forma)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, cor.copy(alpha = 0.4f), forma)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/**
 * O motor pede autorização antes de uma operação sensível (ACP `session/request_permission`).
 * As opções vêm do motor (permitir uma vez / sempre / recusar); mostramo-las tal como vêm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApprovalDialog(vm: MainViewModel, ap: PendingApproval) {
    // O pedido de autorização é um painel que sobe de baixo, como no design. O conteúdo vive no
    // `UiParts.PainelDeAutorizacao` (sem estado próprio, e por isso testável na JVM); aqui fica só
    // a folha e a ligação ao modelo. Antes era um AlertDialog com um botão por opção, que decidia
    // no toque — sem se ver o que se estava a escolher.
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // O painel é uma decisão de segurança: o teclado não pode ficar por cima dele (e no Android 16
    // a transição do `ModalBottomSheet` com o IME aberto deixava a conversa sem redesenhar). Fecha-se
    // o teclado ao nascer o pedido.
    val teclado = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    LaunchedEffect(ap.requestId) { teclado?.hide() }

    ModalBottomSheet(onDismissRequest = { vm.answerApproval(null) }, sheetState = sheet) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
        ) {
            PainelDeAutorizacao(
                requestId = ap.requestId,
                titulo = ap.title,
                detalhe = ap.detail,
                opcoes = ap.options,
                rodape = stringResource(
                    R.string.autorizacao_rodape,
                    android.os.Process.myPid(),
                    vm.modeKind.name.lowercase(),
                ),
                onDecidir = { vm.answerApproval(it) },
            )
        }
    }
}

/**
 * Escolha de uma opção da sessão (modelo, esforço de raciocínio) — as escolhas vêm do motor.
 *
 * Era um `AlertDialog` de Material puro: o único ecrã sem desenho (STATUS §69.6). Passou a ser o
 * mesmo painel que sobe de baixo que a autorização usa — título, a escolha **actual** em mono, as
 * opções com um visto na escolhida e o toque a decidir. É o mesmo gesto em toda a app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfigPickerDialog(vm: MainViewModel, opt: ConfigOption) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = { vm.configPicker = null }, sheetState = sheet) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(opt.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.escolha_actual, opt.currentLabel),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = Mono,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                itemsIndexed(opt.choices) { _, ch ->
                    val selected = ch.value == opt.currentValue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { vm.chooseOption(opt.id, ch.value) }
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            if (selected) "\u2713" else "",
                            color = MaterialTheme.colorScheme.primaryContainer,
                            fontFamily = Mono,
                            modifier = Modifier.width(18.dp),
                        )
                        Text(
                            ch.label,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Unspecified,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = { vm.configPicker = null }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.fechar))
            }
        }
    }
}

/** A lista de conversas do motor (a segunda aba) — extraída para o ecrã principal a poder compor. */
@Composable
private fun ListaDeSessoes(vm: MainViewModel) {
    var aApagar by remember { mutableStateOf<String?>(null) }
    val previaDesconhecida = stringResource(R.string.sessao_curta)
    val ultima = vm.transcript.lastOrNull { it.role != "system" }
    val items = vm.sessions.map { s ->
        val activa = s.id == vm.sessionId
        ItemConversa(
            id = s.id,
            titulo = s.title,
            previa = when {
                // A conversa aberta tem o texto à mão (e é o mais fresco).
                activa && ultima != null -> ultima.text.replace(Regex("\\s+"), " ").trim().take(90)
                // As outras: a última mensagem que o daemon leu do ficheiro da sessão.
                s.previa.isNotBlank() -> s.previa.take(90)
                // Sem metadados (modo embutido) não se inventa uma prévia.
                else -> previaDesconhecida.format(s.id.take(8))
            },
            quando = quandoCurto(s.updatedAt),
            activa = activa,
            falhou = activa && vm.transcript.lastOrNull()?.role == "error",
        )
    }
    ListaDeConversas(
        conversas = items,
        onAbrir = { vm.resumeSession(it) },
        onNova = { vm.newSession() },
        onApagar = { aApagar = it },
    )

    // Apagar é sem volta: pergunta-se primeiro, com o título da conversa à vista — para não se
    // apagar a errada (o toque longo é fácil de disparar sem querer).
    aApagar?.let { id ->
        val titulo = items.firstOrNull { it.id == id }?.titulo ?: id.take(8)
        AlertDialog(
            onDismissRequest = { aApagar = null },
            title = { Text(stringResource(R.string.apagar_conversa)) },
            text = { Text(stringResource(R.string.apagar_conversa_texto, titulo)) },
            confirmButton = {
                TextButton(onClick = {
                    aApagar = null
                    vm.apagarSessao(id)
                }) { Text(stringResource(R.string.apagar)) }
            },
            dismissButton = {
                TextButton(onClick = { aApagar = null }) { Text(stringResource(R.string.cancelar)) }
            },
        )
    }
}

/**
 * Quando, no formato curto do design («14/10 21:14»). O motor dá o instante em UTC; converte-se
 * para a hora do telefone — mostrar a hora de Greenwich num telefone português era um erro de uma
 * hora que ninguém percebia de onde vinha.
 */
private fun quandoCurto(iso: String): String = runCatching {
    val t = java.time.OffsetDateTime.parse(iso).atZoneSameInstant(java.time.ZoneId.systemDefault())
    "%02d/%02d %02d:%02d".format(t.dayOfMonth, t.monthValue, t.hour, t.minute)
}.getOrElse { iso.replace("T", " ").take(16) }

/** Uma entrada do menu dos Ajustes: rótulos (recursos), ícone e a secção que abre. */
internal class EntradaDeAjuste(
    val titulo: Int,
    val detalhe: Int?,
    val icone: androidx.compose.ui.graphics.vector.ImageVector,
    val destino: String,
)

internal val ENTRADAS_DE_AJUSTE = listOf(
    EntradaDeAjuste(R.string.motor, R.string.motor_detalhe, Icons.Filled.Memory, "motor"),
    EntradaDeAjuste(R.string.chave_provedor, R.string.chave_detalhe, Icons.Filled.Key, "provedor"),
    EntradaDeAjuste(R.string.capacidades_titulo, null, Icons.Filled.Tune, "capacidades"),
    EntradaDeAjuste(R.string.acessibilidade, R.string.acessibilidade_detalhe, Icons.Filled.Accessibility, "acessibilidade"),
    EntradaDeAjuste(R.string.areas_bash, R.string.areas_detalhe, Icons.Filled.Terminal, "areas"),
    EntradaDeAjuste(R.string.aprovacoes, R.string.aprovacoes_detalhe, Icons.Filled.Security, "aprovacoes"),
    EntradaDeAjuste(R.string.mcp_titulo, R.string.mcp_detalhe, Icons.Filled.Hub, "mcp"),
    EntradaDeAjuste(R.string.vscreen_titulo, R.string.vscreen_detalhe, Icons.Filled.PhoneAndroid, "vscreen"),
    EntradaDeAjuste(R.string.backup_e_licencas, null, Icons.Filled.Backup, "backup"),
)

/**
 * O que o agente pode fazer no telefone: interruptores por capacidade e o registo do
 * que ele já pediu. É a barreira de segurança do projecto (ver D10 no plano) — no
 * Android não há sandbox a travar o agente, por isso quem decide é o utilizador.
 */
@Composable
private fun AjustesScreen(vm: MainViewModel) {
    var secao by rememberSaveable { mutableStateOf("menu") }

    // Outra secção pode pedir para abrir uma concreta (o ecrã virtual manda para «Capacidades»
    // quando lhe falta uma autorização). Consome-se uma vez.
    LaunchedEffect(vm.pedidoDeSecao) {
        vm.pedidoDeSecao?.let {
            secao = it
            vm.pedidoDeSecao = null
        }
    }

    // O «voltar» do sistema não pode fechar a app a partir de uma secção: volta ao menu.
    // (Sem isto, o BACK numa secção terminava a Activity — medido no S10+ em 2026-10-14.)
    if (secao != "menu") {
        androidx.activity.compose.BackHandler { secao = "menu" }
    }

    // O menu é uma lista, com a forma do desenho: título de página, um grupo de linhas altas
    // (72dp, ícone em círculo tonal, título + detalhe, chevron e separador recuado) — como as
    // Definições do Android, e não as linhas finas que aqui estavam.
    if (secao == "menu") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.ajustes_titulo),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(R.string.ajustes_modulos, ENTRADAS_DE_AJUSTE.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
            ) {
                Column {
                    ENTRADAS_DE_AJUSTE.forEachIndexed { i, e ->
                        LinhaDeAjuste(
                            titulo = stringResource(e.titulo),
                            detalhe = e.detalhe?.let { stringResource(it) },
                            icone = e.icone,
                        ) { secao = e.destino }
                        // Sem separador depois da última: o cartão já fecha a lista.
                        if (i < ENTRADAS_DE_AJUSTE.lastIndex) DivisoriaDeAjuste()
                    }
                }
            }

            // Repetir o assistente fica fora do grupo, destacado (como no design).
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            ) {
                LinhaDeAjuste(
                    titulo = stringResource(R.string.wizard_repetir),
                    detalhe = stringResource(R.string.ajustes_repetir_detalhe),
                    icone = Icons.Filled.RestartAlt,
                ) { vm.repetirWizard() }
            }

            // O aviso de perigo, em cartão próprio (o «PERIGO» do design).
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.12f)
                        .compositeOver(MaterialTheme.colorScheme.surface),
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Etiqueta(stringResource(R.string.perigo), Modifier.weight(1f), cor = MaterialTheme.colorScheme.error)
                    }
                    Text(
                        stringResource(R.string.aviso_root),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        return
    }

    // Secção aberta: ecrã próprio. Cabeçalho fixo com o «voltar» e **um só** contentor com
    // scroll — as secções já não trazem o seu por dentro. Era isso que rebentava a app com
    // «Vertically scrollable component was measured with an infinity maximum height
    // constraints» (reproduzido no S10+ em 2026-10-14, ao abrir «Motor» e «Chave do provedor»;
    // as duas secções tinham `fillMaxSize().verticalScroll()` dentro do scroll dos Ajustes).
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // O «voltar» como na conversa: seta e título em Space Grotesk.
            IconButton(onClick = { secao = "menu" }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.ajustes_titulo),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                tituloDaSecao(secao),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (secao) {
                "motor" -> {
                    StatusScreen(vm)
                    // O Magisk recusou o root: o cartão diz onde se autoriza e leva lá. Antes
                    // disto, só aparecia «su saiu com 13: Permission denied» (READINESS, P0).
                    if (vm.rootNegado && vm.modeKind == DaemonController.Mode.DAEMON) {
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        AvisoMagiskRecusou(
                            onAbrir = if (RootShell.magiskInstalado(ctx)) {
                                { RootShell.abrirMagisk(ctx) }
                            } else {
                                null
                            },
                            onTentar = { vm.refreshStatus(consultarSistema = true) },
                            podeTentar = !vm.busy,
                        )
                    }
                    // Estes dois só fazem sentido no modo embutido (é o Node e o kernel da APK).
                    // Ficavam sempre à vista, no fim de uma lista que parecia não acabar — o autor
                    // notou-o: «tens uma lista enorme, nunca acaba» (`STATUS` §83).
                    if (vm.modeKind == DaemonController.Mode.EMBEDDED) {
                        CartaoTesteExecucao(vm)
                        CartaoKernelDownload(vm)
                    }
                }
                "provedor" -> KeyScreen(vm)
                "capacidades" -> {
                    CartaoCapacidades(vm)
                    CartaoRegisto(vm)
                }
                "acessibilidade" -> CartaoAcessibilidade()
                "areas" -> CartaoAreasBash(vm)
                "aprovacoes" -> CartaoModoYolo(
                    ligado = vm.yoloMode,
                    onLigar = { vm.definirYoloMode(true) },
                    onDesligar = { vm.definirYoloMode(false) },
                )
                "mcp" -> CartaoMcp(vm)
                "vscreen" -> CartaoVscreen(vm)
                "backup" -> {
                    CartaoBackup(vm)
                    CartaoLicencas(vm)
                }
            }
        }
    }
}

/** Título da secção aberta, para o cabeçalho. */
@Composable
private fun tituloDaSecao(secao: String): String = stringResource(
    when (secao) {
        "motor" -> R.string.motor
        "provedor" -> R.string.chave_provedor
        "capacidades" -> R.string.capacidades_titulo
        "acessibilidade" -> R.string.acessibilidade
        "areas" -> R.string.areas_bash
        "aprovacoes" -> R.string.aprovacoes
        "mcp" -> R.string.mcp_titulo
        "vscreen" -> R.string.vscreen_titulo
        else -> R.string.backup_e_licencas
    },
)

@Composable
private fun CartaoAcessibilidade() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val accessibilityOn = CachaloteAccessibilityService.isEnabled()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (accessibilityOn) stringResource(R.string.acessibilidade_servico_ligado)
                else stringResource(R.string.acessibilidade_servico_desligado),
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = {
                runCatching {
                    ctx.startActivity(
                        android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }) { Text(stringResource(R.string.abrir_acessibilidade)) }
        }
    }
}

/** Testa se o Node embutido na APK corre a partir da biblioteca nativa. */
@Composable
private fun CartaoTesteExecucao(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.testar_execucao), fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.testar_execucao_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(vm.embedTest, fontFamily = Mono, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { vm.testEmbeddedNode() }, enabled = !vm.busy) { Text(stringResource(R.string.testar_execucao)) }
        }
    }
}

/** Onde o modo embutido vai buscar o kernel (por download, em vez de dentro da APK). */
@Composable
private fun CartaoKernelDownload(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.kernel_titulo), fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.kernel_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = vm.kernelUrlText,
                onValueChange = { vm.kernelUrlText = it },
                placeholder = { Text(stringResource(R.string.placeholder_url)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
            )
            OutlinedButton(onClick = { vm.saveKernelUrl() }, enabled = !vm.busy) { Text(stringResource(R.string.gravar_url)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoCapacidades(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current as android.app.Activity
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.capacidades_explicacao),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = {
                    vm.capabilityNames.forEach { vm.setCapability(it, true) }
                    vm.pedirNotificacoes(ctx)   // a capacidade de notificar precisa da permissão
                }) {
                    Text(stringResource(R.string.autorizar_todas))
                }
                OutlinedButton(onClick = { vm.capabilityNames.forEach { vm.setCapability(it, false) } }) {
                    Text(stringResource(R.string.negar_todas))
                }
            }
            Spacer(Modifier.height(4.dp))
            CapabilityToggles(
                nomes = vm.capabilityNames,
                autorizadas = vm.capabilityToggles,
                onToggle = { cap, ligado -> vm.setCapability(cap, ligado) },
                onPrecisaNotificacoes = { vm.pedirNotificacoes(ctx) },
            )
        }
    }
}

@Composable
private fun CartaoRegisto(vm: MainViewModel) {
    // Sem isto o registo só se actualizava ao mudar de aba: abrir a secção logo a seguir a uma
    // acção mostrava «ainda não houve pedidos» com a acção já gravada (visto no S10+ em 2026-10-15).
    LaunchedEffect(Unit) { vm.refreshCapabilities() }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.registo), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.clearAudit() }) { Text(stringResource(R.string.limpar)) }
            }
            if (vm.audit.isEmpty()) {
                Text(stringResource(R.string.sem_pedidos), style = MaterialTheme.typography.bodySmall)
            } else {
                vm.audit.take(25).forEach { line ->
                    Text(
                        line,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        modifier = Modifier.padding(vertical = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoAreasBash(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.areas_bash_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = vm.allowedRootsText,
                onValueChange = { vm.allowedRootsText = it },
                placeholder = { Text(stringResource(R.string.placeholder_areas)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { vm.saveAllowedRoots() }, enabled = !vm.busy) { Text(stringResource(R.string.gravar_reiniciar)) }
                if (vm.allowedRootsSaved.isNotBlank()) {
                    Text(vm.allowedRootsSaved, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoMcp(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.mcp_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // O exemplo é uma linha de JSON com 159 caracteres (190 em português) e **sem um
            // único espaço**: num Text normal o motor de texto parte-o a meio dos identificadores
            // e o cartão cresce para 8–10 linhas estreitas (visto no S10+ em 2026-10-15). Aqui
            // fica em mono e rola na horizontal, que é como se lê um comando.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    stringResource(R.string.mcp_exemplo),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = Mono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    softWrap = false,
                )
            }
            Text(
                stringResource(R.string.mcp_aviso),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = vm.mcpJsonText,
                onValueChange = { vm.mcpJsonText = it },
                placeholder = { Text(stringResource(R.string.placeholder_mcp)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 6,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = { vm.saveMcpServers() }, enabled = !vm.busy) { Text(stringResource(R.string.gravar_mcp)) }
                if (vm.mcpSaved.isNotBlank()) {
                    Text(vm.mcpSaved, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * O ecrã virtual, como o desenho o pede ([`design/ecras/ecra-virtual.png`]): o monitor com a
 * moldura, o estado da pré-visualização, a resolução e a frequência, a linha técnica em
 * monospace e a latência **medida**; os quatro controlos em grelha; o cartão do isolamento; e o
 * registo em monospace com os comandos com que o agente põe apps lá dentro.
 *
 * É a última peça da comparação ecrã a ecrã do design do Stitch (ver STATUS §61–§66).
 */
@Composable
private fun CartaoVscreen(vm: MainViewModel) {
    val clipboard = LocalClipboardManager.current
    var copiado by remember { mutableStateOf(false) }
    val id = vm.vscreenDisplayId
    // Antes do primeiro `Iniciar` não há display nenhum: os comandos mostram o marcador, para
    // ninguém os copiar com um `--display 0` (que é o ecrã físico, não o virtual).
    val idTexto = if (id > 0) id.toString() else "<id>"
    // Os três comandos do desenho, com o display que existe **neste** telefone. O pacote da
    // calculadora era `com.android.calculator2` fixo — que não existe em muitos aparelhos (o
    // LineageOS deste usa outro). Descobre-se o que está instalado e, se não houver nenhum, o
    // comando fica com um marcador em vez de apontar para uma app que não existe.
    val pacoteCalculadora = remember {
        listOf(
            "com.android.calculator2",
            "com.google.android.calculator",
            "org.lineageos.calculator",
            "com.android.calculator",
        ).firstOrNull { p ->
            runCatching {
                vm.getApplication<android.app.Application>()
                    .packageManager.getPackageInfo(p, 0)
            }.isSuccess
        }
    }
    val comandos = listOf(
        if (pacoteCalculadora != null) {
            "am start --display $idTexto -n $pacoteCalculadora/.Calculator"
        } else {
            "am start --display $idTexto -n <pacote>/<activity>"
        },
        "input -d $idTexto tap 105 838",
        "input -d $idTexto keyevent KEYCODE_BACK",
    )

    // Ao vivo: um fotograma a cada 1,5 s enquanto o interruptor estiver ligado e o ecrã virtual
    // existir. É o que deixa o dono *ver* o agente a trabalhar.
    if (vm.vscreenAoVivo && vm.vscreenRunning) {
        LaunchedEffect(vm.vscreenRunning, vm.vscreenAoVivo) {
            while (true) {
                vm.vscreenRefresh(silencioso = true)
                kotlinx.coroutines.delay(1500)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.size(6.dp))
            Etiqueta(stringResource(R.string.vscreen_etiqueta))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.vscreen_titulo_longo),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            ChipComPonto(
                texto = stringResource(
                    R.string.vscreen_display_id,
                    if (vm.vscreenRunning) id.toString() else "\u2014",
                ),
                cor = if (vm.vscreenRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // ---- o monitor ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (textoChip, corChip) = when {
                        vm.vscreenRunning && vm.vscreenAoVivo ->
                            stringResource(R.string.ao_vivo) to MaterialTheme.colorScheme.primary
                        vm.vscreenRunning ->
                            stringResource(R.string.vscreen_em_pausa) to MaterialTheme.colorScheme.onSurfaceVariant
                        else ->
                            stringResource(R.string.vscreen_parado) to MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    ChipComPonto(textoChip, corChip)
                    Spacer(Modifier.size(10.dp))
                    Text(
                        if (vm.vscreenLargura > 0) "${vm.vscreenLargura}\u00D7${vm.vscreenAltura} @ ${vm.vscreenHz} Hz" else "\u2014",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Filled.Cast,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Etiqueta(stringResource(R.string.vscreen_render))
                }

                // A moldura: o fotograma vive aqui dentro, com o contorno do desenho.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = vm.vscreenBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = stringResource(R.string.fotograma_desc),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Text(
                            if (vm.vscreenRunning) stringResource(R.string.vscreen_sem_fotograma, id)
                            else stringResource(R.string.vscreen_sem_ecra),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 44.dp),
                        )
                    }
                }

                // Frase de ajuda (prosa), não telemetria: fonte de texto. O resto desta linha
                // técnica — resolução, KB, latência — fica em mono, que é o que o design manda.
                Text(
                    stringResource(
                        R.string.vscreen_rodape,
                        idTexto,
                        if (vm.vscreenLargura > 0) "${vm.vscreenLargura}\u00D7${vm.vscreenAltura}" else "\u2014",
                        vm.vscreenKb,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ponto(if (vm.vscreenRunning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.size(6.dp))
                    Text(
                        stringResource(R.string.vscreen_latencia, vm.vscreenLatenciaMs),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Sem a autorização da capacidade, o «Iniciar» só dava um erro e o utilizador tinha de
        // descobrir sozinho onde se autoriza. Aqui diz-se e leva-se lá.
        val vscreenAutorizado = vm.capabilityToggles["vscreen_start"] == true
        if (!vscreenAutorizado) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.vscreen_falta_autorizacao),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { vm.pedirSecao("capacidades") }) {
                        Text(stringResource(R.string.vscreen_abrir_capacidades))
                    }
                }
            }
        }

        VscreenControls(
            rodando = vm.vscreenRunning,
            aoVivo = vm.vscreenAoVivo,
            enabled = !vm.busy,
            onStart = { vm.vscreenStart() },
            onRefresh = { vm.vscreenRefresh() },
            onStop = { vm.vscreenStop() },
            onAoVivo = { vm.vscreenAoVivo = it },
        )

        // ---- porque é que isto é seguro (o cartão do desenho) ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    Text(
                        stringResource(R.string.vscreen_isolamento_titulo),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    stringResource(R.string.vscreen_texto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("\u2713", color = MaterialTheme.colorScheme.primaryContainer)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.vscreen_isolamento_nota), style = MaterialTheme.typography.bodySmall)
                }
                Chip(stringResource(R.string.vscreen_isolamento_chip))
            }
        }

        // ---- o registo: os comandos, como no desenho ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Ponto(MaterialTheme.colorScheme.error, 8)
                    Spacer(Modifier.size(5.dp))
                    Ponto(MaterialTheme.colorScheme.onSurfaceVariant, 8)
                    Spacer(Modifier.size(5.dp))
                    Ponto(MaterialTheme.colorScheme.primaryContainer, 8)
                    Spacer(Modifier.size(12.dp))
                    Text(
                        "$ cachalote-agent --display-target=$idTexto",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(comandos.joinToString("\n")))
                            copiado = true
                        },
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.vscreen_copiar),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    comandos.forEachIndexed { i, cmd ->
                        Row {
                            Text(
                                "${i + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = Mono,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.width(18.dp),
                            )
                            Text(
                                cmd,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = Mono,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (copiado) {
                        Text(
                            stringResource(R.string.vscreen_copiado),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        )
                    }
                    Spacer(Modifier.size(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("\u2713", color = MaterialTheme.colorScheme.primaryContainer)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            stringResource(R.string.vscreen_registo_nota),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** O ponto de estado (verde a correr, apagado parado) — está em meia dúzia de sítios do design. */
@Composable
private fun Ponto(cor: Color, tamanho: Int = 7) {
    Box(modifier = Modifier.size(tamanho.dp).clip(CircleShape).background(cor))
}

/** Pill com um ponto à esquerda: o «AO VIVO» e o `display_id=2` do desenho. */
@Composable
private fun ChipComPonto(texto: String, cor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Ponto(cor, 6)
        Spacer(Modifier.size(6.dp))
        Text(
            texto.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp,
            color = cor,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoBackup(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.backup_titulo), fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.backup_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val exportar = rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
            ) { uri -> if (uri != null) vm.exportarDefinicoes(uri) }
            val importar = rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
            ) { uri -> if (uri != null) vm.importarDefinicoes(uri) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { exportar.launch(Backup.nomeFicheiro()) },
                    enabled = !vm.busy,
                ) { Text(stringResource(R.string.backup_exportar)) }
                OutlinedButton(
                    onClick = { importar.launch(arrayOf("application/json", "*/*")) },
                    enabled = !vm.busy,
                ) { Text(stringResource(R.string.backup_importar)) }
            }
            if (vm.backupAviso.isNotBlank()) {
                Text(vm.backupAviso, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun CartaoLicencas(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.licencas_titulo), fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.licencas_texto),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = { vm.carregarLicencas() }, enabled = !vm.busy) {
                Text(stringResource(R.string.ver_licencas))
            }
        }
    }
}

/**
 * Primeiros passos: mostra o que falta para o agente funcionar, item a item, com o botão
 * que resolve cada um. Desaparece quando está tudo pronto.
 */
@Composable
private fun OnboardingCard(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val accessibility = vm.accessibilityOn
    val allowed = vm.capabilityToggles.count { it.value }
    // Os rótulos vinham todos escritos à mão em português, dentro do código: com a app em inglês
    // este cartão — o primeiro que um utilizador vê — ficava em português (visto no S10+ em
    // 2026-10-15). Passaram a recursos.
    val sKernel = stringResource(R.string.passos_kernel_extraido)
    val sAutomatico = stringResource(R.string.passos_automatico)
    val sMotorEmbutido = stringResource(R.string.passos_motor_embutido)
    val sVerificar = stringResource(R.string.passos_verificar)
    val sChave = stringResource(R.string.passos_chave_provedor)
    val sNaAbaChave = stringResource(R.string.passos_no_separador_chave)
    val sA11y = stringResource(R.string.passos_acessibilidade_ligada)
    val sAbrirA11y = stringResource(R.string.passos_abrir_acessibilidade)
    val sCapacidades = stringResource(R.string.passos_capacidades_autorizadas)
    val sNaAbaPoderes = stringResource(R.string.passos_no_separador_poderes)
    val sDaemon = stringResource(R.string.passos_daemon_instalado)
    val sLigarDaemon = stringResource(R.string.passos_ligar_daemon)
    val sRoot = stringResource(R.string.passos_root_concedido)
    // O rótulo do botão segue o modo: «Obter token (root)» num telefone sem root manda o
    // utilizador correr `su` sem lhe dizer nada (é a mesma incoerência que o Resumo já corrigiu).
    val sObterToken = stringResource(
        if (vm.modeKind == DaemonController.Mode.SHIZUKU) R.string.passos_obter_token_shizuku
        else R.string.passos_obter_token,
    )
    val sToken = stringResource(R.string.passos_token_canal)
    val abrirA11y: Pair<String, () -> Unit> = sAbrirA11y to {
        runCatching {
            ctx.startActivity(
                android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        Unit
    }
    val checks = if (vm.embeddedMode) listOf(
        Triple(sKernel, vm.daemonInstalled != null && vm.embeddedInfo.contains("extraído"), sAutomatico to {}),
        Triple(sMotorEmbutido, vm.embeddedInfo.contains("a correr") || vm.embeddedInfo.contains("extraído"), sVerificar to {}),
        Triple(sChave, vm.keyPresent, sNaAbaChave to {}),
        Triple(sA11y, accessibility, abrirA11y),
        Triple(sCapacidades, allowed > 0, sNaAbaPoderes to {}),
    ) else if (vm.modeKind == DaemonController.Mode.SHIZUKU) listOf(
        // Sem root neste modo: a linha do root não se mostra (mostrava ✗ para sempre e o botão
        // «Obter token (root)» corria `su` a quem escolheu Shizuku).
        Triple(sDaemon, vm.daemonInstalled == true, sLigarDaemon to { vm.startDaemon() }),
        Triple(sToken, vm.tokenOk, sObterToken to { vm.obtainToken() }),
        Triple(sChave, vm.keyPresent, sNaAbaChave to {}),
        Triple(sA11y, accessibility, abrirA11y),
        Triple(sCapacidades, allowed > 0, sNaAbaPoderes to {}),
    ) else listOf(
        Triple(sDaemon, vm.daemonInstalled == true, sLigarDaemon to { vm.startDaemon() }),
        Triple(sRoot, vm.rootOk == true, sObterToken to { vm.obtainToken() }),
        Triple(sToken, vm.tokenOk, sObterToken to { vm.obtainToken() }),
        Triple(sChave, vm.keyPresent, sNaAbaChave to {}),
        Triple(sA11y, accessibility, abrirA11y),
        Triple(sCapacidades, allowed > 0, sNaAbaPoderes to {}),
    )
    val missing = checks.count { !it.second }
    if (missing == 0) return
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2A44)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.primeiros_passos, missing), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.refreshStatus(consultarSistema = true); vm.refreshCapabilities() }, enabled = !vm.busy) { Text(stringResource(R.string.verificar)) }
            }
            checks.forEach { (label, done, action) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (done) "✓" else "•", modifier = Modifier.width(20.dp))
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                    )
                    if (!done && action.first.isNotBlank() && !action.first.startsWith("(")) {
                        TextButton(onClick = action.second, enabled = !vm.busy) { Text(action.first) }
                    } else if (!done) {
                        Text(action.first, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/**
 * O ecrã do motor (`Ajustes → Motor`), em **blocos**.
 *
 * Antes era um cartão de texto, um cartão de «acesso» e depois uma fila de botões soltos
 * («Atualizar», «Ligar daemon», «Obter token (root)», «Reiniciar motor», «Desligar», «Modo completo»,
 * «Parar tudo»). O autor disse-o sem rodeios: «não faço ideia o que fazem». Agora cada bloco tem um
 * título, uma frase a dizer o que é, e as acções **dentro** dele, cada uma com uma linha a explicar
 * o que vai acontecer — e só aparece o que faz sentido no modo em que a app está (`STATUS` §83).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusScreen(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // Relê o estado **ao entrar**: o painel guarda o que a última consulta disse, e um «Autorizar
    // no Shizuku» que já foi autorizado (ou um «daemon instalado ✗» depois de uma instalação) ficavam
    // no ecrã até alguém carregar em «Verificar» (visto no S10+ em 2026-10-21).
    LaunchedEffect(vm.modeKind) {
        vm.refreshStatus(consultarSistema = true)
        // O interruptor «arrancar com o telefone» lê o service.d do Magisk (precisa de root).
        if (vm.modeKind == DaemonController.Mode.DAEMON) vm.refreshArranqueBoot()
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OnboardingCard(vm)
        BlocoMotor(vm)
        BlocoModo(vm, ctx)
        if (vm.modeKind == DaemonController.Mode.DAEMON) BlocoArranque(vm)
        BlocoInterfaceWeb(vm, ctx)
        BlocoTecnico(vm)
        BlocoPararTudo(vm)
    }
}

/**
 * «O motor»: o estado e as três coisas que se fazem com ele — ligar/desligar, reiniciar e atualizar
 * o que se lê no ecrã. Cada uma com a frase do que faz.
 */
@Composable
private fun BlocoMotor(vm: MainViewModel) {
    val embutido = vm.modeKind == DaemonController.Mode.EMBEDDED
    Bloco(
        titulo = stringResource(R.string.bloco_motor),
        nota = if (embutido) stringResource(R.string.bloco_motor_nota_embutido) else stringResource(R.string.bloco_motor_nota),
    ) {
        Chip(
            if (vm.connected) stringResource(R.string.estado_ligado) else stringResource(R.string.estado_desligado),
            cor = if (vm.connected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (embutido) {
            Acao(
                rotulo = stringResource(R.string.reiniciar_motor),
                nota = stringResource(R.string.nota_reiniciar_embutido),
                botao = stringResource(R.string.reiniciar_motor),
                enabled = !vm.busy,
                destaque = true,
            ) { vm.restartEngine() }
        } else {
            if (vm.connected) {
                Acao(
                    rotulo = stringResource(R.string.acao_desligar_motor),
                    nota = stringResource(R.string.nota_desligar_motor),
                    botao = stringResource(R.string.servico_desligar),
                    enabled = !vm.busy,
                    perigo = true,
                ) { vm.stopDaemon() }
            } else {
                Acao(
                    rotulo = stringResource(R.string.acao_ligar_motor),
                    nota = stringResource(R.string.ligar_daemon_nota),
                    botao = stringResource(R.string.servico_ligar),
                    enabled = !vm.busy,
                    destaque = true,
                ) { vm.startDaemon() }
            }
            Acao(
                rotulo = stringResource(R.string.acao_reiniciar_motor),
                nota = stringResource(R.string.nota_reiniciar),
                botao = stringResource(R.string.reiniciar_motor),
                enabled = !vm.busy,
            ) { vm.restartEngine() }
        }
        // O serviço da app (a notificação e a ligação em segundo plano). Tem estado próprio e é
        // outra coisa que o motor: chama-se pelo nome, não «Desligar» solto.
        Acao(
            rotulo = if (CachaloteAgentService.running) {
                stringResource(R.string.servico_titulo_ligado)
            } else {
                stringResource(R.string.servico_titulo_desligado)
            },
            nota = stringResource(R.string.nota_servico),
            botao = if (CachaloteAgentService.running) stringResource(R.string.servico_desligar) else stringResource(R.string.servico_ligar),
            enabled = !vm.busy,
        ) {
            val ctx2 = vm.getApplication<android.app.Application>()
            if (CachaloteAgentService.running) CachaloteAgentService.stop(ctx2) else CachaloteAgentService.start(ctx2)
        }
        // O token só se oferece quando falta: é a password entre a app e o motor, e quando já está
        // guardado o botão era só um sítio onde se podia carregar sem querer.
        if (vm.tokenOk != true && !embutido) {
            Acao(
                rotulo = stringResource(R.string.token_titulo),
                nota = stringResource(R.string.obter_token_nota),
                botao = stringResource(if (vm.modeKind == DaemonController.Mode.SHIZUKU) R.string.obter_token_shizuku else R.string.obter_token),
                enabled = !vm.busy,
            ) { vm.obtainToken() }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(
                    R.string.linha_de_acesso,
                    stringResource(
                        R.string.root_rotulo,
                        when (vm.rootOk) {
                            true -> stringResource(R.string.root_concedido)
                            false -> stringResource(R.string.root_negado)
                            null -> stringResource(R.string.root_desconhecido)
                        },
                    ),
                    stringResource(R.string.token_rotulo, vm.tokenState),
                ),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = Mono,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { vm.refreshStatus(consultarSistema = true) }, enabled = !vm.busy) {
                Text(stringResource(R.string.acao_atualizar_estado))
            }
        }
    }
}

/**
 * «Modo do motor»: as três formas de correr, cada uma com uma frase que diz o que muda. O modo
 * instalado/activo ganha o contorno e o resto fica clicável — antes eram três `FilterChip` sem
 * explicação nenhuma ao lado.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlocoModo(vm: MainViewModel, ctx: android.content.Context) {
    Bloco(
        titulo = stringResource(R.string.bloco_modo),
        nota = stringResource(R.string.bloco_modo_nota),
    ) {
        listOf(
            Triple(DaemonController.Mode.DAEMON, "root", R.string.modo_root_curto),
            Triple(DaemonController.Mode.SHIZUKU, "Shizuku", R.string.modo_shizuku_curto),
            Triple(DaemonController.Mode.EMBEDDED, stringResource(R.string.modo_embutido_curto_nome), R.string.modo_embutido_curto),
        ).forEach { (kind, etiqueta, nota) ->
            LinhaDeModo(
                etiqueta = etiqueta,
                nota = stringResource(nota),
                activo = vm.modeKind == kind,
                enabled = !vm.busy,
            ) { vm.switchMode(kind) }
        }
        // **As conversas são por motor** e é aqui, no sítio onde se troca de modo, que se diz
        // onde ficam as deste (ROADMAP G6): sem isto a troca parecia perder o histórico.
        Text(
            stringResource(R.string.conversas_deste_modo, vm.workspacePath),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = Mono,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Sem motor instalado, o cartão que o instala — a app já leva tudo o que precisa.
        if (vm.daemonInstalled != true && vm.modeKind != DaemonController.Mode.EMBEDDED) {
            CartaoInstalarMotor(
                shizuku = vm.modeKind == DaemonController.Mode.SHIZUKU,
                fracao = vm.instalacaoFracao,
                passo = vm.instalacaoPasso,
                podeInstalar = !vm.busy && (vm.modeKind != DaemonController.Mode.SHIZUKU || !vm.precisoPermissaoShizuku),
                onInstalar = { vm.instalarMotor(ctx as android.app.Activity) },
                onAutorizarShizuku = { vm.requestShizukuPermission(ctx as android.app.Activity) },
            )
        }
        if (vm.modeKind == DaemonController.Mode.SHIZUKU) {
            // Pede a permissão assim que se sabe que falta, sem o utilizador ter de descobrir o
            // botão (o diálogo do Shizuku precisa de uma Activity). Guarda-se que já se pediu numa
            // chave que **não** é a `precisoPermissaoShizuku`: essa fica a verdadeira enquanto a
            // permissão faltar, para o aviso se poder desenhar.
            var jaPedimos by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(vm.precisoPermissaoShizuku) {
                if (vm.precisoPermissaoShizuku && !jaPedimos) {
                    jaPedimos = true
                    vm.requestShizukuPermission(ctx as android.app.Activity)
                }
            }
            if (vm.precisoPermissaoShizuku) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Etiqueta(stringResource(R.string.shizuku_falta), cor = MaterialTheme.colorScheme.error)
                        Text(stringResource(R.string.shizuku_falta_texto), style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = { vm.requestShizukuPermission(ctx as android.app.Activity) },
                            enabled = !vm.busy,
                        ) { Text(stringResource(R.string.shizuku_autorizar)) }
                        Passos(
                            titulo = stringResource(R.string.shizuku_como_titulo),
                            itens = listOf(
                                stringResource(R.string.shizuku_como_1),
                                stringResource(R.string.shizuku_como_2),
                                stringResource(R.string.shizuku_como_3),
                            ),
                        )
                    }
                }
            }
        }
        if (vm.modeKind == DaemonController.Mode.EMBEDDED) {
            if (vm.embeddedInfo.isNotBlank()) {
                Text(
                    vm.embeddedInfo,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = Mono,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Uma linha escolhível do bloco «Modo do motor»: nome, uma frase, e o indicador à esquerda. */
@Composable
private fun LinhaDeModo(etiqueta: String, nota: String, activo: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val cor = if (activo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (activo) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // O «rádio» desenhado: um círculo com o ponto dentro quando é o escolhido.
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(50))
                .border(1.5.dp, cor, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            if (activo) {
                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(cor))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(etiqueta, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = cor)
            Text(nota, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** «Arrancar com o telefone»: o interruptor e a frase do que ele faz no próximo arranque. */
@Composable
private fun BlocoArranque(vm: MainViewModel) {
    if (vm.arranqueBoot == null) return
    Bloco(
        titulo = stringResource(R.string.arranque_boot),
        nota = stringResource(R.string.arranque_boot_texto_novo),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (vm.arranqueBoot == true) stringResource(R.string.arranque_ligado_estado)
                else stringResource(R.string.arranque_desligado_estado),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = vm.arranqueBoot == true,
                enabled = !vm.busy && vm.arranqueBootAInda == false,
                onCheckedChange = { vm.definirArranqueBoot(it) },
            )
        }
    }
}

/** «Interface web»: o motor do perfil web (a interface completa do DSH) dentro da app. */
@Composable
private fun BlocoInterfaceWeb(vm: MainViewModel, ctx: android.content.Context) {
    Bloco(
        titulo = stringResource(R.string.bloco_web),
        nota = stringResource(R.string.bloco_web_nota),
    ) {
        Acao(
            rotulo = stringResource(R.string.acao_abrir_web),
            nota = stringResource(R.string.nota_abrir_web),
            botao = stringResource(R.string.acao_abrir),
            enabled = !vm.busy,
            destaque = true,
        ) {
            vm.busy = true
            ctx.startActivity(android.content.Intent(ctx, WebModeActivity::class.java))
        }
    }
}

/** Os detalhes técnicos (JSON do daemon, diagnóstico interno) — fechados, como já estavam. */
@Composable
private fun BlocoTecnico(vm: MainViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        var tecnicos by rememberSaveable { mutableStateOf(false) }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { tecnicos = !tecnicos },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.detalhes_tecnicos),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    if (tecnicos) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (tecnicos) {
                Text(
                    stringResource(
                        R.string.diagnostico,
                        android.os.Process.myPid(),
                        vm.accessibilityOn.toString(),
                        vm.a11yTicks,
                        CachaloteAccessibilityService.isEnabled().toString(),
                    ),
                    fontFamily = Mono,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    stringResource(R.string.motor_rotulo, vm.agentInfo.ifBlank { stringResource(R.string.handshake_pendente) }),
                    fontFamily = Mono,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    vm.daemonInfo,
                    fontFamily = Mono,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/**
 * «Parar tudo» no fim e com o contorno de perigo: é a saída de emergência de quem sente o telefone
 * quente e não sabe o que está a correr. A frase diz exactamente o que pára.
 */
@Composable
private fun BlocoPararTudo(vm: MainViewModel) {
    var confirmarParar by remember { mutableStateOf(false) }
    if (confirmarParar) {
        AlertDialog(
            onDismissRequest = { confirmarParar = false },
            title = { Text(stringResource(R.string.parar_tudo_confirmar)) },
            text = { Text(stringResource(R.string.parar_tudo_confirmar_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmarParar = false
                    vm.pararTudo()
                }) { Text(stringResource(R.string.parar_tudo)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarParar = false }) { Text(stringResource(R.string.cancelar)) }
            },
        )
    }
    Bloco(
        titulo = stringResource(R.string.parar_tudo),
        nota = stringResource(R.string.parar_tudo_explicacao),
    ) {
        OutlinedButton(
            onClick = { confirmarParar = true },
            enabled = !vm.busy,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) { Text(stringResource(R.string.parar_tudo)) }
    }
}

/** Uma mensagem da conversa: bolha do utilizador, cartão do agente, cartão de erro. */
@Composable
private fun CartaoDeMensagem(line: ChatLine) {
    // Como no desenho (design/ecras/conversa-sessao.html): o que o dono escreve é uma bolha
    // encostada à direita; o agente escreve **sem bolha**, a toda a largura, como texto corrido; o
    // erro é um cartão discreto com contorno vermelho. Antes era tudo cartões com rótulo
    // («AGENTE», «TU») — o ecrã ficava apertado e a conversa não se lia como conversa.
    when (line.role) {
        "user" -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                line.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .wrapContentWidth(Alignment.End)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(BolhaDoDono)
                    .border(
                        1.dp,
                        ContornoDaBolha,
                        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        "error" -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                Icons.Filled.ErrorOutline,
                contentDescription = stringResource(R.string.etiqueta_erro),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Text(line.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        // O agente escreve em markdown: passa pelo renderizador.
        else -> Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            TextoComMarkdown(line.text)
        }
    }
}

/** A bolha do dono no desenho (`#1e2835`, contorno `#2e3b4b` a 80%). */
private val BolhaDoDono = Color(0xFF1E2835)
private val ContornoDaBolha = Color(0xCC2E3B4B)

/** Aviso do sistema no meio da conversa — a pílula centrada do desenho («sessão 33c12f8c criada»). */
@Composable
private fun AvisoDoSistema(texto: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            // Cantos de 12 dp e não um círculo: numa linha parece a pílula do desenho, e um aviso
            // comprido (o comando de uma autorização) não fica numa cápsula deformada.
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Ponto(MaterialTheme.colorScheme.outline, 6)
            Text(
                texto,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KeyScreen(vm: MainViewModel) {
    var value by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    // Sem scroll próprio: quem rola é o contentor da secção (ver AjustesScreen).
    // A forma segue o ecrã «Chave de API» do Stitch: etiqueta + título, cartão da chave com o
    // chip «HTTPS ONLY», botão principal a toda a largura e o cartão de privacidade.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Etiqueta(stringResource(R.string.chave_sistema))
        Text(
            stringResource(R.string.chave_acesso),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // O título saiu: a secção («Chave do provedor») e o cabeçalho da página
                    // («Acesso ao provedor») já o dizem. Fica o chip do HTTPS.
                    Chip(stringResource(R.string.chave_https))
                }
                Text(
                    stringResource(R.string.chave_explicacao),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.trim() },
                    label = { Text("DEEPSEEK_API_KEY") },
                    placeholder = { Text("sk-…") },
                    singleLine = true,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {}),
                    supportingText = { Text(stringResource(R.string.chave_segredo)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (vm.keyPresent) stringResource(R.string.chave_presente, vm.keyLength, vm.keyUpdatedAt)
                        else stringResource(R.string.chave_ausente),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { visible = !visible }) {
                        Text(stringResource(if (visible) R.string.esconder else R.string.mostrar))
                    }
                }
            }
        }

        // O botão principal é o que interessa neste ecrã: largura toda, como no design.
        Button(
            onClick = { vm.saveKey(value); value = "" },
            enabled = !vm.busy && value.length >= 8,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.guardar_no_daemon)) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { vm.refreshKeyStatus() },
                enabled = !vm.busy,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.verificar_estado)) }
            OutlinedButton(
                onClick = { vm.removeKey() },
                enabled = !vm.busy,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.remover_chave)) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Etiqueta(stringResource(R.string.chave_privacidade), Modifier.weight(1f))
                    Chip(stringResource(R.string.chave_auditavel))
                }
                Text(
                    stringResource(R.string.chave_privacidade_texto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinhaValor(stringResource(R.string.chave_posix), "0600 (-rw-------)")
                LinhaValor(stringResource(R.string.chave_telemetria), stringResource(R.string.chave_zero))
                LinhaValor(stringResource(R.string.chave_armazenamento), stringResource(R.string.chave_efemero))
            }
        }
    }
}

/**
 * A **conversa aberta**, a ocupar o ecrã todo. É o ecrã a que se chega tocando numa linha da lista
 * e — como num chat do WhatsApp — **não tem barra de abas nem o cabeçalho da app**: em cima só o
 * voltar, o título e o estado; em baixo só a barra de escrita.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ConversaScreen(vm: MainViewModel) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val ctx = androidx.compose.ui.platform.LocalContext.current

    // As ferramentas e os pensamentos seguidos formam uma actividade só: uma conversa com 54
    // passos deixava 54 cartões «bash concluída» seguidos. O grupo fecha essa parede num cartão
    // e abre na lista completa; cada ferramenta abre depois os seus detalhes.
    val linhasConversa = vm.transcript.toList()
    val itensConversa = remember(linhasConversa) { agruparAtividade(linhasConversa) }
    // Os grupos abertos vivem aqui e não dentro do cabeçalho: os filhos de um grupo aberto são
    // itens próprios do `LazyColumn`, para centenas de ferramentas não serem compostas de uma vez.
    val expandidos = remember(vm.sessionId) { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(itensConversa) {
        itensConversa.forEach { item ->
            if (item is ItemDoTranscript.Atividade && item.bloco.temActiva && expandidos[item.bloco.id] == null) {
                expandidos[item.bloco.id] = true
            }
        }
    }
    val entradas = achatarConversa(itensConversa) { bloco -> expandidos[bloco.id] ?: bloco.temActiva }

    // Levar a vista ao fim: o último item do transcript — ou o «A trabalhar…», que é o item
    // seguinte enquanto o turno corre. Sem contar com ele, o indicador nascia sempre abaixo da
    // área visível e não se via nada (visto no S10+ em 2026-10-15).
    LaunchedEffect(vm.transcript.size, vm.busy) {
        val alvo = if (vm.busy) entradas.size else entradas.size - 1
        if (alvo >= 0) listState.animateScrollToItem(alvo)
    }

    // Cronómetro do turno: só conta enquanto o agente trabalha (a linha «em direto» do design).
    var inicio by remember { mutableStateOf(0L) }
    var agora by remember { mutableStateOf(0L) }
    LaunchedEffect(vm.busy) {
        if (vm.busy) {
            inicio = System.currentTimeMillis()
            agora = inicio
            while (true) {
                kotlinx.coroutines.delay(1000)
                agora = System.currentTimeMillis()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CabecalhoDaConversa(vm)
        LinhaDeTelemetria(vm, if (vm.busy) ((agora - inicio) / 1000).coerceAtLeast(0) else 0)

        // O modelo e o esforço saíram daqui: vivem no menu de overflow do cabeçalho, como o
        // design pedia. Dois chips por cima da conversa custavam ~100 dp de altura em todas as
        // sessões — e o autor notou-o («usa muito height de espaço, e não está bonito»). O modelo
        // continua à vista na linha técnica do cabeçalho, que já o mostrava.
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                entradas,
                key = { it.chave },
                contentType = { entrada ->
                    when (entrada) {
                        is EntradaDaLista.CabecalhoDeAtividade -> "cabecalho"
                        is EntradaDaLista.FilhoDeAtividade -> "filho-${entrada.line.role}"
                        is EntradaDaLista.Simples -> "linha-${entrada.line.role}"
                    }
                },
            ) { entrada ->
                when (entrada) {
                    is EntradaDaLista.CabecalhoDeAtividade -> CabecalhoDeAtividade(
                        entrada.bloco,
                        entrada.aberto,
                        onToggle = { expandidos[entrada.bloco.id] = !entrada.aberto },
                    )
                    is EntradaDaLista.FilhoDeAtividade -> Box(
                        modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
                    ) {
                        when (entrada.line.role) {
                            "tool" -> CartaoFerramenta(entrada.line)
                            "thought" -> BlocoDePensamento(entrada.line.text)
                        }
                    }
                    is EntradaDaLista.Simples -> {
                        val i = entrada.indice
                        val line = entrada.line
                        when (line.role) {
                            // Uma ferramenta ou um pensamento só aparecem isolados quando não há
                            // ferramenta nenhuma à volta (ver `agruparAtividade`).
                            "tool" -> CartaoFerramenta(line)
                            // O erro mais recente traz o «Tentar novamente» do design: repete o
                            // último prompt do utilizador (é o que se quer depois de um turno que
                            // falhou).
                            "error" -> {
                                CartaoDeMensagem(line)
                                val ultimo = vm.transcript.lastOrNull { it.role == "user" }?.text
                                if (i == vm.transcript.lastIndex && !vm.busy && !ultimo.isNullOrBlank()) {
                                    // O «Tentar novamente» do desenho: texto sublinhado, não botão.
                                    Text(
                                        stringResource(R.string.tentar_novamente),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .clickable { vm.send(ultimo) }
                                            .padding(4.dp),
                                    )
                                }
                            }
                            "thought" -> BlocoDePensamento(line.text)
                            "system" -> AvisoDoSistema(line.text)
                            else -> CartaoDeMensagem(line)
                        }
                    }
                }
            }
            // «A trabalhar…» no fundo da conversa, enquanto o agente tem um turno a correr: é o
            // que diz que a app não morreu, e a frase segue o que ele está mesmo a fazer.
            if (vm.busy) {
                item { EstadoDeTrabalho(vm) }
            }
            item { Spacer(Modifier.height(4.dp)) }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f))
        // Imagem anexada pelo utilizador: fica à espera do próximo prompt (o motor já aceita
        // blocos `image` — é o mesmo caminho que o `android_see` usa para mostrar o ecrã).
        vm.pendingImage?.let { img ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.imagem_anexo, img.name, img.kb),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = Mono,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { vm.clearImage() }) { Text(stringResource(R.string.remover)) }
            }
        }
        // Fila de tarefas: a tira do design, e **só quando há algo para mostrar** — com tarefas na
        // fila, ou enquanto se escreve (que é exactamente quando «Juntar à fila» faz falta). Com a
        // fila vazia e o campo vazio não aparece nada: é espaço que volta para a conversa.
        if (vm.tarefas.isNotEmpty() || input.isNotBlank()) {
            FilaCard(
                tarefas = vm.tarefas,
                aCorrer = vm.filaACorrer,
                enabled = !vm.busy,
                onJuntar = {
                    vm.juntarATexto(input)
                    input = ""
                },
                onCorrer = { vm.correrFila() },
                onParar = { vm.pararFila() },
                onRemover = { vm.removerDaFila(it) },
                onLimpar = { vm.limparConcluidas() },
            )
        }
        // A acessibilidade caiu (o Android desliga o serviço quando a app é forçada a parar): a
        // faixa fica **ao lado do campo de escrita**, onde o utilizador está — o único botão para
        // a religar estava em Ajustes → Acessibilidade, três toques longe do erro (READINESS, P1).
        if (vm.a11yAviso) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.faixa_acessibilidade),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = {
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }) { Text(stringResource(R.string.acessibilidade_ligar)) }
                IconButton(
                    onClick = { vm.dispensarAvisoAcessibilidade() },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.dispensar_aviso),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        BarraDeInput(vm, input) { input = it }
    }
}

/**
 * O cabeçalho da conversa aberta: voltar, o título da sessão, a linha técnica em monospace
 * («root · deepseek-v4-flash · contexto …») e o botão que fecha a sessão. A barra de abas não
 * aparece aqui — é isso que faz a conversa parecer um chat do WhatsApp.
 */
@Composable
private fun CabecalhoDaConversa(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val modo = when (vm.modeKind) {
        DaemonController.Mode.DAEMON -> "root"
        DaemonController.Mode.SHIZUKU -> "Shizuku"
        else -> "on-device"
    }
    var menuAberto by remember { mutableStateOf(false) }
    val modelo = Modelo.curto(vm.configOptions.firstOrNull { it.id == "model" }?.currentLabel)
    // O cabeçalho do desenho: 64 dp, voltar, título em Space Grotesk e, por baixo, uma linha mono
    // pequena com «● ROOT · modelo · ctx …».
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { vm.fecharConversa() }) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.voltar_conversas),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                vm.sessionTitles[vm.sessionId]
                    ?: stringResource(R.string.sessao_curta, vm.sessionId?.take(8) ?: stringResource(R.string.nenhuma)),
                style = MaterialTheme.typography.headlineSmall,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Segunda linha: o «quem responde», em pedaços que se leem de relance — nunca uma frase
            // corrida. Antes era `root · deepseek-official: DeepSeek-V4-Flash · contexto: 8 772 /
            // 1 000 000 · 1%`, que enchia a linha e acabava em «co…»; e o contexto voltava a
            // aparecer na linha de telemetria, logo abaixo (duas vezes o mesmo número).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            ) {
                Ponto(if (vm.connected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.error, 6)
                Spacer(Modifier.width(6.dp))
                val cinza = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                val teal = MaterialTheme.colorScheme.primaryContainer
                val vermelho = MaterialTheme.colorScheme.error
                Text(
                    androidx.compose.ui.text.buildAnnotatedString {
                        // Também aqui: o modo YOLO não pode deixar de estar à vista.
                        if (vm.yoloMode) {
                            withStyle(androidx.compose.ui.text.SpanStyle(color = vermelho, fontWeight = FontWeight.SemiBold)) { append("YOLO") }
                            append(" · ")
                        }
                        withStyle(androidx.compose.ui.text.SpanStyle(color = teal, fontWeight = FontWeight.SemiBold)) { append(modo.uppercase()) }
                        if (modelo.isNotBlank()) append(" · $modelo")
                        vm.uso?.takeIf { it.limite > 0 }?.let { append(" · ctx ${it.numeros()}") }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = cinza,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (vm.reconnecting) {
            Text(
                stringResource(R.string.a_reconectar),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Menu de overflow, como o design o pede: o modelo e o esforço vivem aqui, e não em chips
        // por cima da conversa (que comiam ~100 dp e empurravam o transcript para baixo), e o
        // «fechar a sessão» passou a ter **nome** em vez de ser um ícone de power que ninguém sabia
        // o que fazia.
        Box {
            IconButton(onClick = { menuAberto = true }) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.menu_conversa),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                vm.configOptions.forEach { opt ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(opt.name)
                                Text(
                                    opt.currentLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = Mono,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        onClick = {
                            menuAberto = false
                            vm.configPicker = opt
                        },
                    )
                }
                if (vm.configOptions.isNotEmpty()) HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.fechar_sessao_menu)) },
                    enabled = !vm.busy,
                    leadingIcon = {
                        Icon(
                            Icons.Filled.PowerSettingsNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = {
                        menuAberto = false
                        vm.sessionId?.let { vm.closeSession(it) }
                    },
                )
            }
        }
    }
}

/**
 * A linha «em direto» do design: enquanto o agente trabalha, mostra há quanto tempo, quantas
 * ferramentas já chamou e o consumo de contexto. Sem turno a correr e sem números do motor, não
 * ocupa espaço nenhum.
 */
/**
 * «A pensar…», «A correr um comando…» — o estado do agente, no fundo da conversa.
 *
 * A frase vem da ferramenta que está a correr ([`recursoDaFerramenta`]); só quando não há nenhuma
 * — o agente está a pensar — é que as palavras rodam entre si. Rodar palavras ao acaso enquanto
 * ele corre um comando seria bonito e falso.
 */
@Composable
private fun EstadoDeTrabalho(vm: MainViewModel) {
    val ferramenta = vm.transcript.lastOrNull { it.role == "tool" && !it.done }?.text
    val especifica = ferramenta?.let { recursoDaFerramenta(it) }
    val genericas = listOf(
        R.string.trabalho_pensar,
        R.string.trabalho_raciocinar,
        R.string.trabalho_preparar,
        R.string.trabalho_responder,
    )
    var volta by remember { mutableStateOf(0) }
    LaunchedEffect(especifica) {
        volta = 0
        // Só roda quando não há nada de concreto para dizer.
        if (especifica == null) {
            while (true) {
                kotlinx.coroutines.delay(2_600)
                volta++
            }
        }
    }
    val frase = if (especifica != null) {
        stringResource(especifica)
    } else {
        stringResource(genericas[volta % genericas.size])
    }
    // Os pontinhos, a mudar ao ritmo de sempre.
    var pontos by remember { mutableStateOf(1) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(420)
            pontos = pontos % 3 + 1
        }
    }
    // O ponto pulsa de leve: dá movimento sem chamar mais atenção do que a resposta que vai chegar.
    val pulso = rememberInfiniteTransition(label = "trabalho")
    val alfa by pulso.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alfa",
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .alpha(alfa)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        )
        Text(
            frase + ".".repeat(pontos),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LinhaDeTelemetria(vm: MainViewModel, segundos: Long) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val ultimo = vm.ultimoTurno
    val ferramentas = vm.transcript.count { it.role == "tool" }
    // O **contexto** saiu daqui: passou a ser um medidor no cabeçalho (barra + percentagem). Nesta
    // linha ele aparecia duas vezes seguidas do mesmo número, e era metade do texto que se via
    // antes da conversa começar.
    if (!vm.busy && ultimo == null && ferramentas == 0) return

    val aCorrer = vm.transcript.count { it.role == "tool" && !it.done }
    val partes = ArrayList<String>(3)
    // As ferramentas só entram **enquanto correm**: acabado o turno, o rótulo do turno já diz os
    // passos, e «2 ferramentas · turno 3 · 1 passo» punha um número da sessão ao lado de números do
    // turno — dois âmbitos na mesma linha.
    if (ferramentas > 0 && (vm.busy || aCorrer > 0)) {
        partes.add(
            if (aCorrer > 0) stringResource(R.string.telemetria_ferramentas, ferramentas, aCorrer)
            else stringResource(R.string.telemetria_ferramentas_paradas, ferramentas),
        )
    }
    if (vm.busy) partes.add(stringResource(R.string.telemetria_tempo, segundos))
    // Depois de o turno acabar, os números do **turno que acabou** (passos, duração): o motor
    // não os manda pelo protocolo, vêm do registo da sessão (ver Turno e STATUS §82).
    else ultimo?.let { partes.add(it.rotulo(ctx)) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (vm.busy) Chip(stringResource(R.string.em_direto), cor = MaterialTheme.colorScheme.primaryContainer)
        Text(
            partes.joinToString("  ·  "),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = Mono,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            // Uma linha, sempre: o que não couber desvanece no fim em vez de empurrar a conversa
            // para baixo e partir o «·» a meio de um número (era o que se via a 360 dp).
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * A barra de escrita: **um** campo largo com os ícones por dentro (anexar à esquerda, ditar à
 * direita) e o botão de enviar redondo ao lado — como no design. Antes disto eram dois botões de
 * texto encostados a uma caixa pequena, e era a parte mais feia do ecrã.
 */
@Composable
private fun BarraDeInput(vm: MainViewModel, input: String, onInput: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // Uma leitura por composição do ecrã: `isRecognitionAvailable` consulta o PackageManager.
    val temReconhecedor = remember { android.speech.SpeechRecognizer.isRecognitionAvailable(ctx) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.attachImage(uri)
    }
    // Voz: usa o reconhecedor do sistema (`RecognizerIntent`), que é quem pede o microfone — a app
    // não precisa de permissão nenhuma para isto. O texto reconhecido entra no campo, onde pode ser
    // corrigido antes de enviar: ditar e enviar à cegueira é pior do que ditar e ver.
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()?.trim()
        when {
            result.resultCode == Activity.RESULT_OK && !spoken.isNullOrBlank() ->
                onInput(if (input.isBlank()) spoken else "$input $spoken")
            result.resultCode == Activity.RESULT_OK -> vm.error = ctx.getString(R.string.voz_nao_percebi)
            // Cancelado pelo utilizador: não é erro.
        }
    }
    fun enviar() {
        if (input.isNotBlank() || vm.pendingImage != null) {
            onInput("")
            vm.send(input)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // A cápsula do desenho: surface-container-low com contorno container-high, ícones dentro.
        Surface(
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { picker.launch("image/*") }, enabled = !vm.busy) {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = stringResource(R.string.anexar),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextField(
                    value = input,
                    onValueChange = onInput,
                    placeholder = {
                        Text(
                            stringResource(R.string.escreve_tarefa),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { enviar() }),
                )
                // O microfone só aparece se o telefone **tem** reconhecedor de voz. Sem isto, o
                // botão existia sempre e o toque dava «não há reconhecedor de voz neste dispositivo»
                // — um erro que o utilizador não pode resolver (visto no S10+ em 2026-10-21).
                if (temReconhecedor) {
                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, ctx.getString(R.string.voz_prompt))
                            }
                            runCatching { voice.launch(intent) }
                                .onFailure { vm.error = ctx.getString(R.string.voz_sem_reconhecedor) }
                        },
                        enabled = !vm.busy,
                    ) {
                        Icon(
                            Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.ditar_texto),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        // O botão de enviar do desenho: círculo teal de 48 dp com a seta para cima. Sem texto para
        // enviar fica o mesmo teal, só mais apagado — o cinzento do Material parecia avariado.
        if (vm.busy) {
            FilledIconButton(
                onClick = { vm.cancelTurn() },
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) { Icon(Icons.Filled.Stop, contentDescription = stringResource(R.string.parar)) }
        } else {
            FilledIconButton(
                onClick = { enviar() },
                enabled = input.isNotBlank() || vm.pendingImage != null,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                ),
            ) { Icon(Icons.Filled.ArrowUpward, contentDescription = stringResource(R.string.enviar)) }
        }
    }
}

/**
 * As licenças de terceiros, num painel que sobe de baixo (como o seletor de modelo e a autorização
 * — é o mesmo gesto em toda a app).
 *
 * Era um `AlertDialog` com uma lista e um texto corrido lá dentro: cabia pouco e não se podia fazer
 * nada com o texto. O Apache-2.0 pede a licença junto do binário, por isso agora há **copiar** e
 * **abrir a página** de origem — e o texto lê-se em ecrã quase inteiro (`STATUS` §82).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LicencasSheet(vm: MainViewModel) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { vm.mostrarLicencas = false; vm.licencaAberta = null },
        sheetState = sheet,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val aberta = vm.licencaAberta
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (aberta == null) stringResource(R.string.licencas_titulo) else aberta.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (aberta != null) {
                    TextButton(onClick = {
                        val clip = ctx.getSystemService(android.content.ClipboardManager::class.java)
                        clip?.setPrimaryClip(android.content.ClipData.newPlainText(aberta.nome, aberta.texto))
                        android.widget.Toast.makeText(
                            ctx,
                            ctx.getString(R.string.licenca_copiada),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }) { Text(stringResource(R.string.licenca_copiar)) }
                    if (aberta.url.isNotBlank()) {
                        TextButton(onClick = {
                            runCatching {
                                ctx.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(aberta.url),
                                    ),
                                )
                            }
                        }) { Text(stringResource(R.string.licenca_abrir)) }
                    }
                }
            }
            LicensesBody(
                licencas = vm.licencas,
                aberta = aberta,
                onAbrir = { vm.licencaAberta = it },
            )
            TextButton(onClick = {
                if (aberta != null) {
                    vm.licencaAberta = null
                } else {
                    vm.mostrarLicencas = false
                    vm.licencaAberta = null
                }
            }) {
                Text(stringResource(if (aberta != null) R.string.voltar else R.string.fechar))
            }
        }
    }
}
