package com.example.guru.home

import android.graphics.Color as AndroidColor
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Canvas
import com.example.guru.R
import com.example.guru.AdicionarScreen
import com.example.guru.analise.AnaliseScreen
import com.example.guru.perfil.PerfilScreen

// ──────────────────────────────────────────────
// Paleta de cores (preservada do original)
// ──────────────────────────────────────────────
private val Teal          = Color(0xFF1FA79D)
private val GreenInc      = Color(0xFF4CAF50)
private val RedExp        = Color(0xFFE53935)
private val BgPage        = Color(0xFFF5F7FA)
private val CardWhite     = Color.White
private val TextPrimary   = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF8A8A9A)
private val NavyBlue      = Color(0xFF1A237E)

// Skeleton
private val SkeletonBase  = Color(0xFFE0E0E0)
private val SkeletonShine = Color(0xFFF5F5F5)

// Cores do donut — mesmas da AnaliseScreen
private val ColorAlimentacao = Color(0xFF9C27B0)
private val ColorTransporte  = Color(0xFF1A237E)
private val ColorCasa        = Color(0xFFFFB300)
private val ColorOutros      = Color(0xFF90A4AE)
private val ColorSaude       = Color(0xFF4CAF50)

// ──────────────────────────────────────────────
// Modelos de dados
// ──────────────────────────────────────────────
data class Transacao(
    val id: Int = 0,
    val descricao: String,
    val valor: Double,
    val tipo: String,           // "receita" ou "despesa"
    val categoria: String = "Outros",
    val iconRes: Int,
    val iconBg: Color
)

data class CategoriaHome(
    val nome: String,
    val valor: Double,
    val cor: Color
)

// ──────────────────────────────────────────────
// Estado global compartilhado (estado local)
// ──────────────────────────────────────────────
@Composable
fun rememberTransacoes() = remember {
    mutableStateOf(
        listOf(
            Transacao(1, "Salário",     4500.0, "receita", "Outros",      R.drawable.transacao, Color(0xFFE8F5E9)),
            Transacao(2, "Freelancer",   720.0, "receita", "Outros",      R.drawable.transacao, Color(0xFFE8F5E9)),
            Transacao(3, "Mc'Donalds",    45.0, "despesa", "Alimentação", R.drawable.analise,   Color(0xFFFFEBEE)),
            Transacao(4, "Uber",          23.0, "despesa", "Transporte",  R.drawable.analise,   Color(0xFFFFEBEE)),
            Transacao(5, "Aluguel",      800.0, "despesa", "Casa",        R.drawable.analise,   Color(0xFFFFEBEE)),
            Transacao(6, "Farmácia",      92.0, "despesa", "Saúde",       R.drawable.analise,   Color(0xFFFFEBEE)),
            Transacao(7, "Supermercado", 250.0, "despesa", "Alimentação", R.drawable.analise,   Color(0xFFFFEBEE)),
            Transacao(8, "Ônibus",        50.0, "despesa", "Transporte",  R.drawable.analise,   Color(0xFFFFEBEE)),
        )
    )
}

// ──────────────────────────────────────────────
// Tela principal (estrutura original preservada)
// ──────────────────────────────────────────────
@Composable
fun DashboardScreen(onLogout: () -> Unit = {}) {

    var telaSelecionada  by remember { mutableStateOf(0) }
    var mostrarAdicionar by remember { mutableStateOf(false) }

    // Estado compartilhado de transações entre Home e futuras telas
    var transacoes by rememberTransacoes()

    Scaffold(
        containerColor = BgPage,
        bottomBar = {
            BottomNavigationMenu(
                selecionado = telaSelecionada,
                onSelect    = { telaSelecionada = it },
                onAdicionar = { mostrarAdicionar = true }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (mostrarAdicionar) {
                AdicionarScreen(onFechar = { mostrarAdicionar = false })
            } else {
                when (telaSelecionada) {
                    0 -> HomeContent(
                        transacoes = transacoes,
                        onAdicionarTransacao = { nova ->
                            transacoes = transacoes + nova.copy(
                                id = (transacoes.maxOfOrNull { it.id } ?: 0) + 1
                            )
                        },
                        onExcluirTransacao = { id ->
                            transacoes = transacoes.filter { it.id != id }
                        }
                    )
                    1 -> TransacoesScreen()
                    2 -> AnaliseScreen()
                    3 -> PerfilScreen()
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// HomeContent — recebe estado de transações
// ──────────────────────────────────────────────
@Composable
fun HomeContent(
    transacoes: List<Transacao>,
    onAdicionarTransacao: (Transacao) -> Unit,
    onExcluirTransacao: (Int) -> Unit
) {
    // Skeleton loading
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1000)
        isLoading = false
    }

    // Saldo calculado dinamicamente
    val totalReceitas = transacoes.filter { it.tipo == "receita" }.sumOf { it.valor }
    val totalDespesas = transacoes.filter { it.tipo == "despesa" }.sumOf { it.valor }
    val saldoTotal    = totalReceitas - totalDespesas

    // Categorias derivadas das transações reais (mesmas cores da AnaliseScreen)
    val corPorCategoria = mapOf(
        "Alimentação" to ColorAlimentacao,
        "Transporte"  to ColorTransporte,
        "Casa"        to ColorCasa,
        "Saúde"       to ColorSaude,
        "Outros"      to ColorOutros
    )
    val categorias = transacoes
        .filter { it.tipo == "despesa" }
        .groupBy { it.categoria }
        .map { (cat, lista) ->
            CategoriaHome(
                nome  = cat,
                valor = lista.sumOf { it.valor },
                cor   = corPorCategoria[cat] ?: ColorOutros
            )
        }
        .sortedByDescending { it.valor }

    // Estado de ocultar saldo
    var saldoOculto by remember { mutableStateOf(false) }

    // Dialog de nova transação
    var showNovaTransacao by remember { mutableStateOf(false) }

    // Filtro e busca
    var filtroTipo by remember { mutableStateOf("Todos") }
    var busca      by remember { mutableStateOf("") }

    val transacoesFiltradas = transacoes
        .filter { t ->
            (filtroTipo == "Todos" || t.tipo == filtroTipo.lowercase()) &&
                    (busca.isBlank() || t.descricao.contains(busca, ignoreCase = true))
        }

    // Animação de entrada dos cards
    var cardsVisiveis by remember { mutableStateOf(false) }
    LaunchedEffect(isLoading) {
        if (!isLoading) {
            kotlinx.coroutines.delay(100)
            cardsVisiveis = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            if (isLoading) SkeletonHeader()
            else AnimatedVisibility(
                visible = cardsVisiveis,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -40 }
            ) {
                HeaderSection(
                    saldo       = saldoTotal,
                    saldoOculto = saldoOculto,
                    onToggleOculto = { saldoOculto = !saldoOculto }
                )
            }
        }

        item {
            if (isLoading) SkeletonCard()
            else AnimatedVisibility(
                visible = cardsVisiveis,
                enter = fadeIn(tween(500, delayMillis = 100)) + slideInVertically(tween(500, 100)) { 60 }
            ) {
                MainCard(
                    totalReceitas        = totalReceitas,
                    totalDespesas        = totalDespesas,
                    transacoes           = transacoesFiltradas,
                    filtroTipo           = filtroTipo,
                    busca                = busca,
                    saldoOculto          = saldoOculto,
                    onFiltroChange       = { filtroTipo = it },
                    onBuscaChange        = { busca = it },
                    onAdicionarTransacao = { showNovaTransacao = true },
                    onExcluirTransacao   = onExcluirTransacao
                )
            }
        }

        item {
            if (isLoading) SkeletonCard(height = 200)
            else AnimatedVisibility(
                visible = cardsVisiveis,
                enter = fadeIn(tween(600, delayMillis = 200)) + slideInVertically(tween(600, 200)) { 60 }
            ) {
                PieChartSection(categorias = categorias, totalDespesas = totalDespesas)
            }
        }
    }

    if (showNovaTransacao) {
        DialogNovaTransacao(
            onSalvar = { nova ->
                onAdicionarTransacao(nova)
                showNovaTransacao = false
            },
            onFechar = { showNovaTransacao = false }
        )
    }
}

// ══════════════════════════════════════════════
// SKELETON LOADING
// ══════════════════════════════════════════════
@Composable
fun skeletonColor(): Color {
    val anim = rememberInfiniteTransition(label = "sk")
    val t by anim.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "skT"
    )
    return lerp(SkeletonBase, SkeletonShine, t)
}

private fun lerp(a: Color, b: Color, t: Float) = Color(
    red   = a.red   + (b.red   - a.red)   * t,
    green = a.green + (b.green - a.green) * t,
    blue  = a.blue  + (b.blue  - a.blue)  * t,
    alpha = 1f
)

@Composable
fun SkeletonHeader() {
    val c = skeletonColor()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.width(80.dp).height(16.dp).clip(RoundedCornerShape(8.dp)).background(c))
        Box(Modifier.width(200.dp).height(36.dp).clip(RoundedCornerShape(8.dp)).background(c))
        Box(Modifier.width(120.dp).height(14.dp).clip(RoundedCornerShape(8.dp)).background(c))
    }
}

@Composable
fun SkeletonCard(height: Int = 180) {
    val c = skeletonColor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(height.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(c)
    )
}

// ══════════════════════════════════════════════
// HEADER — ocultar/exibir saldo funcional
// ══════════════════════════════════════════════
@Composable
fun HeaderSection(
    saldo: Double,
    saldoOculto: Boolean,
    onToggleOculto: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(top = 24.dp, bottom = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.menu),
                    contentDescription = "Menu",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Text("Guru", fontSize = 30.sp, fontWeight = FontWeight.Bold,
                color = NavyBlue, letterSpacing = 1.sp)

            Spacer(Modifier.height(8.dp))

            Text("Saldo em contas", fontSize = 13.sp, color = TextSecondary)

            // Saldo com animação de troca
            AnimatedContent(
                targetState = saldoOculto,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "saldo_anim"
            ) { oculto ->
                Text(
                    text = if (oculto) "R$ ••••••" else formatarMoeda(saldo),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(6.dp))

            // Botão do olho — funcional
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onToggleOculto() }
                    .padding(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.eye),
                    contentDescription = if (saldoOculto) "Exibir saldo" else "Ocultar saldo",
                    tint = if (saldoOculto) Teal else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

// ══════════════════════════════════════════════
// MAIN CARD — com filtro, busca, excluir, adicionar
// ══════════════════════════════════════════════
@Composable
fun MainCard(
    totalReceitas: Double,
    totalDespesas: Double,
    transacoes: List<Transacao>,
    filtroTipo: String,
    busca: String,
    saldoOculto: Boolean,
    onFiltroChange: (String) -> Unit,
    onBuscaChange: (String) -> Unit,
    onAdicionarTransacao: () -> Unit,
    onExcluirTransacao: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Receitas / Despesas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.seta_cima), "Receitas",
                            tint = GreenInc, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Receitas", fontSize = 13.sp, color = GreenInc,
                            fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (saldoOculto) "R$ ••••" else "+${formatarMoeda(totalReceitas)}",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GreenInc
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Despesas", fontSize = 13.sp, color = RedExp,
                            fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (saldoOculto) "R$ ••••" else "-${formatarMoeda(totalDespesas)}",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RedExp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(Color(0xFFFFEBEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.seta_baixo), "Despesas",
                            tint = RedExp, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── NOVO: Campo de busca ──
            OutlinedTextField(
                value = busca,
                onValueChange = onBuscaChange,
                placeholder = { Text("Buscar transação...", fontSize = 13.sp) },
                leadingIcon = {
                    Text("🔍", fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
                },
                trailingIcon = {
                    if (busca.isNotBlank()) {
                        Text("✕", fontSize = 14.sp, color = TextSecondary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onBuscaChange("") }
                                .padding(8.dp))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = NavyBlue
                )
            )

            Spacer(Modifier.height(10.dp))

            // ── NOVO: Chips de filtro + botão adicionar ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Todos", "Receita", "Despesa").forEach { tipo ->
                        val sel = filtroTipo == tipo
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    when {
                                        sel && tipo == "Receita" -> Color(0xFFE8F5E9)
                                        sel && tipo == "Despesa" -> Color(0xFFFFEBEE)
                                        sel -> Color(0xFFE8EAF6)
                                        else -> Color(0xFFF5F5F5)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        sel && tipo == "Receita" -> GreenInc
                                        sel && tipo == "Despesa" -> RedExp
                                        sel -> NavyBlue
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { onFiltroChange(tipo) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                tipo, fontSize = 12.sp,
                                color = when {
                                    sel && tipo == "Receita" -> GreenInc
                                    sel && tipo == "Despesa" -> RedExp
                                    sel -> NavyBlue
                                    else -> TextSecondary
                                },
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Botão + adicionar transação
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyBlue)
                        .clickable { onAdicionarTransacao() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+ Adicionar", fontSize = 12.sp,
                        color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Extrato", fontSize = 13.sp, color = TextSecondary)
                Text(
                    "${transacoes.size} registro${if (transacoes.size != 1) "s" else ""}",
                    fontSize = 11.sp, color = TextSecondary
                )
            }

            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp,
                modifier = Modifier.padding(vertical = 10.dp))

            if (transacoes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (busca.isNotBlank()) "Nenhum resultado para \"$busca\""
                        else "Nenhuma transação encontrada",
                        fontSize = 13.sp, color = TextSecondary, textAlign = TextAlign.Center
                    )
                }
            } else {
                transacoes.forEach { transacao ->
                    TransacaoRow(
                        transacao   = transacao,
                        saldoOculto = saldoOculto,
                        onExcluir   = { onExcluirTransacao(transacao.id) }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

// ══════════════════════════════════════════════
// TRANSAÇÃO ROW — com swipe para excluir
// ══════════════════════════════════════════════
@Composable
fun TransacaoRow(
    transacao: Transacao,
    saldoOculto: Boolean,
    onExcluir: () -> Unit
) {
    var offsetX   by remember { mutableStateOf(0f) }
    var excluindo by remember { mutableStateOf(false) }

    val animOffset by animateFloatAsState(
        targetValue = if (excluindo) -300f else offsetX.coerceIn(-120f, 0f),
        animationSpec = tween(200),
        label = "swipe"
    )

    // Dispara exclusão quando swipe suficiente
    LaunchedEffect(excluindo) {
        if (excluindo) {
            kotlinx.coroutines.delay(250)
            onExcluir()
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Fundo vermelho (revelado pelo swipe)
        Row(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFFEBEE))
                .padding(end = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { excluindo = true }
                    .padding(8.dp)
            ) {
                Text("🗑️", fontSize = 18.sp)
                Text("Excluir", fontSize = 10.sp, color = RedExp,
                    fontWeight = FontWeight.Bold)
            }
        }

        // Item principal com drag
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = animOffset.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardWhite)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX < -80f) excluindo = true
                            else offsetX = 0f
                        },
                        onHorizontalDrag = { _, delta ->
                            offsetX = (offsetX + delta).coerceIn(-120f, 0f)
                        }
                    )
                }
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(transacao.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(transacao.iconRes),
                        transacao.descricao,
                        tint = if (transacao.tipo == "receita") GreenInc else RedExp,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(transacao.descricao, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(transacao.categoria, fontSize = 11.sp, color = TextSecondary)
                }
            }

            Text(
                text = if (saldoOculto) "••••"
                else if (transacao.tipo == "receita") "+${formatarMoeda(transacao.valor)}"
                else "-${formatarMoeda(transacao.valor)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (transacao.tipo == "receita") GreenInc else RedExp
            )
        }
    }

    Spacer(Modifier.height(4.dp))
}

// ══════════════════════════════════════════════
// PIE CHART — Canvas puro, dados reais, cores da AnaliseScreen
// ══════════════════════════════════════════════
@Composable
fun PieChartSection(
    categorias: List<CategoriaHome>,
    totalDespesas: Double
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text("Despesas por categoria", fontSize = 16.sp,
            fontWeight = FontWeight.Bold, color = TextPrimary,
            modifier = Modifier.padding(bottom = 10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            if (categorias.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhuma despesa registrada",
                        fontSize = 13.sp, color = TextSecondary)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DonutChartHome(
                        categorias = categorias,
                        modifier   = Modifier.size(160.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        categorias.forEach { cat ->
                            val pct = if (totalDespesas > 0)
                                (cat.valor / totalDespesas * 100) else 0.0
                            PieLegendItem(
                                color   = cat.cor,
                                label   = cat.nome,
                                percent = "${"%.0f".format(pct)}%"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChartHome(categorias: List<CategoriaHome>, modifier: Modifier = Modifier) {
    val total = categorias.sumOf { it.valor }.toFloat()
    var animado by remember { mutableStateOf(false) }
    val sweep by animateFloatAsState(
        targetValue = if (animado) 360f else 0f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "donut_home"
    )
    LaunchedEffect(categorias) { animado = false; animado = true }

    Canvas(modifier = modifier) {
        var startAngle = -90f
        val strokeW = size.minDimension * 0.18f
        val radius  = (size.minDimension - strokeW) / 2f
        val topLeft = Offset((size.width - radius * 2) / 2f, (size.height - radius * 2) / 2f)
        val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)

        categorias.forEach { cat ->
            val sweepAngle = (cat.valor.toFloat() / total) * sweep
            drawArc(
                color       = cat.cor,
                startAngle  = startAngle,
                sweepAngle  = sweepAngle,
                useCenter   = false,
                topLeft     = topLeft,
                size        = arcSize,
                style       = Stroke(strokeW, cap = StrokeCap.Butt)
            )
            startAngle += sweepAngle
        }
    }
}

// PieLegendItem — preservado do original
@Composable
fun PieLegendItem(color: Color, label: String, percent: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.width(88.dp))
        Text(percent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

// ══════════════════════════════════════════════
// DIALOG: Nova Transação
// ══════════════════════════════════════════════
@Composable
fun DialogNovaTransacao(
    onSalvar: (Transacao) -> Unit,
    onFechar: () -> Unit
) {
    var descricao  by remember { mutableStateOf("") }
    var valor      by remember { mutableStateOf("") }
    var tipo       by remember { mutableStateOf("despesa") }
    var categoria  by remember { mutableStateOf("Outros") }

    val categorias = listOf("Alimentação", "Transporte", "Casa", "Saúde", "Outros")

    Dialog(onDismissRequest = onFechar) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Nova transação", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                // Tipo: receita / despesa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("receita" to "📈 Receita", "despesa" to "📉 Despesa").forEach { (t, label) ->
                        val sel = tipo == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (sel && t == "receita") Color(0xFFE8F5E9)
                                    else if (sel) Color(0xFFFFEBEE)
                                    else Color(0xFFF5F5F5)
                                )
                                .border(
                                    1.dp,
                                    if (sel && t == "receita") GreenInc
                                    else if (sel) RedExp
                                    else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { tipo = t }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color = if (sel && t == "receita") GreenInc
                                else if (sel) RedExp else TextSecondary)
                        }
                    }
                }

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Categoria (só para despesa)
                AnimatedVisibility(visible = tipo == "despesa") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Categoria", fontSize = 13.sp, color = TextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categorias) { cat ->
                                val sel = categoria == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) NavyBlue else Color(0xFFE8EAF6))
                                        .clickable { categoria = cat }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(cat, fontSize = 12.sp,
                                        color = if (sel) Color.White else TextPrimary,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onFechar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancelar") }

                    Button(
                        onClick = {
                            val v = valor.replace(",", ".").toDoubleOrNull()
                            if (descricao.isNotBlank() && v != null && v > 0) {
                                onSalvar(
                                    Transacao(
                                        descricao = descricao,
                                        valor     = v,
                                        tipo      = tipo,
                                        categoria = if (tipo == "receita") "Outros" else categoria,
                                        iconRes   = if (tipo == "receita") R.drawable.transacao else R.drawable.analise,
                                        iconBg    = if (tipo == "receita") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    )
                                )
                            }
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

// ══════════════════════════════════════════════
// BOTTOM NAVIGATION (original preservado)
// ══════════════════════════════════════════════
@Composable
fun BottomNavigationMenu(
    selecionado: Int = 0,
    onSelect: (Int) -> Unit = {},
    onAdicionar: () -> Unit = {}
) {
    data class NavItem(val label: String, val iconRes: Int)

    val navItems = listOf(
        NavItem("Home",       R.drawable.home),
        NavItem("Transações", R.drawable.transacao),
        NavItem("Análise",    R.drawable.analise),
        NavItem("Perfil",     R.drawable.perfil)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp)
            .background(CardWhite)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.take(2).forEachIndexed { index, item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = { onSelect(index) }) {
                        Icon(
                            painterResource(item.iconRes), item.label,
                            tint = if (selecionado == index) Teal else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(item.label, fontSize = 11.sp,
                        color = if (selecionado == index) Teal else TextSecondary)
                }
            }

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .offset(y = (-10).dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(
                            listOf(Color(0xFF26C6DA), Color(0xFF00897B))))
                        .clickable { onAdicionar() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.add), "Adicionar",
                        tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            navItems.takeLast(2).forEachIndexed { index, item ->
                val realIndex = index + 2
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = { onSelect(realIndex) }) {
                        Icon(
                            painterResource(item.iconRes), item.label,
                            tint = if (selecionado == realIndex) Teal else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(item.label, fontSize = 11.sp,
                        color = if (selecionado == realIndex) Teal else TextSecondary)
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Utilitário de moeda
// ──────────────────────────────────────────────
private fun formatarMoeda(valor: Double): String {
    val locale = java.util.Locale("pt", "BR")
    val nf = java.text.NumberFormat.getCurrencyInstance(locale)
    return nf.format(valor)
}

