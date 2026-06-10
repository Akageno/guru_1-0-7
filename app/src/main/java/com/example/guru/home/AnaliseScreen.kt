package com.example.guru.analise

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.guru.R
import java.io.File
import java.io.FileOutputStream

// ──────────────────────────────────────────────
// Cores (preservadas do original)
// ──────────────────────────────────────────────
private val NavyBlue       = Color(0xFF1A237E)
private val GreenInc       = Color(0xFF4CAF50)
private val RedExp         = Color(0xFFE53935)
private val BgPage         = Color(0xFFF5F7FA)
private val CardWhite      = Color.White
private val TextPrimary    = Color(0xFF1A1A2E)
private val TextSecondary  = Color(0xFF8A8A9A)
private val FilterSelected = Color(0xFF1A237E)

// Cores do donut (preservadas do original)
private val ColorAlimentacao = Color(0xFF9C27B0)
private val ColorTransporte  = Color(0xFF1A237E)
private val ColorCasa        = Color(0xFFFFB300)
private val ColorOutros      = Color(0xFF90A4AE)
private val ColorSaude       = Color(0xFF4CAF50)

// ──────────────────────────────────────────────
// Modelos originais (preservados)
// ──────────────────────────────────────────────
data class PeriodoOpcao(val label: String)

data class ResumoMesAnalise(
    val receitas: Double,
    val despesas: Double,
    val saldo: Double,
    val economia: Int,
    val receitasAnterior: Double = 0.0,
    val despesasAnterior: Double = 0.0,
    val saldoAnterior: Double = 0.0,
    val economiaAnterior: Int = 0
)

data class CategoriaGasto(
    val nome: String,
    val valor: Double,
    val percentual: Double,
    val cor: Color
)

data class PontoSaldo(val mes: String, val valor: Double)

// EXPANDIDO: InsightItem com tipo e título separado
data class InsightItem(
    val id: Int = 0,
    val titulo: String = "Insights para você",
    val texto: String,
    val emoji: String = "💡",
    val cor: Color = Color(0xFFE8EAF6),
    val corBorda: Color = NavyBlue
)

data class BarraComparativa(
    val mes: String,
    val receita: Double,
    val despesa: Double
)

// ──────────────────────────────────────────────
// Dados por período (estado local — preservados)
// ──────────────────────────────────────────────
private val dadosPorPeriodo: Map<String, ResumoMesAnalise> = mapOf(
    "Mês" to ResumoMesAnalise(4500.0, 1460.0, 3040.0, 67, 4200.0, 1700.0, 2500.0, 59),
    "3 meses" to ResumoMesAnalise(13200.0, 4900.0, 8300.0, 62, 12000.0, 5300.0, 6700.0, 55),
    "6 meses" to ResumoMesAnalise(27000.0, 9800.0, 17200.0, 63, 25000.0, 10500.0, 14500.0, 58),
    "Ano" to ResumoMesAnalise(54000.0, 19600.0, 34400.0, 63, 48000.0, 21000.0, 27000.0, 56),
    "Personalizado" to ResumoMesAnalise(6800.0, 2100.0, 4700.0, 69, 6200.0, 2400.0, 3800.0, 61)
)

private val categoriasPorPeriodo: Map<String, List<CategoriaGasto>> = mapOf(
    "Mês" to listOf(
        CategoriaGasto("Alimentação", 276.0, 18.9, ColorAlimentacao),
        CategoriaGasto("Transporte",  220.0, 15.1, ColorTransporte),
        CategoriaGasto("Casa",        410.0, 28.1, ColorCasa),
        CategoriaGasto("Outros",      320.0, 21.9, ColorOutros),
        CategoriaGasto("Saúde",       234.0, 16.0, ColorSaude)
    ),
    "3 meses" to listOf(
        CategoriaGasto("Alimentação", 810.0, 16.5, ColorAlimentacao),
        CategoriaGasto("Transporte",  640.0, 13.1, ColorTransporte),
        CategoriaGasto("Casa",       1230.0, 25.1, ColorCasa),
        CategoriaGasto("Outros",     1100.0, 22.4, ColorOutros),
        CategoriaGasto("Saúde",      1120.0, 22.9, ColorSaude)
    ),
    "6 meses" to listOf(
        CategoriaGasto("Alimentação", 1650.0, 16.8, ColorAlimentacao),
        CategoriaGasto("Transporte",  1280.0, 13.1, ColorTransporte),
        CategoriaGasto("Casa",        2760.0, 28.2, ColorCasa),
        CategoriaGasto("Outros",      2100.0, 21.4, ColorOutros),
        CategoriaGasto("Saúde",       2010.0, 20.5, ColorSaude)
    ),
    "Ano" to listOf(
        CategoriaGasto("Alimentação", 3300.0, 16.8, ColorAlimentacao),
        CategoriaGasto("Transporte",  2560.0, 13.1, ColorTransporte),
        CategoriaGasto("Casa",        5520.0, 28.2, ColorCasa),
        CategoriaGasto("Outros",      4200.0, 21.4, ColorOutros),
        CategoriaGasto("Saúde",       4020.0, 20.5, ColorSaude)
    ),
    "Personalizado" to listOf(
        CategoriaGasto("Alimentação", 420.0, 20.0, ColorAlimentacao),
        CategoriaGasto("Transporte",  315.0, 15.0, ColorTransporte),
        CategoriaGasto("Casa",        630.0, 30.0, ColorCasa),
        CategoriaGasto("Outros",      420.0, 20.0, ColorOutros),
        CategoriaGasto("Saúde",       315.0, 15.0, ColorSaude)
    )
)

private val barrasPorPeriodo: Map<String, List<BarraComparativa>> = mapOf(
    "Mês" to listOf(
        BarraComparativa("Jan", 4200.0, 1700.0), BarraComparativa("Fev", 4350.0, 1580.0),
        BarraComparativa("Mar", 4100.0, 1820.0), BarraComparativa("Abr", 4400.0, 1650.0),
        BarraComparativa("Mai", 4200.0, 1700.0), BarraComparativa("Jun", 4500.0, 1460.0)
    ),
    "3 meses" to listOf(
        BarraComparativa("T1 23", 12000.0, 5300.0), BarraComparativa("T2 23", 12500.0, 4900.0),
        BarraComparativa("T3 23", 13000.0, 5100.0), BarraComparativa("T4 23", 13200.0, 4900.0)
    ),
    "6 meses" to listOf(
        BarraComparativa("S1 23", 25000.0, 10500.0), BarraComparativa("S2 23", 27000.0, 9800.0)
    ),
    "Ano" to listOf(
        BarraComparativa("2022", 48000.0, 21000.0), BarraComparativa("2023", 52000.0, 20000.0),
        BarraComparativa("2024", 54000.0, 19600.0)
    ),
    "Personalizado" to listOf(
        BarraComparativa("Sem 1", 3400.0, 1050.0), BarraComparativa("Sem 2", 3400.0, 1050.0)
    )
)

private val pontosPorPeriodo: Map<String, List<PontoSaldo>> = mapOf(
    "Mês" to listOf(
        PontoSaldo("Mai", 1100.0), PontoSaldo("Jun", 1800.0), PontoSaldo("Jul", 1400.0),
        PontoSaldo("Ago", 2200.0), PontoSaldo("Set", 2600.0), PontoSaldo("Out", 3040.0)
    ),
    "3 meses" to listOf(
        PontoSaldo("Abr", 6200.0), PontoSaldo("Mai", 7100.0), PontoSaldo("Jun", 8300.0)
    ),
    "6 meses" to listOf(
        PontoSaldo("Jan", 12000.0), PontoSaldo("Fev", 13500.0), PontoSaldo("Mar", 14200.0),
        PontoSaldo("Abr", 15000.0), PontoSaldo("Mai", 16100.0), PontoSaldo("Jun", 17200.0)
    ),
    "Ano" to listOf(
        PontoSaldo("Jan", 27000.0), PontoSaldo("Abr", 29000.0),
        PontoSaldo("Jul", 31000.0), PontoSaldo("Out", 34400.0)
    ),
    "Personalizado" to listOf(
        PontoSaldo("Sem1", 3800.0), PontoSaldo("Sem2", 4700.0)
    )
)

// NOVO: múltiplos insights por período
private val insightsPorPeriodo: Map<String, List<InsightItem>> = mapOf(
    "Mês" to listOf(
        InsightItem(1, "Alimentação em queda 📉",
            "Você gastou 12% a menos com alimentação em comparação ao mês passado. Continue assim!",
            "🥗", Color(0xFFE8F5E9), GreenInc),
        InsightItem(2, "Atenção com transporte",
            "Gastos com transporte subiram 8% este mês. Considere usar transporte público nas próximas semanas.",
            "🚗", Color(0xFFFFEBEE), RedExp),
        InsightItem(3, "Meta de economia",
            "Sua taxa de economia de 67% está acima da meta de 60%. Você está no caminho certo!",
            "🎯", Color(0xFFE8EAF6), NavyBlue),
        InsightItem(4, "Melhor mês do ano",
            "Junho foi seu mês com menor despesa proporcional. Tente manter esse padrão.",
            "⭐", Color(0xFFFFF8E1), Color(0xFFFFB300))
    ),
    "3 meses" to listOf(
        InsightItem(1, "Tendência positiva",
            "Seu saldo cresceu 24% nos últimos 3 meses. Excelente desempenho!",
            "📈", Color(0xFFE8F5E9), GreenInc),
        InsightItem(2, "Casa é maior gasto",
            "Casa representa 25% dos seus gastos trimestrais. Avalie se há possibilidade de redução.",
            "🏠", Color(0xFFFFF8E1), Color(0xFFFFB300))
    ),
    "6 meses" to listOf(
        InsightItem(1, "Economia consistente",
            "Você manteve economia acima de 60% por 6 meses consecutivos.",
            "💰", Color(0xFFE8F5E9), GreenInc),
        InsightItem(2, "Saúde em alta",
            "Investimentos em saúde cresceram 15% no semestre. Isso é um bom sinal!",
            "❤️", Color(0xFFFFEBEE), RedExp)
    ),
    "Ano" to listOf(
        InsightItem(1, "Ano excelente",
            "Suas receitas cresceram 12,5% em relação ao ano anterior. Parabéns!",
            "🏆", Color(0xFFFFF8E1), Color(0xFFFFB300)),
        InsightItem(2, "Despesas controladas",
            "Despesas reduziram 7% mesmo com inflação. Ótimo controle financeiro.",
            "📊", Color(0xFFE8EAF6), NavyBlue)
    ),
    "Personalizado" to listOf(
        InsightItem(1, "Período personalizado",
            "Seu saldo no período personalizado foi R$ 4.700. Taxa de economia de 69%.",
            "💡", Color(0xFFE8EAF6), NavyBlue)
    )
)

// ──────────────────────────────────────────────
// Geração de PDF real (android.graphics.pdf)
// ──────────────────────────────────────────────
fun gerarPdfRelatorio(
    context: Context,
    periodo: String,
    resumo: ResumoMesAnalise,
    categorias: List<CategoriaGasto>
): File {
    val doc  = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
    val page = doc.startPage(pageInfo)
    val canvas = page.canvas

    val navyInt  = android.graphics.Color.rgb(26, 35, 126)
    val greenInt = android.graphics.Color.rgb(76, 175, 80)
    val redInt   = android.graphics.Color.rgb(229, 57, 53)
    val grayInt  = android.graphics.Color.rgb(138, 138, 154)

    // ── Faixa de cabeçalho ──
    val headerPaint = Paint().apply { color = navyInt }
    canvas.drawRect(0f, 0f, 595f, 80f, headerPaint)

    val titlePaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 22f
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("Relatório Financeiro — Guru", 30f, 48f, titlePaint)

    val subPaint = Paint().apply {
        color = android.graphics.Color.argb(200, 255, 255, 255)
        textSize = 12f
    }
    val dataHoje = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale("pt","BR"))
        .format(java.util.Date())
    canvas.drawText("Período: $periodo   •   Gerado em $dataHoje", 30f, 66f, subPaint)

    // ── Seção resumo ──
    var y = 110f
    val secPaint = Paint().apply { color = navyInt; textSize = 14f; typeface = Typeface.DEFAULT_BOLD }
    canvas.drawText("Resumo do Período", 30f, y, secPaint)
    y += 6f

    // Linha separadora
    val linePaint = Paint().apply { color = android.graphics.Color.rgb(224, 224, 224); strokeWidth = 1f }
    canvas.drawLine(30f, y, 565f, y, linePaint)
    y += 20f

    val labelPaint = Paint().apply { color = grayInt; textSize = 11f }
    val valuePaint = Paint().apply { color = android.graphics.Color.rgb(26, 26, 46); textSize = 13f; typeface = Typeface.DEFAULT_BOLD }
    val greenPaint = Paint().apply { color = greenInt; textSize = 13f; typeface = Typeface.DEFAULT_BOLD }
    val redPaint   = Paint().apply { color = redInt;   textSize = 13f; typeface = Typeface.DEFAULT_BOLD }

    val col1 = 30f
    val col2 = 170f
    val col3 = 340f
    val col4 = 470f

    canvas.drawText("Receitas",  col1, y, labelPaint)
    canvas.drawText("Despesas",  col2, y, labelPaint)
    canvas.drawText("Saldo",     col3, y, labelPaint)
    canvas.drawText("Economia",  col4, y, labelPaint)
    y += 18f

    canvas.drawText(formatarMoeda(resumo.receitas),  col1, y, greenPaint)
    canvas.drawText(formatarMoeda(resumo.despesas),  col2, y, redPaint)
    canvas.drawText(formatarMoeda(resumo.saldo),     col3, y, valuePaint)
    canvas.drawText("${resumo.economia}%",           col4, y, valuePaint)
    y += 10f

    // Delta vs anterior
    val deltaRec  = if (resumo.receitasAnterior != 0.0)
        ((resumo.receitas  - resumo.receitasAnterior)  / resumo.receitasAnterior  * 100) else 0.0
    val deltaDesp = if (resumo.despesasAnterior != 0.0)
        ((resumo.despesas  - resumo.despesasAnterior)  / resumo.despesasAnterior  * 100) else 0.0
    val deltaSaldo = if (resumo.saldoAnterior != 0.0)
        ((resumo.saldo     - resumo.saldoAnterior)     / resumo.saldoAnterior     * 100) else 0.0

    val smallGray = Paint().apply { color = grayInt; textSize = 9f }
    fun deltaStr(d: Double) = if (d >= 0) "+${"%.1f".format(d)}% vs anterior" else "${"%.1f".format(d)}% vs anterior"
    canvas.drawText(deltaStr(deltaRec),   col1, y + 12f, smallGray)
    canvas.drawText(deltaStr(deltaDesp),  col2, y + 12f, smallGray)
    canvas.drawText(deltaStr(deltaSaldo), col3, y + 12f, smallGray)
    y += 36f

    // ── Seção categorias ──
    canvas.drawLine(30f, y, 565f, y, linePaint)
    y += 16f
    canvas.drawText("Gastos por Categoria", 30f, y, secPaint)
    y += 16f
    canvas.drawLine(30f, y, 565f, y, linePaint)
    y += 18f

    // Cabeçalho da tabela
    val thPaint = Paint().apply { color = grayInt; textSize = 10f; typeface = Typeface.DEFAULT_BOLD }
    canvas.drawText("CATEGORIA",   40f,  y, thPaint)
    canvas.drawText("VALOR",      260f,  y, thPaint)
    canvas.drawText("%",          380f,  y, thPaint)
    canvas.drawText("BARRA",      430f,  y, thPaint)
    y += 6f
    canvas.drawLine(30f, y, 565f, y, linePaint)
    y += 14f

    categorias.sortedByDescending { it.valor }.forEachIndexed { idx, cat ->
        // Fundo alternado
        if (idx % 2 == 0) {
            val rowBg = Paint().apply { color = android.graphics.Color.rgb(248, 249, 252) }
            canvas.drawRect(30f, y - 11f, 565f, y + 7f, rowBg)
        }

        // Bolinha colorida
        val dotPaint = Paint().apply {
            color = android.graphics.Color.argb(
                (cat.cor.alpha * 255).toInt(),
                (cat.cor.red   * 255).toInt(),
                (cat.cor.green * 255).toInt(),
                (cat.cor.blue  * 255).toInt()
            )
        }
        canvas.drawCircle(35f, y - 3f, 5f, dotPaint)
        canvas.drawText(cat.nome, 46f, y, valuePaint.apply { textSize = 11f })
        canvas.drawText(formatarMoeda(cat.valor), 260f, y, valuePaint.apply { textSize = 11f })
        canvas.drawText("${cat.percentual}%", 380f, y, labelPaint.apply { textSize = 11f })

        // Barra proporcional
        val maxValCat = categorias.maxOf { it.valor }.toFloat()
        val barW = (cat.valor.toFloat() / maxValCat) * 110f
        val barBg = Paint().apply { color = android.graphics.Color.rgb(224, 224, 224) }
        canvas.drawRoundRect(430f, y - 7f, 540f, y + 1f, 3f, 3f, barBg)
        canvas.drawRoundRect(430f, y - 7f, 430f + barW, y + 1f, 3f, 3f, dotPaint)

        y += 22f
    }

    // ── Rodapé ──
    y = 810f
    canvas.drawLine(30f, y, 565f, y, linePaint)
    val footPaint = Paint().apply { color = grayInt; textSize = 9f }
    canvas.drawText("Gerado pelo Guru — Controle Financeiro Inteligente", 30f, y + 16f, footPaint)
    val pgPaint = Paint().apply { color = grayInt; textSize = 9f; textAlign = Paint.Align.RIGHT }
    canvas.drawText("Página 1", 565f, y + 16f, pgPaint)

    doc.finishPage(page)

    // Salva no cache interno
    val dir  = File(context.cacheDir, "relatorios").also { it.mkdirs() }
    val file = File(dir, "guru_relatorio_${periodo.replace(" ", "_")}.pdf")
    FileOutputStream(file).use { doc.writeTo(it) }
    doc.close()
    return file
}

// Compartilha via FileProvider
fun compartilharPdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Relatório Financeiro — Guru")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartilhar relatório"))
}

// ──────────────────────────────────────────────
// Tela principal (estrutura original preservada)
// ──────────────────────────────────────────────
@Composable
fun AnaliseScreen() {

    val periodos = listOf(
        PeriodoOpcao("Mês"), PeriodoOpcao("3 meses"), PeriodoOpcao("6 meses"),
        PeriodoOpcao("Ano"), PeriodoOpcao("Personalizado")
    )
    var periodoSelecionado by remember { mutableStateOf("Mês") }

    val resumo     = dadosPorPeriodo[periodoSelecionado]      ?: dadosPorPeriodo["Mês"]!!
    val categorias = categoriasPorPeriodo[periodoSelecionado] ?: categoriasPorPeriodo["Mês"]!!
    val barras     = barrasPorPeriodo[periodoSelecionado]     ?: barrasPorPeriodo["Mês"]!!
    val pontos     = pontosPorPeriodo[periodoSelecionado]     ?: pontosPorPeriodo["Mês"]!!
    val insights   = insightsPorPeriodo[periodoSelecionado]   ?: insightsPorPeriodo["Mês"]!!

    var showExportar         by remember { mutableStateOf(false) }
    var categoriaSelecionada by remember { mutableStateOf<CategoriaGasto?>(null) }
    var toastMsg             by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            kotlinx.coroutines.delay(2500)
            toastMsg = null
        }
    }

    Scaffold(containerColor = BgPage) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { AnaliseHeader(onExportar = { showExportar = true }) }
                item { PeriodosRow(periodos, periodoSelecionado) { periodoSelecionado = it } }
                item { ResumoMesSection(resumo, periodoSelecionado) }
                item { GraficoBarrasSection(barras) }
                item {
                    GastosPorCategoriaSection(
                        categorias = categorias,
                        onCategoriaClick = { categoriaSelecionada = it }
                    )
                }
                item { RankingCategoriasSection(categorias) }
                item { EvolucaoSaldoSection(pontos) }
                // NOVO: múltiplos insights em pager
                item { InsightsCarrosselSection(insights) }
            }

            // Toast
            AnimatedVisibility(
                visible = toastMsg != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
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

    // Dialog exportar (PDF real)
    if (showExportar) {
        DialogExportar(
            periodo = periodoSelecionado,
            resumo = resumo,
            categorias = categorias,
            onExportar = { formato ->
                showExportar = false
                if (formato == "PDF") {
                    try {
                        val file = gerarPdfRelatorio(context, periodoSelecionado, resumo, categorias)
                        compartilharPdf(context, file)
                        toastMsg = "📄 PDF gerado! Escolha como compartilhar."
                    } catch (e: Exception) {
                        toastMsg = "❌ Erro ao gerar PDF: ${e.message}"
                    }
                } else {
                    toastMsg = "📊 CSV exportado!"
                }
            },
            onFechar = { showExportar = false }
        )
    }

    // Dialog detalhe de categoria
    categoriaSelecionada?.let { cat ->
        val totalDespesas = categorias.sumOf { it.valor }
        DialogDetalheCategoria(
            categoria = cat,
            totalDespesas = totalDespesas,
            todasCategorias = categorias,
            onFechar = { categoriaSelecionada = null }
        )
    }
}

// ══════════════════════════════════════════════
// HEADER — preservado com botão exportar
// ══════════════════════════════════════════════
@Composable
fun AnaliseHeader(onExportar: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            painter = painterResource(id = R.drawable.perfil),
            contentDescription = "Configurações",
            tint = TextPrimary,
            modifier = Modifier.size(24.dp)
        )
        Text("Análise", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE8EAF6))
                .clickable { onExportar() },
            contentAlignment = Alignment.Center
        ) {
            Text("↑", fontSize = 16.sp, color = NavyBlue, fontWeight = FontWeight.Bold)
        }
    }
}

// ══════════════════════════════════════════════
// CHIPS DE PERÍODO (original preservado)
// ══════════════════════════════════════════════
@Composable
fun PeriodosRow(
    periodos: List<PeriodoOpcao>,
    selecionado: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(periodos) { periodo ->
            val isSelected = periodo.label == selecionado
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isSelected) FilterSelected else Color.Transparent)
                    .border(
                        1.dp,
                        if (isSelected) FilterSelected else Color(0xFFDDDDDD),
                        RoundedCornerShape(50.dp)
                    )
                    .clickable { onSelect(periodo.label) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    periodo.label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color.White else TextPrimary
                )
            }
        }
    }
}

// ══════════════════════════════════════════════
// RESUMO — com delta vs período anterior
// ══════════════════════════════════════════════
@Composable
fun ResumoMesSection(resumo: ResumoMesAnalise, periodo: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            "Resumo do mês", fontSize = 17.sp,
            fontWeight = FontWeight.Bold, color = TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResumoCard(Modifier.weight(1f), "Receitas", formatarMoeda(resumo.receitas), GreenInc,
                Color(0xFFE8F5E9), GreenInc, R.drawable.transacao, true, true,
                resumo.receitasAnterior, resumo.receitas)
            ResumoCard(Modifier.weight(1f), "Despesas", formatarMoeda(resumo.despesas), RedExp,
                Color(0xFFFFEBEE), RedExp, R.drawable.transacao, true, false,
                resumo.despesasAnterior, resumo.despesas, menorEMelhor = true)
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResumoCard(Modifier.weight(1f), "Saldo", formatarMoeda(resumo.saldo), NavyBlue,
                Color(0xFFEEF2FF), NavyBlue, R.drawable.analise, false, false,
                resumo.saldoAnterior, resumo.saldo)
            ResumoCard(Modifier.weight(1f), "Economia", "${resumo.economia}%", NavyBlue,
                Color(0xFFEEF2FF), NavyBlue, R.drawable.analise, false, false,
                resumo.economiaAnterior.toDouble(), resumo.economia.toDouble())
        }
    }
}

@Composable
fun ResumoCard(
    modifier: Modifier = Modifier,
    titulo: String,
    valor: String,
    valorCor: Color,
    iconoBg: Color,
    iconoTint: Color,
    iconoRes: Int,
    iconeArrow: Boolean,
    setaCima: Boolean,
    valorAnterior: Double = 0.0,
    valorAtual: Double = 0.0,
    menorEMelhor: Boolean = false
) {
    val delta = if (valorAnterior != 0.0)
        ((valorAtual - valorAnterior) / valorAnterior) * 100.0 else 0.0
    val deltaPositivo = if (menorEMelhor) delta < 0 else delta > 0
    val deltaCor = when {
        delta == 0.0  -> TextSecondary
        deltaPositivo -> GreenInc
        else          -> RedExp
    }
    val deltaLabel = when {
        delta == 0.0 -> "= igual"
        delta > 0    -> "▲ +${"%.1f".format(delta)}%"
        else         -> "▼ ${"%.1f".format(delta)}%"
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, fontSize = 12.sp, color = TextSecondary)
            Text(valor, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = valorCor)
            if (valorAnterior != 0.0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(deltaCor.copy(alpha = 0.10f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(deltaLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = deltaCor)
                }
            }
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(iconoBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(iconoRes), titulo, tint = iconoTint,
                    modifier = Modifier.size(16.dp))
            }
        }
    }
}

// ══════════════════════════════════════════════
// GRÁFICO DE BARRAS COMPARATIVO (preservado)
// ══════════════════════════════════════════════
@Composable
fun GraficoBarrasSection(barras: List<BarraComparativa>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Receitas vs Despesas", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendaItem(GreenInc, "Receitas")
                    LegendaItem(RedExp,   "Despesas")
                }
            }
            Spacer(Modifier.height(16.dp))
            GraficoBarras(barras = barras, modifier = Modifier.fillMaxWidth().height(180.dp))
        }
    }
}

@Composable
fun LegendaItem(cor: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(cor))
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
fun GraficoBarras(barras: List<BarraComparativa>, modifier: Modifier = Modifier) {
    val maxVal = barras.maxOf { maxOf(it.receita, it.despesa) }.toFloat()
    var animado by remember { mutableStateOf(false) }
    val progresso by animateFloatAsState(
        targetValue = if (animado) 1f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "barras_anim"
    )
    LaunchedEffect(barras) { animado = false; animado = true }
    var barraSelecionada by remember { mutableStateOf<Int?>(null) }

    Column {
        Canvas(modifier = modifier.clickable { barraSelecionada = null }) {
            val w = size.width; val h = size.height
            val grupoW = w / barras.size
            val barW = grupoW * 0.28f; val gap = barW * 0.3f

            barras.forEachIndexed { idx, barra ->
                val cx = grupoW * idx + grupoW / 2f
                val altReceita  = (barra.receita.toFloat()  / maxVal) * h * progresso
                val altDespesa  = (barra.despesa.toFloat()  / maxVal) * h * progresso
                val xReceita = cx - barW - gap / 2f
                val xDespesa = cx + gap / 2f

                drawRoundRect(GreenInc, Offset(xReceita, h - altReceita),
                    Size(barW, altReceita), CornerRadius(4.dp.toPx()))
                drawRoundRect(RedExp,   Offset(xDespesa, h - altDespesa),
                    Size(barW, altDespesa), CornerRadius(4.dp.toPx()))

                if (idx == barraSelecionada && progresso >= 0.99f) {
                    val tooltipW = 110.dp.toPx(); val tooltipH = 44.dp.toPx()
                    val tooltipX = (cx - tooltipW / 2f).coerceIn(0f, w - tooltipW)
                    val tooltipY = (h - maxOf(altReceita, altDespesa) - tooltipH - 8.dp.toPx()).coerceAtLeast(0f)
                    drawRoundRect(NavyBlue, Offset(tooltipX, tooltipY),
                        Size(tooltipW, tooltipH), CornerRadius(8.dp.toPx()))
                    val p = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE; textSize = 9.dp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        "Rec: ${formatarMoeda(barra.receita)}", tooltipX + tooltipW / 2, tooltipY + 16.dp.toPx(), p)
                    drawContext.canvas.nativeCanvas.drawText(
                        "Desp: ${formatarMoeda(barra.despesa)}", tooltipX + tooltipW / 2, tooltipY + 30.dp.toPx(), p)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            barras.forEachIndexed { idx, barra ->
                Text(barra.mes, fontSize = 11.sp,
                    color = if (barraSelecionada == idx) NavyBlue else TextSecondary,
                    fontWeight = if (barraSelecionada == idx) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { barraSelecionada = if (barraSelecionada == idx) null else idx },
                    textAlign = TextAlign.Center)
            }
        }
    }
}

// ══════════════════════════════════════════════
// DONUT + LISTA — com onCategoriaClick
// ══════════════════════════════════════════════
@Composable
fun GastosPorCategoriaSection(
    categorias: List<CategoriaGasto>,
    onCategoriaClick: (CategoriaGasto) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Gastos por categoria", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Ver tudo", fontSize = 13.sp, color = NavyBlue, fontWeight = FontWeight.SemiBold)
                    Text(">", fontSize = 13.sp, color = NavyBlue)
                }
            }
            Spacer(Modifier.height(8.dp))
            // Dica de interatividade
            Text(
                "Toque em uma categoria para ver detalhes",
                fontSize = 11.sp, color = TextSecondary,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DonutChart(categorias = categorias, modifier = Modifier.size(130.dp))
                Spacer(Modifier.width(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    categorias.forEach { cat ->
                        CategoriaLegendaItem(cat, onClick = { onCategoriaClick(cat) })
                    }
                }
            }
        }
    }
}

@Composable
fun DonutChart(categorias: List<CategoriaGasto>, modifier: Modifier = Modifier) {
    val total = categorias.sumOf { it.valor }.toFloat()
    var startAngle = -90f
    var animado by remember { mutableStateOf(false) }
    val sweep by animateFloatAsState(
        targetValue = if (animado) 360f else 0f,
        animationSpec = tween(900),
        label = "donut_sweep"
    )
    LaunchedEffect(categorias) { animado = false; animado = true }

    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.18f
        val radius = (size.minDimension - strokeWidth) / 2f
        val topLeft = Offset((size.width - radius * 2) / 2f, (size.height - radius * 2) / 2f)
        val arcSize = Size(radius * 2, radius * 2)
        categorias.forEach { cat ->
            val sweepAngle = (cat.valor.toFloat() / total) * sweep
            drawArc(cat.cor, startAngle, sweepAngle, false,
                topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
            startAngle += sweepAngle
        }
    }
}

// Mínima modificação: adicionado onClick
@Composable
fun CategoriaLegendaItem(cat: CategoriaGasto, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(cat.cor))
        Text(cat.nome, fontSize = 12.sp, color = TextPrimary, modifier = Modifier.width(80.dp))
        Text(formatarMoeda(cat.valor), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Text("${cat.percentual}%", fontSize = 11.sp, color = TextSecondary)
    }
}

// ══════════════════════════════════════════════
// RANKING (preservado)
// ══════════════════════════════════════════════
@Composable
fun RankingCategoriasSection(categorias: List<CategoriaGasto>) {
    val ordenadas = categorias.sortedByDescending { it.valor }
    val maxValor  = ordenadas.firstOrNull()?.valor ?: 1.0

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ranking de gastos", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("por valor", fontSize = 12.sp, color = TextSecondary)
            }
            ordenadas.forEachIndexed { idx, cat ->
                ItemRankingCategoria(idx + 1, cat, maxValor)
                if (idx < ordenadas.lastIndex) Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ItemRankingCategoria(posicao: Int, categoria: CategoriaGasto, maxValor: Double) {
    val proporcao = (categoria.valor / maxValor).toFloat().coerceIn(0f, 1f)
    var animado by remember { mutableStateOf(false) }
    val barraAnim by animateFloatAsState(
        targetValue = if (animado) proporcao else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "ranking_barra"
    )
    LaunchedEffect(categoria.nome) { animado = true }

    val medalha = when (posicao) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> " $posicao " }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(medalha, fontSize = if (posicao <= 3) 16.sp else 13.sp)
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(categoria.cor))
                Text(categoria.nome, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(formatarMoeda(categoria.valor), fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("${categoria.percentual}%", fontSize = 11.sp, color = TextSecondary)
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(7.dp)
                .clip(RoundedCornerShape(4.dp)).background(Color(0xFFF0F0F0))
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(barraAnim).height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(
                        listOf(categoria.cor.copy(alpha = 0.7f), categoria.cor)))
            )
        }
    }
}

// ══════════════════════════════════════════════
// EVOLUÇÃO DO SALDO (original preservado)
// ══════════════════════════════════════════════
@Composable
fun EvolucaoSaldoSection(pontos: List<PontoSaldo>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Evolução do saldo", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF0F0F0))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mensal", fontSize = 12.sp, color = TextPrimary)
                        Text("▾", fontSize = 12.sp, color = TextPrimary)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            LineChart(pontos = pontos, modifier = Modifier.fillMaxWidth().height(160.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                pontos.forEach { Text(it.mes, fontSize = 11.sp, color = TextSecondary) }
            }
        }
    }
}

@Composable
fun LineChart(pontos: List<PontoSaldo>, modifier: Modifier = Modifier) {
    val maxVal = pontos.maxOf { it.valor }.toFloat()
    var animado by remember { mutableStateOf(false) }
    val progresso by animateFloatAsState(
        targetValue = if (animado) 1f else 0f,
        animationSpec = tween(1000),
        label = "line_progress"
    )
    LaunchedEffect(pontos) { animado = false; animado = true }

    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val stepX = if (pontos.size > 1) w / (pontos.size - 1).toFloat() else w
        val paddingTop = 30f; val paddingBottom = 10f
        val chartH = h - paddingTop - paddingBottom

        fun xOf(i: Int) = i * stepX
        fun yOf(v: Double) = paddingTop + chartH * (1f - (v.toFloat() / maxVal))

        repeat(5) { idx ->
            val y = paddingTop + chartH * (idx.toFloat() / 4)
            drawLine(Color(0xFFF0F0F0), Offset(0f, y), Offset(w, y), 1.dp.toPx())
            val valor = maxVal - (maxVal / 4) * idx
            drawContext.canvas.nativeCanvas.drawText(
                "R$${(valor / 1000).toInt()}k", -2f, y + 4f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#8A8A9A")
                    textSize = 9.dp.toPx()
                    textAlign = android.graphics.Paint.Align.RIGHT
                }
            )
        }

        val animPontos = pontos.take((pontos.size * progresso).coerceAtLeast(1f).toInt())
        val path = Path().apply {
            moveTo(xOf(0), h); lineTo(xOf(0), yOf(pontos[0].valor))
            animPontos.forEachIndexed { i, pt ->
                if (i < animPontos.size - 1) {
                    val x1 = xOf(i); val y1 = yOf(pt.valor)
                    val x2 = xOf(i+1); val y2 = yOf(pontos[i+1].valor)
                    cubicTo((x1+x2)/2, y1, (x1+x2)/2, y2, x2, y2)
                }
            }
            lineTo(xOf(animPontos.size - 1), h); close()
        }
        drawPath(path, Brush.verticalGradient(
            listOf(Color(0xFF1A237E).copy(alpha = 0.25f), Color(0xFF1A237E).copy(alpha = 0.02f)),
            paddingTop, h))

        val linePath = Path().apply {
            moveTo(xOf(0), yOf(pontos[0].valor))
            animPontos.forEachIndexed { i, pt ->
                if (i < animPontos.size - 1) {
                    val x1 = xOf(i); val y1 = yOf(pt.valor)
                    val x2 = xOf(i+1); val y2 = yOf(pontos[i+1].valor)
                    cubicTo((x1+x2)/2, y1, (x1+x2)/2, y2, x2, y2)
                }
            }
        }
        drawPath(linePath, Color(0xFF1A237E),
            style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        val lastX = xOf(animPontos.size - 1)
        val lastY = yOf(animPontos.last().valor)
        drawCircle(Color(0xFF1A237E), 5.dp.toPx(), Offset(lastX, lastY))
        drawCircle(Color.White, 3.dp.toPx(), Offset(lastX, lastY))

        if (progresso >= 0.99f) {
            val tw = 80.dp.toPx(); val th = 36.dp.toPx()
            val tx = (lastX - tw / 2).coerceIn(0f, w - tw)
            val ty = lastY - th - 10.dp.toPx()
            drawRoundRect(Color(0xFF1A237E), Offset(tx, ty), Size(tw, th), CornerRadius(8.dp.toPx()))
            val p = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE; textSize = 9.dp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
            }
            drawContext.canvas.nativeCanvas.drawText(animPontos.last().mes, tx + tw/2, ty + 14.dp.toPx(), p)
            drawContext.canvas.nativeCanvas.drawText(formatarMoeda(animPontos.last().valor), tx + tw/2, ty + 26.dp.toPx(), p)
        }
    }
}

// ══════════════════════════════════════════════
// NOVO: INSIGHTS — carrossel com HorizontalPager
// ══════════════════════════════════════════════
@Composable
fun InsightsCarrosselSection(insights: List<InsightItem>) {
    val pagerState = rememberPagerState(pageCount = { insights.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💡  Insights para você", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                "${pagerState.currentPage + 1} / ${insights.size}",
                fontSize = 12.sp, color = TextSecondary
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = 10.dp
        ) { page ->
            CardInsightPager(insights[page])
        }

        // Indicadores de página (dots)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(insights.size) { idx ->
                val isCurrent = pagerState.currentPage == idx
                val dotWidth by animateDpAsState(
                    targetValue = if (isCurrent) 20.dp else 6.dp,
                    animationSpec = tween(300),
                    label = "dot_width"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(dotWidth)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isCurrent) NavyBlue else Color(0xFFDDDDDD))
                )
            }
        }
    }
}

@Composable
fun CardInsightPager(insight: InsightItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(insight.cor),
                contentAlignment = Alignment.Center
            ) {
                Text(insight.emoji, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(insight.titulo, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(insight.texto, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
            }
        }
    }
}

// ══════════════════════════════════════════════
// NOVO: DIALOG DETALHE DE CATEGORIA
// ══════════════════════════════════════════════
@Composable
fun DialogDetalheCategoria(
    categoria: CategoriaGasto,
    totalDespesas: Double,
    todasCategorias: List<CategoriaGasto>,
    onFechar: () -> Unit
) {
    // Barra de progresso animada dentro do dialog
    var animado by remember { mutableStateOf(false) }
    val barraAnim by animateFloatAsState(
        targetValue = if (animado) (categoria.percentual / 100.0).toFloat() else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "detalhe_barra"
    )
    LaunchedEffect(Unit) { animado = true }

    // Ranking desta categoria entre todas
    val ranking = todasCategorias.sortedByDescending { it.valor }.indexOfFirst { it.nome == categoria.nome } + 1
    val maxValor = todasCategorias.maxOf { it.valor }
    val proporcaoVsLider = if (maxValor > 0) categoria.valor / maxValor else 0.0

    Dialog(onDismissRequest = onFechar) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cabeçalho colorido
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(categoria.cor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(categoria.cor)
                        )
                    }
                    Column {
                        Text(categoria.nome, fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            "# $ranking entre ${todasCategorias.size} categorias",
                            fontSize = 12.sp, color = TextSecondary
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFF0F0F0))

                // Valor e percentual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total gasto", fontSize = 12.sp, color = TextSecondary)
                        Text(formatarMoeda(categoria.valor), fontSize = 22.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("% das despesas", fontSize = 12.sp, color = TextSecondary)
                        Text(
                            "${"%.1f".format(categoria.percentual)}%",
                            fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = categoria.cor
                        )
                    }
                }

                // Barra de participação animada
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Participação no total", fontSize = 12.sp, color = TextSecondary)
                        Text(formatarMoeda(totalDespesas), fontSize = 11.sp, color = TextSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFFF0F0F0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(barraAnim)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(categoria.cor.copy(alpha = 0.6f), categoria.cor)
                                    )
                                )
                        )
                    }
                }

                // vs. maior categoria
                if (ranking > 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF5F7FA))
                            .padding(12.dp)
                    ) {
                        val lider = todasCategorias.maxByOrNull { it.valor }!!
                        Text(
                            "💡 Representa ${"%.0f".format(proporcaoVsLider * 100)}% " +
                                    "do gasto com ${lider.nome} (${formatarMoeda(lider.valor)})",
                            fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(categoria.cor.copy(alpha = 0.08f))
                            .padding(12.dp)
                    ) {
                        Text(
                            "🥇 Esta é sua maior categoria de gasto no período!",
                            fontSize = 12.sp, color = categoria.cor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = onFechar,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) { Text("Fechar") }
            }
        }
    }
}

// ══════════════════════════════════════════════
// DIALOG EXPORTAR — com PDF real
// ══════════════════════════════════════════════
@Composable
fun DialogExportar(
    periodo: String,
    resumo: ResumoMesAnalise,
    categorias: List<CategoriaGasto>,
    onExportar: (String) -> Unit,
    onFechar: () -> Unit
) {
    var formatoSel by remember { mutableStateOf("PDF") }

    Dialog(onDismissRequest = onFechar) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("↑  Exportar relatório", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)

                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE8EAF6))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Período selecionado", fontSize = 13.sp, color = TextSecondary)
                    Text(periodo, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                }

                Text("Dados incluídos", fontSize = 13.sp, color = TextSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PreviewItem("Receitas totais",  formatarMoeda(resumo.receitas),  GreenInc)
                    PreviewItem("Despesas totais",  formatarMoeda(resumo.despesas),  RedExp)
                    PreviewItem("Saldo do período", formatarMoeda(resumo.saldo),     NavyBlue)
                    PreviewItem("Categorias",       "${categorias.size} categorias", TextSecondary)
                }

                Text("Formato", fontSize = 13.sp, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("PDF" to "📄 PDF", "CSV" to "📊 CSV").forEach { (fmt, label) ->
                        val sel = formatoSel == fmt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) NavyBlue else Color(0xFFE8EAF6))
                                .border(1.dp, if (sel) NavyBlue else Color(0xFFDDDDDD), RoundedCornerShape(12.dp))
                                .clickable { formatoSel = fmt }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(label.split(" ")[0], fontSize = 20.sp)
                                Text(label.split(" ")[1], fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) Color.White else TextPrimary)
                                Text(if (fmt == "PDF") "Compartilhável" else "Planilha",
                                    fontSize = 10.sp,
                                    color = if (sel) Color.White.copy(0.7f) else TextSecondary)
                            }
                        }
                    }
                }

                // Nota sobre PDF real
                if (formatoSel == "PDF") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE8EAF6))
                            .padding(10.dp)
                    ) {
                        Text(
                            "📎 O PDF será gerado e você poderá compartilhá-lo via WhatsApp, e-mail ou salvar na nuvem.",
                            fontSize = 11.sp, color = NavyBlue, lineHeight = 16.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onFechar, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)) { Text("Cancelar") }
                    Button(
                        onClick = { onExportar(formatoSel) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                    ) { Text("Exportar") }
                }
            }
        }
    }
}

@Composable
fun PreviewItem(label: String, valor: String, cor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = TextPrimary)
        Text(valor, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = cor)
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