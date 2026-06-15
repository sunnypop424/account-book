package com.jinsun.kakeibo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Share2
import com.composables.icons.lucide.X
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.TransactionEntity
import com.jinsun.kakeibo.ui.Comparison
import com.jinsun.kakeibo.ui.MainViewModel
import com.jinsun.kakeibo.ui.components.AmountText
import com.jinsun.kakeibo.ui.components.CategoryBadge
import com.jinsun.kakeibo.ui.components.DonutChart
import com.jinsun.kakeibo.ui.components.KBottomSheet
import com.jinsun.kakeibo.ui.components.KCard
import com.jinsun.kakeibo.ui.components.KFillButton
import com.jinsun.kakeibo.ui.components.KSelectPill
import com.jinsun.kakeibo.ui.components.KSwitch
import com.jinsun.kakeibo.ui.components.KWeakButton
import com.jinsun.kakeibo.ui.components.MerchantIcon
import com.jinsun.kakeibo.ui.components.SharedBadge
import com.jinsun.kakeibo.ui.components.SheetLabel
import com.jinsun.kakeibo.ui.components.SheetTitle
import com.jinsun.kakeibo.ui.components.won
import com.jinsun.kakeibo.ui.theme.KColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun TransactionEntity.localDate(): LocalDate =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

private fun TransactionEntity.timeText(): String =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm"))

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onShareMonth: () -> Unit,
    onGoSettings: () -> Unit
) {
    val month by viewModel.month.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val monthTransactions by viewModel.monthTransactions.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val categoryFilter by viewModel.categoryFilter.collectAsState()
    val sharedFilter by viewModel.sharedFilter.collectAsState()
    val comparison by viewModel.comparison.collectAsState()
    val foodBudget by viewModel.foodBudget.collectAsState()
    var editing by remember { mutableStateOf<TransactionEntity?>(null) }
    var searching by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    val isSearchMode = searching || query.isNotBlank()

    Column(Modifier.fillMaxSize()) {
        // 월 선택 + 검색 + 공유
        if (!isSearchMode) {
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.prevMonth() }) {
                    Icon(Lucide.ChevronLeft, contentDescription = "이전 달", tint = KColors.Grey700)
                }
                // 타이틀 탭 → 월 선택 시트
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
                IconButton(onClick = { searching = true }) {
                    Icon(Lucide.Search, contentDescription = "검색", tint = KColors.Grey700)
                }
                IconButton(onClick = onShareMonth) {
                    Icon(Lucide.Share2, contentDescription = "월간 리포트 공유", tint = KColors.Blue500)
                }
            }
        } else {
            // 토스식 검색바 — 회색 필 + 돋보기 내장 + 자동 포커스
            val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
            androidx.compose.runtime.LaunchedEffect(Unit) { focusRequester.requestFocus() }
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(KColors.Grey100, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Lucide.Search, contentDescription = null,
                        tint = KColors.Grey400, modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = query,
                        onValueChange = { viewModel.searchQuery.value = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = KColors.Grey900),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(KColors.Blue500),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            Box {
                                if (query.isEmpty()) {
                                    Text(
                                        "어디에서 썼나요?",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = KColors.Grey400
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (query.isNotEmpty()) {
                        Icon(
                            Lucide.X, contentDescription = "지우기",
                            tint = KColors.Grey400,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { viewModel.searchQuery.value = "" }
                        )
                    }
                }
                TextButton(onClick = {
                    viewModel.searchQuery.value = ""
                    searching = false
                }) {
                    Text("취소", style = MaterialTheme.typography.bodyMedium, color = KColors.Grey600)
                }
            }
        }

        // 필터 칩 — 카테고리 그룹과 공동/개인 그룹을 구분선과 의미 색상으로 분리
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterToggleChip("식비", categoryFilter == Category.FOOD,
                KColors.FoodBadgeBg, KColors.FoodBadgeText) {
                viewModel.categoryFilter.value = if (categoryFilter == Category.FOOD) null else Category.FOOD
            }
            FilterToggleChip("생활비", categoryFilter == Category.LIVING,
                KColors.LivingBadgeBg, KColors.LivingBadgeText) {
                viewModel.categoryFilter.value = if (categoryFilter == Category.LIVING) null else Category.LIVING
            }
            FilterToggleChip("기타", categoryFilter == Category.OTHER,
                KColors.ElephantBg, KColors.Grey700) {
                viewModel.categoryFilter.value = if (categoryFilter == Category.OTHER) null else Category.OTHER
            }
            Box(
                Modifier
                    .padding(horizontal = 2.dp)
                    .size(width = 1.dp, height = 20.dp)
                    .background(KColors.Grey200)
            )
            FilterToggleChip("공동", sharedFilter == true,
                KColors.BlueWeakBg, KColors.Blue600) {
                viewModel.sharedFilter.value = if (sharedFilter == true) null else true
            }
            FilterToggleChip("개인", sharedFilter == false,
                KColors.ElephantBg, KColors.Grey700) {
                viewModel.sharedFilter.value = if (sharedFilter == false) null else false
            }
        }

        val filtersActive = categoryFilter != null || sharedFilter != null
        if (transactions.isEmpty() && isSearchMode) {
            // 검색 결과 없음
            Column(
                Modifier.fillMaxSize().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(80.dp))
                Box(
                    Modifier.size(72.dp).background(KColors.Grey50, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🔍", fontSize = 32.sp,
                        fontFamily = com.jinsun.kakeibo.ui.theme.Tossface
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    if (query.isBlank()) "사용처 이름으로 찾아보세요" else "검색 결과가 없어요",
                    style = MaterialTheme.typography.titleMedium,
                    color = KColors.Grey900
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (query.isBlank()) "전체 기간의 내역에서 검색돼요"
                    else "다른 키워드로 검색해 보세요",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.Grey500
                )
            }
        } else if (transactions.isEmpty() && !filtersActive) {
            // DESIGN.md §14 Empty (first use) — 이 달에 수집된 내역이 없음
            Column(Modifier.fillMaxSize()) {
                SummaryCard(month, monthTransactions, comparison, foodBudget)
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier.size(88.dp).background(KColors.Grey50, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "💸", fontSize = 40.sp,
                            fontFamily = com.jinsun.kakeibo.ui.theme.Tossface
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "아직 내역이 없어요",
                        style = MaterialTheme.typography.titleMedium,
                        color = KColors.Grey900
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "결제 알림이 오면 자동으로 기록돼요",
                        style = MaterialTheme.typography.bodySmall,
                        color = KColors.Grey500
                    )
                    Spacer(Modifier.height(20.dp))
                    TextButton(
                        onClick = onGoSettings,
                        shape = RoundedCornerShape(14.dp),
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                            containerColor = KColors.Blue50,
                            contentColor = KColors.Blue500
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("알림 권한 설정하기", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            val headerPattern = if (isSearchMode) "yyyy년 M월 d일 (E)" else "M월 d일 (E)"
            val grouped = transactions.groupBy { it.localDate() }
            LazyColumn(Modifier.fillMaxSize()) {
                // 요약은 리스트와 함께 스크롤되어 사라진다 — 내역이 화면 전체를 쓸 수 있게
                if (!isSearchMode) {
                    item(key = "summary") {
                        SummaryCard(month, monthTransactions, comparison, foodBudget)
                    }
                    item(key = "summary-divider") {
                        com.jinsun.kakeibo.ui.components.SectionDivider()
                    }
                }
                if (transactions.isEmpty()) {
                    // 필터 조건에 맞는 내역이 없음 — DESIGN.md §14 Empty (filter cleared)
                    item(key = "filter-empty") {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "조건에 맞는 내역이 없어요",
                                style = MaterialTheme.typography.bodySmall,
                                color = KColors.Grey500
                            )
                        }
                    }
                }
                grouped.forEach { (date, txs) ->
                    item(key = "header-$date") {
                        Text(
                            date.format(DateTimeFormatter.ofPattern(headerPattern, java.util.Locale.KOREAN)),
                            style = MaterialTheme.typography.labelSmall,
                            color = KColors.Grey400,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp)
                        )
                    }
                    items(txs, key = { it.id }) { tx ->
                        TransactionRow(
                            tx = tx,
                            onToggleShared = { viewModel.toggleShared(tx) },
                            onClick = { editing = tx }
                        )
                    }
                }
            }
        }
    }

    editing?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onDismiss = { editing = null },
            onSave = { viewModel.updateTransaction(it); editing = null },
            onDelete = { viewModel.deleteTransaction(tx); editing = null }
        )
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

/** 월 선택 시트 — 연도 이동 + 12개월 그리드 + 이번 달 바로가기 */
@Composable
internal fun MonthPickerSheet(
    current: java.time.YearMonth,
    onDismiss: () -> Unit,
    onSelect: (java.time.YearMonth) -> Unit
) {
    var year by remember { mutableStateOf(current.year) }
    val now = java.time.YearMonth.now()

    KBottomSheet(onDismiss = onDismiss) {
        // 연도 선택
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = { year-- }) {
                Icon(Lucide.ChevronLeft, contentDescription = "이전 해", tint = KColors.Grey700)
            }
            Text(
                "${year}년",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            IconButton(onClick = { year++ }) {
                Icon(Lucide.ChevronRight, contentDescription = "다음 해", tint = KColors.Grey700)
            }
        }
        Spacer(Modifier.height(12.dp))
        // 12개월 그리드 (4 x 3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (0 until 3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..4).forEach { col ->
                        val m = row * 4 + col
                        val ym = java.time.YearMonth.of(year, m)
                        val selected = ym == current
                        val isNow = ym == now
                        Box(
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        selected -> KColors.Blue500
                                        isNow -> KColors.Blue50
                                        else -> KColors.Grey50
                                    }
                                )
                                .clickable { onSelect(ym) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${m}월",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected || isNow) FontWeight.SemiBold
                                    else FontWeight.Normal
                                ),
                                color = when {
                                    selected -> Color.White
                                    isNow -> KColors.Blue600
                                    else -> KColors.Grey700
                                }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        KWeakButton(
            "이번 달로 이동",
            onClick = { onSelect(now) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** 필터 토글 칩 — 다시 탭하면 해제. 선택 색은 카테고리/구분 뱃지와 동일한 의미 색상. */
@Composable
private fun FilterToggleChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit
) {
    com.jinsun.kakeibo.ui.components.KSelectPill(
        label = label,
        selected = selected,
        onClick = onClick,
        selectedBg = selectedBg,
        selectedFg = selectedFg,
        compact = true
    )
}

/**
 * 히어로 합계 카드 — 이 앱의 핵심 지표인 **공동 지출**이 주인공.
 * 블루 그라데이션 히어로(공동) + 공동 카테고리 브레이크다운 + 개인 지출은 보조 행.
 */
@Composable
private fun SummaryCard(
    month: java.time.YearMonth,
    transactions: List<TransactionEntity>,
    comparison: Comparison?,
    foodBudget: Long
) {
    val counted = transactions.filter { it.included && !it.canceled }
    val sharedTx = counted.filter { it.shared }
    val sharedTotal = sharedTx.sumOf { it.amount }
    val personalTotal = counted.filterNot { it.shared }.sumOf { it.amount }
    val sharedFood = sharedTx.filter { it.category == Category.FOOD.name }.sumOf { it.amount }
    val sharedLiving = sharedTx.filter { it.category == Category.LIVING.name }.sumOf { it.amount }
    val sharedOther = sharedTx.filter { it.category == Category.OTHER.name }.sumOf { it.amount }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main hero — 블루 그라데이션 + 플로팅 Tossface, 공동 지출이 큰 숫자
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF3182F6), Color(0xFF5FA8F8))
                    )
                )
        ) {
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier
                        .size(150.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 45.dp, y = (-45).dp)
                        .background(Color.White.copy(alpha = 0.10f), CircleShape)
                )
                Box(
                    Modifier
                        .size(72.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-28).dp, y = 30.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                )
            }
            Column(Modifier.padding(20.dp)) {
                Text(
                    "${month.monthValue}월 공동 지출",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(6.dp))
                AmountText(
                    sharedTotal,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                // 구성 바 — 전체 중 공동(흰색)과 개인(반투명)의 비율
                val total = sharedTotal + personalTotal
                if (total > 0) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    ) {
                        if (sharedTotal > 0) {
                            Box(
                                Modifier
                                    .weight(sharedTotal.toFloat())
                                    .fillMaxHeight()
                                    .background(Color.White)
                            )
                        }
                        if (personalTotal > 0) {
                            Box(
                                Modifier
                                    .weight(personalTotal.toFloat())
                                    .fillMaxHeight()
                                    .background(Color.White.copy(alpha = 0.35f))
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (personalTotal > 0)
                            "개인 ${won(personalTotal)}을 더하면 전체 ${won(total)}"
                        else "이번 달 지출은 전부 공동이에요",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                comparison?.let { c ->
                    val diff = sharedTotal - c.baseline
                    if (c.baseline > 0 || sharedTotal > 0) {
                        val phrase = when {
                            diff > 0 -> "공동 지출이 ${won(diff)} 늘었어요"
                            diff < 0 -> "공동 지출이 ${won(-diff)} 줄었어요"
                            else -> "공동 지출이 지난달과 같아요"
                        }
                        val prefix = if (c.toDate) "지난달 이맘때보다" else "지난달보다"
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "$prefix $phrase",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    }
                }
            }
        }

        // Sub hero — 카테고리 요약 (카드 없이 캔버스에 직접). 기본은 한 줄, 탭하면 펼쳐진다
        var expanded by rememberSaveable { mutableStateOf(false) }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 10.dp)
        ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (expanded) {
                        Text(
                            "카테고리별 내역",
                            style = MaterialTheme.typography.bodySmall,
                            color = KColors.Grey500,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // 이모지 + 숫자만 — 금액이 커지거나 화면이 좁아도 줄바꿈되지 않게
                        Row(
                            Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val stats = buildList {
                                if (sharedFood > 0) add(Category.FOOD to sharedFood)
                                if (sharedLiving > 0) add(Category.LIVING to sharedLiving)
                                if (sharedOther > 0) add(Category.OTHER to sharedOther)
                            }
                            if (stats.isEmpty()) {
                                Text(
                                    "이번 달 공동 지출이 없어요",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KColors.Grey500
                                )
                            } else {
                                stats.forEach { (cat, amount) -> CompactStat(cat, amount) }
                            }
                        }
                    }
                    Icon(
                        Lucide.ChevronDown,
                        contentDescription = if (expanded) "접기" else "펼치기",
                        tint = KColors.Grey400,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                }
                // 접힌 상태에서도 예산 진행률은 얇게 보여준다
                if (!expanded && foodBudget > 0) {
                    Spacer(Modifier.height(8.dp))
                    val ratio = (sharedFood.toFloat() / foodBudget).coerceIn(0f, 1f)
                    val over = sharedFood > foodBudget
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = if (over) KColors.Red500 else KColors.Blue500,
                        trackColor = KColors.Grey100,
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
                if (expanded) {
                    Spacer(Modifier.height(12.dp))
                    SummaryRow(Category.FOOD, "식비", sharedFood)
                    if (foodBudget > 0) {
                        Spacer(Modifier.height(6.dp))
                        val ratio = (sharedFood.toFloat() / foodBudget).coerceIn(0f, 1f)
                        val over = sharedFood > foodBudget
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = if (over) KColors.Red500 else KColors.Blue500,
                            trackColor = KColors.Grey100,
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "예산 ${won(foodBudget)} 중 ${won(sharedFood)}" + if (over) " — 예산 초과" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (over) KColors.Red500 else KColors.Grey500
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SummaryRow(Category.LIVING, "생활비", sharedLiving)
                    if (sharedOther > 0) {
                        Spacer(Modifier.height(12.dp))
                        SummaryRow(Category.OTHER, "기타", sharedOther)
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = KColors.Grey100)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "개인 지출",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KColors.Grey500,
                            modifier = Modifier.weight(1f)
                        )
                        AmountText(personalTotal, color = KColors.Grey500)
                    }
                }
            }
    }
}

/** 접힌 요약의 항목 — 이모지 + 숫자(원 생략, 정확한 자릿수)로 폭을 아낀다 */
@Composable
private fun CompactStat(category: Category, amount: Long) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            com.jinsun.kakeibo.ui.components.merchantEmoji("", category),
            fontSize = 13.sp,
            fontFamily = com.jinsun.kakeibo.ui.theme.Tossface
        )
        Spacer(Modifier.width(4.dp))
        Text(
            "%,d".format(amount),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = KColors.Grey800,
            maxLines = 1
        )
    }
}

@Composable
private fun SummaryRow(category: Category, label: String, amount: Long) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MerchantIcon(merchant = "", category = category, size = 32.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = KColors.Grey800,
            modifier = Modifier.weight(1f)
        )
        AmountText(amount)
    }
}

/** 내역 행 — 이모지 서클 아이콘 + 정보 + 금액. 공동/개인 뱃지는 탭으로 전환, 포함/제외는 편집 시트에서. */
@Composable
private fun TransactionRow(
    tx: TransactionEntity,
    onToggleShared: () -> Unit,
    onClick: () -> Unit
) {
    val dimmed = !tx.included || tx.canceled
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 60.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.alpha(if (dimmed) 0.45f else 1f)) {
            MerchantIcon(tx.merchant, Category.fromName(tx.category))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                tx.merchant + if (tx.canceled) " (취소됨)" else "",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                textDecoration = if (tx.canceled) TextDecoration.LineThrough else null,
                color = if (dimmed) KColors.Grey400 else KColors.Grey900
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(Category.fromName(tx.category))
                Spacer(Modifier.width(6.dp))
                SharedBadge(tx.shared, onClick = onToggleShared)
                Spacer(Modifier.width(6.dp))
                Text(
                    "${tx.timeText()} · ${sourceLabel(tx.source)}" +
                        if (tx.payer == TransactionEntity.PAYER_HUSBAND) " · 옥수 카드" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = KColors.Grey500
                )
            }
        }
        AmountText(
            tx.amount,
            color = if (dimmed) KColors.Grey400 else KColors.Grey900,
            strikethrough = dimmed
        )
    }
}

private fun sourceLabel(source: String) = when (source) {
    "SMS" -> "문자"
    "KAKAO" -> "카카오톡"
    "PUSH" -> "앱 알림"
    "MANUAL" -> "직접 입력"
    else -> source
}

/** 카테고리 선택 — 의미 색상 필 (식비 green · 생활비 teal · 기타 grey) */
@Composable
fun CategoryChips(selected: Category, onSelect: (Category) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KSelectPill("식비", selected == Category.FOOD, { onSelect(Category.FOOD) },
            KColors.FoodBadgeBg, KColors.FoodBadgeText)
        KSelectPill("생활비", selected == Category.LIVING, { onSelect(Category.LIVING) },
            KColors.LivingBadgeBg, KColors.LivingBadgeText)
        KSelectPill("기타", selected == Category.OTHER, { onSelect(Category.OTHER) },
            KColors.ElephantBg, KColors.Grey700)
    }
}

/** TDS TextField(box) — 라벨은 위에, 필드는 연회색 박스 + 포커스 시 파란 보더 */
@Composable
fun KTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = KColors.Grey500)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .background(KColors.Grey50, RoundedCornerShape(14.dp))
                .border(
                    width = if (focused) 1.5.dp else 1.dp,
                    color = if (focused) KColors.Blue500 else Color(0x0D022047),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = KColors.Grey800),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(KColors.Blue500),
                interactionSource = interactionSource,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** 결제자 선택 — 서니(내 카드) / 옥수(남편 카드) */
@Composable
fun PayerChips(payer: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KSelectPill("서니", payer == TransactionEntity.PAYER_ME,
            { onSelect(TransactionEntity.PAYER_ME) })
        KSelectPill("옥수", payer == TransactionEntity.PAYER_HUSBAND,
            { onSelect(TransactionEntity.PAYER_HUSBAND) })
    }
}

/** 공동/개인 선택 — 공동 blue · 개인 grey (뱃지와 동일한 의미 색상) */
@Composable
fun SharedChips(shared: Boolean, onSelect: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KSelectPill("공동", shared, { onSelect(true) })
        KSelectPill("개인", !shared, { onSelect(false) },
            KColors.ElephantBg, KColors.Grey700)
    }
}

@Composable
private fun EditTransactionDialog(
    tx: TransactionEntity,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit,
    onDelete: () -> Unit
) {
    var merchant by remember { mutableStateOf(tx.merchant) }
    var category by remember { mutableStateOf(Category.fromName(tx.category)) }
    var included by remember { mutableStateOf(tx.included) }
    var shared by remember { mutableStateOf(tx.shared) }
    var payer by remember { mutableStateOf(tx.payer) }
    var showRaw by remember { mutableStateOf(false) }

    KBottomSheet(onDismiss = onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SheetTitle("내역 편집", Modifier.weight(1f))
            TextButton(onClick = onDelete) {
                Text("삭제", color = KColors.Red500, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MerchantIcon(tx.merchant, category, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            AmountText(tx.amount, style = MaterialTheme.typography.displayMedium)
        }
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KTextField(merchant, { merchant = it }, "사용처", Modifier.fillMaxWidth())
            SheetLabel("카테고리")
            CategoryChips(category) { category = it }
            SheetLabel("구분 · 결제")
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SharedChips(shared) { shared = it }
                PayerChips(payer) { payer = it }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("합계에 포함", style = MaterialTheme.typography.bodyLarge, color = KColors.Grey800)
                KSwitch(checked = included, onCheckedChange = { included = it })
            }
            if (tx.rawText.isNotBlank() && tx.source != "MANUAL") {
                Text(
                    if (showRaw) "원문 숨기기" else "수신 원문 보기",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.Blue500,
                    modifier = Modifier.clickable { showRaw = !showRaw }.padding(vertical = 4.dp)
                )
                if (showRaw) {
                    Text(
                        tx.rawText,
                        style = MaterialTheme.typography.bodySmall,
                        color = KColors.Grey600,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(KColors.Grey50, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        // TDS Double CTA — weak(취소) + fill(저장)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KWeakButton("취소", onDismiss, Modifier.weight(1f))
            KFillButton(
                text = "저장",
                onClick = {
                    onSave(
                        tx.copy(
                            merchant = merchant.trim(),
                            category = category.name,
                            included = included,
                            shared = shared,
                            payer = payer
                        )
                    )
                },
                modifier = Modifier.weight(2f)
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onAdd: (amount: Long, merchant: String, category: Category, shared: Boolean, payer: String, timestamp: Long) -> Unit,
    frequentMerchants: List<String> = emptyList(),
    rules: List<com.jinsun.kakeibo.data.model.RuleEntity> = emptyList()
) {
    var amountText by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.FOOD) }
    var shared by remember { mutableStateOf(true) }
    var payer by remember { mutableStateOf(TransactionEntity.PAYER_ME) }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val amount = amountText.replace(",", "").toLongOrNull()

    KBottomSheet(onDismiss = onDismiss) {
        SheetTitle("직접 입력")
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KTextField(
                amountText,
                { input -> amountText = input.filter { ch -> ch.isDigit() } },
                "금액 (원)",
                Modifier.fillMaxWidth()
            )
            // 자주 쓰는 사용처 — 탭하면 사용처가 채워지고 카테고리도 규칙대로 자동 선택
            if (frequentMerchants.isNotEmpty()) {
                SheetLabel("자주 쓰는 사용처")
                Row(
                    Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    frequentMerchants.forEach { name ->
                        KSelectPill(
                            label = name,
                            selected = merchant.trim() == name || merchant.startsWith("$name "),
                            onClick = {
                                merchant = "$name "
                                rules.firstOrNull { name.contains(it.keyword, ignoreCase = true) }
                                    ?.let { category = Category.fromName(it.category) }
                            },
                            compact = true
                        )
                    }
                }
            }
            KTextField(merchant, { merchant = it }, "사용처", Modifier.fillMaxWidth())
            // 날짜 — 탭하면 캘린더에서 선택 (옥수 카드 외식을 나중에 입력할 때)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .background(KColors.Grey50, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("날짜", style = MaterialTheme.typography.bodyMedium, color = KColors.Grey500)
                Text(
                    date.format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", java.util.Locale.KOREAN)),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = KColors.Blue600
                )
            }
            SheetLabel("카테고리")
            CategoryChips(category) { category = it }
            SheetLabel("구분 · 결제")
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SharedChips(shared) { shared = it }
                PayerChips(payer) { payer = it }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KWeakButton("취소", onDismiss, Modifier.weight(1f))
            KFillButton(
                text = "추가",
                enabled = amount != null && amount > 0,
                onClick = {
                    if (amount != null && amount > 0) {
                        // 오늘이면 현재 시각, 과거 날짜면 그날 정오로 기록
                        val timestamp = if (date == LocalDate.now()) {
                            System.currentTimeMillis()
                        } else {
                            date.atTime(12, 0).atZone(ZoneId.systemDefault())
                                .toInstant().toEpochMilli()
                        }
                        onAdd(amount, merchant.ifBlank { "(직접 입력)" }, category, shared, payer, timestamp)
                    }
                },
                modifier = Modifier.weight(2f)
            )
        }
    }

    if (showDatePicker) {
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("확인", color = KColors.Blue500) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("취소", color = KColors.Grey600)
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }
}
