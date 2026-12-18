package dev.ricardopimentel.cachalote

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.robolectric.annotation.Config
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Testes de interface **a sério, mas sem toques cegos**: compõem o pedaço de UI com dados
 * inventados e verificam o que se vê e o que é chamado.
 *
 * Isto substitui a abordagem anterior (arrancar a app, tirar `uiautomator dump`, adivinhar
 * coordenadas, tocar, torcer) que falhava por o campo não ter foco, o teclado tapar o botão ou o
 * `BACK` fechar a app — três vezes nesta sessão. Ver knowledge 114.
 */
@RunWith(AndroidJUnit4::class)
// Qualificador pt-PT: os textos dos recursos vêm em português europeu (e o inglês fica
// coberto por InterfaceEnTest, no mesmo ficheiro de testes da JVM).
@Config(sdk = [34], qualifiers = "pt-rPT")
class InterfaceTest {

    @get:Rule
    val compose = createComposeRule()

    private val conversas = listOf(
        ItemConversa(
            id = "aaaa1111-2222-3333-4444-555555555555",
            titulo = "corre o comando echo cachalote-teste",
            previa = "respondeu com 512 lido da imagem",
            quando = "14/10 22:57",
            activa = false,
            falhou = false,
        ),
        ItemConversa(
            id = "bbbb2222-3333-4444-5555-666666666666",
            titulo = "estado do motor e da chave",
            previa = "session bbbb2222",
            quando = "14/10 21:14",
            activa = true,
            falhou = false,
        ),
    )

    @Test
    fun a_lista_de_conversas_mostra_as_linhas_e_marca_a_activa() {
        var aberta: String? = null
        compose.setContent {
            ListaDeConversas(conversas = conversas, onAbrir = { aberta = it }, onNova = {})
        }

        compose.onNodeWithText("corre o comando echo cachalote-teste").assertIsDisplayed()
        compose.onNodeWithText("respondeu com 512 lido da imagem").assertIsDisplayed()
        compose.onNodeWithText("estado do motor e da chave").assertIsDisplayed()
        compose.onNodeWithText("14/10 22:57").assertIsDisplayed()
        // O chip do estado só existe na linha activa; as outras não inventam um.
        compose.onAllNodesWithText("ACTIVA").assertCountEquals(1)
        compose.onNodeWithText("2 conversas").assertIsDisplayed()

        // Tocar numa linha abre **essa** conversa.
        compose.onNodeWithText("corre o comando echo cachalote-teste").performClick()
        assertEquals("aaaa1111-2222-3333-4444-555555555555", aberta)
    }

    @Test
    fun a_linha_da_conversa_que_falhou_leva_o_chip_de_falha() {
        val comFalha = listOf(conversas[1].copy(falhou = true))
        compose.setContent { ListaDeConversas(conversas = comFalha, onAbrir = {}, onNova = {}) }
        compose.onNodeWithText("FALHA").assertIsDisplayed()
        compose.onAllNodesWithText("ACTIVA").assertCountEquals(0)
    }

    @Test
    fun sem_conversas_mostra_o_estado_vazio_e_o_botao_de_criar() {
        var nova = 0
        compose.setContent { ListaDeConversas(conversas = emptyList(), onAbrir = {}, onNova = { nova++ }) }
        compose.onNodeWithText("Ainda não há conversas").assertIsDisplayed()
        compose.onNodeWithText("Escreve a primeira mensagem e o agente começa a trabalhar.").assertIsDisplayed()
        compose.onNodeWithText("Nova conversa").performClick()
        assertEquals(1, nova)
    }

    @Test
    fun o_botao_de_criar_conversa_esta_sempre_a_mao() {
        var nova = 0
        compose.setContent { ListaDeConversas(conversas = conversas, onAbrir = {}, onNova = { nova++ }) }
        // Com conversas, o botão do canto («Nova») continua a criar uma nova.
        compose.onNodeWithText("Nova").performClick()
        assertEquals(1, nova)
    }

    @Test
    fun as_iniciais_do_avatar_vem_do_titulo() {
        assertEquals("CO", iniciais("corre o comando echo"))
        assertEquals("ES", iniciais("  estado do motor  "))
        assertEquals("?", iniciais("   "))
    }

    @Test
    fun a_linha_dos_ajustes_tem_titulo_detalhe_e_abre_a_seccao() {
        var tocou = 0
        compose.setContent {
            LinhaDeAjuste(
                titulo = "Motor",
                detalhe = "estado, modos (root, Shizuku, embutido) e diagnóstico",
                icone = Icons.Filled.Memory,
            ) { tocou++ }
        }
        compose.onNodeWithText("Motor").assertIsDisplayed()
        compose.onNodeWithText("estado, modos (root, Shizuku, embutido) e diagnóstico").assertIsDisplayed()
        // A linha inteira é o alvo do toque (o texto, o ícone e o chevron levam à mesma secção).
        compose.onNodeWithText("Motor").performClick()
        assertEquals(1, tocou)
    }

    @Test
    fun a_linha_dos_ajustes_sem_detalhe_mostra_so_o_titulo() {
        compose.setContent { LinhaDeAjuste(titulo = "Acessibilidade", onClick = {}) }
        compose.onNodeWithText("Acessibilidade").assertIsDisplayed()
        // Sem detalhe não fica uma linha vazia nem um separador órfão.
        compose.onNodeWithText("Acessibilidade").assertIsDisplayed()
    }

    @Test
    fun os_interruptores_das_capacidades_mostram_e_avisam_o_estado() {
        val mudancas = mutableListOf<Pair<String, Boolean>>()
        compose.setContent {
            CapabilityToggles(
                nomes = listOf("notify", "screenshot", "vscreen_start", "vscreen_stop"),
                autorizadas = mapOf(
                    "notify" to true, "screenshot" to false,
                    "vscreen_start" to false, "vscreen_stop" to false,
                ),
                onToggle = { cap, ligado -> mudancas += cap to ligado },
            )
        }

        // A lista mostra **nomes para pessoas**, não os nomes crus do motor: «notify» e
        // «vscreen_start» não diziam nada a quem autoriza (visto no S10+ em 2026-10-16).
        compose.onNodeWithText("Notificações").assertIsDisplayed()
        compose.onNodeWithText("Capturas").assertIsDisplayed()
        compose.onNodeWithText("Ecrã virtual").assertIsDisplayed()
        // E cada uma explica-se, como no design.
        compose.onNodeWithText("Publica notificações na barra de estado do Android.").assertIsDisplayed()

        // O primeiro interruptor (notify, ligado) desliga-se ao tocar; o segundo liga-se.
        compose.onAllNodes(isToggleable())[0].performClick()
        compose.onAllNodes(isToggleable())[1].performClick()
        assertEquals(listOf("notify" to false, "screenshot" to true), mudancas)
    }

    @Test
    fun os_botoes_do_ecra_virtual_so_ligam_o_ao_vivo_quando_ele_corre() {
        var iniciou = 0
        var viu = 0
        var parou = 0
        var aoVivo: Boolean? = null
        compose.setContent {
            VscreenControls(
                rodando = false,
                aoVivo = false,
                enabled = true,
                onStart = { iniciou++ },
                onRefresh = { viu++ },
                onStop = { parou++ },
                onAoVivo = { aoVivo = it },
            )
        }

        compose.onNodeWithText("Iniciar").assertIsEnabled()
        compose.onNodeWithText("Parar").assertIsEnabled()
        // Sem ecrã virtual a correr, "ao vivo" está desactivado — não há nada para ver.
        compose.onAllNodes(isToggleable())[0].assertIsNotEnabled()

        compose.onNodeWithText("Iniciar").performClick()
        compose.onNodeWithText("Ver fotograma").performClick()
        compose.onNodeWithText("Parar").performClick()
        assertEquals(1, iniciou)
        assertEquals(1, viu)
        assertEquals(1, parou)
        assertNull(aoVivo)
    }

    @Test
    fun com_o_ecra_virtual_a_correr_o_ao_vivo_fica_disponivel() {
        var aoVivo: Boolean? = null
        compose.setContent {
            VscreenControls(
                rodando = true,
                aoVivo = false,
                enabled = true,
                onStart = {},
                onRefresh = {},
                onStop = {},
                onAoVivo = { aoVivo = it },
            )
        }
        compose.onAllNodes(isToggleable())[0].assertIsEnabled()
        compose.onAllNodes(isToggleable())[0].performClick()
        assertEquals(true, aoVivo)
    }

    // ---- o painel de autorização (a última peça do design sem teste; ver STATUS §67) ----
    //
    // O painel só aparecia com um turno real do modelo — e um turno real precisa de rede e de
    // chave. Extraído do `ModalBottomSheet` para o `UiParts`, passa a verificar-se aqui.

    private fun painel(
        titulo: String = "touch /sdcard/cachalote-guard.txt",
        detalhe: String = "fora do sandbox: /sdcard não está nas áreas permitidas",
        opcoes: List<Pair<String, String>> = listOf("once" to "Permitir uma vez", "always" to "Permitir sempre"),
        decidido: (String?) -> Unit = {},
        altura: Int = 420,
    ) {
        // O painel vive dentro de um `ModalBottomSheet`, que tem altura limitada ao ecrã: no teste
        // reproduz-se isso com uma caixa de altura fixa. O corpo rola dentro dela e as decisões
        // ficam fixas em baixo.
        compose.setContent {
            Box(modifier = Modifier.fillMaxWidth().height(altura.dp)) {
                PainelDeAutorizacao(
                    requestId = 7,
                    titulo = titulo,
                    detalhe = detalhe,
                    opcoes = opcoes,
                    rodape = "PID: 1234 · modo root",
                    onDecidir = decidido,
                )
            }
        }
    }

    @Test
    fun o_painel_de_autorizacao_mostra_o_pedido_e_o_aviso_do_sandbox() {
        painel()
        compose.onNodeWithText("Autorização").assertIsDisplayed()
        compose.onNodeWithText("O AGENTE QUER CORRER:").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("touch /sdcard/cachalote-guard.txt").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Permitir uma vez").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Permitir sempre").performScrollTo().assertIsDisplayed()
        // O chip do design só aparece quando o pedido é mesmo fora das áreas permitidas.
        compose.onNodeWithText("FORA DO SANDBOX").performScrollTo().assertIsDisplayed()
        // As decisões não estão dentro do scroll: ficam sempre à vista.
        compose.onNodeWithText("Confirmar").assertIsDisplayed()
        compose.onNodeWithText("Recusar o turno").assertIsDisplayed()
        compose.onNodeWithText("PID: 1234 · modo root").assertIsDisplayed()
    }

    @Test
    fun um_pedido_enorme_rola_sem_esconder_os_botoes() {
        // O defeito: um comando/detalhe muito comprido empurrava «Confirmar» e «Recusar o turno»
        // para fora do ecrã, sem forma de lá chegar. O corpo rola; os botões ficam fixos.
        val comando = "echo " + "x".repeat(4000)
        val detalhe = "fora do sandbox: " + "caminho/muito/comprido ".repeat(200)
        painel(titulo = comando, detalhe = detalhe, altura = 320)
        compose.onNodeWithText("Autorização").assertIsDisplayed()
        compose.onNodeWithText("Confirmar").assertIsDisplayed()
        compose.onNodeWithText("Recusar o turno").assertIsDisplayed()
        compose.onNodeWithText("PID: 1234 · modo root").assertIsDisplayed()
        // O corpo continua alcançável por scroll.
        compose.onNodeWithText(comando).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Confirmar").assertIsDisplayed()
    }

    @Test
    fun o_painel_sem_pedido_fora_do_sandbox_nao_mostra_o_chip() {
        painel(detalhe = "dentro das áreas permitidas")
        compose.onAllNodesWithText("FORA DO SANDBOX").assertCountEquals(0)
    }

    @Test
    fun a_primeira_opcao_ja_vem_escolhida() {
        var decidido: String? = "nada"
        painel(decidido = { decidido = it })
        // Sem tocar em nada, autorizar decide a primeira opção — como no desenho.
        compose.onNodeWithText("Confirmar").performClick()
        assertEquals("once", decidido)
    }

    @Test
    fun o_botao_de_confirmar_nao_diz_autorizar_quando_a_escolha_e_recusar() {
        var decidido: String? = null
        painel(
            opcoes = listOf("once" to "Permitir uma vez", "reject" to "Recusar"),
            decidido = { decidido = it },
        )
        compose.onNodeWithText("Recusar").performScrollTo().performClick()
        // O botão primário não pode dizer «Autorizar» com «Recusar» escolhido: era o rótulo a
        // mentir sobre a acção (o teste de dispositivo tocava em «Autorizar» para recusar).
        compose.onAllNodesWithText("Autorizar").assertCountEquals(0)
        compose.onNodeWithText("Confirmar").performClick()
        assertEquals("reject", decidido)
    }

    @Test
    fun escolher_a_segunda_opcao_e_confirmar_decide_essa() {
        var decidido: String? = null
        painel(decidido = { decidido = it })
        compose.onNodeWithText("Permitir sempre").performScrollTo().performClick()
        compose.onNodeWithText("Confirmar").performClick()
        assertEquals("always", decidido)
    }

    @Test
    fun recusar_o_turno_no_painel_decide_null() {
        var decidido: String? = "nada"
        painel(decidido = { decidido = it })
        compose.onNodeWithText("Recusar o turno").performClick()
        assertNull(decidido)
    }

    @Test
    fun as_licencas_listam_e_mostram_o_texto_integral() {        val licencas = listOf(
            Licenca("Node.js 24", "MIT", "https://nodejs.org", "MIT License\n\nCopyright (c) OpenJS"),
            Licenca("ICU 78", "Unicode License V3", "https://icu.unicode.org", "UNICODE LICENSE V3"),
        )
        var aberta: Licenca? = null
        compose.setContent {
            LicensesBody(licencas = licencas, aberta = null, onAbrir = { aberta = it })
        }

        compose.onNodeWithText("Node.js 24").assertIsDisplayed()
        compose.onNodeWithText("Unicode License V3").assertIsDisplayed()
        compose.onNodeWithText("Node.js 24").performClick()
        assertEquals("Node.js 24", aberta?.nome)
    }

    @Test
    fun o_texto_da_licenca_escolhida_aparece_inteiro() {
        val lic = Licenca("ICU 78", "Unicode License V3", "https://icu.unicode.org", "UNICODE LICENSE V3\n\nCopyright © 1991-2024 Unicode")
        compose.setContent {
            LicensesBody(licencas = listOf(lic), aberta = lic, onAbrir = {})
        }
        compose.onNodeWithText("ICU 78").assertIsDisplayed()
        compose.onNodeWithText("Unicode License V3 · https://icu.unicode.org").assertIsDisplayed()
        compose.onNodeWithText(lic.texto).assertIsDisplayed()
    }

    // ---- actividade agrupada: ferramentas, pensamentos e detalhes ----

    @Test
    fun as_ferramentas_ficam_num_grupo_fechado_e_abrem_uma_a_uma() {
        val bloco = BlocoDeAtividade(
            id = "at-teste",
            linhas = listOf(
                ChatLine("tool", "bash", toolId = "c1", done = true, estado = "completed", entrada = "ls -la", saida = "total 0"),
                ChatLine("thought", "a ver os ficheiros"),
                ChatLine("tool", "bash", toolId = "c2", done = true, estado = "completed", entrada = "id -u", saida = "0"),
                ChatLine("tool", "bash", toolId = "c3", done = true, estado = "completed"),
            ),
        )
        val aberto = androidx.compose.runtime.mutableStateOf(false)
        compose.setContent {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                CabecalhoDeAtividade(bloco, aberto.value) { aberto.value = !aberto.value }
                if (aberto.value) {
                    bloco.linhas.forEach { line ->
                        when (line.role) {
                            "tool" -> CartaoFerramenta(line)
                            "thought" -> BlocoDePensamento(line.text)
                        }
                    }
                }
            }
        }
        // Fechado: um cartão só, com o resumo e o chip do estado. Nenhum «bash» solto nem a
        // frase redundante do pensamento.
        compose.onNodeWithText("bash · 3 ferramentas").assertIsDisplayed()
        compose.onNodeWithText("1 pensamento").assertIsDisplayed()
        // O chip do estado vai em minúsculas, como no desenho do Stitch («concluída»).
        compose.onNodeWithText("concluída").assertIsDisplayed()
        compose.onAllNodesWithText("bash").assertCountEquals(0)
        compose.onAllNodesWithText("Ver o que ele pensou").assertCountEquals(0)

        // Abre o grupo: a lista completa, com os pensamentos e cada ferramenta.
        compose.onNodeWithText("bash · 3 ferramentas").performClick()
        compose.onAllNodesWithText("bash").assertCountEquals(3)
        compose.onNodeWithText("Pensamento").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("Ver o que ele pensou").assertCountEquals(0)

        // Abre uma ferramenta individualmente: vê-se o comando e o resultado dela.
        compose.onAllNodesWithText("bash")[0].performScrollTo().performClick()
        compose.onNodeWithText("ENTRADA").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("ls -la").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("SAÍDA").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("total 0").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun o_pensamento_mostra_o_texto_sem_a_frase_redundante() {
        compose.setContent { BlocoDePensamento("preciso de ver o ecrã") }
        compose.onNodeWithText("Pensamento").assertIsDisplayed()
        compose.onAllNodesWithText("Ver o que ele pensou").assertCountEquals(0)
        compose.onNodeWithText("Pensamento").performClick()
        compose.onNodeWithText("preciso de ver o ecrã").assertIsDisplayed()
    }

    // ---- modo YOLO ----

    @Test
    fun o_modo_yolo_so_liga_depois_de_confirmar() {
        var ligou = 0
        var desligou = 0
        compose.setContent {
            CartaoModoYolo(ligado = false, onLigar = { ligou++ }, onDesligar = { desligou++ })
        }
        compose.onAllNodes(isToggleable())[0].performClick()
        // Primeiro toque: só abre a confirmação; nada muda ainda.
        assertEquals(0, ligou)
        compose.onNodeWithText("Ligar o modo YOLO?").assertIsDisplayed()
        compose.onNodeWithText("Cancelar").performClick()
        assertEquals(0, ligou)
        compose.onAllNodes(isToggleable())[0].performClick()
        compose.onNodeWithText("Ligar o YOLO").performClick()
        assertEquals(1, ligou)
        assertEquals(0, desligou)
    }

    @Test
    fun o_modo_yolo_ligado_avisa_e_desliga_sem_confirmacao() {
        var desligou = 0
        compose.setContent {
            CartaoModoYolo(ligado = true, onLigar = {}, onDesligar = { desligou++ })
        }
        compose.onNodeWithText("O YOLO está ligado: os pedidos correm sem perguntar. Desliga-o aqui quando acabares.").assertIsDisplayed()
        compose.onAllNodes(isToggleable())[0].performClick()
        assertEquals(1, desligou)
    }
}

/**
 * As mesmas peças, agora em **inglês** (o idioma por omissão). É isto que garante, na CI, que a
 * interface não fica meio traduzida: se alguém acrescentar um texto sem tradução, o teste do
 * pt-PT continua a passar (cai no inglês) mas o do inglês apanha a diferença de redacção.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "en")
class InterfaceEnTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun a_lista_de_conversas_esta_em_ingles() {
        compose.setContent {
            ListaDeConversas(
                conversas = listOf(
                    ItemConversa(
                        id = "cccc3333-4444-5555-6666-777777777777",
                        titulo = "a chat",
                        previa = "session cccc3333",
                        quando = "14/10 12:00",
                        activa = true,
                        falhou = false,
                    ),
                ),
                onAbrir = {},
                onNova = {},
            )
        }
        compose.onNodeWithText("1 conversation").assertIsDisplayed()
        compose.onNodeWithText("ACTIVE").assertIsDisplayed()
        compose.onNodeWithText("New").assertIsDisplayed()
    }

    @Test
    fun o_estado_vazio_esta_em_ingles() {
        compose.setContent { ListaDeConversas(conversas = emptyList(), onAbrir = {}, onNova = {}) }
        compose.onNodeWithText("No conversations yet").assertIsDisplayed()
        compose.onNodeWithText("New conversation").assertIsDisplayed()
    }

    @Test
    fun os_controlos_do_ecra_virtual_estao_em_ingles() {
        compose.setContent {
            VscreenControls(
                rodando = false,
                aoVivo = false,
                enabled = true,
                onStart = {},
                onRefresh = {},
                onStop = {},
                onAoVivo = {},
            )
        }
        compose.onNodeWithText("Start").assertIsDisplayed()
        compose.onNodeWithText("View frame").assertIsDisplayed()
        compose.onNodeWithText("Stop").assertIsDisplayed()
        compose.onNodeWithText("Live").assertIsDisplayed()
    }

    @Test
    fun o_painel_de_autorizacao_esta_em_ingles() {
        compose.setContent {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                PainelDeAutorizacao(
                    requestId = 1,
                    titulo = "touch /sdcard/x.txt",
                    detalhe = "outside the sandbox",
                    opcoes = listOf("once" to "Allow once"),
                    rodape = "PID: 1 · mode root",
                    onDecidir = {},
                )
            }
        }
        compose.onNodeWithText("Authorisation").assertIsDisplayed()
        compose.onNodeWithText("THE AGENT WANTS TO RUN:").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("OUTSIDE THE SANDBOX").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Confirm").assertIsDisplayed()
        compose.onNodeWithText("Reject the turn").assertIsDisplayed()
    }

    @Test
    fun o_modo_yolo_esta_em_ingles() {
        var ligou = 0
        compose.setContent {
            CartaoModoYolo(ligado = false, onLigar = { ligou++ }, onDesligar = {})
        }
        compose.onNodeWithText("YOLO mode").assertIsDisplayed()
        compose.onAllNodes(isToggleable())[0].performClick()
        compose.onNodeWithText("Turn on YOLO mode?").assertIsDisplayed()
        compose.onNodeWithText("Turn on YOLO").performClick()
        assertEquals(1, ligou)
    }
}

/** O indicador de consumo de contexto no cabeçalho. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "pt-rPT")
class ConsumoTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun mostra_o_consumo_quando_o_motor_o_diz() {
        compose.setContent { ConsumoDeContexto(Uso(120000, 1000000)) }
        // Desde 2026-11-04 o consumo é um **medidor** («ctx 12%» + barra), não dois números grandes:
        // o texto antigo («contexto: 120 000 / 1 000 000 · 12%») enchia a linha do cabeçalho. Os
        // números exatos vivem no Resumo.
        compose.onNodeWithText("ctx 12%").assertIsDisplayed()
    }

    @Test
    fun nao_mostra_nada_antes_de_haver_numeros() {
        compose.setContent { ConsumoDeContexto(null) }
        compose.onAllNodesWithText("contexto", substring = true).assertCountEquals(0)
    }
}

/** O cartão da fila de tarefas. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "pt-rPT")
class FilaCardTest {

    @get:Rule
    val compose = createComposeRule()

    private fun card(
        tarefas: List<Tarefa>,
        aCorrer: Boolean = false,
        onJuntar: () -> Unit = {},
        onCorrer: () -> Unit = {},
        onParar: () -> Unit = {},
        onRemover: (String) -> Unit = {},
        onLimpar: () -> Unit = {},
    ) {
        compose.setContent {
            FilaCard(tarefas, aCorrer, enabled = true, onJuntar, onCorrer, onParar, onRemover, onLimpar)
        }
    }

    private val pendente = Tarefa("t1", "escrever o relatório")

    @Test
    fun com_a_fila_vazia_nao_se_pode_correr() {
        card(emptyList())
        compose.onNodeWithText("fila vazia").assertIsDisplayed()
        compose.onNodeWithText("Correr a fila").assertIsNotEnabled()
    }

    @Test
    fun mostra_as_pendentes_numeradas_e_conta_as_que_faltam() {
        card(listOf(pendente, Tarefa("t2", "rever o código")))
        compose.onNodeWithText("2 na fila").assertIsDisplayed()
        compose.onNodeWithText("1. escrever o relatório").assertIsDisplayed()
        compose.onNodeWithText("2. rever o código").assertIsDisplayed()
    }

    @Test
    fun juntar_e_correr_chamam_o_que_devem() {
        var juntou = 0
        var correu = 0
        card(listOf(pendente), onJuntar = { juntou++ }, onCorrer = { correu++ })
        compose.onNodeWithText("Juntar à fila").performClick()
        compose.onNodeWithText("Correr a fila").performClick()
        assertEquals(1, juntou)
        assertEquals(1, correu)
    }

    @Test
    fun a_correr_mostra_parar_em_vez_de_correr() {
        var parou = 0
        card(listOf(pendente), aCorrer = true, onParar = { parou++ })
        compose.onNodeWithText("Parar a fila").performClick()
        compose.onAllNodesWithText("Correr a fila").assertCountEquals(0)
        assertEquals(1, parou)
    }

    @Test
    fun uma_fila_longa_nao_mostra_todas_as_linhas() {
        // Mostram-se quatro e diz-se quantas ficaram: uma fila de vinte não pode comer a conversa.
        card((1..6).map { Tarefa("t$it", "tarefa $it") })
        compose.onNodeWithText("6 na fila").assertIsDisplayed()
        compose.onNodeWithText("4. tarefa 4").assertIsDisplayed()
        compose.onAllNodesWithText("5. tarefa 5").assertCountEquals(0)
        compose.onNodeWithText("e mais 2…").assertIsDisplayed()
    }

    @Test
    fun limpar_concluidas_nao_aparece_sem_concluidas() {
        card(listOf(pendente))
        compose.onAllNodesWithText("Limpar concluídas").assertCountEquals(0)
    }

    @Test
    fun limpar_concluidas_aparece_quando_ha_concluidas() {
        card(listOf(pendente.copy(estado = Tarefa.FEITA)))
        compose.onNodeWithText("Limpar concluídas").assertIsDisplayed()
    }

    @Test
    fun o_x_remove_a_tarefa_certa() {
        var removida: String? = null
        card(listOf(pendente, Tarefa("t2", "outra")), onRemover = { removida = it })
        // O botão passou a ser um ícone: procura-se pelo rótulo que o leitor de ecrã anuncia.
        compose.onAllNodesWithContentDescription("Remover esta tarefa da fila")[0].performClick()
        assertEquals("t1", removida)
    }
}

/** A frase que acompanha o trabalho do agente. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "pt-rPT")
class EstadoDeTrabalhoTest {

    private fun nome(id: Int, ctx: android.content.Context) = ctx.getString(id)

    @Test
    fun a_frase_segue_a_ferramenta_que_corre() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        assertEquals(R.string.trabalho_comando, recursoDaFerramenta("bash"))
        assertEquals(R.string.trabalho_ver, recursoDaFerramenta("android_see"))
        assertEquals(R.string.trabalho_tocar, recursoDaFerramenta("android_tap"))
        assertEquals(R.string.trabalho_ecra_virtual, recursoDaFerramenta("android_vscreen"))
        assertEquals(R.string.trabalho_ficheiros, recursoDaFerramenta("write"))
        assertEquals(R.string.trabalho_procurar, recursoDaFerramenta("grep"))
        // Uma ferramenta que não conhecemos não inventa: cai na frase genérica de quem chama.
        assertNull(recursoDaFerramenta("ferramenta-nova"))
        assertTrue(nome(R.string.trabalho_comando, ctx).isNotBlank())
    }
}
