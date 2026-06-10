package com.example.guru.home

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.guru.R
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import kotlin.math.abs

private val NavyBlue = Color(0xFF1A237E)
private val GreenInc = Color(0xFF4CAF50)
private val RedExp = Color(0xFFE53935)
private val BgPage = Color(0xFFF5F7FA)
private val CardWhite = Color.White
private val TextPrimary = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF8A8A9A)
private val FilterSelected = Color(0xFF1A237E)

enum class TipoTransacao {
    RECEITA,
    DESPESA
}

enum class PeriodoFiltro {
    TODOS,
    DIA,
    SEMANA,
    MES,
    PERSONALIZADO
}

data class CategoriaFinanceira(
    val id: Long,
    val nome: String,
    val iconRes: Int,
    val cor: Color,
    val tint: Color
)

data class HistoricoAlteracao(
    val descricao: String,
    val dataHora: LocalDateTime = LocalDateTime.now()
)

data class TransacaoItem(
    val id: Long,
    val descricao: String,
    val categoria: String,
    val valor: Double,
    val tipo: String,
    val data: LocalDate,
    val horario: String,
    val observacoes: String = "",
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color,
    val historico: List<HistoricoAlteracao> = emptyList()
)

data class GrupoTransacao(
    val titulo: String,
    val total: Double,
    val totalTipo: String,
    val itens: List<TransacaoItem>
)

data class ResumoMes(
    val mes: String,
    val receitas: Double,
    val despesas: Double,
    val saldo: Double,
    val variacaoReceitas: Double,
    val variacaoDespesas: Double,
    val gastosPorCategoria: Map<String, Double>
)

data class MetaEconomia(
    val objetivo: String,
    val valorAlvo: Double,
    val valorAtual: Double
)

data class FiltroAvancado(
    val categoria: String? = null,
    val periodo: PeriodoFiltro = PeriodoFiltro.TODOS,
    val inicio: LocalDate? = null,
    val fim: LocalDate? = null,
    val valorMinimo: Double? = null,
    val valorMaximo: Double? = null,
    val tipo: TipoTransacao? = null
)

class TransacoesViewModel : ViewModel() {
    var busca by mutableStateOf("")
        private set

    var filtroRapido by mutableStateOf("Todas")
        private set

    var filtroAvancado by mutableStateOf(FiltroAvancado())
        private set

    var transacaoSelecionada by mutableStateOf<TransacaoItem?>(null)
        private set

    var transacaoEmEdicao by mutableStateOf<TransacaoItem?>(null)
        private set

    var mostrarFormulario by mutableStateOf(false)
        private set

    var mostrarFiltros by mutableStateOf(false)
        private set

    var mostrarCategorias by mutableStateOf(false)
        private set

    var mostrarMeta by mutableStateOf(false)
        private set

    var meta by mutableStateOf(MetaEconomia("Reserva de emergência", 5000.0, 3040.0))
        private set

    private var nextTransacaoId = 6L
    private var nextCategoriaId = 5L

    val categorias = mutableStateListOf(
        CategoriaFinanceira(1, "Alimentação", R.drawable.transacao, Color(0xFFFFEBEE), RedExp),
        CategoriaFinanceira(2, "Transporte", R.drawable.transacao, Color(0xFFFFEBEE), RedExp),
        CategoriaFinanceira(3, "Trabalho", R.drawable.transacao, Color(0xFFE8F5E9), GreenInc),
        CategoriaFinanceira(4, "Outros", R.drawable.transacao, Color(0xFFEEF2FF), NavyBlue)
    )

    private val transacoes = mutableStateListOf(
        TransacaoItem(
            id = 1,
            descricao = "Supermercado",
            categoria = "Alimentação",
            valor = 80.0,
            tipo = "despesa",
            data = LocalDate.now(),
            horario = "10:23",
            observacoes = "Compra semanal",
            iconRes = R.drawable.transacao,
            iconBg = Color(0xFFFFEBEE),
            iconTint = RedExp
        ),
        TransacaoItem(
            id = 2,
            descricao = "Posto Shell",
            categoria = "Transporte",
            valor = 40.0,
            tipo = "despesa",
            data = LocalDate.now(),
            horario = "08:15",
            observacoes = "Combustível",
            iconRes = R.drawable.transacao,
            iconBg = Color(0xFFFFEBEE),
            iconTint = RedExp
        ),
        TransacaoItem(
            id = 3,
            descricao = "Freelancer - Projeto",
            categoria = "Trabalho",
            valor = 250.0,
            tipo = "receita",
            data = LocalDate.now().minusDays(1),
            horario = "24/05",
            observacoes = "Pagamento recebido",
            iconRes = R.drawable.transacao,
            iconBg = Color(0xFFE8F5E9),
            iconTint = GreenInc
        ),
        TransacaoItem(
            id = 4,
            descricao = "Restaurante",
            categoria = "Alimentação",
            valor = 65.5,
            tipo = "despesa",
            data = LocalDate.now().minusDays(3),
            horario = "22/05",
            observacoes = "",
            iconRes = R.drawable.transacao,
            iconBg = Color(0xFFFFEBEE),
            iconTint = RedExp
        ),
        TransacaoItem(
            id = 5,
            descricao = "Ônibus",
            categoria = "Transporte",
            valor = 30.0,
            tipo = "despesa",
            data = LocalDate.now().minusDays(3),
            horario = "22/05",
            observacoes = "",
            iconRes = R.drawable.transacao,
            iconBg = Color(0xFFFFEBEE),
            iconTint = RedExp
        )
    )

    val transacoesFiltradas: List<TransacaoItem>
        get() = transacoes.filter { item ->
            val textoOk =
                busca.isBlank() ||
                        item.descricao.contains(busca, ignoreCase = true) ||
                        item.categoria.contains(busca, ignoreCase = true) ||
                        item.observacoes.contains(busca, ignoreCase = true)

            val rapidoOk = when (filtroRapido) {
                "Receitas" -> item.tipo == "receita"
                "Despesas" -> item.tipo == "despesa"
                else -> true
            }

            val avancado = filtroAvancado

            val categoriaOk =
                avancado.categoria.isNullOrBlank() || item.categoria == avancado.categoria

            val tipoOk =
                avancado.tipo == null || item.tipo == avancado.tipo.name.lowercase()

            val hoje = LocalDate.now()

            val periodoOk = when (avancado.periodo) {
                PeriodoFiltro.TODOS -> true
                PeriodoFiltro.DIA -> item.data == hoje
                PeriodoFiltro.SEMANA -> !item.data.isBefore(hoje.minusDays(7))
                PeriodoFiltro.MES -> item.data.month == hoje.month && item.data.year == hoje.year
                PeriodoFiltro.PERSONALIZADO -> {
                    val inicioOk = avancado.inicio?.let { !item.data.isBefore(it) } ?: true
                    val fimOk = avancado.fim?.let { !item.data.isAfter(it) } ?: true
                    inicioOk && fimOk
                }
            }

            val minimoOk = avancado.valorMinimo?.let { item.valor >= it } ?: true
            val maximoOk = avancado.valorMaximo?.let { item.valor <= it } ?: true

            textoOk && rapidoOk && categoriaOk && tipoOk && periodoOk && minimoOk && maximoOk
        }

    val grupos: List<GrupoTransacao>
        get() = transacoesFiltradas
            .groupBy { tituloData(it.data) }
            .map { (titulo, itens) ->
                val totalReceitas = itens.filter { it.tipo == "receita" }.sumOf { it.valor }
                val totalDespesas = itens.filter { it.tipo == "despesa" }.sumOf { it.valor }
                val total = totalReceitas - totalDespesas

                GrupoTransacao(
                    titulo = titulo,
                    total = total,
                    totalTipo = if (total >= 0) "receita" else "despesa",
                    itens = itens
                )
            }

    val resumo: ResumoMes
        get() {
            val receitas = transacoes.filter { it.tipo == "receita" }.sumOf { it.valor }
            val despesas = transacoes.filter { it.tipo == "despesa" }.sumOf { it.valor }

            val porCategoria = transacoes
                .filter { it.tipo == "despesa" }
                .groupBy { it.categoria }
                .mapValues { entry -> entry.value.sumOf { it.valor } }

            return ResumoMes(
                mes = "Atual",
                receitas = receitas,
                despesas = despesas,
                saldo = receitas - despesas,
                variacaoReceitas = 8.0,
                variacaoDespesas = -4.5,
                gastosPorCategoria = porCategoria
            )
        }

    fun atualizarBusca(valor: String) {
        busca = valor
    }

    fun selecionarFiltro(valor: String) {
        if (valor == "Filtros") {
            mostrarFiltros = true
        } else {
            filtroRapido = valor
        }
    }

    fun abrirNovaTransacao() {
        transacaoEmEdicao = null
        mostrarFormulario = true
    }

    fun editarTransacao(item: TransacaoItem) {
        transacaoSelecionada = null
        transacaoEmEdicao = item
        mostrarFormulario = true
    }

    fun salvarTransacao(item: TransacaoItem) {
        val categoria = categorias.firstOrNull { it.nome == item.categoria }

        val ajustada = item.copy(
            id = if (item.id == 0L) nextTransacaoId++ else item.id,
            iconRes = categoria?.iconRes ?: R.drawable.transacao,
            iconBg = categoria?.cor ?: Color(0xFFEEF2FF),
            iconTint = categoria?.tint ?: NavyBlue,
            historico = item.historico + HistoricoAlteracao(
                if (item.id == 0L) "Transação criada" else "Transação editada"
            )
        )

        val index = transacoes.indexOfFirst { it.id == ajustada.id }
        if (index >= 0) {
            transacoes[index] = ajustada
        } else {
            transacoes.add(0, ajustada)
        }

        mostrarFormulario = false
        transacaoEmEdicao = null
    }

    fun excluirTransacao(item: TransacaoItem) {
        transacoes.removeAll { it.id == item.id }
        transacaoSelecionada = null
        mostrarFormulario = false
    }

    fun selecionarTransacao(item: TransacaoItem?) {
        transacaoSelecionada = item
    }

    fun fecharFormulario() {
        mostrarFormulario = false
    }

    fun abrirCategorias() {
        mostrarCategorias = true
    }

    fun fecharCategorias() {
        mostrarCategorias = false
    }

    fun abrirMeta() {
        mostrarMeta = true
    }

    fun fecharMeta() {
        mostrarMeta = false
    }

    fun abrirFiltros() {
        mostrarFiltros = true
    }

    fun fecharFiltros() {
        mostrarFiltros = false
    }

    fun aplicarFiltroAvancado(filtro: FiltroAvancado) {
        filtroAvancado = filtro
        mostrarFiltros = false
    }

    fun limparFiltros() {
        filtroAvancado = FiltroAvancado()
        filtroRapido = "Todas"
        busca = ""
    }

    fun salvarCategoria(categoria: CategoriaFinanceira) {
        if (categoria.id == 0L) {
            categorias.add(categoria.copy(id = nextCategoriaId++))
        } else {
            val index = categorias.indexOfFirst { it.id == categoria.id }
            if (index >= 0) categorias[index] = categoria
        }
    }

    fun removerCategoria(categoria: CategoriaFinanceira) {
        if (transacoes.none { it.categoria == categoria.nome }) {
            categorias.remove(categoria)
        }
    }

    fun salvarMeta(nova: MetaEconomia) {
        meta = nova
        mostrarMeta = false
    }

    fun csv(): String {
        return buildString {
            appendLine("Descricao,Categoria,Valor,Tipo,Data,Horario,Observacoes")
            transacoes.forEach {
                appendLine(
                    "\"${it.descricao}\",\"${it.categoria}\",${it.valor},${it.tipo},${it.data},${it.horario},\"${it.observacoes}\""
                )
            }
        }
    }

    private fun tituloData(data: LocalDate): String {
        val hoje = LocalDate.now()

        return when (data) {
            hoje -> "Hoje"
            hoje.minusDays(1) -> "Ontem"
            else -> "${data.dayOfMonth}/${data.monthValue}"
        }
    }
}

@Composable
fun TransacoesScreen(vm: TransacoesViewModel = viewModel()) {
    val context = LocalContext.current

    Scaffold(
        containerColor = BgPage,
        floatingActionButton = {
            FloatingActionButton(
                onClick = vm::abrirNovaTransacao,
                containerColor = NavyBlue,
                contentColor = Color.White
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                TransacoesHeader(
                    onCategorias = vm::abrirCategorias,
                    onNotificacoes = vm::abrirMeta
                )
            }

            item {
                SearchBar(
                    query = vm.busca,
                    onQueryChange = vm::atualizarBusca,
                    onAdvanced = vm::abrirFiltros
                )
            }

            item {
                FiltrosRow(
                    filtros = listOf("Todas", "Receitas", "Despesas", "Filtros"),
                    selecionado = vm.filtroRapido,
                    onSelect = vm::selecionarFiltro
                )
            }

            if (vm.grupos.isEmpty()) {
                item { EmptyState() }
            } else {
                vm.grupos.forEach { grupo ->
                    item { GrupoHeader(grupo) }

                    items(
                        items = grupo.itens,
                        key = { it.id }
                    ) { item ->
                        TransacaoCard(
                            item = item,
                            onClick = { vm.selecionarTransacao(item) }
                        )
                    }

                    item { Spacer(Modifier.height(8.dp)) }
                }
            }

            item { ResumoMesCard(vm.resumo) }
            item { EstatisticasFinanceiras(vm.resumo) }
            item { MetaEconomiaCard(vm.meta, onClick = vm::abrirMeta) }

            item {
                ExportacaoCard(
                    onCsv = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Transações")
                            putExtra(Intent.EXTRA_TEXT, vm.csv())
                        }

                        context.startActivity(
                            Intent.createChooser(intent, "Exportar transações")
                        )
                    }
                )
            }
        }
    }

    if (vm.mostrarFormulario) {
        TransacaoFormDialog(
            item = vm.transacaoEmEdicao,
            categorias = vm.categorias,
            onDismiss = vm::fecharFormulario,
            onSalvar = vm::salvarTransacao,
            onExcluir = vm::excluirTransacao
        )
    }

    vm.transacaoSelecionada?.let { item ->
        TransacaoDetalhesDialog(
            item = item,
            onDismiss = { vm.selecionarTransacao(null) },
            onEditar = vm::editarTransacao,
            onExcluir = vm::excluirTransacao
        )
    }

    if (vm.mostrarFiltros) {
        FiltrosAvancadosDialog(
            filtro = vm.filtroAvancado,
            categorias = vm.categorias.map { it.nome },
            onDismiss = vm::fecharFiltros,
            onAplicar = vm::aplicarFiltroAvancado,
            onLimpar = vm::limparFiltros
        )
    }

    if (vm.mostrarCategorias) {
        CategoriasDialog(
            categorias = vm.categorias,
            onDismiss = vm::fecharCategorias,
            onSalvar = vm::salvarCategoria,
            onRemover = vm::removerCategoria
        )
    }

    if (vm.mostrarMeta) {
        MetaDialog(
            meta = vm.meta,
            onDismiss = vm::fecharMeta,
            onSalvar = vm::salvarMeta
        )
    }
}

@Composable
fun TransacoesHeader(
    onCategorias: () -> Unit,
    onNotificacoes: () -> Unit
) {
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
            contentDescription = "Categorias",
            tint = TextPrimary,
            modifier = Modifier
                .size(24.dp)
                .clickable(onClick = onCategorias)
        )

        Text(
            text = "Transações",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )

        Icon(
            painter = painterResource(id = R.drawable.perfil),
            contentDescription = "Notificações e metas",
            tint = TextPrimary,
            modifier = Modifier
                .size(24.dp)
                .clickable(onClick = onNotificacoes)
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onAdvanced: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = "Buscar transações",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.analise),
                    contentDescription = "Buscar",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFDDDDDD),
                unfocusedBorderColor = Color(0xFFDDDDDD),
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            ),
            singleLine = true
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardWhite)
                .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(12.dp))
                .clickable(onClick = onAdvanced),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.analise),
                contentDescription = "Filtros avançados",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun FiltrosRow(
    filtros: List<String>,
    selecionado: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filtros) { filtro ->
            val isSelected = filtro == selecionado

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isSelected) FilterSelected else CardWhite)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) FilterSelected else Color(0xFFDDDDDD),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .clickable { onSelect(filtro) }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (filtro == "Filtros") "Filtros ▾" else filtro,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color.White else TextPrimary
                )
            }
        }
    }
}

@Composable
fun GrupoHeader(grupo: GrupoTransacao) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = grupo.titulo,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        val totalFormatado = formatarMoedaT(abs(grupo.total))
        val prefixo = if (grupo.total >= 0) "Total: +" else "Total: -"

        Text(
            text = "$prefixo$totalFormatado",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (grupo.total >= 0) GreenInc else RedExp
        )
    }
}

@Composable
fun TransacaoCard(
    item: TransacaoItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(item.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.descricao,
                        tint = item.iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = item.descricao,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    Text(
                        text = item.categoria,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val valorFormatado = formatarMoedaT(item.valor)

                Text(
                    text = if (item.tipo == "receita") "+$valorFormatado" else "-$valorFormatado",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.tipo == "receita") GreenInc else RedExp
                )

                Text(
                    text = item.horario,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun ResumoMesCard(resumo: ResumoMes) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEEF2FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.analise),
                            contentDescription = "Resumo",
                            tint = Color(0xFF5C6BC0),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Resumo do mês (${resumo.mes})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        Text(
                            text = "Receitas ${formatarMoedaT(resumo.receitas)} • Despesas ${formatarMoedaT(resumo.despesas)}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = formatarMoedaT(resumo.saldo),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (resumo.saldo >= 0) GreenInc else RedExp
                )
            }

            Spacer(Modifier.height(12.dp))

            resumo.gastosPorCategoria.forEach { (categoria, valor) ->
                val percentual =
                    if (resumo.despesas > 0) (valor / resumo.despesas).toFloat() else 0f

                Text(
                    text = "$categoria • ${(percentual * 100).toInt()}%",
                    fontSize = 12.sp,
                    color = TextPrimary
                )

                LinearProgressIndicator(
                    progress = { percentual },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = NavyBlue,
                    trackColor = Color(0xFFE7E9F2)
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun EstatisticasFinanceiras(resumo: ResumoMes) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Estatísticas financeiras",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(Modifier.height(10.dp))

            IndicadorLinha("Receitas", resumo.receitas, GreenInc, resumo.variacaoReceitas)
            IndicadorLinha("Despesas", resumo.despesas, RedExp, resumo.variacaoDespesas)
            IndicadorLinha("Saldo", resumo.saldo, NavyBlue, resumo.variacaoReceitas + resumo.variacaoDespesas)
        }
    }
}

@Composable
fun IndicadorLinha(
    label: String,
    valor: Double,
    cor: Color,
    variacao: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondary
        )

        Text(
            text = "${formatarMoedaT(valor)}  ${if (variacao >= 0) "+" else ""}${variacao}%",
            fontSize = 13.sp,
            color = cor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun MetaEconomiaCard(
    meta: MetaEconomia,
    onClick: () -> Unit
) {
    val progresso =
        if (meta.valorAlvo > 0) (meta.valorAtual / meta.valorAlvo).toFloat().coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Meta de economia",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Text(
                text = meta.objetivo,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progresso },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = GreenInc,
                trackColor = Color(0xFFE8F5E9)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "${formatarMoedaT(meta.valorAtual)} de ${formatarMoedaT(meta.valorAlvo)}",
                fontSize = 12.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun ExportacaoCard(onCsv: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Exportar dados",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Text(
                    text = "CSV compatível com Android",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Button(
                onClick = onCsv,
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
            ) {
                Text("CSV")
            }
        }
    }
}

@Composable
fun TransacaoFormDialog(
    item: TransacaoItem?,
    categorias: List<CategoriaFinanceira>,
    onDismiss: () -> Unit,
    onSalvar: (TransacaoItem) -> Unit,
    onExcluir: (TransacaoItem) -> Unit
) {
    var descricao by remember(item) { mutableStateOf(item?.descricao ?: "") }
    var categoria by remember(item) { mutableStateOf(item?.categoria ?: categorias.firstOrNull()?.nome.orEmpty()) }
    var valor by remember(item) { mutableStateOf(item?.valor?.toString() ?: "") }
    var tipo by remember(item) { mutableStateOf(item?.tipo ?: "despesa") }
    var observacoes by remember(item) { mutableStateOf(item?.observacoes ?: "") }
    var erro by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (item == null) "Nova transação" else "Editar transação")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tipo == "receita",
                        onClick = { tipo = "receita" },
                        label = { Text("Receita") }
                    )

                    FilterChip(
                        selected = tipo == "despesa",
                        onClick = { tipo = "despesa" },
                        label = { Text("Despesa") }
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categorias) {
                        FilterChip(
                            selected = categoria == it.nome,
                            onClick = { categoria = it.nome },
                            label = { Text(it.nome) }
                        )
                    }
                }

                OutlinedTextField(
                    value = observacoes,
                    onValueChange = { observacoes = it },
                    label = { Text("Observações") }
                )

                erro?.let {
                    Text(
                        text = it,
                        color = RedExp,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valorDouble = valor.replace(",", ".").toDoubleOrNull()

                    when {
                        descricao.isBlank() -> erro = "Informe a descrição."
                        valorDouble == null || valorDouble <= 0 -> erro = "Informe um valor válido."
                        categoria.isBlank() -> erro = "Selecione uma categoria."
                        else -> {
                            onSalvar(
                                TransacaoItem(
                                    id = item?.id ?: 0L,
                                    descricao = descricao.trim(),
                                    categoria = categoria,
                                    valor = valorDouble,
                                    tipo = tipo,
                                    data = item?.data ?: LocalDate.now(),
                                    horario = item?.horario ?: LocalTime.now().toString().take(5),
                                    observacoes = observacoes.trim(),
                                    iconRes = item?.iconRes ?: R.drawable.transacao,
                                    iconBg = item?.iconBg ?: Color(0xFFEEF2FF),
                                    iconTint = item?.iconTint ?: NavyBlue,
                                    historico = item?.historico ?: emptyList()
                                )
                            )
                        }
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Row {
                if (item != null) {
                    TextButton(onClick = { onExcluir(item) }) {
                        Text("Excluir", color = RedExp)
                    }
                }

                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
fun TransacaoDetalhesDialog(
    item: TransacaoItem,
    onDismiss: () -> Unit,
    onEditar: (TransacaoItem) -> Unit,
    onExcluir: (TransacaoItem) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(item.descricao)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailLine("Categoria", item.categoria)
                DetailLine("Data", item.data.toString())
                DetailLine("Horário", item.horario)
                DetailLine("Valor", formatarMoedaT(item.valor))
                DetailLine("Tipo", item.tipo)
                DetailLine("Observações", item.observacoes.ifBlank { "Sem observações" })

                if (item.historico.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Histórico",
                        fontWeight = FontWeight.SemiBold
                    )

                    item.historico.forEach {
                        Text(
                            text = "${it.descricao} • ${it.dataHora.toLocalDate()}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onEditar(item) }) {
                Text("Editar")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onExcluir(item) }) {
                    Text("Excluir", color = RedExp)
                }

                TextButton(onClick = onDismiss) {
                    Text("Fechar")
                }
            }
        }
    )
}

@Composable
fun DetailLine(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 13.sp
        )

        Text(
            text = value,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun FiltrosAvancadosDialog(
    filtro: FiltroAvancado,
    categorias: List<String>,
    onDismiss: () -> Unit,
    onAplicar: (FiltroAvancado) -> Unit,
    onLimpar: () -> Unit
) {
    var categoria by remember { mutableStateOf(filtro.categoria ?: "") }
    var periodo by remember { mutableStateOf(filtro.periodo) }
    var valorMin by remember { mutableStateOf(filtro.valorMinimo?.toString() ?: "") }
    var valorMax by remember { mutableStateOf(filtro.valorMaximo?.toString() ?: "") }
    var tipo by remember { mutableStateOf(filtro.tipo) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Filtros avançados")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Categoria",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categorias) {
                        FilterChip(
                            selected = categoria == it,
                            onClick = {
                                categoria = if (categoria == it) "" else it
                            },
                            label = { Text(it) }
                        )
                    }
                }

                Text(
                    text = "Período",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PeriodoFiltro.entries.toList()) { p ->
                        FilterChip(
                            selected = periodo == p,
                            onClick = { periodo = p },
                            label = {
                                Text(
                                    p.name
                                        .lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                )
                            }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tipo == TipoTransacao.RECEITA,
                        onClick = {
                            tipo = if (tipo == TipoTransacao.RECEITA) null else TipoTransacao.RECEITA
                        },
                        label = { Text("Receita") }
                    )

                    FilterChip(
                        selected = tipo == TipoTransacao.DESPESA,
                        onClick = {
                            tipo = if (tipo == TipoTransacao.DESPESA) null else TipoTransacao.DESPESA
                        },
                        label = { Text("Despesa") }
                    )
                }

                OutlinedTextField(
                    value = valorMin,
                    onValueChange = { valorMin = it },
                    label = { Text("Valor mínimo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                OutlinedTextField(
                    value = valorMax,
                    onValueChange = { valorMax = it },
                    label = { Text("Valor máximo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAplicar(
                        FiltroAvancado(
                            categoria = categoria.ifBlank { null },
                            periodo = periodo,
                            valorMinimo = valorMin.replace(",", ".").toDoubleOrNull(),
                            valorMaximo = valorMax.replace(",", ".").toDoubleOrNull(),
                            tipo = tipo
                        )
                    )
                }
            ) {
                Text("Aplicar")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onLimpar) {
                    Text("Limpar")
                }

                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
fun CategoriasDialog(
    categorias: List<CategoriaFinanceira>,
    onDismiss: () -> Unit,
    onSalvar: (CategoriaFinanceira) -> Unit,
    onRemover: (CategoriaFinanceira) -> Unit
) {
    var editando by remember { mutableStateOf<CategoriaFinanceira?>(null) }
    var nome by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Categorias")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categorias.forEach { cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(cat.cor)
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(cat.nome)
                        }

                        Row {
                            TextButton(
                                onClick = {
                                    editando = cat
                                    nome = cat.nome
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(onClick = { onRemover(cat) }) {
                                Text("Remover", color = RedExp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome da categoria") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nome.isNotBlank()) {
                        onSalvar(
                            CategoriaFinanceira(
                                id = editando?.id ?: 0L,
                                nome = nome.trim(),
                                iconRes = R.drawable.transacao,
                                cor = editando?.cor ?: Color(0xFFEEF2FF),
                                tint = editando?.tint ?: NavyBlue
                            )
                        )

                        nome = ""
                        editando = null
                    }
                }
            ) {
                Text(if (editando == null) "Criar" else "Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
fun MetaDialog(
    meta: MetaEconomia,
    onDismiss: () -> Unit,
    onSalvar: (MetaEconomia) -> Unit
) {
    var objetivo by remember { mutableStateOf(meta.objetivo) }
    var alvo by remember { mutableStateOf(meta.valorAlvo.toString()) }
    var atual by remember { mutableStateOf(meta.valorAtual.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Meta de economia")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = objetivo,
                    onValueChange = { objetivo = it },
                    label = { Text("Objetivo") }
                )

                OutlinedTextField(
                    value = alvo,
                    onValueChange = { alvo = it },
                    label = { Text("Valor alvo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                OutlinedTextField(
                    value = atual,
                    onValueChange = { atual = it },
                    label = { Text("Valor atual") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Text(
                    text = "Notificações financeiras podem ser conectadas ao sistema Android usando WorkManager e NotificationManager.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSalvar(
                        MetaEconomia(
                            objetivo = objetivo.ifBlank { "Meta financeira" },
                            valorAlvo = alvo.replace(",", ".").toDoubleOrNull() ?: meta.valorAlvo,
                            valorAtual = atual.replace(",", ".").toDoubleOrNull() ?: meta.valorAtual
                        )
                    )
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nenhuma transação encontrada",
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        Text(
            text = "Ajuste a busca ou os filtros.",
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}

private fun formatarMoedaT(valor: Double): String {
    val locale = Locale("pt", "BR")
    val nf = NumberFormat.getCurrencyInstance(locale)
    return nf.format(valor)
}