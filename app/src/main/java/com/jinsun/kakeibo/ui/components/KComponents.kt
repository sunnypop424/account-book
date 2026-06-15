package com.jinsun.kakeibo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.ui.theme.Tossface
import com.jinsun.kakeibo.ui.theme.KColors

fun won(amount: Long): String = "%,d원".format(amount)

/**
 * 표준 카드 — 그림자 없는 1px 보더 박스 (사용자 선호 + TDS Compact 카드 패턴).
 * 흰 배경, Grey200 보더, radius 16.
 */
@Composable
fun KCard(
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(radius))
            .border(1.dp, KColors.Grey200, RoundedCornerShape(radius)),
        content = content
    )
}

/**
 * TDS Bottom Sheet — 입력/선택 UI의 표준 컨테이너.
 * 상단 라운드 20, 드래그 핸들, 흰 배경 (DESIGN.md §4 Dialogs / Bottom Sheet).
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun KBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = androidx.compose.ui.graphics.Color.White,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(KColors.Grey200, RoundedCornerShape(2.dp))
            )
        }
    ) {
        androidx.compose.foundation.layout.Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)
                .navigationBarsPadding(),
            content = content
        )
    }
}

/** 바텀 시트 타이틀 — TDS Heading Large (22/700) */
@Composable
fun SheetTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        color = KColors.Grey900,
        modifier = modifier
    )
}

/**
 * 도넛 링 차트 — 전체 지출에서 각 항목의 비율.
 * 중앙에 두 줄(라벨 + 값) 표시. 모든 값이 0이면 회색 트랙만 그린다.
 */
@Composable
fun DonutChart(
    segments: List<Pair<androidx.compose.ui.graphics.Color, Long>>,
    centerTop: String,
    centerBottom: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 110.dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 12.dp
) {
    val total = segments.sumOf { it.second }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.size(size)) {
            val sw = strokeWidth.toPx()
            val inset = sw / 2
            val arcSize = androidx.compose.ui.geometry.Size(
                this.size.width - sw, this.size.height - sw
            )
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = sw)
            if (total <= 0) {
                drawArc(
                    KColors.Grey100, 0f, 360f, false,
                    topLeft = topLeft, size = arcSize, style = stroke
                )
            } else {
                var start = -90f
                segments.forEach { (color, value) ->
                    if (value > 0) {
                        val sweep = value.toFloat() / total * 360f
                        drawArc(
                            color, start, sweep, false,
                            topLeft = topLeft, size = arcSize, style = stroke
                        )
                        start += sweep
                    }
                }
            }
        }
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(centerTop, style = MaterialTheme.typography.labelSmall, color = KColors.Grey500)
            Text(
                centerBottom,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = KColors.Grey900
            )
        }
    }
}

/** TDS Border(height16) — 섹션 사이를 가르는 두꺼운 회색 띠 */
@Composable
fun SectionDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(KColors.Grey100)
    )
}

/**
 * 화면 섹션 라벨 — 모든 목록 화면에서 동일한 위치 규칙을 쓴다.
 * 13sp(bodySmall) · Grey500 · 좌우 20 · 위 20 · 아래 6.
 */
@Composable
fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = KColors.Grey500,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 6.dp)
    )
}

/** 바텀 시트 섹션 라벨 */
@Composable
fun SheetLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = KColors.Grey500,
        modifier = Modifier.padding(top = 4.dp)
    )
}

/** TDS Button — Fill / Primary, xlarge (높이 56 · 17/600 · radius 16, TDS 기본 크기) */
@Composable
fun KFillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: androidx.compose.ui.graphics.Color = KColors.Blue500
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = androidx.compose.ui.graphics.Color.White,
            disabledContainerColor = color.copy(alpha = 0.4f),
            disabledContentColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** TDS Button — Weak variants, xlarge (반투명 배경 · radius 16) */
@Composable
fun KWeakButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false
) {
    val bg = if (danger) KColors.RedWeakBg else KColors.ElephantBg
    val fg = if (danger) KColors.RedWeakText else KColors.Grey700
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** DESIGN.md §4 Badges — weak variant, medium (radius 12 · 13/700 · 3x7) */
@Composable
fun CategoryBadge(category: Category, modifier: Modifier = Modifier) {
    val (bg, fg) = when (category) {
        Category.FOOD -> KColors.FoodBadgeBg to KColors.FoodBadgeText
        Category.LIVING -> KColors.LivingBadgeBg to KColors.LivingBadgeText
        Category.OTHER -> KColors.ElephantBg to KColors.ElephantText
    }
    Text(
        category.label,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

/**
 * 공동/개인 뱃지 — 탭 한 번으로 전환된다 (DESIGN.md §4 Badges weak variant).
 * 공동 = blue weak (옥수와 공유), 개인 = elephant (서니 개인 지출).
 */
@Composable
fun SharedBadge(shared: Boolean, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val (bg, fg, text) = if (shared)
        Triple(KColors.BlueWeakBg, KColors.Blue600, "공동")
    else
        Triple(KColors.ElephantBg, KColors.ElephantText, "개인")
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

/** 사용처 키워드 → 이모지 매핑. 컬러 이모지가 입체감 있는 아이콘 역할을 한다. */
fun merchantEmoji(merchant: String, category: Category): String {
    val m = merchant
    fun has(vararg keys: String) = keys.any { m.contains(it, ignoreCase = true) }
    return when {
        has("쿠팡이츠", "배달의민족", "배민", "요기요", "배달") -> "🛵"
        has("쿠팡") -> "📦"
        has("GS25", "CU", "세븐일레븐", "이마트24", "미니스톱", "편의점") -> "🏪"
        has("이마트", "홈플러스", "롯데마트", "마트", "코스트코") -> "🛒"
        has("스타벅스", "투썸", "이디야", "메가커피", "커피", "카페", "빽다방") -> "☕"
        has("맥도날드", "버거", "롯데리아", "KFC", "맘스터치") -> "🍔"
        has("치킨", "BBQ", "BHC", "교촌") -> "🍗"
        has("피자") -> "🍕"
        has("베이커리", "파리바게뜨", "뚜레쥬르", "빵") -> "🥐"
        has("다이소") -> "🧺"
        has("올리브영", "화장품") -> "🧴"
        has("약국", "병원", "의원", "치과") -> "💊"
        has("주유", "오일", "셀프") -> "⛽"
        has("택시", "카카오T", "버스", "지하철", "교통") -> "🚕"
        has("영화", "CGV", "메가박스", "롯데시네마") -> "🎬"
        else -> when (category) {
            Category.FOOD -> "🍚"
            Category.LIVING -> "🧺"
            Category.OTHER -> "💳"
        }
    }
}

/** 내역 행의 리딩 아이콘 — 카테고리 틴트 서클 + 이모지 */
@Composable
fun MerchantIcon(merchant: String, category: Category, size: androidx.compose.ui.unit.Dp = 40.dp) {
    val bg = when (category) {
        Category.FOOD -> KColors.FoodBadgeBg
        Category.LIVING -> KColors.LivingBadgeBg
        Category.OTHER -> KColors.ElephantBg
    }
    Box(
        modifier = Modifier
            .size(size)
            .background(bg, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            merchantEmoji(merchant, category),
            fontSize = (size.value * 0.5f).sp,
            fontFamily = Tossface
        )
    }
}

/**
 * 선택 필 — 보더 없는 토스식 선택 버튼.
 * 선택 시 의미 색상(weak 배경 + 진한 글자), 미선택 시 Grey50.
 */
@Composable
fun KSelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedBg: androidx.compose.ui.graphics.Color = KColors.BlueWeakBg,
    selectedFg: androidx.compose.ui.graphics.Color = KColors.Blue600,
    compact: Boolean = false
) {
    Text(
        label,
        style = (if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium)
            .copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
        color = if (selected) selectedFg else KColors.Grey600,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedBg else KColors.Grey50)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 7.dp else 9.dp
            )
    )
}

/** 금액 텍스트 — 700 weight + tabular nums (DESIGN.md §3, §7) */
@Composable
fun AmountText(
    amount: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: androidx.compose.ui.graphics.Color = KColors.Grey900,
    strikethrough: Boolean = false
) {
    Text(
        won(amount),
        modifier = modifier,
        style = style.copy(
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
            textDecoration = if (strikethrough)
                androidx.compose.ui.text.style.TextDecoration.LineThrough else null
        ),
        color = color,
        textAlign = TextAlign.End
    )
}

/** DESIGN.md §4 Toggles — blue500 on / grey300 off, 흰 thumb */
@Composable
fun KSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = KColors.Blue500,
            checkedThumbColor = androidx.compose.ui.graphics.Color.White,
            uncheckedTrackColor = KColors.Grey300,
            uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
            uncheckedBorderColor = KColors.Grey300
        )
    )
}
