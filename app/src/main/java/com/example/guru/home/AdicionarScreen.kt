package com.example.guru

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.guru.R
import kotlin.math.ceil

// ──────────────────────────────────────────────
// Cores (preservadas do original)
// ──────────────────────────────────────────────
private val NavyBlue      = Color(0xFF1A237E)
private val GreenInc      = Color(0xFF4CAF50)
private val RedExp        = Color(0xFFE53935)
private val BgPage        = Color(0xFFF5F7FA)
private val CardWhite     = Color.White
private val TextPrimary   = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF8A8A9A)

// Novas cores para funcionalidades adicionadas
private val SkeletonBase  = Color(0xFFE0E0E0)
private val SkeletonShine = Color(0xFFF5F5F5)
private val GoldStar      = Color(0xFFFFC107)
private val PurpleGoal    = Color(0xFF7C4DFF)
private val OrangeTrans   = Color(0xFFFF6D00)

// Notificações e insights
private val YellowAlert   = Color(0xFFFFF8E1)
private val YellowBorder  = Color(0xFFFFCA28)
private val RedAlert      = Color(0xFFFFEBEE)
private val RedBorder     = Color(0xFFE53935)
private val BlueInsight   = Color(0xFFE3F2FD)
private val BlueBorder    = Color(0xFF1976D2)
private val GreenInsight  = Color(0xFFE8F5E9)
private val GreenBorder   = Color(0xFF43A047)

// ──────────────────────────────────────────────
// Modelos originais (preservados)
// ──────────────────────────────────────────────
data class OpcaoAdicionar(
    val titulo: String,
    val descricao: String,
    val iconRes: Int,
    val iconBg: Color = Color(0xFFE8EAF6),
    val iconTint: Color = NavyBlue
)

data class OpcaoRapida(
    val titulo: String,
    val subtitulo: String,
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color
)

// ──────────────────────────────────────────────
// NOVO: ModeloRecente expandido com favorito/uso
// ──────────────────────────────────────────────
data class ModeloRecente(
    val id: Int,
    val nome: String,
    val valor: Double,
    val tipo: String,           // "receita" ou "despesa"
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color,
    val favorito: Boolean = false,
    val usos: Int = 0           // frequência de uso para ordenação
)

// ──────────────────────────────────────────────
// NOVO: Modelos de dados — Metas e Transferências
// ──────────────────────────────────────────────
data class MetaFinanceira(
    val id: Int,
    val nome: String,
    val valorTotal: Double,
    val valorAtual: Double,
    val prazoMeses: Int,        // quantos meses para atingir
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color,
    val historico: List<ContribuicaoMeta> = emptyList()
) {
    val progresso: Float
        get() = if (valorTotal > 0)
            (valorAtual.toFloat() / valorTotal.toFloat()).coerceIn(0f, 1f)
        else
            0f
    val valorRestante: Double get() = (valorTotal - valorAtual).coerceAtLeast(0.0)
    val valorMensal: Double get() = if (prazoMeses > 0) ceil(valorRestante / prazoMeses * 100) / 100 else 0.0
}

data class ContribuicaoMeta(
    val data: String,
    val valor: Double,
    val descricao: String = "Contribuição"
)

data class Conta(
    val id: Int,
    val nome: String,
    val saldo: Double,
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color
)

data class Transferencia(
    val id: Int,
    val contaOrigem: String,
    val contaDestino: String,
    val valor: Double,
    val data: String,
    val agendada: Boolean = false
)

// ──────────────────────────────────────────────
// NOVO: Notificações / Lembretes
// ──────────────────────────────────────────────
enum class TipoAlerta { VENCIMENTO, META_PRAZO, LIMITE_GASTO, LEMBRETE }

data class Notificacao(
    val id: Int,
    val titulo: String,
    val descricao: String,
    val tipo: TipoAlerta,
    val ativa: Boolean = true,
    val limiteValor: Double? = null  // usado em LIMITE_GASTO
)

// ──────────────────────────────────────────────
// NOVO: Insights financeiros
// ──────────────────────────────────────────────
enum class TipoInsight { AUMENTO, REDUCAO, PREVISAO, RECOMENDACAO }

data class Insight(
    val id: Int,
    val titulo: String,
    val descricao: String,
    val tipo: TipoInsight,
    val valor: Double? = null,
    val categoria: String? = null
)

// ──────────────────────────────────────────────
// Tela principal (estrutura original preservada)
// ──────────────────────────────────────────────
@Composable
fun AdicionarScreen(onFechar: () -> Unit = {}) {

    // ── Estado de carregamento (skeleton) ──
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1200)
        isLoading = false
    }

    // ── Feedback toast ──
    var toastMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            kotlinx.coroutines.delay(2000)
            toastMsg = null
        }
    }

    // ── Opcoes fixas (preservadas) ──
    val opcoes = listOf(
        OpcaoAdicionar("Nova transação", "Adicionar uma receita ou despesa", R.drawable.add),
        OpcaoAdicionar("Escanear nota", "Use a câmera para adicionar via OCR", R.drawable.analise),
        OpcaoAdicionar("Novo objetivo", "Crie um novo objetivo financeiro", R.drawable.analise),
        OpcaoAdicionar("Transferência", "Transferir entre contas", R.drawable.analise)
    )

    val opcoesRapidas = listOf(
        OpcaoRapida("Receita", "Ex.: Salário, Freelance, Venda",
            R.drawable.transacao, Color(0xFFE8F5E9), GreenInc),
        OpcaoRapida("Despesa", "Ex.: Supermercado, Aluguel, Transporte",
            R.drawable.transacao, Color(0xFFFFEBEE), RedExp),
        OpcaoRapida("Cartão de crédito", "Ex.: Fatura, Compra parcelada",
            R.drawable.analise, Color(0xFFE8EAF6), NavyBlue),
        OpcaoRapida("Conta", "Ex.: Conta bancária, Dinheiro",
            R.drawable.analise, Color(0xFFE8EAF6), NavyBlue)
    )

    // ── Modelos recentes (state gerenciável) ──
    var modelos by remember {
        mutableStateOf(
            listOf(
                ModeloRecente(1, "Supermercado", 156.80, "despesa",
                    R.drawable.transacao, Color(0xFFE8F5E9), GreenInc, usos = 12),
                ModeloRecente(2, "Combustível", 80.00, "despesa",
                    R.drawable.transacao, Color(0xFFFFEBEE), RedExp, usos = 8),
                ModeloRecente(3, "Restaurante", 65.40, "despesa",
                    R.drawable.transacao, Color(0xFFFFEBEE), Color(0xFFAB47BC), usos = 5),
                ModeloRecente(4, "Salário", 4500.00, "receita",
                    R.drawable.analise, Color(0xFFE8EAF6), NavyBlue, usos = 1)
            )
        )
    }

    // ── Metas financeiras ──
    var metas by remember {
        mutableStateOf(
            listOf(
                MetaFinanceira(1, "Viagem Europa", 15000.0, 4200.0, 12,
                    R.drawable.analise, Color(0xFFE8EAF6), PurpleGoal,
                    historico = listOf(
                        ContribuicaoMeta("01/05/2025", 700.0),
                        ContribuicaoMeta("01/04/2025", 500.0)
                    )),
                MetaFinanceira(2, "Reserva de emergência", 10000.0, 3500.0, 18,
                    R.drawable.analise, Color(0xFFE8F5E9), GreenInc,
                    historico = listOf(
                        ContribuicaoMeta("15/05/2025", 300.0)
                    ))
            )
        )
    }

    // ── Contas e transferências ──
    var contas by remember {
        mutableStateOf(
            listOf(
                Conta(1, "Conta Corrente", 3240.50, R.drawable.analise,
                    Color(0xFFE8EAF6), NavyBlue),
                Conta(2, "Poupança", 8750.00, R.drawable.analise,
                    Color(0xFFE8F5E9), GreenInc),
                Conta(3, "Carteira", 350.00, R.drawable.transacao,
                    Color(0xFFFFEBEE), OrangeTrans)
            )
        )
    }
    var transferencias by remember {
        mutableStateOf(
            listOf(
                Transferencia(1, "Conta Corrente", "Poupança", 500.0, "02/06/2025"),
                Transferencia(2, "Poupança", "Carteira", 100.0, "10/06/2025", agendada = true)
            )
        )
    }

    // ── Notificações ──
    var notificacoes by remember {
        mutableStateOf(
            listOf(
                Notificacao(1, "Fatura do cartão",
                    "Vencimento em 3 dias — R$ 1.240,00", TipoAlerta.VENCIMENTO),
                Notificacao(2, "Meta: Viagem Europa",
                    "Prazo termina em 2 meses", TipoAlerta.META_PRAZO),
                Notificacao(3, "Limite de alimentação",
                    "Você atingiu 85% do limite mensal", TipoAlerta.LIMITE_GASTO,
                    limiteValor = 600.0),
                Notificacao(4, "Lembrete: Conta de luz",
                    "Vencimento dia 10/06", TipoAlerta.LEMBRETE)
            )
        )
    }

    // ── Insights financeiros ──
    val insights = remember {
        listOf(
            Insight(1, "Gastos com alimentação subiram 22%",
                "Em maio você gastou R$ 890 com alimentação, contra R$ 729 em abril.",
                TipoInsight.AUMENTO, valor = 22.0, categoria = "Alimentação"),
            Insight(2, "Transporte reduziu 15%",
                "Você economizou R$ 48 em transporte comparado ao mês anterior.",
                TipoInsight.REDUCAO, valor = 15.0, categoria = "Transporte"),
            Insight(3, "Previsão de gastos: R$ 3.200",
                "Com base no seu ritmo atual, você deve gastar R$ 3.200 este mês.",
                TipoInsight.PREVISAO, valor = 3200.0),
            Insight(4, "Reduza assinaturas em R$ 89/mês",
                "Você tem 4 serviços de streaming ativos. Cancelar 1 economizaria R$ 89/mês.",
                TipoInsight.RECOMENDACAO, valor = 89.0)
        )
    }

    // ── Dialogs ──
    var showEditarModelo by remember { mutableStateOf<ModeloRecente?>(null) }
    var showNovaMeta     by remember { mutableStateOf(false) }
    var showContribuicao by remember { mutableStateOf<MetaFinanceira?>(null) }
    var showHistoricoMeta by remember { mutableStateOf<MetaFinanceira?>(null) }
    var showTransferencia by remember { mutableStateOf(false) }
    var showHistoricoTrans by remember { mutableStateOf(false) }
    var showGerenciarAlertas by remember { mutableStateOf(false) }
    var showNovaNotificacao  by remember { mutableStateOf(false) }

    // ────────────────────────────────────────
    Scaffold(containerColor = BgPage) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { AdicionarHeader(onFechar) }

                if (isLoading) {
                    item { SkeletonSecao() }
                    item { SkeletonSecao(height = 80) }
                    item { SkeletonSecao() }
                    item { SkeletonSecao(height = 120) }
                } else {
                    item { SecaoOQueDeseja(opcoes) }
                    item { SecaoAdicionarRapido(opcoesRapidas) }
                    item {
                        SecaoModelosRecentes(
                            modelos = modelos,
                            onFavoritar = { modelo ->
                                modelos = modelos.map {
                                    if (it.id == modelo.id) it.copy(favorito = !it.favorito) else it
                                }.sortedWith(
                                    compareByDescending<ModeloRecente> { it.favorito }
                                        .thenByDescending { it.usos }
                                )
                                toastMsg = if (!modelo.favorito) "⭐ ${modelo.nome} favoritado!" else "Removido dos favoritos"
                            },
                            onEditar = { showEditarModelo = it },
                            onExcluir = { modelo ->
                                modelos = modelos.filter { it.id != modelo.id }
                                toastMsg = "🗑️ ${modelo.nome} removido"
                            },
                            onDuplicar = { modelo ->
                                val novoId = (modelos.maxOfOrNull { it.id } ?: 0) + 1
                                modelos = modelos + modelo.copy(id = novoId, nome = "${modelo.nome} (cópia)", usos = 0)
                                toastMsg = "📋 ${modelo.nome} duplicado!"
                            }
                        )
                    }
                    // NOVO: Seção de metas
                    item {
                        SecaoMetas(
                            metas = metas,
                            onNovaMeta = { showNovaMeta = true },
                            onContribuir = { showContribuicao = it },
                            onVerHistorico = { showHistoricoMeta = it }
                        )
                    }
                    // NOVO: Seção de transferências
                    item {
                        SecaoTransferencias(
                            transferencias = transferencias,
                            onNovaTransferencia = { showTransferencia = true },
                            onVerHistorico = { showHistoricoTrans = true }
                        )
                    }
                    // NOVO: Notificações e alertas
                    item {
                        SecaoNotificacoes(
                            notificacoes = notificacoes,
                            onToggleAtiva = { notif ->
                                notificacoes = notificacoes.map {
                                    if (it.id == notif.id) it.copy(ativa = !it.ativa) else it
                                }
                            },
                            onExcluir = { notif ->
                                notificacoes = notificacoes.filter { it.id != notif.id }
                                toastMsg = "🗑️ Alerta removido"
                            },
                            onNovaNotificacao = { showNovaNotificacao = true },
                            onGerenciar = { showGerenciarAlertas = true }
                        )
                    }
                    // NOVO: Insights e sugestões
                    item {
                        SecaoInsights(insights = insights)
                    }
                }
            }

            // Toast feedback visual
            AnimatedVisibility(
                visible = toastMsg != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyBlue),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Text(
                        text = toastMsg ?: "",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    // ── Dialogs ──
    showEditarModelo?.let { modelo ->
        DialogEditarModelo(
            modelo = modelo,
            onSalvar = { editado ->
                modelos = modelos.map { if (it.id == editado.id) editado else it }
                toastMsg = "✅ ${editado.nome} atualizado!"
                showEditarModelo = null
            },
            onFechar = { showEditarModelo = null }
        )
    }

    if (showNovaMeta) {
        DialogNovaMeta(
            onSalvar = { meta ->
                val novoId = (metas.maxOfOrNull { it.id } ?: 0) + 1
                metas = metas + meta.copy(id = novoId)
                toastMsg = "🎯 Meta \"${meta.nome}\" criada!"
                showNovaMeta = false
            },
            onFechar = { showNovaMeta = false }
        )
    }

    showContribuicao?.let { meta ->
        DialogContribuicao(
            meta = meta,
            onSalvar = { valor, descricao ->
                val hoje = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale("pt","BR"))
                    .format(java.util.Date())
                metas = metas.map {
                    if (it.id == meta.id) it.copy(
                        valorAtual = it.valorAtual + valor,
                        historico = it.historico + ContribuicaoMeta(hoje, valor, descricao)
                    ) else it
                }
                toastMsg = "💰 ${formatarMoeda(valor)} adicionado à ${meta.nome}!"
                showContribuicao = null
            },
            onFechar = { showContribuicao = null }
        )
    }

    showHistoricoMeta?.let { meta ->
        // Atualiza referência caso a meta tenha mudado
        val metaAtual = metas.find { it.id == meta.id } ?: meta
        DialogHistoricoMeta(
            meta = metaAtual,
            onFechar = { showHistoricoMeta = null }
        )
    }

    if (showTransferencia) {
        DialogTransferencia(
            contas = contas,
            onSalvar = { origem, destino, valor, data, agendada ->
                val novoId = (transferencias.maxOfOrNull { it.id } ?: 0) + 1
                // Atualiza saldos se não agendada
                if (!agendada) {
                    contas = contas.map {
                        when (it.id) {
                            origem.id -> it.copy(saldo = it.saldo - valor)
                            destino.id -> it.copy(saldo = it.saldo + valor)
                            else -> it
                        }
                    }
                }
                transferencias = transferencias + Transferencia(
                    novoId, origem.nome, destino.nome, valor, data, agendada
                )
                toastMsg = if (agendada) "📅 Transferência agendada!" else "✅ Transferência realizada!"
                showTransferencia = false
            },
            onFechar = { showTransferencia = false }
        )
    }

    if (showHistoricoTrans) {
        DialogHistoricoTransferencias(
            transferencias = transferencias,
            onFechar = { showHistoricoTrans = false }
        )
    }

    if (showNovaNotificacao) {
        DialogNovaNotificacao(
            onSalvar = { notif ->
                val novoId = (notificacoes.maxOfOrNull { it.id } ?: 0) + 1
                notificacoes = notificacoes + notif.copy(id = novoId)
                toastMsg = "🔔 Alerta \"${notif.titulo}\" criado!"
                showNovaNotificacao = false
            },
            onFechar = { showNovaNotificacao = false }
        )
    }

    if (showGerenciarAlertas) {
        DialogGerenciarAlertas(
            notificacoes = notificacoes,
            onToggle = { notif ->
                notificacoes = notificacoes.map {
                    if (it.id == notif.id) it.copy(ativa = !it.ativa) else it
                }
            },
            onExcluir = { notif ->
                notificacoes = notificacoes.filter { it.id != notif.id }
                toastMsg = "🗑️ Alerta removido"
            },
            onFechar = { showGerenciarAlertas = false }
        )
    }
}

// ══════════════════════════════════════════════
// SKELETON LOADING
// ══════════════════════════════════════════════
@Composable
fun SkeletonSecao(height: Int = 100) {
    val shimmerAnim = rememberInfiniteTransition(label = "shimmer")
    val offset by shimmerAnim.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)),
        label = "shimmerOffset"
    )

    val bgColor = lerp(SkeletonBase, SkeletonShine, offset)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Título skeleton
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(height.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                )
            }
        }
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color = Color(
    red   = a.red   + (b.red   - a.red)   * t,
    green = a.green + (b.green - a.green) * t,
    blue  = a.blue  + (b.blue  - a.blue)  * t,
    alpha = 1f
)

// ══════════════════════════════════════════════
// HEADER (original preservado)
// ══════════════════════════════════════════════
@Composable
fun AdicionarHeader(onFechar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onFechar() },
            contentAlignment = Alignment.Center
        ) {
            Text("✕", fontSize = 18.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Adicionar",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(32.dp))
    }
}

// ══════════════════════════════════════════════
// SEÇÃO "O que você deseja?" (original preservado)
// ══════════════════════════════════════════════
@Composable
fun SecaoOQueDeseja(opcoes: List<OpcaoAdicionar>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "O que você deseja fazer?",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(opcoes.size) { CardOpcao(opcoes[it]) }
        }
    }
}

@Composable
fun CardOpcao(opcao: OpcaoAdicionar) {
    // Animação de escala ao pressionar
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )

    Card(
        modifier = Modifier
            .width(145.dp)
            .scale(scale)
            .clickable {
                pressed = true
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(opcao.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(opcao.iconRes), opcao.titulo, tint = opcao.iconTint,
                    modifier = Modifier.size(24.dp))
            }
            Text(opcao.titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                color = TextPrimary, lineHeight = 18.sp)
            Text(opcao.descricao, fontSize = 11.sp, color = TextSecondary, lineHeight = 15.sp)
            Text("→", fontSize = 18.sp, color = NavyBlue, fontWeight = FontWeight.Bold)
        }
    }
}

// ══════════════════════════════════════════════
// SEÇÃO "Adicionar rapidamente" (original preservado)
// ══════════════════════════════════════════════
@Composable
fun SecaoAdicionarRapido(opcoes: List<OpcaoRapida>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Adicionar rapidamente", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE8EAF6))
                    .clickable { }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ver mais", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NavyBlue)
                    Text(">", fontSize = 12.sp, color = NavyBlue)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            opcoes.forEachIndexed { index, opcao ->
                ItemOpcaoRapida(opcao)
                if (index < opcoes.lastIndex)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF0F0F0))
            }
        }
    }
}

@Composable
fun ItemOpcaoRapida(opcao: OpcaoRapida) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(opcao.iconBg),
                contentAlignment = Alignment.Center) {
                Icon(painterResource(opcao.iconRes), opcao.titulo, tint = opcao.iconTint,
                    modifier = Modifier.size(20.dp))
            }
            Column {
                Text(opcao.titulo, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(opcao.subtitulo, fontSize = 12.sp, color = TextSecondary)
            }
        }
        Text(">", fontSize = 14.sp, color = TextSecondary)
    }
}

// ══════════════════════════════════════════════
// SEÇÃO MODELOS RECENTES — com favorito, editar, excluir, duplicar
// ══════════════════════════════════════════════
@Composable
fun SecaoModelosRecentes(
    modelos: List<ModeloRecente>,
    onFavoritar: (ModeloRecente) -> Unit,
    onEditar: (ModeloRecente) -> Unit,
    onExcluir: (ModeloRecente) -> Unit,
    onDuplicar: (ModeloRecente) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Usar modelo recente", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            // "Editar" abre opções inline via estado — sem novas rotas
            Text("Gerenciar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NavyBlue,
                modifier = Modifier.clickable { /* abre tela de gerenciamento futuro */ })
        }

        if (modelos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhum modelo cadastrado", fontSize = 13.sp, color = TextSecondary)
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(modelos.size) { index ->
                    CardModeloRecente(
                        modelo = modelos[index],
                        onFavoritar = onFavoritar,
                        onEditar = onEditar,
                        onExcluir = onExcluir,
                        onDuplicar = onDuplicar
                    )
                }
            }
        }
    }
}

@Composable
fun CardModeloRecente(
    modelo: ModeloRecente,
    onFavoritar: (ModeloRecente) -> Unit,
    onEditar: (ModeloRecente) -> Unit,
    onExcluir: (ModeloRecente) -> Unit,
    onDuplicar: (ModeloRecente) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "modeloScale"
    )

    Box(modifier = Modifier.scale(scale)) {
        Card(
            modifier = Modifier
                .width(120.dp)
                .clickable { pressed = !pressed },
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Ícone + estrela de favorito no topo
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(modelo.iconBg)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(modelo.iconRes), modelo.nome,
                            tint = modelo.iconTint, modifier = Modifier.size(22.dp))
                    }
                    // Estrela favorito
                    Text(
                        text = if (modelo.favorito) "⭐" else "☆",
                        fontSize = 13.sp,
                        color = if (modelo.favorito) GoldStar else TextSecondary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clickable { onFavoritar(modelo) }
                    )
                }

                Text(modelo.nome, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    color = TextPrimary, textAlign = TextAlign.Center,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)

                Text(
                    text = formatarMoeda(modelo.valor),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (modelo.tipo == "receita") GreenInc else RedExp,
                    textAlign = TextAlign.Center
                )

                // Botão de menu (3 pontos)
                Box {
                    Text(
                        text = "•••",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        letterSpacing = 2.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { menuExpanded = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(CardWhite)
                    ) {
                        DropdownMenuItem(
                            text = { Text("✏️  Editar", fontSize = 14.sp) },
                            onClick = { menuExpanded = false; onEditar(modelo) }
                        )
                        DropdownMenuItem(
                            text = { Text("📋  Duplicar", fontSize = 14.sp) },
                            onClick = { menuExpanded = false; onDuplicar(modelo) }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("🗑️  Excluir", fontSize = 14.sp, color = RedExp) },
                            onClick = { menuExpanded = false; onExcluir(modelo) }
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
// SEÇÃO METAS FINANCEIRAS — nova
// ══════════════════════════════════════════════
@Composable
fun SecaoMetas(
    metas: List<MetaFinanceira>,
    onNovaMeta: () -> Unit,
    onContribuir: (MetaFinanceira) -> Unit,
    onVerHistorico: (MetaFinanceira) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🎯  Minhas metas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE8EAF6))
                    .clickable { onNovaMeta() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("+ Nova", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NavyBlue)
            }
        }

        metas.forEach { meta ->
            CardMeta(
                meta = meta,
                onContribuir = { onContribuir(meta) },
                onVerHistorico = { onVerHistorico(meta) }
            )
            Spacer(Modifier.height(10.dp))
        }

        if (metas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhuma meta criada ainda", fontSize = 13.sp, color = TextSecondary)
            }
        }
    }
}

@Composable
fun CardMeta(
    meta: MetaFinanceira,
    onContribuir: () -> Unit,
    onVerHistorico: () -> Unit
) {
    // Animação da barra de progresso ao aparecer
    var progressoAnimado by remember { mutableStateOf(0f) }
    val progressoAnim by animateFloatAsState(
        targetValue = progressoAnimado,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "progressoMeta"
    )
    LaunchedEffect(meta.id) {
        progressoAnimado = meta.progresso
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Linha topo: ícone + nome + progresso %
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(meta.iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(meta.iconRes), meta.nome,
                            tint = meta.iconTint, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(meta.nome, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            text = "Prazo: ${meta.prazoMeses} meses",
                            fontSize = 12.sp, color = TextSecondary
                        )
                    }
                }
                Text(
                    text = "${(meta.progresso * 100).toInt()}%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = meta.iconTint
                )
            }

            // Barra de progresso animada
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFFF0F0F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressoAnim)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(meta.iconTint)
                )
            }

            // Valores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Acumulado", fontSize = 11.sp, color = TextSecondary)
                    Text(formatarMoeda(meta.valorAtual), fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = GreenInc)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Faltam", fontSize = 11.sp, color = TextSecondary)
                    Text(formatarMoeda(meta.valorRestante), fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Por mês", fontSize = 11.sp, color = TextSecondary)
                    Text(formatarMoeda(meta.valorMensal), fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, color = NavyBlue)
                }
            }

            // Botões
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onContribuir,
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("+ Contribuir", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onVerHistorico,
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyBlue),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Histórico", fontSize = 13.sp)
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
// SEÇÃO TRANSFERÊNCIAS — nova
// ══════════════════════════════════════════════
@Composable
fun SecaoTransferencias(
    transferencias: List<Transferencia>,
    onNovaTransferencia: () -> Unit,
    onVerHistorico: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("↔  Transferências", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE8EAF6))
                        .clickable { onVerHistorico() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Histórico", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NavyBlue)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NavyBlue)
                        .clickable { onNovaTransferencia() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+ Nova", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }

        // Últimas 2 transferências como preview
        val preview = transferencias.takeLast(2).reversed()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            if (preview.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhuma transferência ainda", fontSize = 13.sp, color = TextSecondary)
                }
            } else {
                preview.forEachIndexed { index, trans ->
                    ItemTransferencia(trans)
                    if (index < preview.lastIndex)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF0F0F0))
                }
            }
        }
    }
}

@Composable
fun ItemTransferencia(trans: Transferencia) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (trans.agendada) Color(0xFFFFF3E0) else Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (trans.agendada) "📅" else "↔", fontSize = 16.sp)
            }
            Column {
                Text("${trans.contaOrigem} → ${trans.contaDestino}",
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(trans.data, fontSize = 11.sp, color = TextSecondary)
                    if (trans.agendada) Text("• Agendada", fontSize = 11.sp, color = OrangeTrans)
                }
            }
        }
        Text(
            text = formatarMoeda(trans.valor),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )
    }
}

// ══════════════════════════════════════════════
// DIALOGS
// ══════════════════════════════════════════════

@Composable
fun DialogEditarModelo(
    modelo: ModeloRecente,
    onSalvar: (ModeloRecente) -> Unit,
    onFechar: () -> Unit
) {
    var nome by remember { mutableStateOf(modelo.nome) }
    var valor by remember { mutableStateOf(modelo.valor.toString()) }

    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Editar modelo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onFechar, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val v = valor.replace(",", ".").toDoubleOrNull() ?: modelo.valor
                            onSalvar(modelo.copy(nome = nome.ifBlank { modelo.nome }, valor = v))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                    ) { Text("Salvar") }
                }
            }
        }
    }
}

@Composable
fun DialogNovaMeta(
    onSalvar: (MetaFinanceira) -> Unit,
    onFechar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var valorTotal by remember { mutableStateOf("") }
    var prazo by remember { mutableStateOf("12") }

    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("🎯  Nova meta", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome da meta") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = valorTotal,
                    onValueChange = { valorTotal = it },
                    label = { Text("Valor total (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = prazo,
                    onValueChange = { prazo = it },
                    label = { Text("Prazo (meses)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Preview do valor mensal
                val vt = valorTotal.replace(",", ".").toDoubleOrNull() ?: 0.0
                val pm = prazo.toIntOrNull() ?: 1
                if (vt > 0 && pm > 0) {
                    val mensal = ceil(vt / pm * 100) / 100
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE8EAF6))
                            .padding(12.dp)
                    ) {
                        Text("💡 Você precisa poupar ${formatarMoeda(mensal)}/mês",
                            fontSize = 13.sp, color = NavyBlue, fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onFechar, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (nome.isNotBlank() && vt > 0) {
                                onSalvar(
                                    MetaFinanceira(
                                        id = 0,
                                        nome = nome,
                                        valorTotal = vt,
                                        valorAtual = 0.0,
                                        prazoMeses = pm.coerceAtLeast(1),
                                        iconRes = R.drawable.analise,
                                        iconBg = Color(0xFFE8EAF6),
                                        iconTint = PurpleGoal
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                    ) { Text("Criar") }
                }
            }
        }
    }
}

@Composable
fun DialogContribuicao(
    meta: MetaFinanceira,
    onSalvar: (Double, String) -> Unit,
    onFechar: () -> Unit
) {
    var valor by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("Contribuição") }

    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("💰  Contribuir para \"${meta.nome}\"",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                // Progresso atual
                Text(
                    "${formatarMoeda(meta.valorAtual)} de ${formatarMoeda(meta.valorTotal)}",
                    fontSize = 13.sp, color = TextSecondary
                )
                Box(
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                        .clip(RoundedCornerShape(4.dp)).background(Color(0xFFF0F0F0))
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(meta.progresso).height(8.dp)
                            .clip(RoundedCornerShape(4.dp)).background(meta.iconTint)
                    )
                }

                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor a contribuir (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onFechar, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val v = valor.replace(",", ".").toDoubleOrNull()
                            if (v != null && v > 0) onSalvar(v, descricao)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                    ) { Text("Adicionar") }
                }
            }
        }
    }
}

@Composable
fun DialogHistoricoMeta(
    meta: MetaFinanceira,
    onFechar: () -> Unit
) {
    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Histórico — ${meta.nome}", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                if (meta.historico.isEmpty()) {
                    Text("Nenhuma contribuição registrada.", fontSize = 13.sp, color = TextSecondary)
                } else {
                    meta.historico.reversed().forEach { contrib ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(contrib.descricao, fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Text(contrib.data, fontSize = 12.sp, color = TextSecondary)
                            }
                            Text(formatarMoeda(contrib.valor), fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = GreenInc)
                        }
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                }

                Button(
                    onClick = onFechar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) { Text("Fechar") }
            }
        }
    }
}

@Composable
fun DialogTransferencia(
    contas: List<Conta>,
    onSalvar: (Conta, Conta, Double, String, Boolean) -> Unit,
    onFechar: () -> Unit
) {
    var contaOrigemIdx by remember { mutableStateOf(0) }
    var contaDestinoIdx by remember { mutableStateOf(if (contas.size > 1) 1 else 0) }
    var valor by remember { mutableStateOf("") }
    var agendada by remember { mutableStateOf(false) }
    var dataAgendamento by remember { mutableStateOf("") }
    val hoje = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale("pt","BR"))
        .format(java.util.Date())

    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("↔  Nova Transferência", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                // Seleção conta origem
                Text("Conta de origem", fontSize = 13.sp, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(contas.size) { idx ->
                        val selecionado = idx == contaOrigemIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selecionado) NavyBlue else Color(0xFFE8EAF6))
                                .clickable { contaOrigemIdx = idx }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(contas[idx].nome, fontSize = 12.sp,
                                    color = if (selecionado) Color.White else TextPrimary,
                                    fontWeight = FontWeight.SemiBold)
                                Text(formatarMoeda(contas[idx].saldo), fontSize = 11.sp,
                                    color = if (selecionado) Color.White.copy(0.8f) else TextSecondary)
                            }
                        }
                    }
                }

                // Seta indicativa
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("↓", fontSize = 22.sp, color = NavyBlue, fontWeight = FontWeight.Bold)
                }

                // Seleção conta destino
                Text("Conta de destino", fontSize = 13.sp, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(contas.size) { idx ->
                        val selecionado = idx == contaDestinoIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selecionado) GreenInc else Color(0xFFE8EAF6))
                                .clickable { contaDestinoIdx = idx }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(contas[idx].nome, fontSize = 12.sp,
                                    color = if (selecionado) Color.White else TextPrimary,
                                    fontWeight = FontWeight.SemiBold)
                                Text(formatarMoeda(contas[idx].saldo), fontSize = 11.sp,
                                    color = if (selecionado) Color.White.copy(0.8f) else TextSecondary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Toggle: agendar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Agendar para outra data?", fontSize = 13.sp, color = TextPrimary)
                    Switch(
                        checked = agendada,
                        onCheckedChange = { agendada = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NavyBlue,
                            checkedTrackColor = Color(0xFFBBC8F5))
                    )
                }
                if (agendada) {
                    OutlinedTextField(
                        value = dataAgendamento,
                        onValueChange = { dataAgendamento = it },
                        label = { Text("Data (dd/MM/yyyy)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Validação visual: mesmo destino
                if (contaOrigemIdx == contaDestinoIdx) {
                    Text("⚠️ Selecione contas diferentes",
                        fontSize = 12.sp, color = RedExp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onFechar, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = {
                            val v = valor.replace(",", ".").toDoubleOrNull()
                            if (v != null && v > 0 && contaOrigemIdx != contaDestinoIdx) {
                                val data = if (agendada && dataAgendamento.isNotBlank())
                                    dataAgendamento else hoje
                                onSalvar(
                                    contas[contaOrigemIdx],
                                    contas[contaDestinoIdx],
                                    v, data, agendada
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                        enabled = contaOrigemIdx != contaDestinoIdx
                    ) { Text(if (agendada) "Agendar" else "Transferir") }
                }
            }
        }
    }
}

@Composable
fun DialogHistoricoTransferencias(
    transferencias: List<Transferencia>,
    onFechar: () -> Unit
) {
    Dialog(onDismissRequest = onFechar) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Histórico de transferências", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                if (transferencias.isEmpty()) {
                    Text("Nenhuma transferência realizada.", fontSize = 13.sp, color = TextSecondary)
                } else {
                    transferencias.reversed().forEach { trans ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${trans.contaOrigem} → ${trans.contaDestino}",
                                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(trans.data, fontSize = 11.sp, color = TextSecondary)
                                    if (trans.agendada)
                                        Text("Agendada", fontSize = 11.sp, color = OrangeTrans)
                                }
                            }
                            Text(formatarMoeda(trans.valor), fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = NavyBlue)
                        }
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                }

                Button(
                    onClick = onFechar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) { Text("Fechar") }
            }
        }
    }
}

// ══════════════════════════════════════════════
// SEÇÃO NOTIFICAÇÕES E ALERTAS — nova
// ══════════════════════════════════════════════
@Composable
fun SecaoNotificacoes(
    notificacoes: List<Notificacao>,
    onToggleAtiva: (Notificacao) -> Unit,
    onExcluir: (Notificacao) -> Unit,
    onNovaNotificacao: () -> Unit,
    onGerenciar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔔  Alertas e lembretes", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE8EAF6))
                        .clickable { onGerenciar() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Gerenciar", fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, color = NavyBlue)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NavyBlue)
                        .clickable { onNovaNotificacao() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+ Novo", fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }

        if (notificacoes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhum alerta configurado", fontSize = 13.sp, color = TextSecondary)
            }
        } else {
            // Mostra apenas os 3 alertas ativos mais recentes como preview
            val preview = notificacoes.filter { it.ativa }.take(3)
                .ifEmpty { notificacoes.take(3) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                preview.forEach { notif ->
                    CardNotificacao(
                        notif = notif,
                        onToggle = { onToggleAtiva(notif) },
                        onExcluir = { onExcluir(notif) }
                    )
                }
                if (notificacoes.size > 3) {
                    Text(
                        text = "+ ${notificacoes.size - 3} alertas • Toque em Gerenciar para ver todos",
                        fontSize = 12.sp,
                        color = NavyBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGerenciar() }
                            .padding(vertical = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun CardNotificacao(
    notif: Notificacao,
    onToggle: () -> Unit,
    onExcluir: () -> Unit
) {
    val (bgColor, borderColor, emoji) = when (notif.tipo) {
        TipoAlerta.VENCIMENTO    -> Triple(YellowAlert, YellowBorder, "📅")
        TipoAlerta.META_PRAZO   -> Triple(BlueInsight,  BlueBorder,   "🎯")
        TipoAlerta.LIMITE_GASTO -> Triple(RedAlert,     RedBorder,    "⚠️")
        TipoAlerta.LEMBRETE     -> Triple(GreenInsight, GreenBorder,  "🔔")
    }

    val alpha by animateFloatAsState(
        targetValue = if (notif.ativa) 1f else 0.45f,
        animationSpec = tween(300),
        label = "notifAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(emoji, fontSize = 22.sp)
                Column {
                    Text(
                        notif.titulo,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        notif.descricao,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    notif.limiteValor?.let {
                        Text(
                            "Limite: ${formatarMoeda(it)}",
                            fontSize = 11.sp,
                            color = borderColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked = notif.ativa,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.scale(0.75f),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = borderColor,
                        checkedTrackColor = borderColor.copy(alpha = 0.3f),
                        uncheckedTrackColor = Color(0xFFE0E0E0)
                    )
                )
                Text(
                    "✕",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onExcluir() }
                        .padding(4.dp)
                )
            }
        }
    }
}

// ══════════════════════════════════════════════
// SEÇÃO INSIGHTS E SUGESTÕES INTELIGENTES — nova
// ══════════════════════════════════════════════
@Composable
fun SecaoInsights(insights: List<Insight>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💡  Insights financeiros", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE8EAF6))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Baseado no seu histórico", fontSize = 11.sp,
                    color = NavyBlue, fontWeight = FontWeight.SemiBold)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(insights.size) { index ->
                CardInsight(insights[index])
            }
        }
    }
}

@Composable
fun CardInsight(insight: Insight) {
    var expanded by remember { mutableStateOf(false) }
    val (bgColor, borderColor, emoji) = when (insight.tipo) {
        TipoInsight.AUMENTO       -> Triple(RedAlert,     RedBorder,    "📈")
        TipoInsight.REDUCAO       -> Triple(GreenInsight, GreenBorder,  "📉")
        TipoInsight.PREVISAO      -> Triple(BlueInsight,  BlueBorder,   "🔮")
        TipoInsight.RECOMENDACAO  -> Triple(YellowAlert,  YellowBorder, "💡")
    }

    val cardHeight by animateDpAsState(
        targetValue = if (expanded) 180.dp else 140.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "insightHeight"
    )

    Card(
        modifier = Modifier
            .width(200.dp)
            .height(cardHeight)
            .border(1.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Text(emoji, fontSize = 24.sp)
                insight.valor?.let { v ->
                    val label = when (insight.tipo) {
                        TipoInsight.AUMENTO, TipoInsight.REDUCAO ->
                            "${v.toInt()}%"
                        TipoInsight.PREVISAO, TipoInsight.RECOMENDACAO ->
                            formatarMoeda(v)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(borderColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(label, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, color = borderColor)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                insight.categoria?.let {
                    Text(it, fontSize = 10.sp, color = borderColor,
                        fontWeight = FontWeight.Bold)
                }
                Text(
                    insight.titulo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = if (expanded) 3 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedVisibility(visible = expanded) {
                    Text(
                        insight.descricao,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 15.sp
                    )
                }
                Text(
                    text = if (expanded) "▲ menos" else "▼ mais",
                    fontSize = 10.sp,
                    color = borderColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ══════════════════════════════════════════════
// DIALOG: Nova Notificação
// ══════════════════════════════════════════════
@Composable
fun DialogNovaNotificacao(
    onSalvar: (Notificacao) -> Unit,
    onFechar: () -> Unit
) {
    var titulo    by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var tipoSel   by remember { mutableStateOf(TipoAlerta.LEMBRETE) }
    var limite    by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onFechar) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("🔔  Novo alerta", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                // Seletor de tipo
                Text("Tipo de alerta", fontSize = 13.sp, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tipos = listOf(
                        TipoAlerta.LEMBRETE     to "📝 Lembrete",
                        TipoAlerta.VENCIMENTO   to "📅 Vencimento",
                        TipoAlerta.LIMITE_GASTO to "⚠️ Limite",
                        TipoAlerta.META_PRAZO   to "🎯 Meta"
                    )
                    items(tipos.size) { idx ->
                        val (tipo, label) = tipos[idx]
                        val sel = tipoSel == tipo
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sel) NavyBlue else Color(0xFFE8EAF6))
                                .clickable { tipoSel = tipo }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(label, fontSize = 12.sp,
                                color = if (sel) Color.White else TextPrimary,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Campo de limite — só aparece para LIMITE_GASTO
                AnimatedVisibility(visible = tipoSel == TipoAlerta.LIMITE_GASTO) {
                    OutlinedTextField(
                        value = limite,
                        onValueChange = { limite = it },
                        label = { Text("Valor limite (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onFechar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (titulo.isNotBlank()) {
                                onSalvar(
                                    Notificacao(
                                        id = 0,
                                        titulo = titulo,
                                        descricao = descricao,
                                        tipo = tipoSel,
                                        ativa = true,
                                        limiteValor = if (tipoSel == TipoAlerta.LIMITE_GASTO)
                                            limite.replace(",", ".").toDoubleOrNull()
                                        else null
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                    ) { Text("Criar") }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
// DIALOG: Gerenciar todos os alertas
// ══════════════════════════════════════════════
@Composable
fun DialogGerenciarAlertas(
    notificacoes: List<Notificacao>,
    onToggle: (Notificacao) -> Unit,
    onExcluir: (Notificacao) -> Unit,
    onFechar: () -> Unit
) {
    Dialog(onDismissRequest = onFechar) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Gerenciar alertas", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                val ativas = notificacoes.count { it.ativa }
                Text("$ativas de ${notificacoes.size} alertas ativos",
                    fontSize = 13.sp, color = TextSecondary)

                if (notificacoes.isEmpty()) {
                    Text("Nenhum alerta cadastrado.", fontSize = 13.sp, color = TextSecondary)
                } else {
                    notificacoes.forEach { notif ->
                        val (_, borderColor, emoji) = when (notif.tipo) {
                            TipoAlerta.VENCIMENTO    -> Triple(YellowAlert, YellowBorder, "📅")
                            TipoAlerta.META_PRAZO   -> Triple(BlueInsight,  BlueBorder,   "🎯")
                            TipoAlerta.LIMITE_GASTO -> Triple(RedAlert,     RedBorder,    "⚠️")
                            TipoAlerta.LEMBRETE     -> Triple(GreenInsight, GreenBorder,  "🔔")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(emoji, fontSize = 18.sp)
                                Column {
                                    Text(notif.titulo, fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold, color = TextPrimary,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(notif.descricao, fontSize = 11.sp, color = TextSecondary,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Switch(
                                    checked = notif.ativa,
                                    onCheckedChange = { onToggle(notif) },
                                    modifier = Modifier.scale(0.75f),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = borderColor,
                                        checkedTrackColor = borderColor.copy(alpha = 0.3f)
                                    )
                                )
                                Text("✕", fontSize = 14.sp, color = RedExp,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onExcluir(notif) }
                                        .padding(6.dp))
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                }

                Button(
                    onClick = onFechar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) { Text("Fechar") }
            }
        }
    }
}

// ══════════════════════════════════════════════
// Utilitário de moeda
// ══════════════════════════════════════════════
private fun formatarMoeda(valor: Double): String {
    val locale = java.util.Locale("pt", "BR")
    val nf = java.text.NumberFormat.getCurrencyInstance(locale)
    return nf.format(valor)
}