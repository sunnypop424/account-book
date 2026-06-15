package com.jinsun.kakeibo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.TransactionEntity
import com.jinsun.kakeibo.ui.MainViewModel
import com.jinsun.kakeibo.ui.components.AmountText
import com.jinsun.kakeibo.ui.components.DonutChart
import com.jinsun.kakeibo.ui.components.KCard
import com.jinsun.kakeibo.ui.components.MerchantIcon
import com.jinsun.kakeibo.ui.components.SectionDivider
import com.jinsun.kakeibo.ui.components.SectionLabel
import com.jinsun.kakeibo.ui.components.won
import com.jinsun.kakeibo.ui.theme.KColors
import com.jinsun.kakeibo.ui.theme.Tossface

// 차트 전용 고대비 팔레트 — 식비/생활비가 한눈에 구분되도록
private val ChartFood = Color(0xFF03B26C)     // green500
private val ChartLiving = Color(0xFFFE9800)   // orange500
private val ChartOther = Color(0xFF8B95A1)    // grey500

/** 통계 — 월별 추이, 카테고리 구성, 사용처 TOP 5, 서니·옥수 정산 */
@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val month by viewModel.month.collectAsState()
    val monthTransactions by viewModel.monthTransactions.collectAsState()
    val trend by viewModel.monthlyTrend.collectAsState()
    val rules by viewModel.rules.collectAsState()
    var showMonthPicker by remember { mutableStateOf(false) }

    val counted = monthTransactions.filter { it.included && !it.canceled }
    val sharedTx = counted.filter { it.shared }
    val sharedFood = sharedTx.filter { it.category == Category.FOOD.name }.sumOf { it.amount }
    val sharedLiving = sharedTx.filter { it.category == Category.LIVING.name }.sumOf { it.amount }
    val sharedOther = sharedTx.filter { it.category == Category.OTHER.name }.sumOf { it.amount }
    val sharedTotal = sharedTx.sumOf { it.amount }

    Column(Modifier.fillMaxSize()) {
        // 월 네비 — 내역 화면과 동일한 위치/구조
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.prevMonth() }) {
                Icon(Lucide.ChevronLeft, contentDescription = "이전 달", tint = KColors.Grey700)
            }
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showMonthPicker = true },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${month.year}년 ${month.monthValue}월",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Lucide.ChevronDown,
                    contentDescription = "월 선택",
                    tint = KColors.Grey400,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = { viewModel.nextMonth() }) {
                Icon(Lucide.ChevronRight, contentDescription = "다음 달", tint = KColors.Grey700)
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SectionLabel("월별 공동 지출")
            TrendBarChart(
                trend = trend,
                highlight = month,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )

            Spacer(Modifier.height(12.dp))
            SectionDivider()
            SectionLabel("카테고리 구성")
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                    DonutChart(
                        segments = listOf(
                            ChartFood to sharedFood,
                            ChartLiving to sharedLiving,
                            ChartOther to sharedOther
                        ),
                        centerTop = "공동",
                        centerBottom = shortWon(sharedTotal),
                        size = 104.dp
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatLegend(ChartFood, "식비", sharedFood, sharedTotal)
                        StatLegend(ChartLiving, "생활비", sharedLiving, sharedTotal)
                        if (sharedOther > 0) {
                            StatLegend(ChartOther, "기타", sharedOther, sharedTotal)
                        }
                    }
            }

            Spacer(Modifier.height(12.dp))
            SectionDivider()
            SectionLabel("사용처 TOP 5")
            run {
                // 수기 입력("쿠팡이츠 햄버거")도 규칙 키워드 기준으로 묶는다 — 데이터는 그대로
                val ruleKeywords = rules.map { it.keyword }
                val grouped = sharedTx.groupBy {
                    com.jinsun.kakeibo.data.MerchantGrouping.canonical(it.merchant, ruleKeywords)
                }
                val top5 = grouped
                    .map { (merchant, txs) -> Triple(merchant, txs, txs.sumOf { it.amount }) }
                    .sortedByDescending { it.third }
                    .take(5)
                val maxSum = top5.firstOrNull()?.third ?: 1L
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    if (top5.isEmpty()) {
                        Text(
                            "이번 달 공동 지출이 없어요",
                            style = MaterialTheme.typography.bodySmall,
                            color = KColors.Grey500,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        top5.forEachIndexed { i, (merchant, txs, sum) ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MerchantIcon(
                                    merchant,
                                    Category.fromName(txs.first().category),
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            merchant,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = KColors.Grey900,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "${txs.size}건",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KColors.Grey400
                                        )
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    // 1위 대비 비중 바
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .background(KColors.Grey100, RoundedCornerShape(2.dp))
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(sum.toFloat() / maxSum)
                                                .fillMaxHeight()
                                                .background(
                                                    if (i == 0) KColors.Blue500 else KColors.Grey300,
                                                    RoundedCornerShape(2.dp)
                                                )
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                AmountText(sum)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            SectionDivider()
            SectionLabel("서니 · 옥수")
            PayerBlock(sharedTx, Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showMonthPicker) {
        MonthPickerSheet(
            current = month,
            onDismiss = { showMonthPicker = false },
            onSelect = {
                viewModel.setMonth(it)
                showMonthPicker = false
            }
        )
    }
}

/** 서니·옥수 결제 금액 — 보여주기 전용 */
@Composable
private fun PayerBlock(sharedTx: List<TransactionEntity>, modifier: Modifier = Modifier) {
    val sunnyPaid = sharedTx.filter { it.payer == TransactionEntity.PAYER_ME }.sumOf { it.amount }
    val oksuPaid = sharedTx.filter { it.payer == TransactionEntity.PAYER_HUSBAND }.sumOf { it.amount }

    Row(modifier.fillMaxWidth()) {
        PersonStat("👩🏻", "서니", sunnyPaid, KColors.Blue50, Modifier.weight(1f))
        PersonStat("👨🏻", "옥수", oksuPaid, Color(0x26FE9800), Modifier.weight(1f))
    }
}

@Composable
private fun PersonStat(
    emoji: String,
    name: String,
    paid: Long,
    circleBg: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(48.dp).background(circleBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp, fontFamily = Tossface)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            name,
            style = MaterialTheme.typography.labelSmall,
            color = KColors.Grey500
        )
        Spacer(Modifier.height(2.dp))
        AmountText(paid, style = MaterialTheme.typography.titleMedium)
    }
}

private fun shortWon(amount: Long): String = when {
    amount >= 100_000_000 -> "%.1f억".format(amount / 100_000_000.0)
    amount >= 10_000 -> "%,d만".format(amount / 10_000)
    else -> "%,d".format(amount)
}

@Composable
private fun StatLegend(color: Color, label: String, amount: Long, total: Long) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = KColors.Grey700,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (total > 0) "${amount * 100 / total}%" else "0%",
            style = MaterialTheme.typography.labelSmall,
            color = KColors.Grey400
        )
        Spacer(Modifier.width(8.dp))
        AmountText(amount, style = MaterialTheme.typography.bodySmall)
    }
}

/** 최근 6개월 막대 차트 — 블루 톤, 선택한 달만 진하게 + 값 라벨 */
@Composable
private fun TrendBarChart(
    trend: List<Pair<java.time.YearMonth, Long>>,
    highlight: java.time.YearMonth,
    modifier: Modifier = Modifier
) {
    val max = (trend.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
    Row(
        modifier.fillMaxWidth().height(132.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        trend.forEach { (ym, amount) ->
            val isHighlight = ym == highlight
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.weight(1f))
                if (isHighlight && amount > 0) {
                    Text(
                        shortWon(amount),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = KColors.Blue600,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                }
                val ratio = amount.toFloat() / max
                Box(
                    Modifier
                        .fillMaxWidth(0.5f)
                        .height((86 * ratio).coerceAtLeast(if (amount > 0) 6f else 3f).dp)
                        .background(
                            when {
                                isHighlight -> KColors.Blue500
                                amount > 0 -> KColors.Blue50
                                else -> KColors.Grey100
                            },
                            RoundedCornerShape(4.dp)
                        )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${ym.monthValue}월",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isHighlight) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isHighlight) KColors.Grey900 else KColors.Grey400
                )
            }
        }
    }
}

