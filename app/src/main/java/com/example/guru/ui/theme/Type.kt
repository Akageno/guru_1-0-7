package com.example.guru.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.guru.R

// Set of Material typography styles to start with

val ReadexPro = FontFamily(
    Font(R.font.readexpro_regular, FontWeight.Normal),
    Font(R.font.readexpro_bold, FontWeight.Bold)
)

val Typography = Typography(

    // Texto padrão (descrições)
    bodyLarge = TextStyle(
        fontFamily = ReadexPro,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),

    // Títulos (onboarding etc)
    titleLarge = TextStyle(
        fontFamily = ReadexPro,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),

    bodySmall = TextStyle(
        fontFamily = ReadexPro,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    )
)



    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */