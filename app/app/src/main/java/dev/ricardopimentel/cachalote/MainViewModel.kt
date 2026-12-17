package dev.ricardopimentel.cachalote

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/** Pedido de aprovação vindo do motor (ACP `session/request_permission`). */
data class PendingApproval(
    val requestId: Int,
    val title: String,
    val detail: String,
    val options: List<Pair<String, String>>, // optionId -> nome visível
)

/** Uma opção de autorização tal como o motor a mandou (o `kind` é o que diz se permite ou recusa). */
data class OpcaoDePermissao(
    val id: String,
    val kind: String,
    val nome: String,
)

/**
 * Qual das opções do motor é que o modo YOLO escolhe. Prefere `allow_once` (não muda regras
 * persistentes no motor), depois `allow_always`; nunca escolhe uma recusa. Sem nenhuma opção de
 * permitir devolve `null`, e o pedido volta a aparecer no painel normal.
 */
fun idParaAutorizarAutomaticamente(opcoes: List<OpcaoDePermissao>): String? {
    fun permite(o: OpcaoDePermissao): Boolean {
        val k = o.kind.lowercase()
        val id = o.id.lowercase()
        return k.startsWith("allow") || id.startsWith("allow")
    }
    val permitir = opcoes.filter(::permite)
    return (permitir.firstOrNull {
        it.kind.equals("allow_once", ignoreCase = true) ||
            (it.id.contains("once", ignoreCase = true) && !it.id.contains("reject", ignoreCase = true))
    } ?: permitir.firstOrNull { it.kind.equals("allow_always", ignoreCase = true) }
        ?: permitir.firstOrNull())?.id
}

/** Uma escolha dentro de uma opção de configuração (modelo, esforço…). */
data class ConfigChoice(val value: String, val label: String)

/** Opção de configuração da sessão, tal como o motor a descreve (ACP `configOptions`). */
data class ConfigOption(
    val id: String,
    val name: String,
    val currentValue: String,
    val choices: List<ConfigChoice>,
) {
    val currentLabel: String get() = choices.firstOrNull { it.value == currentValue }?.label ?: currentValue
}

/** Linha da lista de sessões persistidas no motor. */
data class SessionRow(
    val id: String,
    val title: String,
    val updatedAt: String,
    /** A última mensagem da conversa (prévia da lista). Vazia quando o daemon não a sabe dar. */
    val previa: String = "",
)

data class ChatLine(
    val role: String,          // user | assistant | thought | tool | error | system
    val text: String,
    val toolId: String? = null,
    val done: Boolean = false,
    // Estado da ferramenta tal como o motor o manda (`in_progress`, `completed`, `failed`…). É o
    // que o cartão da ferramenta mostra no chip — antes isto ia colado ao texto («  [completed]»)
    // e não dava para desenhar nada de jeito.
    val estado: String? = null,
    // O que a ferramenta recebeu (comando/argumentos) e o que devolveu, para abrir no cartão.
    // Fica à parte do título para a lista poder mostrar só «bash» e o detalhe só a pedido.
    val entrada: String = "",
    val saida: String = "",
)

/**
 * Imagem anexada pelo utilizador, à espera de ir no próximo prompt.
 *
 * Não é guardada no estado da sessão (só o nome vai para o transcript): o que fica em disco é
 * o registo da conversa, não os bytes escolhidos.
 */
class PendingImage(val bytes: ByteArray, val mime: String, val name: String) {
    val kb: Int get() = (bytes.size + 1023) / 1024
}

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val controller = DaemonController(app)

    companion object {
        /**
         * Um laço de ligação por processo — não um por `ViewModel`.
         *
         * O daemon só aceita **um** cliente ACP de cada vez e expulsa o anterior quando entra
         * outro ([`daemon/bridge.cjs`]). Com dois laços (duas instâncias da actividade, ou uma
         * instância antiga que ninguém libertou) cada ligação expulsava a outra e a app passava a
         * viver num ciclo de 1–2 s: `connected` a oscilar e o cabeçalho a piscar
         * «ligado/desligado» (S10+, 2026-11-04 — 971 autenticações no log do daemon).
         */
        private val lacoDeLigacao = java.util.concurrent.atomic.AtomicBoolean(false)
    }

    /** Este ViewModel é o dono do laço (só ele o pode libertar em `onCleared`). */
    private var donoDoLaco = false

    /**
     * Sessões que o motor já disse estarem **activas**. Enquanto um id estiver aqui, o laço não
     * volta a mandar `session/resume` para ele: a resposta seria outra vez «already active» e, em
     * vez de resolver, alimentava o ciclo acima. A conversa continua utilizável — o que o resume
     * daria (modelo e esforço) é reposto do que está guardado.
     */
    private val sessoesActivas = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    var daemonInfo by mutableStateOf("")   // preenchido no arranque; ver init()
    var rootOk by mutableStateOf<Boolean?>(null)
    /**
     * O Magisk **negou** o pedido de root (política `policy=1`, que ele guarda e aplica em
     * silêncio, sem voltar a perguntar). Não é o mesmo que «este telefone não tem root»: é uma
     * definição no Magisk que o utilizador tem de mudar, e a app tem de o dizer (READINESS, P0).
     */
    var rootNegado by mutableStateOf(false)
    var daemonInstalled by mutableStateOf<Boolean?>(null)
    var tokenState by mutableStateOf("")

    /**
     * O token do canal existe?
     *
     * É um booleano e não uma comparação com o texto do estado: o assistente comparava
     * `tokenState != "(por obter)"`, ou seja, a lógica dependia de uma frase que o utilizador lê —
     * bastava traduzi-la para o passo passar a mentir.
     */
    var tokenOk by mutableStateOf(false)
    var keyPresent by mutableStateOf(false)
    var keyLength by mutableStateOf(0)
    var keyUpdatedAt by mutableStateOf("")
    var busy by mutableStateOf(false)
    var error by mutableStateOf("")
    var agentInfo by mutableStateOf("")
    var sessionId by mutableStateOf<String?>(null)
    var connected by mutableStateOf(false)
    var approval by mutableStateOf<PendingApproval?>(null)
    var configOptions by mutableStateOf<List<ConfigOption>>(emptyList())
    var sessions by mutableStateOf<List<SessionRow>>(emptyList())

    /**
     * Título por sessão. O motor pode gerar um (`session/title`), mas hoje não o expõe no
     * `session/list` — por isso derivamos um do **primeiro prompt** do utilizador. É
     * determinístico, não gasta chamadas e é o que faz a lista deixar de ser só hexadecimais.
     */
    var sessionTitles by mutableStateOf<Map<String, String>>(emptyMap())

    /**
     * A conversa está aberta a ocupar o ecrã (como um chat do WhatsApp: sem barra de abas). Vive
     * no modelo, e não na UI, para o `newSession`/`resumeSession` a poderem abrir ao mesmo tempo
     * que abrem a sessão — e para o `closeSession` a fechar quando a sessão deixa de existir.
     */
    var conversaAberta by mutableStateOf(false)
    var configPicker by mutableStateOf<ConfigOption?>(null)

    /**
     * Pedido de navegação de outra secção (ex.: o ecrã virtual a mandar abrir «Capacidades» quando
     * falta uma autorização). Consumido uma vez por quem o lê — ver `AjustesScreen`.
     */
    var pedidoDeSecao by mutableStateOf<String?>(null)

    /** Última causa de falha de ligação e quantas vezes seguidas — ver o laço de reconexão. */
    private var erroDeLigacao by mutableStateOf("")
    /**
     * Falhas de ligação seguidas. É `mutableStateOf` porque o **cabeçalho** passou a ler isto
     * para só dizer «desligado» depois de a ligação estar mesmo perdida (ver `Header`): com um
     * `Int` simples, a etiqueta não voltava a compor e ficava presa no primeiro valor.
     */
    var falhasDeLigacao by mutableStateOf(0)
        private set
    fun pedirSecao(secao: String) { pedidoDeSecao = secao }
    var reconnecting by mutableStateOf(false)
    var pendingImage by mutableStateOf<PendingImage?>(null)
    var audit by mutableStateOf<List<String>>(emptyList())
    var embedTest by mutableStateOf("")    // idem

    /**
     * Acessibilidade ligada? Lido pela MESMA via que o agente usa (`caps.status`), e não pelo
     * singleton do serviço: verificado no dispositivo que a flag do singleton pode dizer
     * `false` enquanto `android_screen` funciona (o valor tem de ser o que o agente vê).
     */
    var accessibilityOn by mutableStateOf(CachaloteAccessibilityService.isEnabled())

    // ---------------------------------------------------------------- fila de tarefas

    // `getApplication()` e não `LocalContext`: isto é um ViewModel, não um composable.
    private var fila = Fila.em(getApplication())

    var tarefas by mutableStateOf<List<Tarefa>>(emptyList())
    var filaACorrer by mutableStateOf(false)

    /** Junta o que está escrito no campo à fila (sem enviar). */
    fun juntarATexto(texto: String) {
        fila.adicionar(texto) ?: return
        tarefas = fila.todas
    }

    fun removerDaFila(id: String) {
        fila.remover(id)
        tarefas = fila.todas
    }

    fun limparConcluidas() {
        fila.limparConcluidas()
        tarefas = fila.todas
    }

    fun pararFila() {
        filaACorrer = false
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.fila_parada)))
    }

    /**
     * Corre a fila: uma tarefa de cada vez, esperando pelo fim de cada turno. Cada turno gera a
     * sua notificação (é o `enviarPrompt` que a manda), e um pedido de autorização pára-a
     * naturalmente — o turno não acaba até o dono responder.
     */
    fun correrFila() {
        if (filaACorrer) return
        filaACorrer = true
        viewModelScope.launch {
            transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.fila_corrida)))
            while (filaACorrer) {
                val tarefa = fila.proxima() ?: break
                try {
                    enviarPrompt(tarefa.texto)
                    fila.concluir(tarefa.id)
                } catch (t: Throwable) {
                    fila.concluir(tarefa.id, falhou = true)
                    transcript.add(ChatLine("error", getApplication<Application>().getString(R.string.fila_tarefa_falhou, t.message ?: "?")))
                }
                tarefas = fila.todas
            }
            filaACorrer = false
            tarefas = fila.todas
            if (fila.vazia) transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.fila_concluida)))
        }
    }

    /** Consumo de contexto, como o motor o reporta (`usage_update`). */
    var uso by mutableStateOf<Uso?>(null)

    /**
     * Os turnos desta conversa (passos, ferramentas, duração), lidos do registo da sessão. O motor
     * não os manda pelo ACP — ver [`Turno`] e `STATUS` §82. O último turno fechado é o que a linha
     * de telemetria mostra depois de o turno acabar.
     */
    var turnos by mutableStateOf<List<Turno>>(emptyList())
        private set

    val ultimoTurno: Turno? get() = turnos.lastOrNull { it.ms != null }

    /** Resumo do `cachalote doctor`, trazido pela ponte (estruturado). */
    var doctor by mutableStateOf<JSONObject?>(null)

    fun refreshDoctor() = run("diagnóstico") {
        doctor = controller.client.callForResult("cachalote.doctor", JSONObject(), 60_000)
    }

    /** O assistente de configuração inicial aparece enquanto isto for falso. */
    var wizardConcluido by mutableStateOf(Prefs(getApplication()).wizardConcluido)

    fun concluirWizard() {
        Prefs(getApplication()).wizardConcluido = true
        wizardConcluido = true
        // Agora sim: o utilizador acabou de escolher, e a app pode ligar-se e dizer o estado.
        refreshStatus(consultarSistema = true)
    }

    /** Repetir a configuração inicial (Ajustes → Motor, por exemplo). */
    fun repetirWizard() {
        Prefs(getApplication()).wizardConcluido = false
        wizardConcluido = false
    }

    private val vigia = VigiaAcessibilidade(CachaloteAccessibilityService.isEnabled())
    var a11yTicks by mutableStateOf(0)

    /**
     * Mostrar a faixa «a acessibilidade está desligada» por cima do campo de escrita?
     *
     * Só a quem **já a teve ligada** (ver `Prefs.a11yJaEsteveLigada`): quem nunca a ligou não
     * perdeu nada, e uma faixa permanente seria ruído. É o caso do `force-stop`, em que o Android
     * desliga o serviço e o agente fica sem olhos nem dedos (READINESS, P1).
     */
    var a11yAviso by mutableStateOf(false)

    /** Uma só tentativa automática por processo, para não chamar `su` em ciclo se falhar. */
    private val a11yAutoTentada = java.util.concurrent.atomic.AtomicBoolean(false)

    fun dispensarAvisoAcessibilidade() {
        Prefs(getApplication()).a11yAvisoDispensado = true
        a11yAviso = false
    }

    /**
     * Liga a acessibilidade sem passar pelas Definições quando há root (ou Shizuku autorizado).
     * No modo embutido não há privilégio: fica a faixa com o botão «Ligar».
     */
    private suspend fun tentarLigarAcessibilidadeAutomatica() {
        if (!wizardConcluido || CachaloteAccessibilityService.isEnabled()) return
        val modo = modeKind
        if (modo != DaemonController.Mode.DAEMON && modo != DaemonController.Mode.SHIZUKU) return
        if (modo == DaemonController.Mode.SHIZUKU && !ShizukuBridge.hasPermission()) return
        if (!a11yAutoTentada.compareAndSet(false, true)) return
        val ctx = getApplication<Application>()
        val r = if (modo == DaemonController.Mode.DAEMON) {
            Acessibilidade.ligarComRoot(ctx)
        } else {
            Acessibilidade.ligarComShizuku(ctx)
        }
        if (r.isSuccess) {
            // O Android liga o serviço logo depois do `settings put`, mas não no mesmo instante.
            repeat(10) {
                kotlinx.coroutines.delay(300)
                if (CachaloteAccessibilityService.isEnabled()) {
                    accessibilityOn = true
                    a11yAviso = false
                    Prefs(ctx).a11yJaEsteveLigada = true
                    return
                }
            }
        }
    }

    /** Que motor está em uso: daemon com root, daemon via Shizuku, ou motor embutido. */
    var modeKind by mutableStateOf(controller.mode)
    val embeddedMode: Boolean get() = modeKind == DaemonController.Mode.EMBEDDED

    /** Onde ficam as conversas **deste** modo (cada motor tem o seu `$DSH_HOME`). */
    val workspacePath: String get() = controller.workspace
    var embeddedInfo by mutableStateOf("")
    var shizukuState by mutableStateOf("")

    /** Progresso da instalação do motor (null = não está a instalar). */
    var instalacaoFracao by mutableStateOf<Float?>(null)
    var instalacaoPasso by mutableStateOf("")
    var allowedRootsText by mutableStateOf("")
    var allowedRootsSaved by mutableStateOf("")
    var capabilityToggles by mutableStateOf<Map<String, Boolean>>(emptyMap())

    /** Modo YOLO: pedidos de autorização do motor respondidos sem painel. */
    var yoloMode by mutableStateOf(Prefs(app).yoloMode)

    private val store = SessionStore(app)
    private val caps = HostCapabilities(app, Prefs(app))
    val capabilityNames: List<String> = HostCapabilities.CAPABILITIES
    private var loaded = false

    val transcript = mutableStateListOf<ChatLine>()

    init {
        // Os rótulos de estado que antes eram literais no `mutableStateOf` (agora traduzíveis).
        daemonInfo = getApplication<Application>().getString(R.string.sem_dados)
        embedTest = getApplication<Application>().getString(R.string.nao_testado)
        // 1) Repor a conversa anterior (a app pode ter sido morta pelo sistema).
        var snapModel: String? = null
        var snapEffort: String? = null
        store.load()?.let { snap ->
            transcript.clear()
            transcript.addAll(snap.lines)
            sessionId = snap.sessionId
            // Sem esta linha os títulos derivados perdiam-se a cada arranque: o primeiro
            // `saveState()` gravava um mapa vazio por cima do que estava no ficheiro, e a lista de
            // conversas ficava só com hexadecimais (apanhado em 2026-10-15, ao pôr a lista).
            sessionTitles = snap.titles
            // O medidor de contexto do cabeçalho sobrevive ao arranque: sem isto ficava a faltar
            // até ao turno seguinte (o motor só o manda durante um turno).
            uso = snap.uso
            snapModel = snap.model
            snapEffort = snap.effort
            loaded = true
        }
        // 2) Laço de reconexão: o daemon pode reiniciar (ex.: ao mudar a chave) e o socket
        // cai; a app volta sozinha e retoma a sessão.
        //
        // Duas coisas que este laço fazia mal:
        //   · esperava sempre 5 s, sem recuo — com o daemon em baixo, batia à porta para
        //     sempre ao mesmo ritmo;
        //   · tratava `session/resume` recusado como falha e engolia-a. Quando o motor
        //     responde "session is already active" **não é falha nenhuma**: a sessão está
        //     activa, que é exactamente o que queríamos. Era a origem das centenas de
        //     `session is already active` no log do motor.
        viewModelScope.launch {
            // **Um laço por processo, não um por ViewModel.** O `singleTask` do manifesto impede
            // duas instâncias da actividade, mas isto é a rede de segurança: com dois laços, cada
            // ligação nova do daemon expulsava a anterior («a substituir o cliente ACP anterior»,
            // daemon/bridge.cjs) e as duas pontas ficavam a expulsar-se de 1–2 em 1–2 s — a
            // etiqueta do cabeçalho a piscar «ligado/desligado». Visto no S10+ em 2026-11-04,
            // com duas MainActivity na mesma tarefa e 971 autenticações no log do daemon.
            if (!lacoDeLigacao.compareAndSet(false, true)) return@launch
            donoDoLaco = true
            var waitMs = 1_000L
            while (true) {
                // Sem o assistente feito não há nada a que ligar — e tentar ligar **antes** de a
                // app explicar o que é o root faz aparecer o diálogo do Magisk a quem acabou de a
                // instalar. Foi o que o autor viu no S10+ em 2026-10-16: a app a pedir root mal
                // abria, antes do assistente. Espera-se, sem tocar em nada.
                if (!wizardConcluido) {
                    kotlinx.coroutines.delay(1_000)
                    continue
                }
                // O dono mandou «Parar tudo»: o laço não ressuscita nada (era o que fazia a app
                // parecer não obedecer — a auto-reparação do G1 arrancava o daemon de novo).
                if (Prefs(getApplication()).motorParado && modeKind != DaemonController.Mode.EMBEDDED) {
                    kotlinx.coroutines.delay(3_000)
                    continue
                }
                if (controller.client.connected.value) {
                    waitMs = 1_000L
                    kotlinx.coroutines.delay(2_000)
                    continue
                }
                // `runCatching` guarda o erro, e não só um booleano: quando o motor não sobe (ou
                // sobe e não responde), o laço tentava para sempre **em silêncio** e o utilizador
                // via «desligado» sem uma única pista (visto no S10+ em 2026-10-16, no modo
                // embutido: um `libnode` novo a cada poucos segundos e nada no ecrã).
                val tentativa = runCatching {
                    reconnecting = true
                    controller.ensureConnected()
                    controller.ensureAcp()
                    // Retomar a sessão é um extra: se ainda não há nenhuma (primeira execução,
                    // sem chave) o transporte reconecta-se à mesma. Exigir `loaded` aqui deixava
                    // a app "desligada" para sempre quando o motor morria antes de haver sessão
                    // — foi o que se viu a matar o motor embutido no emulador.
                    val sid = sessionId
                    val cwd = controller.workspace
                    if (!sid.isNullOrBlank() && cwd.isNotBlank()) {
                        // Já sabemos que o motor tem esta sessão activa: **não se volta a pedir**.
                        // Um `session/resume` recusado não é inofensivo: o daemon trata a ligação
                        // seguinte como um cliente novo e expulsa a anterior (bridge.cjs), a app vê
                        // `connected = false`, reconecta, volta a pedir… — o ciclo de 1–2 s que
                        // piscava «ligado/desligado» no cabeçalho (S10+, 2026-11-04). Os chips
                        // vêm do que está guardado, que é o que o resume devolveria de qualquer
                        // maneira. Esquecer o id volta a permitir o resume quando ele mudar.
                        if (sid in sessoesActivas) {
                            restoreChips(snapModel, snapEffort)
                        } else try {
                            applyConfigOptions(controller.resumeSession(sid, cwd))
                        } catch (t: Throwable) {
                            when {
                                isSessionAlreadyActive(t) -> {
                                    sessoesActivas.add(sid)
                                    restoreChips(snapModel, snapEffort)
                                }
                                // O motor já não tem esta sessão (reiniciou, ou foi fechada noutro
                                // sítio). Insistir no mesmo id prendia a app num ciclo para sempre:
                                // «desligado» no cabeçalho, «retomar: a ligação ao motor caiu» ao
                                // abrir uma conversa, e um `auth`/`resume` a cada 1–3 s — medido no
                                // S10+ em 2026-10-15, e só se saía trocando de motor. Larga-se a
                                // sessão; a próxima mensagem abre uma nova.
                                sessaoJaNaoExiste(t) -> {
                                    transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_perdida)))
                                    sessionId = null
                                    saveState()
                                }
                                // Queda de ligação a meio: é transitório, vale a pena tentar outra
                                // vez com o mesmo id (o recuo do laço trata do ritmo).
                                else -> throw t
                            }
                        }
                    }
                }
                val ok = tentativa.isSuccess
                reconnecting = false
                // Depois de três tentativas seguidas sem ligar, diz-se o que se passa — uma vez,
                // e não a cada volta (senão vira ruído). Some quando a ligação volta.
                if (ok) {
                    falhasDeLigacao = 0
                    if (erroDeLigacao.isNotBlank()) { erroDeLigacao = ""; error = "" }
                } else {
                    falhasDeLigacao++
                    val causa = tentativa.exceptionOrNull()?.message.orEmpty()
                    if (falhasDeLigacao == 3 || (causa.isNotBlank() && causa != erroDeLigacao)) {
                        erroDeLigacao = causa
                        error = getApplication<Application>().getString(
                            R.string.erro_motor_sem_ligacao,
                            getApplication<Application>().getString(
                                when (modeKind) {
                                    DaemonController.Mode.EMBEDDED -> R.string.motor_embutido_nome
                                    DaemonController.Mode.SHIZUKU -> R.string.motor_shizuku_nome
                                    else -> R.string.motor_root_nome
                                },
                            ),
                            explicaErroDoMotor(causa.ifBlank { "?" }),
                        )
                    }
                }
                waitMs = if (ok) 1_000L else (waitMs * 2).coerceAtMost(30_000L)
                kotlinx.coroutines.delay(waitMs)
            }
        }
        // Ligações automáticas ao arrancar: se o token já estiver guardado e o daemon
        // estiver de pé, a app fica operacional sem tocar em nada.
        viewModelScope.launch {
            // A mesma regra: numa instalação nova não se liga a nada antes do assistente. Sem isto,
            // o modo por omissão (root) fazia correr o `su` no arranque — e o Magisk pedia root a
            // quem ainda não tinha escolhido nada.
            if (!wizardConcluido) return@launch
            runCatching {
                controller.ensureConnected()
                controller.ensureAcp()
            }.onSuccess {
                tokenState = getApplication<Application>().getString(R.string.token_obtido_guardado)
                tokenOk = true
                agentInfo = "deepseek-harness-acp"
                // Se temos uma sessão guardada, tentar retomá-la para recuperar as opções
                // (modelo/esforço). Se o motor ainda a tiver activa, o resume é recusado —
                // nesse caso mostramos os rótulos que guardámos.
                val sid = sessionId
                if (!sid.isNullOrBlank()) {
                    runCatching { controller.resumeSession(sid, controller.workspace) }
                        .onSuccess { applyConfigOptions(it) }
                        .onFailure { restoreChips(snapModel, snapEffort) }
                }
            }.onFailure {
                tokenState = getApplication<Application>().getString(R.string.token_em_falta)
                tokenOk = false
            }
            runCatching { refreshStatus() }
            runCatching { run("chave") { refreshKeyStatus() } }
            runCatching { tentarLigarAcessibilidadeAutomatica() }
        ShizukuBridge.init(app)
        refreshCapabilities()
        }
        viewModelScope.launch {
            controller.client.events.collect { onEvent(it) }
        }
        viewModelScope.launch {
            controller.client.requests.collect { onRequest(it) }
        }
        viewModelScope.launch {
            controller.client.connected.collect { connected = it }
        }
    }

    /**
     * Liberta o laço de ligação do processo, se este ViewModel era o dono. Sem isto, uma instância
     * antiga a ser destruída deixava o processo com a marca «já há um laço» e ninguém a ligar ao
     * motor — trocava-se um ciclo por uma app parada.
     */
    override fun onCleared() {
        super.onCleared()
        if (donoDoLaco) {
            donoDoLaco = false
            lacoDeLigacao.set(false)
        }
    }

    // ---------------------------------------------------------------- estado

    /**
     * Troca entre o daemon (root/Shizuku) e o motor embutido (sem root). No modo embutido a
     * app extrai o kernel de `files/kernel.zip` (uma vez) e arranca o motor como seu filho.
     */
    /**
     * Troca de motor:
     *  · DAEMON   — daemon em /data/adb, root, arranca no boot (o mais poderoso)
     *  · SHIZUKU  — daemon em /data/local/tmp arrancado pelo Shizuku (uid shell)
     *  · EMBEDDED — motor dentro da app, sem root nem Shizuku (sandbox do Android)
     */
    fun switchMode(kind: DaemonController.Mode) = run("modo") {
        if (kind == modeKind) return@run
        // Escolher um modo é dizer «quero isto a correr»: limpa o «Parar tudo».
        Prefs(getApplication()).motorParado = false
        val anterior = modeKind
        // Guardar o estado deste modo antes de sair: cada modo tem a sua sessão e o seu
        // histórico (o cwd é diferente e o motor recusa retomar sessões de outro).
        runCatching { saveState() }
        // O daemon do modo que se está a deixar **pára**. Sem isto ficavam dois daemons, dois
        // motores e dois `$DSH_HOME` no mesmo telefone — e, até o porto ser por base (ROADMAP G1),
        // a app chegava a ligar-se ao daemon errado. No root só se pára se o acesso já estiver
        // concedido, para não fazer aparecer o diálogo do Magisk a quem escolheu Shizuku.
        if (anterior == DaemonController.Mode.SHIZUKU || anterior == DaemonController.Mode.DAEMON) {
            controller.pararDaemonDe(anterior, comRoot = rootOk == true)
        }
        sessionId = null
        transcript.clear()
        turnos = emptyList()
        controller.stopEmbedded()
        controller.mode = kind
        modeKind = kind
        shizukuState = ""
        // As conversas são **por motor** (cada um tem o seu `$DSH_HOME`): dizer onde ficam as
        // deste modo evita que a troca pareça uma perda de histórico (ROADMAP G6).
        if (anterior != kind) {
            transcript.add(
                ChatLine(
                    "system",
                    getApplication<Application>().getString(
                        R.string.conversas_por_modo,
                        controller.workspace,
                    ),
                ),
            )
        }
        when (kind) {
            DaemonController.Mode.SHIZUKU -> {
                if (!controller.shizukuAvailable()) error(getApplication<Application>().getString(R.string.shizuku_nao_corre))
                if (!controller.shizukuHasPermission()) {
                    // O aviso com o botão de autorizar é a UI que o desenha (passo 3 do assistente
                    // e secção Motor) — aqui só se marca que falta.
                    precisoPermissaoShizuku = true
                    shizukuState = getApplication<Application>().getString(R.string.shizuku_sem_permissao)
                    return@run
                }
                precisoPermissaoShizuku = false
                shizukuState = getApplication<Application>().getString(R.string.shizuku_a_arrancar)
                controller.startDaemon()
                shizukuState = getApplication<Application>().getString(R.string.shizuku_activo, controller.ensureToken().take(6))
            }
            DaemonController.Mode.DAEMON -> { tokenState = getApplication<Application>().getString(R.string.token_por_obter); tokenOk = false }
            DaemonController.Mode.EMBEDDED -> {
                tokenState = getApplication<Application>().getString(R.string.token_nd_embutido)
                tokenOk = true
                if (!controller.embeddedPrepared()) provisionKernel()
            }
        }
        controller.ensureConnected()
        // `agentInfo` é o que o passo 3 mostra em «motor a responder»; sem isto ficava ✗ mesmo
        // com o motor embutido de pé (visto no ensaio de instalação limpa de 2026-10-19).
        agentInfo = controller.ensureAcp().optJSONObject("agentInfo")?.toString() ?: ""
        // **Consultar o sistema**, e não só o estado guardado: o painel «Primeiros passos» lê
        // `daemonInstalled`/`rootOk`/`tokenOk`, que sem isto ficavam com os valores do modo
        // anterior — e a app pedia para instalar 600 MB de um motor que já estava instalado e a
        // responder (visto no S10+ em 2026-10-21, ao trocar Shizuku → root).
        refreshStatus(consultarSistema = true)
        runCatching { refreshKeyStatus() }
    }

    /**
     * Garante o kernel no armazenamento da app. Se não houver asset embutido, **descarrega**
     * (com verificação de sha256) — é o que permite distribuir a app sem 389 MB de kernel.
     */
    private suspend fun provisionKernel() {
        val origem = controller.embeddedKernelSource()
        if (origem == null) {
            embeddedInfo = getApplication<Application>().getString(R.string.sem_kernel)
            return
        }
        if (kernelPreparando) return
        kernelPreparando = true
        kernelFracao = 0f
        try {
            val app = getApplication<Application>()
            embeddedInfo = if (origem.startsWith("download")) {
                app.getString(R.string.kernel_a_descarregar)
            } else {
                app.getString(R.string.kernel_a_preparar, origem)
            }
            val n = controller.prepareEmbedded { read, total ->
                val mb = { v: Long -> "%.0f".format(v / 1048576.0) }
                // 95% é o tecto do que a cópia controla: o resto (extrair, verificar) não reporta
                // bytes, e uma barra que chega a 100% e fica lá parada é pior do que uma honesta.
                if (total > 0) kernelFracao = (read.toFloat() / total.toFloat()).coerceIn(0f, 0.95f)
                embeddedInfo = if (total > 0) {
                    app.getString(R.string.kernel_a_descarregar_progresso, mb(read), mb(total))
                } else {
                    app.getString(R.string.kernel_a_descarregar_lido, mb(read))
                }
            }
            embeddedInfo = if (n > 0) app.getString(R.string.kernel_pronto, n) else app.getString(R.string.kernel_ja_pronto)
            kernelFracao = 1f
        } finally {
            // A barra e o bloqueio do «Continuar» têm de sair **sempre**, mesmo a falhar: senão o
            // assistente fica preso num passo que já não está a fazer nada.
            kernelPreparando = false
            kernelFracao = null
        }
    }

    /** A preparar o kernel embutido neste instante? (barra no assistente e «Continuar» travado) */
    var kernelPreparando by mutableStateOf(false)
        private set

    /** Fracção da cópia do kernel (0..1) enquanto `kernelPreparando`; null fora daí. */
    var kernelFracao by mutableStateOf<Float?>(null)
        private set

    /** Botão "Descarregar kernel" (modo embutido sem kernel). */
    fun downloadKernel() = run("kernel") {
        if (controller.embeddedPrepared()) { embeddedInfo = getApplication<Application>().getString(R.string.kernel_ja_pronto); return@run }
        provisionKernel()
        controller.ensureConnected()
        agentInfo = controller.ensureAcp().optJSONObject("agentInfo")?.toString() ?: ""
        refreshStatus()
    }

    var kernelUrlText by mutableStateOf("")
    var mcpJsonText by mutableStateOf("")
    var licencas by mutableStateOf<List<Licenca>>(emptyList())
    var licencaAberta by mutableStateOf<Licenca?>(null)
    var mostrarLicencas by mutableStateOf(false)
    var vscreenRunning by mutableStateOf(false)
    var vscreenBitmap by mutableStateOf<android.graphics.Bitmap?>(null)

    /** Pré-visualização ao vivo: pede fotogramas seguidos enquanto o interruptor estiver ligado. */
    var vscreenAoVivo by mutableStateOf(false)

    // Os números do ecrã virtual em campos próprios: o ecrã do design mostra cada um no seu
    // sítio (chip do display, rodapé do monitor, linha da latência) e uma frase só não dava.
    // -1 = ainda não houve ecrã virtual nenhum. Nunca 0: o display 0 é o **ecrã físico**, e os
    // comandos de exemplo do registo não podem apontar para lá.
    var vscreenDisplayId by mutableStateOf(-1)
    var vscreenLargura by mutableStateOf(0)
    var vscreenAltura by mutableStateOf(0)
    var vscreenDensidade by mutableStateOf(0)
    var vscreenHz by mutableStateOf(0)
    var vscreenKb by mutableStateOf(0)
    var vscreenLatenciaMs by mutableStateOf(0L)

    /** Ecrã virtual: iniciar, parar, estado e ver o fotograma actual. */
    fun vscreenStart() = run("ecrã virtual") {
        val r = capsExecute("vscreen_start", org.json.JSONObject().put("width", 720).put("height", 1280).put("density", 320))
        lerVscreen(r)
        vscreenRunning = r.optBoolean("running")
        transcript.add(
            ChatLine(
                "system",
                getApplication<Application>().getString(
                    R.string.vscreen_iniciado,
                    vscreenDisplayId, vscreenLargura, vscreenAltura, vscreenDensidade,
                ),
            ),
        )
    }

    fun vscreenStop() = run("ecrã virtual") {
        val res = capsExecute("vscreen_stop", org.json.JSONObject())
        // Knowledge 133: se não se conseguiu fechar o que lá estava (sem `su`/Shizuku), o Android
        // move as apps para o ecrã do dono ao libertar o display. Diz-se, em vez de o deixar
        // aparecer de surpresa.
        if (res.optBoolean("tinhaTasks") && res.optInt("tasksFechadas") == 0) {
            transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.vscreen_nao_fechou)))
        }
        vscreenRunning = false
        vscreenBitmap = null
        // O `displayId` fica: é o último que existiu, e os comandos de exemplo do registo
        // continuam a apontar para ele (o chip do cabeçalho diz que já não está a correr).
        vscreenAoVivo = false
    }

    /**
     * Pede um fotograma e guarda-o para o mostrar no ecrã (não vai para o contexto do modelo).
     * `silencioso` é o modo da pré-visualização ao vivo: não mexe em `busy` (senão os botões
     * piscavam a cada 1,5 s) nem na faixa de erro.
     */
    fun vscreenRefresh(silencioso: Boolean = false) {
        if (!silencioso) return run("ecrã virtual") { vscreenFrame() }
        viewModelScope.launch { runCatching { vscreenFrame() } }
    }

    private suspend fun vscreenFrame() {
        // A latência que a app mostra é a do caminho todo do fotograma: pedido → captura →
        // PNG → base64 → volta → descodificação. É o tempo que o dono espera, não o do
        // compositor — e é medido, não inventado.
        val t0 = System.currentTimeMillis()
        val r = capsExecute("vscreen_frame", org.json.JSONObject().put("maxWidth", 540))
        val bytes = android.util.Base64.decode(r.optString("data"), android.util.Base64.NO_WRAP)
        vscreenBitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        vscreenLatenciaMs = System.currentTimeMillis() - t0
        lerVscreen(r)
        vscreenKb = (r.optLong("bytes", bytes.size.toLong()) / 1024).toInt()
        vscreenRunning = true
    }

    /** Copia para campos o que vem do daemon (`vscreen_start`, `vscreen_status`, `vscreen_frame`). */
    private fun lerVscreen(r: org.json.JSONObject) {
        if (r.has("displayId")) vscreenDisplayId = r.optInt("displayId")
        // O `frame` traz as medidas do display em `displayWidth/Height` (o `width/height` dele é
        // a imagem reduzida); o `start`/`status` traz as do display em `width/height`.
        val w = if (r.has("displayWidth")) r.optInt("displayWidth") else r.optInt("width")
        val h = if (r.has("displayHeight")) r.optInt("displayHeight") else r.optInt("height")
        if (w > 0) vscreenLargura = w
        if (h > 0) vscreenAltura = h
        if (r.optInt("density") > 0) vscreenDensidade = r.optInt("density")
        vscreenHz = Math.round(r.optDouble("refreshRate", 0.0)).toInt()
    }

    var backupAviso by mutableStateOf("")

    /** Exporta as definições (modo, capacidades, áreas do bash, URL do kernel, MCP) para um URI. */
    fun exportarDefinicoes(uri: android.net.Uri) = run("exportar definições") {
        val texto = Backup.exportar(getApplication(), Prefs(getApplication())).toString(2)
        getApplication<Application>().contentResolver.openOutputStream(uri)?.use { saida ->
            saida.write(texto.toByteArray())
        } ?: error(getApplication<Application>().getString(R.string.nao_consegui_abrir_destino))
        backupAviso = "definições exportadas"
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.backup_exportado_sem_segredos)))
    }

    /** Restaura um backup. A chave e o token **não** vêm no ficheiro, por decisão do projecto. */
    fun importarDefinicoes(uri: android.net.Uri) = run("importar definições") {
        val texto = getApplication<Application>().contentResolver.openInputStream(uri)
            ?.bufferedReader()?.use { it.readText() } ?: error(getApplication<Application>().getString(R.string.nao_consegui_ler_ficheiro))
        val n = Backup.importar(getApplication(), Prefs(getApplication()), texto)
        refreshCapabilities()
        mcpJsonText = controller.mcpServersJson
        kernelUrlText = controller.kernelUrl
        backupAviso = "$n definições restauradas"
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.backup_restaurado, n)))
    }

    /** Lê as licenças de terceiros (textos integrais) do asset. */
    fun carregarLicencas() {
        if (licencas.isEmpty()) licencas = Licencas.carregar(getApplication())
        mostrarLicencas = true
    }

    /** Chama uma capacidade da app localmente (o mesmo caminho que o agente usa). */
    private suspend fun capsExecute(capability: String, params: org.json.JSONObject): org.json.JSONObject =
        controller.capability(capability, params)

    var mcpSaved by mutableStateOf("")

    /** Grava a lista de servidores MCP (JSON do ACP) que vai em cada sessão nova. */
    fun saveMcpServers() = run("servidores MCP") {
        val txt = mcpJsonText.trim().ifBlank { "[]" }
        val arr = runCatching { org.json.JSONArray(txt) }.getOrElse {
            error("JSON inválido: ${it.message?.take(80)}")
        }
        controller.mcpServersJson = arr.toString()
        mcpSaved = getApplication<Application>().resources.getQuantityString(R.plurals.mcp_gravados_n, arr.length(), arr.length())
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.mcp_gravados, arr.length())))
    }

    fun saveKernelUrl() = run("url do kernel") {
        controller.kernelUrl = kernelUrlText.trim()
        transcript.add(ChatLine(
            "system",
            getApplication<Application>().getString(R.string.kernel_url_gravado, kernelUrlText.trim().ifBlank { getApplication<Application>().getString(R.string.kernel_url_vazio) }),
        ))
    }

    /** Arranca (ou liga-se ao) daemon do modo Shizuku. */
    private suspend fun startShizukuLocked() {
        shizukuState = getApplication<Application>().getString(R.string.shizuku_a_arrancar)
        controller.startDaemon()
        val token = controller.ensureToken()
        shizukuState = "daemon activo via Shizuku (" + token.take(6) + "…)"
    }

    /** Pede a permissão do Shizuku (abre o diálogo do sistema). */
    /**
     * Fica a verdadeiro quando falta a permissão do Shizuku: a UI vê isto e pede-a (o pedido tem
     * de vir de uma Activity, por isso não se faz aqui). Sem isto, quem carregasse em "Ligar
     * daemon" só via um erro e não sabia que havia um botão para autorizar.
     */
    var precisoPermissaoShizuku by mutableStateOf(false)

    fun requestShizukuPermission(activity: android.app.Activity) {
        if (!controller.shizukuAvailable()) {
            shizukuState = "o Shizuku não está a correr"
            return
        }
        ShizukuBridge.requestPermission(activity)
        shizukuState = "pedido enviado ao Shizuku — autoriza no diálogo"
    }

    /** Actualizado pelo listener do MainActivity quando o utilizador responde ao diálogo. */
    fun onShizukuPermissionResult(granted: Boolean) {
        val app = getApplication<Application>()
        shizukuState = if (granted) app.getString(R.string.shizuku_autorizado) else app.getString(R.string.shizuku_recusado)
        // O estado relê-se **antes** de tentar arrancar o motor: com a permissão dada, o aviso tem
        // de desaparecer logo. Se o arranque falhar a seguir (o daemon ainda não está instalado),
        // isso é outro assunto — e antes prendia o aviso no ecrã, porque o `run` rebentava primeiro
        // e o `refreshStatus` nunca corria.
        precisoPermissaoShizuku = !granted
        refreshStatus(consultarSistema = true)
        if (!granted) return
        run("shizuku") {
            startShizukuLocked()
            controller.ensureConnected()
            controller.ensureAcp()
            refreshStatus(consultarSistema = true)
            runCatching { refreshKeyStatus() }
        }
    }

    /**
     * Lê o estado do motor.
     *
     * [consultarSistema] só se liga quando a resposta interessa a quem está a olhar — a escolha do
     * modo no assistente, o passo «ligar o motor», ou a secção Motor. **Não** no arranque.
     *
     * O motivo é concreto: saber se há root, e se o daemon está instalado, obriga a correr `su` (o
     * `/data/adb` é do root). O Magisk mostra então o diálogo do sistema — e a app pedia root a
     * quem acabava de a instalar, antes de explicar o que o root é. Medido no S10+ em 2026-10-16:
     * três `su: request rejected` no arranque de uma instalação nova. Não há forma de saber sem
     * perguntar, por isso a regra é: pergunta-se quando faz sentido perguntar.
     */
    fun refreshStatus(consultarSistema: Boolean = false) = run("estado") {
        if (consultarSistema) {
            // No modo embutido não se pergunta pelo root: quem escolheu «sem nada» não tem de ver
            // um diálogo do Magisk (e o `su` não existe nesse caminho). O que interessa é o kernel
            // extraído na app.
            if (modeKind == DaemonController.Mode.EMBEDDED) {
                rootOk = null
                rootNegado = false
                daemonInstalled = controller.embeddedPrepared()
            } else {
                // Três estados, não dois: «o Magisk negou» pede um cartão a explicar onde se
                // autoriza; «não há root» só pede que se escolha outro modo.
                val acesso = controller.estadoRoot()
                rootOk = acesso == RootShell.Acesso.CONCEDIDO
                rootNegado = acesso == RootShell.Acesso.NEGADO
                daemonInstalled = controller.daemonInstalled()
            }
        }
        // No modo Shizuku, a permissão em falta tem de ser visível na UI (a app tem de a *pedir* —
        // havia o pedido implementado e ninguém o chamava: o autor fez o assistente todo e ficou
        // sem Shizuku, só com um erro).
        if (modeKind == DaemonController.Mode.SHIZUKU) {
            val tem = controller.shizukuHasPermission()
            precisoPermissaoShizuku = !tem
            if (!tem) shizukuState = getApplication<Application>().getString(
                if (controller.shizukuAvailable()) R.string.shizuku_sem_permissao
                else R.string.shizuku_parado,
            )
        }
        // A acessibilidade lê-se pela mesma via que o agente usa (a flag do singleton pode
        // discordar do que o serviço realmente faz — ver knowledge 66).
        accessibilityOn = runCatching {
            caps.execute("status", JSONObject()).optBoolean("accessibility")
        }.getOrElse { CachaloteAccessibilityService.isEnabled() }
        a11yTicks += 1
        // Sem consulta ao sistema não se inventa um estado: os campos ficam como estavam (nulos,
        // numa instalação nova) e a UI mostra o que sabe.
        if (!consultarSistema) return@run
        if (daemonInstalled != true) {
            // Mensagem para **quem usa**, não para quem programa. Dizia «corre daemon/install.sh
            // --base /data/local/tmp/cachalote --no-root», que não quer dizer nada a quem tem o
            // telefone na mão e não sabe o que é um daemon — e é o primeiro erro que aparece a
            // quem escolhe root ou Shizuku numa instalação nova (visto pelo autor em 2026-10-16).
            val app = getApplication<Application>()
            error = if (embeddedMode) app.getString(R.string.erro_kernel_por_extrair)
            else if (modeKind == DaemonController.Mode.SHIZUKU) app.getString(R.string.erro_motor_por_instalar_shizuku)
            else app.getString(R.string.erro_motor_por_instalar_root)
            return@run
        }
        if (embeddedMode) embeddedInfo = if (controller.embeddedEngineRunning()) "motor embutido a correr" else "motor embutido parado"
        runCatching { controller.status().toString(2) }
            .onSuccess { daemonInfo = it }
            .onFailure { daemonInfo = getApplication<Application>().getString(R.string.daemon_sem_resposta, it.message ?: "?") }
    }

    fun obtainToken(rotate: Boolean = false) = run("token") {
        val t = controller.ensureToken(rotate)
        tokenState = getApplication<Application>().getString(R.string.token_obtido_n, t.length).let { if (rotate) getApplication<Application>().getString(R.string.token_rodado, it) else it }
        tokenOk = true
        controller.connect()
        agentInfo = controller.ensureAcp().optJSONObject("agentInfo")?.toString() ?: ""
        refreshKeyStatus()
    }

    /**
     * Instala o motor **no telefone**, sem computador.
     *
     * É a resposta à maior lacuna da primeira utilização: quem instala a app e só tem o telefone
     * ficava limitado ao modo embutido, porque o motor era instalado por um script a partir do
     * computador. A app já levava tudo o que é preciso (kernel, Node, ficheiros do daemon); o que
     * faltava era canalização — ver [MotorSelfInstall].
     */
    fun instalarMotor(activity: android.app.Activity?) = run("instalar motor") {
        val app = getApplication<Application>()
        val destino = when (modeKind) {
            DaemonController.Mode.SHIZUKU -> MotorSelfInstall.Destino.SHIZUKU
            DaemonController.Mode.DAEMON -> MotorSelfInstall.Destino.ROOT
            else -> MotorSelfInstall.Destino.ROOT
        }
        // No modo Shizuku é ele que escreve no destino — sem autorização não há instalação.
        if (destino == MotorSelfInstall.Destino.SHIZUKU && !controller.shizukuHasPermission()) {
            precisoPermissaoShizuku = true
            shizukuState = app.getString(R.string.shizuku_sem_permissao)
            runCatching { activity?.let { vmScopePedirShizuku(it) } }
            error = app.getString(R.string.instalar_precisa_shizuku)
            return@run
        }
        instalacaoFracao = 0f
        instalacaoPasso = app.getString(R.string.instalar_a_comecar)
        try {
            MotorSelfInstall.instalar(app, destino) { p ->
                instalacaoPasso = p.passo
                instalacaoFracao = p.fracao
            }
            // No modo root instala-se também o arranque no boot (é o que o Magisk corre).
            if (destino == MotorSelfInstall.Destino.ROOT) {
                instalacaoPasso = app.getString(R.string.instalar_a_arranque)
                runCatching { MotorSelfInstall.instalarArranque(app, MotorSelfInstall.baseDe(destino)) }
            }
            instalacaoPasso = app.getString(R.string.instalar_a_arrancar)
            controller.startDaemon()
            // O token do canal e a ligação: sem isto o passo 3 ficava com dois ✗ e o utilizador
            // tinha de carregar em dois botões que já não faziam falta nenhuma. Tem de ser aqui o
            // mesmo que o `obtainToken` faz — inclusive **pôr as bandeiras da UI** (`tokenOk`),
            // que era o que faltava: o token era lido mas o ecrã continuava a dizer ✗.
            val t = controller.ensureToken(ignorarCache = true)
            tokenState = app.getString(R.string.token_obtido_n, t.length)
            tokenOk = true
            controller.connect()
            agentInfo = controller.ensureAcp().optJSONObject("agentInfo")?.toString() ?: ""
            refreshStatus(consultarSistema = true)
            runCatching { refreshKeyStatus() }
            transcript.add(ChatLine("system", app.getString(R.string.instalar_feito)))
        } finally {
            instalacaoFracao = null
            instalacaoPasso = ""
        }
    }

    /** Pede a permissão do Shizuku a partir de uma Activity (o diálogo exige uma). */
    fun vmScopePedirShizuku(activity: android.app.Activity) {
        if (controller.shizukuAvailable()) ShizukuBridge.requestPermission(activity)
    }

    /** O `service.d` do Magisk está ativo? (só faz sentido no modo root) */
    var arranqueBoot by mutableStateOf<Boolean?>(null)
    var arranqueBootAInda by mutableStateOf(false)

    fun refreshArranqueBoot() = run("arranque") {
        arranqueBootAInda = true
        arranqueBoot = PararTudo.arranqueInstalado()
        arranqueBootAInda = false
    }

    fun definirArranqueBoot(ligar: Boolean) = run("arranque no boot") {
        val ok = PararTudo.definirArranque(ligar)
        arranqueBoot = PararTudo.arranqueInstalado()
        transcript.add(
            ChatLine(
                "system",
                getApplication<Application>().getString(
                    if (ok) (if (ligar) R.string.arranque_boot_ligado else R.string.arranque_boot_desligado)
                    else R.string.arranque_boot_falhou,
                ),
            ),
        )
    }

    /**
     * **Parar tudo**: os daemons (root e Shizuku), o motor embutido, o serviço de agente — e o
     * arranque no boot, senão o próximo reboot traz tudo de volta.
     *
     * Existe porque o Cachalote corre fora da app: fechar a app não pára nada, e sem um botão o
     * dono não tinha como desligar o que consome bateria (visto em 2026-10-21, com o telefone
     * quente na mão).
     */
    fun pararTudo() = run("parar tudo") {
        Prefs(getApplication()).motorParado = true
        val app = getApplication<Application>()
        val r = PararTudo.parar(app)
        // O arranque no boot também sai — mas só se houver root para o fazer.
        val bootOk = PararTudo.definirArranque(false)
        arranqueBoot = if (bootOk) false else arranqueBoot
        sessionId = null
        transcript.add(
            ChatLine(
                "system",
                if (r.tudoParado) app.getString(R.string.parar_tudo_feito_texto)
                else app.getString(R.string.parar_tudo_parcial, r.falhas.joinToString(", ")),
            ),
        )
        if (!bootOk && modeKind == DaemonController.Mode.DAEMON) {
            transcript.add(ChatLine("system", app.getString(R.string.arranque_boot_falhou)))
        }
        refreshStatus()
    }

    fun startDaemon() = run("arrancar daemon") {
        // Ligar de propósito limpa o «Parar tudo».
        Prefs(getApplication()).motorParado = false
        daemonInfo = controller.startDaemon()
        refreshStatus()
    }

    fun stopDaemon() = run("parar daemon") {
        daemonInfo = controller.stopDaemon()
    }

    fun restartEngine() = run("reiniciar motor") {
        controller.ensureConnected()
        controller.restartEngine()
        agentInfo = controller.ensureAcp().optJSONObject("agentInfo")?.toString() ?: ""
        refreshStatus()
    }

    // ---------------------------------------------------------------- chave

    fun refreshKeyStatus() = run("chave") {
        val st = controller.keyStatus()
        keyPresent = st.optBoolean("present")
        keyLength = st.optInt("length")
        keyUpdatedAt = st.optString("updatedAt")
    }

    /** A app envia a chave ao daemon (que corre como root) e esquece-a. */
    fun saveKey(value: String) = run("guardar chave") {
        val st = controller.setKey(value)
        keyPresent = st.optBoolean("present")
        keyLength = st.optInt("length")
        keyUpdatedAt = st.optString("updatedAt")
    }

    fun removeKey() = run("remover chave") {
        val st = controller.removeKey()
        keyPresent = st.optBoolean("present")
        keyLength = st.optInt("length")
    }

    // ---------------------------------------------------------------- conversa

    fun newSession() = run("nova sessão") {
        val res = controller.newSession()
        sessionId = res.optString("sessionId").takeIf { it.isNotBlank() }
        applyConfigOptions(res)
        transcript.clear()
        turnos = emptyList()
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_criada, sessionId?.take(8) ?: "?")))
        anotarAvisoMcp()
        loaded = true
        conversaAberta = true
        saveState()
    }

    fun send(text: String) = run("prompt") { enviarPrompt(text) }

    /**
     * Se o motor recusou a sessão por causa de um MCP que não responde e ela teve de correr sem
     * eles, di-lo no transcript — o dono tem de saber que os servidores que configurou não entraram
     * nesta sessão (ver `DaemonController.sessaoComMcp` e knowledge 134).
     */
    private fun anotarAvisoMcp() {
        controller.avisoMcp?.let {
            transcript.add(ChatLine("system", it))
            controller.limparAvisoMcp()
        }
    }

    /**
     * Fecha a **conversa aberta** e volta à lista. Não fecha a sessão no motor: é só navegação —
     * a sessão continua viva e a lista volta a mostrá-la com o realce de activa.
     */
    fun fecharConversa() {
        conversaAberta = false
        // A lista é o ecrã para onde se volta; tem de mostrar a conversa que se acabou de fechar.
        // Antes só a flag mudava e a lista só era relida pelo `LaunchedEffect(tab)` (ao trocar de
        // aba): uma conversa nova parecia ter desaparecido (apanhado no ensaio E2E de 2026-11-05).
        // Entra já na lista, com o que a app sabe; o daemon volta a dar a versão canónica quando a
        // lista for recarregada (troca de aba, arranque, etc.).
        val id = sessionId ?: return
        val existente = sessions.firstOrNull { it.id == id }
        val ultima = transcript.lastOrNull { it.role != "system" }?.text
            ?.replace(Regex("\\s+"), " ")?.trim()?.take(90).orEmpty()
        val linha = SessionRow(
            id = id,
            title = existente?.title ?: sessionTitles[id] ?: id.take(8),
            // Uma conversa que já estava na lista não salta para o topo só por a ter aberto e
            // fechado; uma nova entra com a hora actual (é a mais recente de todas).
            updatedAt = existente?.updatedAt ?: java.time.Instant.now().toString(),
            previa = ultima.ifBlank { existente?.previa.orEmpty() },
        )
        sessions = if (existente == null) {
            listOf(linha) + sessions
        } else {
            sessions.map { if (it.id == id) linha else it }
        }
    }

    /**
     * O corpo de um turno. Separado do `send` porque a **fila** tem de o esperar para só mandar a
     * tarefa seguinte quando a anterior acabar (o `run` não dá para esperar).
     */
    private suspend fun enviarPrompt(text: String) {
        val img = pendingImage
        if (text.isBlank() && img == null) return
        var sid = sessionId
        if (sid.isNullOrBlank()) {
            val res = controller.newSession()
            sid = res.optString("sessionId")
            sessionId = sid
            uso = null
            applyConfigOptions(res)
            anotarAvisoMcp()
        }
        val shown = when {
            img == null -> text
            text.isBlank() -> "[imagem: ${img.name}]"
            else -> "$text  [imagem: ${img.name}]"
        }
        // Primeiro prompt desta sessão → é o título que a lista mostra (o motor ainda não
        // expõe títulos no session/list; ver knowledge 97).
        if (sessionTitles[sid].isNullOrBlank() && shown.isNotBlank()) {
            val limpo = shown.replace(Regex("\\s+"), " ").trim()
            sessionTitles = sessionTitles + (sid to limpo.take(48) + if (limpo.length > 48) "…" else "")
        }
        transcript.add(ChatLine("user", shown))
        pendingImage = null
        loaded = true
        saveState()
        // Só regressa no fim do turno; as falhas ficam no transcript (não apenas na faixa
        // de erro), para se perceber o que aconteceu ao turno.
        try {
            controller.prompt(sid!!, text, img?.bytes, img?.mime ?: "image/png")
            // Se os MCP tiveram de ficar de fora para o turno correr, diz-se (ver knowledge 134).
            anotarAvisoMcp()
            // A telemetria do turno (passos, ferramentas, duração) é lida do registo da sessão:
            // o ACP não a manda (§64), o motor grava-a em disco (§82).
            carregarTurnos(sid!!)
            // Turno acabado. Com a app em segundo plano, avisa-se por notificação (é o que
            // permite lançar trabalho e ir fazer outra coisa).
            val resposta = transcript.lastOrNull { it.role == "assistant" }?.text.orEmpty()
            Notificacoes.fimDeTurno(
                getApplication(),
                getApplication<Application>().getString(R.string.notif_turno_titulo),
                resposta.ifBlank { getApplication<Application>().getString(R.string.notif_sem_texto) },
            )
        } catch (t: Throwable) {
            val msg = t.message ?: t::class.java.simpleName
            // O motor pode ter perdido a sessão (reinício, daemon novo, sessão fechada noutro
            // sítio). Sem isto, a app ficava a bater numa sessão que já não existe e **todos** os
            // turnos falhavam com «unknown session» — o utilizador não tem de saber o que é um
            // sessionId para voltar a trabalhar: abre-se sessão nova e repete-se o turno uma vez.
            if (msg.contains("unknown session", ignoreCase = true)) {
                transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_anterior_perdida)))
                val res = controller.newSession()
                val novo = res.optString("sessionId").takeIf { it.isNotBlank() }
                if (novo != null) {
                    sessionId = novo
                    applyConfigOptions(res)
                    uso = null
                    saveState()
                    try {
                        controller.prompt(novo, text, img?.bytes, img?.mime ?: "image/png")
                        carregarTurnos(novo)
                        val resposta = transcript.lastOrNull { it.role == "assistant" }?.text.orEmpty()
                        Notificacoes.fimDeTurno(
                            getApplication(),
                            getApplication<Application>().getString(R.string.notif_turno_titulo),
                            resposta.ifBlank { getApplication<Application>().getString(R.string.notif_sem_texto) },
                        )
                    } catch (t2: Throwable) {
                        transcript.add(ChatLine("error", getApplication<Application>().getString(R.string.turno_falhou_nova_sessao, explicaErroDoMotor(t2.message ?: t2::class.java.simpleName))))
                    }
                    return
                }
            }
            transcript.add(ChatLine("error", getApplication<Application>().getString(R.string.turno_falhou, explicaErroDoMotor(msg))))
            Notificacoes.fimDeTurno(
                getApplication(),
                getApplication<Application>().getString(R.string.notif_turno_titulo),
                getApplication<Application>().getString(R.string.notif_turno_falhou, msg),
            )
        }
    }

    // ---------------------------------------------------------------- anexos

    /** Lê a imagem escolhida pelo utilizador e guarda-a para o próximo prompt. */
    fun attachImage(uri: android.net.Uri) = run("anexar imagem") {
        val cr = getApplication<Application>().contentResolver
        val mime = cr.getType(uri) ?: "image/png"
        // O `lastPathSegment` do photo picker é um id numérico; o nome legível está na coluna
        // DISPLAY_NAME da MediaStore.
        val name = runCatching {
            cr.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "imagem"
        val bytes = cr.openInputStream(uri)?.use { it.readBytes() }
            ?: error("não consegui ler a imagem escolhida")
        pendingImage = PendingImage(bytes, mime, name)
    }

    fun clearImage() { pendingImage = null }

    // ---------------------------------------------------------------- eventos ACP

    private fun onEvent(obj: JSONObject) {
        if (obj.optString("method") != "session/update") return
        val params = obj.optJSONObject("params") ?: return
        val sid = params.optString("sessionId")
        if (sessionId != null && sid.isNotEmpty() && sid != sessionId) return
        val update = params.optJSONObject("update") ?: return
        // O consumo de contexto chega em cada turno. Grava-se logo: sem isto o medidor do cabeçalho
        // voltava vazio em cada arranque (só havia `saveState()` nos apêndices do transcript, que
        // acontecem antes de o número chegar).
        Uso.de(update)?.let { uso = it; saveState(); return }
        when (update.optString("sessionUpdate")) {
            "agent_message_chunk" -> append("assistant", textOf(update))
            "agent_thought_chunk" -> append("thought", textOf(update))
            "tool_call" -> transcript.add(
                ChatLine(
                    "tool",
                    update.optString("title", "ferramenta"),
                    update.optString("toolCallId"),
                    estado = update.optString("status").ifBlank { "in_progress" },
                    // O ACP manda os argumentos em `rawInput` (no bash, o comando). Guardá-lo é o
                    // que deixa abrir cada ferramenta no grupo e ver o que ela correu.
                    entrada = formatarEntradaDaFerramenta(update.opt("rawInput")),
                ),
            )
            "tool_call_update" -> {
                val id = update.optString("toolCallId")
                val idx = transcript.indexOfFirst { it.toolId == id }
                if (idx >= 0) {
                    val old = transcript[idx]
                    val status = update.optString("status", "")
                    val saida = textoDaSaidaDaFerramenta(update.optJSONArray("content"))
                    // O estado passa a ser campo próprio (o cartão mostra-o no chip), em vez de
                    // texto colado ao nome da ferramenta. O resultado chega aqui, no fim.
                    transcript[idx] = old.copy(
                        estado = status.ifBlank { old.estado },
                        done = status == "completed" || status == "failed",
                        saida = saida.ifBlank { old.saida },
                    )
                }
            }
        }
    }

    /**
     * Nome de uma opção de configuração do motor, traduzido quando é uma das conhecidas.
     *
     * O protocolo traz «Model» e «Reasoning effort» em inglês, e essas duas apareciam assim na UI
     * portuguesa (visto no S10+ em 2026-10-15). Uma opção desconhecida fica com o nome que vier —
     * é melhor mostrar o que o motor mandou do que inventar.
     */
    private fun nomeDaOpcao(id: String, nomeDoMotor: String): String = when (id) {
        "model" -> getApplication<Application>().getString(R.string.config_modelo)
        "reasoning_effort" -> getApplication<Application>().getString(R.string.config_esforco)
        else -> nomeDoMotor
    }

    /** Guarda as `configOptions` que o motor devolve em session/new, resume e set_config_option. */
    /**
     * Nome de uma opção de autorização, traduzido pelo `kind` do protocolo.
     *
     * O motor manda «Allow once» e «Reject» em inglês, que apareciam assim numa app portuguesa
     * (visto no S10+ em 2026-10-15). Um `kind` desconhecido fica com o nome que vier.
     */
    private fun nomeDaOpcaoDePermissao(kind: String, nomeDoMotor: String): String {
        val s = getApplication<Application>()
        return when (kind) {
            "allow_once" -> s.getString(R.string.autorizacao_permitir_uma)
            "allow_always" -> s.getString(R.string.autorizacao_permitir_sempre)
            "reject_once", "reject_always" -> s.getString(R.string.autorizacao_recusar)
            else -> nomeDoMotor
        }
    }

    private fun applyConfigOptions(res: JSONObject?) {
        val arr = res?.optJSONArray("configOptions") ?: return
        val out = ArrayList<ConfigOption>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val choices = ArrayList<ConfigChoice>()
            val opts = o.optJSONArray("options") ?: JSONArray()
            for (j in 0 until opts.length()) {
                val e = opts.optJSONObject(j) ?: continue
                val nested = e.optJSONArray("options")
                if (nested != null) {
                    // forma agrupada: {group, name, options:[{value,name}]}
                    val group = e.optString("group", e.optString("name"))
                    for (k in 0 until nested.length()) {
                        val sub = nested.optJSONObject(k) ?: continue
                        choices.add(ConfigChoice(sub.optString("value"), group + ": " + sub.optString("name")))
                    }
                } else if (e.has("value")) {
                    choices.add(ConfigChoice(e.optString("value"), e.optString("name", e.optString("value"))))
                }
            }
            out.add(
                ConfigOption(
                    id = o.optString("id"),
                    // O motor manda os nomes das opções em inglês («Model», «Reasoning effort»).
                    // Conhecem-se os dois que existem e traduzem-se; o resto fica como vier.
                    name = nomeDaOpcao(o.optString("id"), o.optString("name", o.optString("id"))),
                    currentValue = o.optString("currentValue"),
                    choices = choices,
                ),
            )
        }
        configOptions = out
        saveState()
    }

    /**
     * A lista de conversas. A base é o **disco** (o daemon lê os ficheiros das sessões), e não o
     * `session/list` do motor: esse é instável — depois de um reinício chegou a listar 24 de 78
     * sessões, e nunca traz título nem data (knowledge 135). Sem daemon (modo embutido) cai-se no
     * que o motor souber, que é o melhor que há nesse modo.
     *
     * A ordem é a do WhatsApp: a conversa mexida mais recentemente em cima.
     */
    fun refreshSessions() = run("sessões") {
        val meta = runCatching { controller.sessionMeta() }.getOrNull()
        val doDisco = meta?.optJSONArray("sessions")
        val rows = ArrayList<SessionRow>()
        val titulos = HashMap<String, String>()

        if (doDisco != null && doDisco.length() > 0) {
            for (i in 0 until doDisco.length()) {
                val o = doDisco.optJSONObject(i) ?: continue
                val id = o.optString("sessionId").takeIf { it.isNotBlank() } ?: continue
                val doMotor = o.optString("title").takeIf { it.isNotBlank() }
                if (doMotor != null) titulos[id] = doMotor
                rows.add(
                    SessionRow(
                        id = id,
                        title = doMotor ?: sessionTitles[id] ?: id.take(8),
                        updatedAt = o.optString("updatedAt"),
                        previa = o.optString("preview").orEmpty(),
                    ),
                )
            }
        } else {
            val res = runCatching { controller.listSessions(controller.workspace) }.getOrNull()
            val arr = res?.optJSONArray("sessions")
            for (i in 0 until (arr?.length() ?: 0)) {
                val o = arr!!.optJSONObject(i) ?: continue
                val id = o.optString("sessionId")
                rows.add(
                    SessionRow(
                        id = id,
                        title = o.optString("title").takeIf { it.isNotBlank() }
                            ?: sessionTitles[id]
                            ?: id.take(8),
                        updatedAt = o.optString("updatedAt"),
                    ),
                )
            }
        }

        // O título do motor entra no mapa da app: é ele que o cabeçalho da conversa mostra, e
        // sobrevive ao arranque (o do motor é curto e legível; o derivado do prompt é maior).
        if (titulos.isNotEmpty()) sessionTitles = sessionTitles + titulos
        sessions = rows.sortedByDescending { it.updatedAt }
    }

    /** Retoma uma sessão; o transcript local é substituído pelo da sessão escolhida. */
    fun resumeSession(id: String) = run("retomar") {
        val jaEraEsta = id == sessionId
        // «session is already active» **não é falha**: o motor tem um cliente ACP de cada vez e a
        // app retoma a sessão dela ao ligar-se, por isso tocar na conversa que já está em uso
        // caía aqui. Sem isto, abrir a conversa activa dava erro e não abria nada (visto no S10+
        // em 2026-10-15). E, sendo a mesma, o transcript em memória já é o dela: não se apaga.
        val res = try {
            controller.resumeSession(id, controller.workspace)
        } catch (t: Throwable) {
            if (!isSessionAlreadyActive(t)) throw t
            null
        }
        sessionId = id
        res?.let { applyConfigOptions(it) }
        if (!jaEraEsta) {
            transcript.clear()
            transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_retomada, id.take(8))))
            carregarHistorico(id)
        } else {
            // Já era esta: o transcript em memória serve, mas a telemetria pode faltar (app
            // acabada de abrir, modo trocado). Lê-se do registo.
            carregarTurnos(id)
        }
        anotarAvisoMcp()
        conversaAberta = true
        saveState()
    }

    /**
     * Enche o transcript com o que já estava escrito na sessão.
     *
     * É a única forma de abrir uma conversa antiga: o ACP não tem `session/load` (o `dsh-acp`
     * recusa-o), mas o daemon lê o ficheiro da sessão e devolve os eventos na mesma forma em que
     * eles chegaram em direto. Sem isto, tocar numa conversa antiga mostrava só «sessão X retomada».
     *
     * Falhar não é fatal: fica-se com a nota do `resumeSession` e a conversa continua utilizável.
     */
    private suspend fun carregarHistorico(id: String) {
        val res = runCatching { controller.sessionHistory(id) }.getOrNull() ?: return
        val lido = Historico.ler(res)
        if (lido.linhas.isEmpty()) return // sessão sem conversa gravada: fica a nota do resume
        transcript.clear()
        if (lido.truncado) {
            transcript.add(
                ChatLine(
                    "system",
                    getApplication<Application>().getString(R.string.historico_truncado, lido.total),
                ),
            )
        }
        transcript.addAll(lido.linhas)
        carregarTurnos(id)
    }

    /**
     * Lê do daemon os turnos da conversa e guarda os últimos.
     *
     * Repete uma vez, 800 ms depois, quando ainda não há nenhum turno fechado: o motor escreve o
     * registo em lotes e a primeira leitura pode apanhar o ficheiro a meio do turno que acabou de
     * terminar. Não falhar é o normal (modo sem daemon, ficheiro ainda vazio): a lista fica vazia e
     * a linha de telemetria simplesmente não aparece.
     */
    private suspend fun carregarTurnos(id: String, repetir: Boolean = true) {
        val lista = runCatching { Turno.lista(controller.sessionTurns(id)) }.getOrDefault(emptyList())
        if (lista.none { it.ms != null } && repetir) {
            kotlinx.coroutines.delay(800)
            carregarTurnos(id, repetir = false)
            return
        }
        // Só os últimos: é um indicador, não um relatório (o cartão do Resumo mostra seis).
        turnos = lista.takeLast(6)
    }

    /**
     * Fecha uma sessão. Se for a sessão actual, a app fica sem sessão (a próxima mensagem cria
     * uma nova) — é mais honesto do que continuar a escrever numa sessão fechada.
     */
    fun closeSession(id: String) = run("fechar sessão") {
        // O ACP só fecha sessões activas (o motor responde "unknown session" às do histórico),
        // por isso a app diz isso mesmo em vez de mostrar o erro cru do motor.
        if (id != sessionId) {
            error("o motor só fecha a sessão activa — toca na linha para a retomares primeiro")
        }
        controller.closeSession(id)
        sessoesActivas.remove(id)
        if (id == sessionId) {
            sessionId = null
            conversaAberta = false
            turnos = emptyList()
            // Sem isto, o arranque seguinte (ou a troca de modo) voltava a retomar a sessão
            // que acabámos de fechar — verificado em teste.
            controller.forgetLastSession()
            transcript.clear()
            transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_fechada_nova, id.take(8))))
        } else {
            transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_fechada, id.take(8))))
        }
        saveState()
        refreshSessions()
    }

    /**
     * Apaga uma conversa (toque longo na lista). Se for a que está aberta, fecha-a primeiro: o motor
     * tem de largar o ficheiro antes de ele desaparecer.
     */
    fun apagarSessao(id: String) = run("apagar conversa") {
        if (id == sessionId) {
            runCatching { controller.closeSession(id) }
            sessionId = null
            conversaAberta = false
            controller.forgetLastSession()
            transcript.clear()
        }
        controller.deleteSession(id)
        // A lista deixa de a ter: some já, sem esperar por uma ida ao disco.
        sessions = sessions.filterNot { it.id == id }
        sessionTitles = sessionTitles - id
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.sessao_apagada, id.take(8))))
        saveState()
        refreshSessions()
    }

    /** Muda modelo/esforço e o motor devolve as opções actualizadas. */
    /**
     * Escolhe o modo e, se for root, **sonda-o agora** — é aqui que o diálogo do Magisk faz
     * sentido: o utilizador acabou de dizer que quer root, e a app explica-o no cartão ao lado.
     */
    fun escolherModo(kind: DaemonController.Mode) {
        rootOk = null
        rootNegado = false
        // A partir daqui a escolha é do utilizador: a sugestão do assistente não a volta a mudar.
        Prefs(getApplication()).modoEscolhido = true
        switchMode(kind)
        // Escolher root é o momento em que o diálogo do Magisk faz sentido: o utilizador acabou de
        // o pedir. Escolher Shizuku faz aparecer o aviso da permissão (o `switchMode` já lá chega).
        if (kind == DaemonController.Mode.DAEMON) refreshStatus(consultarSistema = true)
        else refreshStatus()
    }

    /**
     * Sugere o modo que este telefone já permite — **sem** pedir root a ninguém.
     *
     * O `Prefs.mode` nascia em `"daemon"` (root), e o passo 2 do assistente marca o Shizuku como
     * RECOMENDADO sem o escolher: num telefone sem root, o primeiro «Continuar» levava ao caminho
     * errado (READINESS, P1). A ordem é a do que não pede nada: Shizuku (se estiver a correr),
     * root (se houver Magisk), embutido (sempre possível).
     *
     * Só corre uma vez e só enquanto o utilizador não escolheu — uma sugestão que se impõe a cada
     * abertura do assistente seria pior do que nenhuma.
     */
    fun sugerirModo() {
        val p = Prefs(getApplication())
        if (p.modoEscolhido || p.wizardConcluido) return
        if (modoSugerido) return
        modoSugerido = true
        val kind = when {
            controller.shizukuAvailable() -> DaemonController.Mode.SHIZUKU
            RootShell.magiskInstalado(getApplication()) -> DaemonController.Mode.DAEMON
            else -> DaemonController.Mode.EMBEDDED
        }
        if (kind != modeKind) switchMode(kind)
    }

    /** A sugestão do modo já correu nesta sessão (não se repete a cada recomposição). */
    private var modoSugerido = false

    /** Pede a permissão de notificações — só quando o utilizador liga a capacidade. */
    fun pedirNotificacoes(activity: android.app.Activity) {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            activity.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            activity.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    fun chooseOption(configId: String, value: String) = run("opção") {
        val sid = sessionId ?: error("sem sessão activa")
        val res = controller.setConfigOption(sid, configId, value)
        applyConfigOptions(res)
        configPicker = null
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.opcao_definida, configId, value.take(60))))
        saveState()
    }

    /** Recarrega os interruptores de capacidades e o registo de auditoria. */
    fun refreshCapabilities() {
        val p = Prefs(getApplication())
        capabilityToggles = HostCapabilities.CAPABILITIES.associateWith { p.isCapabilityAllowed(it) }
        audit = p.auditList()
    }

    fun setCapability(capability: String, allowed: Boolean) {
        Prefs(getApplication()).setCapabilityAllowed(capability, allowed)
        refreshCapabilities()
    }

    fun definirYoloMode(ligado: Boolean) {
        Prefs(getApplication()).yoloMode = ligado
        yoloMode = ligado
    }

    /**
     * Experiência decisiva do flavor "in-app": com targetSdk 35, o directório privado é
     * noexec, mas o `nativeLibraryDir` (onde a APK extrai os jniLibs) é executável. Se
     * isto devolver a versão do Node, o motor pode correr dentro da app sem root.
     */
    fun testEmbeddedNode() = run("teste embutido") {
        val dir = File(getApplication<Application>().applicationInfo.nativeLibraryDir)
        val node = File(dir, "libnode.so")
        if (!node.isFile) {
            embedTest = getApplication<Application>().getString(R.string.embed_libnode_ausente)
            return@run
        }
        embedTest = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                // A AGP só empacota `lib*.so`, portanto os sonames versionados do runtime
                // (libz.so.1, libcrypto.so.3, …) vão embarcados com alias. Aqui
                // reconstruímos os nomes verdadeiros com symlinks no nosso filesDir: o
                // dlopen segue o link e o alvo (nativeLibraryDir) é executável.
                val farm = File(getApplication<Application>().filesDir, "embed-lib").apply { mkdirs() }
                getApplication<Application>().assets.open("embed-libs.txt").bufferedReader().forEachLine { line ->
                    val parts = line.trim().split("=")
                    if (parts.size != 2) return@forEachLine
                    val link = File(farm, parts[0])
                    val target = File(dir, parts[1])
                    if (!target.isFile) return@forEachLine
                    if (link.exists()) link.delete()
                    runCatching { java.nio.file.Files.createSymbolicLink(link.toPath(), target.toPath()) }
                        .onFailure { runCatching { target.copyTo(link, overwrite = true) } }
                }
                val proc = ProcessBuilder(node.absolutePath, "-v")
                    .apply { environment()["LD_LIBRARY_PATH"] = farm.absolutePath }
                    .redirectErrorStream(true)
                    .start()
                val out = proc.inputStream.bufferedReader().readText().trim()
                val ended = proc.waitFor(20, java.util.concurrent.TimeUnit.SECONDS)
                if (!ended) proc.destroyForcibly()
                "libnode.so executou: ${out.ifBlank { "(sem saída)" }}  [exit ${proc.exitValue()}, farm ${farm.list()?.size ?: 0} libs]"
            }.getOrElse { "falhou: ${it.message}" }
        }
    }

    /** Áreas onde o agente pode escrever sem pedir autorização (uma por linha). */
    fun saveAllowedRoots() = run("áreas permitidas") {
        val res = controller.saveAllowedRoots(allowedRootsText.trim())
        allowedRootsSaved = "gravado (" + res.optString("mode") + "): " +
            allowedRootsText.trim().lines().filter { it.isNotBlank() }.joinToString(", ")
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.areas_actualizadas)))
    }

    fun clearAudit() {
        Prefs(getApplication()).auditClear()
        refreshCapabilities()
    }

    /**
     * Pedidos que vêm do motor: `session/request_permission` (aprovação do utilizador) e
     * `host.call` (o agente quer uma capacidade Android — notificação, ecrã, toque…).
     */
    private fun onRequest(obj: JSONObject) {
        val method = obj.optString("method")

        if (method == "host.call") {
            val rawId: Any = obj.opt("id") ?: return
            val params = obj.optJSONObject("params") ?: JSONObject()
            val capability = params.optString("capability")
            val args = params.optJSONObject("params") ?: JSONObject()
            viewModelScope.launch {
                val result = runCatching { caps.execute(capability, args) }
                runCatching {
                    controller.client.respond(
                        rawId,
                        result.getOrElse { e ->
                            JSONObject().put("error", JSONObject().put("code", -32000).put("message", e.message ?: "falhou"))
                        },
                    )
                }
                if (result.isFailure) {
                    transcript.add(ChatLine("error", getApplication<Application>().getString(R.string.capacidade_erro, capability, result.exceptionOrNull()?.message ?: "?")))
                }
                refreshCapabilities()
                saveState()
            }
            return
        }

        if (method != "session/request_permission") {
            // Desconhecido mas com id: responder "cancelled" para não pendurar o turno.
            viewModelScope.launch {
                runCatching { controller.client.respond(obj.optInt("id"), JSONObject().put("outcome", "cancelled")) }
            }
            return
        }
        val params = obj.optJSONObject("params") ?: return
        val tool = params.optJSONObject("toolCall")
        val opts = params.optJSONArray("options")
        val list = ArrayList<Pair<String, String>>()
        val opcoesDoMotor = ArrayList<OpcaoDePermissao>()
        if (opts != null) {
            for (i in 0 until opts.length()) {
                val o = opts.optJSONObject(i) ?: continue
                // Os nomes vêm do motor em inglês («Allow once», «Reject»). Traduzem-se pelo
                // `kind`, que é estável; um `kind` desconhecido fica com o nome que vier.
                val id = o.optString("optionId")
                val kind = o.optString("kind")
                val nome = nomeDaOpcaoDePermissao(kind, o.optString("name", kind))
                opcoesDoMotor.add(OpcaoDePermissao(id, kind, nome))
                list.add(id to nome)
            }
        }
        // O que o agente quer correr. O motor manda `toolCall.toolCallId` e (desde o patch à
        // `dsh-acp`) o `title` e o `rawInput`; no caso da guarda de caminhos o `rawInput` traz o
        // comando e os caminhos a sério. Sem isto o painel dizia «O agente quer correr:» e nada
        // por baixo -- decidia-se às cegas (visto no S10+ em 2026-10-15).
        val raw = tool?.optJSONObject("rawInput")
        val comando = raw?.optString("command").orEmpty().trim()
        val naAreaPermitida = raw?.optJSONArray("paths")?.let { arr ->
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
        } ?: emptyList()
        // `optString` devolve "" (não null) quando a chave não existe: o `?:` antigo nunca
        // disparava e o título ficava vazio. Daí o `ifBlank`.
        val motorTitulo = tool?.optString("title").orEmpty().trim()
        val titulo = comando.ifBlank { motorTitulo }.ifBlank {
            getApplication<Application>().getString(R.string.autorizacao_sem_detalhe)
        }
        val detalhe = when {
            naAreaPermitida.isNotEmpty() -> getApplication<Application>()
                .getString(R.string.autorizacao_fora_da_area, naAreaPermitida.joinToString(", "))
            raw != null && raw.length() > 0 -> raw.toString().take(600)
            else -> ""
        }
        val carimbo = java.text.SimpleDateFormat("dd/MM HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val caminhos = naAreaPermitida.joinToString(", ")
        val permitirId = if (yoloMode) idParaAutorizarAutomaticamente(opcoesDoMotor) else null
        if (permitirId != null) {
            // Modo YOLO: responde já ao motor, sem painel nem notificação. Fica na conversa e no
            // registo tal como um pedido respondido à mão, para se poder reconstruir o que correu.
            Prefs(getApplication()).auditAdd("$carimbo  aprovação automática (YOLO)  ${titulo.ifBlank { "?" }}  $caminhos")
            transcript.add(
                ChatLine(
                    "system",
                    getApplication<Application>().getString(R.string.autorizacao_automatica, titulo.ifBlank { "?" }),
                ),
            )
            val rawId: Any = obj.opt("id") ?: return
            viewModelScope.launch {
                runCatching {
                    controller.client.respond(
                        rawId,
                        JSONObject().put(
                            "outcome",
                            JSONObject().put("outcome", "selected").put("optionId", permitirId),
                        ),
                    )
                }.onFailure { e ->
                    transcript.add(ChatLine("error", e.message ?: "YOLO: falhou responder ao pedido de autorização"))
                }
                refreshCapabilities()
            }
            return
        }
        Prefs(getApplication()).auditAdd("$carimbo  aprovação  ${titulo.ifBlank { "?" }}  $caminhos")
        approval = PendingApproval(
            requestId = obj.optInt("id"),
            title = titulo,
            detail = detalhe,
            options = list,
        )
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.autorizacao_pedido, titulo.ifBlank { "?" })))
        // Com a app em segundo plano ninguém vê o diálogo: o turno fica à espera em silêncio.
        val app = getApplication<Application>()
        Notificacoes.pedidoDeAutorizacao(
            app,
            getApplication<Application>().getString(R.string.notif_autorizacao_titulo),
            getApplication<Application>().getString(R.string.notif_autorizacao_texto, (tool?.optString("title") ?: "?")),
        )
    }

    /** Resposta ao pedido de aprovação. `optionId` nulo = cancelar o turno. */
    fun answerApproval(optionId: String?) = run("aprovação") {
        val req = approval ?: return@run
        approval = null
        Notificacoes.cancelarPedidoDeAutorizacao(getApplication())
        val outcome = if (optionId == null) {
            JSONObject().put("outcome", "cancelled")
        } else {
            JSONObject().put("outcome", JSONObject().put("outcome", "selected").put("optionId", optionId))
        }
        controller.client.respond(req.requestId, outcome)
        // O `optionId` não nulo também pode ser uma recusa («Recusar» escolhido no painel): a
        // linha tem de dizer o que aconteceu, não «autorizado» por o pedido ter tido resposta.
        val recusou = optionId == null || optionId.contains("reject", ignoreCase = true)
        transcript.add(ChatLine("system", if (recusou) "pedido recusado" else "autorizado"))
    }

    /** Interrompe o turno em curso (ACP `session/cancel`). */
    fun cancelTurn() = run("cancelar") {
        val sid = sessionId ?: return@run
        controller.client.notify("session/cancel", JSONObject().put("sessionId", sid))
        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.turno_cancelado)))
    }

    private fun textOf(update: JSONObject): String =
        update.optJSONObject("content")?.optString("text", "") ?: ""

    /**
     * O motor recusa `session/resume` quando a sessão já está activa ("Invalid params: session
     * is already active: …"). Não é uma falha: é o estado que queríamos atingir. Tratar isto
     * como erro enchia o log do motor de resumes recusados sem nada de errado acontecer.
     */
    /**
     * Traduz o erro do motor para algo que se possa ler num telefone.
     *
     * O motor responde em inglês técnico e fala de coisas que não existem nesta app — por exemplo
     * «the web Models page writes it» e «the launching environment». Quem está a segurar o telefone
     * não tem como saber o que isso é nem onde fica (visto no S10+ em 2026-10-15). Os casos
     * conhecidos ganham uma frase da app; o resto fica contido, sem dominar o ecrã.
     */
    private fun explicaErroDoMotor(msg: String): String {
        val m = msg.lowercase()
        return when {
            m.contains("no api key") || m.contains("api key") && m.contains("store") ->
                getApplication<Application>().getString(R.string.erro_sem_chave)
            // **Primeiro** o canal local: um `ConnectException` do socket diz «failed to connect
            // to /127.0.0.1:39733» e caía na regra da rede — a app dizia «o telefone está sem
            // ligação à internet» com o daemon parado (visto no S10+ em 2026-10-21). O `127.0.0.1`
            // é o que separa «a minha porta está fechada» de «a rede do telefone caiu».
            m.contains("127.0.0.1") || m.contains("econnrefused") ||
                m.contains("connection refused") || m.contains("ligação recusada") ->
                getApplication<Application>().getString(R.string.erro_daemon_parado)
            m.contains("network is unreachable") || m.contains("unknownhost") ||
                m.contains("transport failed") || m.contains("failed to connect") ->
                getApplication<Application>().getString(R.string.erro_sem_rede)
            m.contains("401") || m.contains("unauthorized") || m.contains("invalid api key") ->
                getApplication<Application>().getString(R.string.erro_chave_recusada)
            // Falhas de transporte: são a app a falar consigo própria, mas aparecem na faixa.
            m.contains("ligação ao motor caiu") || m.contains("sem ligação ao motor") ->
                getApplication<Application>().getString(R.string.erro_ligacao_caiu)
            m.contains("motor não está a correr") || m.contains("motor não respondeu") ->
                getApplication<Application>().getString(R.string.erro_motor_em_baixo)
            else -> getApplication<Application>().getString(R.string.erro_do_motor, msg.take(300))
        }
    }

    private fun isSessionAlreadyActive(t: Throwable): Boolean =
        t.message?.contains("already active", ignoreCase = true) == true

    /**
     * A sessão que a app guardou já não existe no motor.
     *
     * Distingue-se de uma queda de ligação a meio (essa é transitória e vale a pena repetir) e de
     * «já está activa» (essa é sucesso). Sem esta distinção, o laço de reconexão repetia o mesmo id
     * morto para sempre.
     */
    private fun sessaoJaNaoExiste(t: Throwable): Boolean {
        val m = t.message.orEmpty().lowercase()
        if (m.contains("already active")) return false
        if (m.contains("ligação ao motor caiu") || m.contains("sem ligação")) return false
        return m.contains("unknown session") ||
            m.contains("session not found") ||
            m.contains("sessão não existe") ||
            (m.contains("session") && m.contains("invalid"))
    }

    /** Chips só com o que estava guardado (sem escolhas) — usado quando o motor recusa o resume. */
    private fun restoreChips(model: String?, effort: String?) {
        val out = ArrayList<ConfigOption>()
        if (!model.isNullOrBlank()) {
            // O valor do modelo é uma tupla JSON (["provider","modelo"]) — mostrar só o modelo.
            val label = runCatching {
                val a = JSONArray(model)
                a.optString(a.length() - 1)
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: model
            out.add(ConfigOption("model", getApplication<Application>().getString(R.string.config_modelo), model, listOf(ConfigChoice(model, label))))
        }
        if (!effort.isNullOrBlank()) {
            val label = effort.replaceFirstChar { it.uppercase() }
            out.add(ConfigOption("reasoning_effort", getApplication<Application>().getString(R.string.config_esforco), effort, listOf(ConfigChoice(effort, label))))
        }
        if (out.isNotEmpty()) configOptions = out
    }

    /** Persiste o essencial (sessão, opções e transcript) no armazenamento privado. */
    fun saveState() {
        val model = configOptions.firstOrNull { it.id == "model" }?.currentValue
        val effort = configOptions.firstOrNull { it.id == "reasoning_effort" }?.currentValue
        store.save(sessionId, controller.workspace, model, effort, transcript, sessionTitles, uso)
    }

    private fun append(role: String, chunk: String) {
        if (chunk.isEmpty()) return
        val last = transcript.lastOrNull()
        if (last != null && last.role == role) {
            transcript[transcript.size - 1] = last.copy(text = last.text + chunk)
        } else {
            transcript.add(ChatLine(role, chunk))
        }
        saveState()
    }

    // ---------------------------------------------------------------- utilitário

    init {
        // A fila é lida do ficheiro ao arrancar: sem isto, `tarefas` ficava vazio e a fila parecia
        // perdida depois de fechar a app — que é exactamente o que ela existe para evitar.
        tarefas = fila.todas
        // Vigia a acessibilidade a cada 5 s: se cair a meio da sessão, avisa na conversa (e por
        // notificação, se a app não estiver à frente). Sem isto o agente só o descobre ao falhar.
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(5000)
                val agora = CachaloteAccessibilityService.isEnabled()
                accessibilityOn = agora
                // A faixa do campo de escrita (ROADMAP G5): só para quem já a teve ligada — os
                // outros fizeram uma escolha, não perderam nada.
                val p = Prefs(getApplication())
                if (agora) {
                    p.a11yJaEsteveLigada = true
                    if (p.a11yAvisoDispensado) p.a11yAvisoDispensado = false
                    // Se voltar a cair mais tarde, vale a pena tentar outra vez automatizar.
                    a11yAutoTentada.set(false)
                }
                a11yAviso = !agora && p.a11yJaEsteveLigada && !p.a11yAvisoDispensado
                if (!agora) runCatching { tentarLigarAcessibilidadeAutomatica() }
                if (vigia.observar(agora) != null) {
                    val app = getApplication<Application>()
                    transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.acessibilidade_caiu)))
                    // Persistir: o aviso tem de sobreviver a fechar e reabrir a app (foi por não
                    // gravar que ele não aparecia na leitura do instantâneo).
                    saveState()
                    Notificacoes.acessibilidadeDesligada(
                        app,
                        getApplication<Application>().getString(R.string.notif_acessibilidade_titulo),
                        getApplication<Application>().getString(R.string.notif_acessibilidade_texto),
                    )
                } else if (agora && vigia.ligada) {
                    // Voltou a ligar-se depois de ter caído: diz-se uma vez, sem alarme.
                    if (vigia.quedas > 0 && transcript.lastOrNull()?.text == getApplication<Application>().getString(R.string.acessibilidade_caiu)) {
                        transcript.add(ChatLine("system", getApplication<Application>().getString(R.string.acessibilidade_voltou)))
                        saveState()
                    }
                }
            }
        }
    }

    private fun run(label: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            busy = true
            error = ""
            try {
                block()
            } catch (t: Throwable) {
                // A faixa de erro é lida por uma pessoa: passa pelo mesmo tradutor dos turnos, para
                // não mostrar o inglês do motor nem o jargão de transporte em bruto.
                error = "$label: " + explicaErroDoMotor(t.message ?: t::class.java.simpleName)
                // Falta a permissão do Shizuku? A UI pede-a sozinha (ver `precisoPermissaoShizuku`).
                if (error.contains("permissão do Shizuku")) precisoPermissaoShizuku = true
            } finally {
                busy = false
            }
        }
    }
}
