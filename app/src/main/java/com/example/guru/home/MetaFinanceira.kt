package com.example.guru.home

import androidx.compose.ui.graphics.Color
import com.example.guru.ContribuicaoMeta
import kotlin.math.ceil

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