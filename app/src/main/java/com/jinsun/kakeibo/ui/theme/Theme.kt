package com.jinsun.kakeibo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jinsun.kakeibo.R

/**
 * DESIGN.md (bootstrapped from toss) 토큰.
 * 흰 캔버스 + 차콜 텍스트 + 단일 인터랙티브 블루. 라이트 전용.
 */
object KColors {
    val Blue500 = Color(0xFF3182F6)   // primary — 인터랙티브 전용
    val Blue600 = Color(0xFF2272EB)   // pressed
    val Blue50 = Color(0xFFE8F3FF)    // 안내성 배경

    val Grey900 = Color(0xFF191F28)   // 헤딩
    val Grey800 = Color(0xFF333D4B)
    val Grey700 = Color(0xFF4E5968)
    val Grey600 = Color(0xFF6B7684)   // 본문
    val Grey500 = Color(0xFF8B95A1)   // 캡션
    val Grey400 = Color(0xFFB0B8C1)   // 플레이스홀더/비활성
    val Grey300 = Color(0xFFD1D6DB)
    val Grey200 = Color(0xFFE5E8EB)   // 보더
    val Grey100 = Color(0xFFF2F4F6)   // 서피스
    val Grey50 = Color(0xFFF9FAFB)

    val Red500 = Color(0xFFF04452)    // 오류/취소
    val Green500 = Color(0xFF03B26C)
    val Teal500 = Color(0xFF18A5A5)   // 생활비
    val Orange500 = Color(0xFFFE9800) // 미분류 주의

    // Weak 뱃지 (DESIGN.md §4 Badges)
    val FoodBadgeText = Color(0xFF16A34A)
    val FoodBadgeBg = Color(0x2622C55E)       // rgba(34,197,94,0.15)
    val LivingBadgeText = Teal500
    val LivingBadgeBg = Color(0x2618A5A5)
    val ElephantText = Grey700
    val ElephantBg = Color(0x0D022047)        // rgba(2,32,71,0.05)
    val RedWeakText = Color(0xFFDC2626)
    val RedWeakBg = Color(0x26EF4444)
    val BlueWeakBg = Color(0x2664A8FF)        // rgba(100,168,255,0.15)
}

private val LightColors = lightColorScheme(
    primary = KColors.Blue500,
    onPrimary = Color.White,
    secondary = KColors.Grey700,
    onSecondary = Color.White,
    tertiary = KColors.Teal500,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = KColors.Grey900,
    surface = Color.White,
    onSurface = KColors.Grey900,
    surfaceVariant = KColors.Grey100,
    onSurfaceVariant = KColors.Grey600,
    outline = KColors.Grey200,
    outlineVariant = KColors.Grey200,
    error = KColors.Red500,
    onError = Color.White
)

// DESIGN.md §3 — Pretendard 번들 (Regular 400 / SemiBold 600 / Bold 700)
val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

/** Tossface — 토스 이모지 폰트 (OFL). 이모지 아이콘 전용. */
val Tossface = FontFamily(Font(R.font.tossface))

// DESIGN.md §3 Hierarchy — 400/600/700 세 굵기만
private val KTypography = Typography(
    displayMedium = TextStyle(fontFamily = Pretendard, fontSize = 30.sp, fontWeight = FontWeight.Bold,
        lineHeight = 40.sp, fontFeatureSettings = "tnum"),                   // Display Hero — 금액
    displaySmall = TextStyle(fontFamily = Pretendard, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Pretendard, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = Pretendard, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Pretendard, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = Pretendard, fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Pretendard, fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = Pretendard, fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Pretendard, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp), // 버튼
    labelMedium = TextStyle(fontFamily = Pretendard, fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp),    // 뱃지
    labelSmall = TextStyle(fontFamily = Pretendard, fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp)    // 캡션
)

// DESIGN.md §5 Radius — 인풋 8(box 14), 카드 12, 시트/피처드 16
private val KShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun KakeiboTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = KTypography,
        shapes = KShapes,
        content = content
    )
}
