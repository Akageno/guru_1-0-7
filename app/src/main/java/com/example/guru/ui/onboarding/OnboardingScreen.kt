package com.example.guru.ui.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.example.guru.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.absoluteValue
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember

data class OnboardingPage(
    val image: Int,
    val title1: String,
    val title2: String,
    val description: String
)

val pages = listOf(
    OnboardingPage(
        R.drawable.onboarding1,
        "Organize suas finanças",
        "de forma simples",
        "Acompanhe seus gastos, receitas e metas em um só lugar"
    ),
    OnboardingPage(
        R.drawable.onboarding2,
        "Tenha controle total",
        "do seu dinheiro",
        "Registre suas despesas e receitas em poucos toques"
    ),
    OnboardingPage(
        R.drawable.onboarding3,
        "Alcance seus",
        "objetivos financeiros",
        "Planeje, economize e conquiste seus sonhos"
    )
)

@Composable
    fun TelaOnboarding(onFinish: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { pages.size })
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5FBF9))
        ) {

            // 🧠 CONTEÚDO
            HorizontalPager(

                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = pages[page]
                val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .graphicsLayer {
                            val scale = 0.9f + (1 - pageOffset) * 0.1f
                            val alpha = 0.8f + (1 - pageOffset) * 0.2f

                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Image(
                        painter = painterResource(id = item.image),
                        contentDescription = null,
                        modifier = Modifier.size(220.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = item.title1,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Black // preto forte
                    )

                    Text(
                        text = item.title2,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1FA79D) // verde destaque
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.description,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant // cinza
                    )
                }
            }

            // ÁREA INFERIOR (BOLINHAS + BOTÃO)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                val selected = pagerState.currentPage

                Row {
                    repeat(pages.size) { index ->

                        val isSelected = index == selected

                        val size by animateDpAsState(
                            targetValue = if (isSelected) 12.dp else 8.dp,
                            animationSpec = tween(durationMillis = 300),
                            label = ""
                        )

                        val color =
                            if (isSelected) Color(0xFF1FA79D)
                            else Color.LightGray

                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(size)
                                .background(color, shape = CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                val isLastPage = pagerState.currentPage == pages.lastIndex

                Button(
                    onClick = {
                        if (isLastPage) {
                            println("Entrar no app")
                            onFinish()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = tween(
                                        durationMillis = 800,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1FA79D),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp)
                ) {
                    Text(if (isLastPage) "Começar" else "Próximo")
                }
            }

            Text(
                text = "Pular",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 36.dp)
                    .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pages.lastIndex)
                    }
                },
                color = Color(0xFF1FA79D)
            )
        }
    }