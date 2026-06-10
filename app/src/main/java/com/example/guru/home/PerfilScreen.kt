package com.example.guru.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guru.R

// ──────────────────────────────────────────────
// Cores
// ──────────────────────────────────────────────
private val NavyBlue      = Color(0xFF1A237E)
private val BgPage        = Color(0xFFF5F7FA)
private val CardWhite     = Color.White
private val TextPrimary   = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF8A8A9A)
private val RedLogout     = Color(0xFFE53935)

// ──────────────────────────────────────────────
// Modelos
// ──────────────────────────────────────────────
data class MenuItemPerfil(
    val label: String,
    val iconRes: Int
)

data class SecaoPerfil(
    val titulo: String,
    val itens: List<MenuItemPerfil>
)

// ──────────────────────────────────────────────
// Tela de Perfil
// ──────────────────────────────────────────────
@Composable
fun PerfilScreen(onLogout: () -> Unit = {}) {

    val secoes = listOf(
        SecaoPerfil(
            titulo = "Conta",
            itens = listOf(
                MenuItemPerfil("Dados pessoais",       R.drawable.perfil),   // troque por ic_person
                MenuItemPerfil("Métodos de pagamento", R.drawable.analise),  // troque por ic_card
                MenuItemPerfil("Segurança",            R.drawable.analise),  // troque por ic_shield
                MenuItemPerfil("Backup e sincronização", R.drawable.analise) // troque por ic_cloud
            )
        ),
        SecaoPerfil(
            titulo = "Preferências",
            itens = listOf(
                MenuItemPerfil("Notificações",    R.drawable.analise), // troque por ic_bell
                MenuItemPerfil("Aparência",       R.drawable.analise), // troque por ic_palette
                MenuItemPerfil("Metas e objetivos", R.drawable.analise), // troque por ic_goal
                MenuItemPerfil("Categorias",      R.drawable.analise)  // troque por ic_category
            )
        ),
        SecaoPerfil(
            titulo = "Suporte",
            itens = listOf(
                MenuItemPerfil("Central de ajuda", R.drawable.analise), // troque por ic_help
                MenuItemPerfil("Fale conosco",     R.drawable.analise), // troque por ic_chat
                MenuItemPerfil("Avaliar o app",    R.drawable.analise)  // troque por ic_star
            )
        )
    )

    Scaffold(containerColor = BgPage) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { PerfilHeader() }
            item { CartaoUsuario() }
            item { CartaoPlano() }

            secoes.forEach { secao ->
                item { Spacer(Modifier.height(4.dp)) }
                item { SecaoMenu(secao) }
            }

            item { BotaoSair(onLogout) }
        }
    }
}

// ──────────────────────────────────────────────
// Header
// ──────────────────────────────────────────────
@Composable
fun PerfilHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            painter = painterResource(id = R.drawable.perfil), // troque por ic_settings
            contentDescription = "Configurações",
            tint = TextPrimary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = "Perfil",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue
        )
        Icon(
            painter = painterResource(id = R.drawable.perfil), // troque por ic_bell
            contentDescription = "Notificações",
            tint = TextPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

// ──────────────────────────────────────────────
// Cartão do usuário (avatar + nome + email)
// ──────────────────────────────────────────────
@Composable
fun CartaoUsuario() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.perfil), // troque por ic_person
                    contentDescription = "Avatar",
                    tint = NavyBlue,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column {
                Text(
                    text = "João da Silva",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "joao.silva@email.com",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = Color(0xFFF0F0F0)
        )

        // Plano dentro do mesmo card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8EAF6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.analise), // troque por ic_star_badge
                        contentDescription = "Plano",
                        tint = NavyBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Plano Prata",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Seu plano atual",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable { }
            ) {
                Text(
                    text = "Gerenciar plano",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyBlue
                )
                Text(text = ">", fontSize = 13.sp, color = NavyBlue)
            }
        }
    }
}

// ──────────────────────────────────────────────
// Card antigo separado — mantido como alias
// ──────────────────────────────────────────────
@Composable
fun CartaoPlano() {
    // Vazio — o plano agora fica dentro do CartaoUsuario, igual ao design
}

// ──────────────────────────────────────────────
// Seção de menu com título e itens
// ──────────────────────────────────────────────
@Composable
fun SecaoMenu(secao: SecaoPerfil) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = secao.titulo,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(vertical = 10.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            secao.itens.forEachIndexed { index, item ->
                ItemMenu(item)
                if (index < secao.itens.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color(0xFFF0F0F0)
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Linha individual do menu
// ──────────────────────────────────────────────
@Composable
fun ItemMenu(item: MenuItemPerfil) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = item.label,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = item.label,
                fontSize = 14.sp,
                color = TextPrimary
            )
        }
        Text(text = ">", fontSize = 14.sp, color = TextSecondary)
    }
}

// ──────────────────────────────────────────────
// Botão Sair da conta
// ──────────────────────────────────────────────
@Composable
fun BotaoSair(onLogout: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clickable { onLogout() },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, RedLogout.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.analise), // troque por ic_logout
                contentDescription = "Sair",
                tint = RedLogout,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Sair da conta",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = RedLogout
            )
        }
    }
}