package com.jinsun.kakeibo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.RuleEntity
import com.jinsun.kakeibo.ui.MainViewModel
import com.jinsun.kakeibo.ui.components.CategoryBadge
import com.jinsun.kakeibo.ui.components.KBottomSheet
import com.jinsun.kakeibo.ui.components.KFillButton
import com.jinsun.kakeibo.ui.components.KWeakButton
import com.jinsun.kakeibo.ui.components.MerchantIcon
import com.jinsun.kakeibo.ui.components.SheetLabel
import com.jinsun.kakeibo.ui.components.SheetTitle
import com.jinsun.kakeibo.ui.theme.KColors
import com.jinsun.kakeibo.ui.theme.Tossface

/** 토스식 규칙 목록 — 이모지 아이콘 행, 탭하면 바텀 시트에서 변경/삭제 */
@Composable
fun RulesScreen(viewModel: MainViewModel) {
    val rules by viewModel.rules.collectAsState()
    val suggestions by viewModel.ruleSuggestions.collectAsState()
    var suggestedKeyword by remember { mutableStateOf<String?>(null) }
    var editingRule by remember { mutableStateOf<RuleEntity?>(null) }

    Column(Modifier.fillMaxSize()) {
        // 미분류 정리 도우미 — 배너
        if (suggestions.isNotEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .background(KColors.Blue50, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✨", fontSize = 16.sp, fontFamily = Tossface)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "미분류로 반복 수집된 사용처가 있어요",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = KColors.Grey800
                    )
                }
                Text(
                    "탭해서 규칙을 만들면 기존 내역도 함께 정리돼요",
                    style = MaterialTheme.typography.labelSmall,
                    color = KColors.Grey500,
                    modifier = Modifier.padding(start = 28.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { s ->
                        SuggestionChip(
                            onClick = { suggestedKeyword = s.merchant },
                            label = { Text("${s.merchant} ${s.cnt}건") },
                            shape = RoundedCornerShape(12.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = androidx.compose.ui.graphics.Color.White,
                                labelColor = KColors.Blue600
                            ),
                            border = null
                        )
                    }
                }
            }
        }

        com.jinsun.kakeibo.ui.components.SectionLabel("규칙 ${rules.size}개")

        LazyColumn(Modifier.fillMaxSize()) {
            items(rules, key = { it.id }) { rule ->
                val category = Category.fromName(rule.category)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { editingRule = rule }
                        .defaultMinSize(minHeight = 60.dp)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MerchantIcon(rule.keyword, category, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        rule.keyword,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = KColors.Grey900,
                        modifier = Modifier.weight(1f)
                    )
                    CategoryBadge(category)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Lucide.ChevronRight,
                        contentDescription = null,
                        tint = KColors.Grey300,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            item {
                Text(
                    "키워드가 사용처 또는 알림 원문에 있으면 그 카테고리로 분류돼요. 위 규칙이 먼저 적용돼요.",
                    style = MaterialTheme.typography.labelSmall,
                    color = KColors.Grey400,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }
    }

    suggestedKeyword?.let { keyword ->
        AddRuleDialog(
            initialKeyword = keyword,
            onDismiss = { suggestedKeyword = null },
            onAdd = { kw, category ->
                viewModel.addRule(kw, category)
                suggestedKeyword = null
            }
        )
    }

    editingRule?.let { rule ->
        RuleSheet(
            rule = rule,
            onDismiss = { editingRule = null },
            onDelete = {
                viewModel.deleteRule(rule)
                editingRule = null
            },
            onChangeCategory = { newCategory ->
                if (newCategory.name != rule.category) {
                    viewModel.deleteRule(rule)
                    viewModel.addRule(rule.keyword, newCategory)
                }
                editingRule = null
            }
        )
    }
}

/** 규칙 상세 시트 — 카테고리 변경 또는 삭제 */
@Composable
private fun RuleSheet(
    rule: RuleEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onChangeCategory: (Category) -> Unit
) {
    var category by remember { mutableStateOf(Category.fromName(rule.category)) }

    KBottomSheet(onDismiss = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MerchantIcon(rule.keyword, category, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            SheetTitle(rule.keyword)
        }
        Spacer(Modifier.height(16.dp))
        SheetLabel("카테고리")
        Spacer(Modifier.height(4.dp))
        CategoryChips(category) { category = it }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KWeakButton("삭제", onDelete, Modifier.weight(1f), danger = true)
            KFillButton("저장", { onChangeCategory(category) }, Modifier.weight(2f))
        }
    }
}

@Composable
fun AddRuleDialog(
    onDismiss: () -> Unit,
    onAdd: (keyword: String, category: Category) -> Unit,
    initialKeyword: String = ""
) {
    var keyword by remember { mutableStateOf(initialKeyword) }
    var category by remember { mutableStateOf(Category.FOOD) }

    KBottomSheet(onDismiss = onDismiss) {
        SheetTitle("분류 규칙 추가")
        Spacer(Modifier.height(4.dp))
        Text(
            "이 키워드가 들어간 결제는 자동으로 분류돼요. 기존 미분류 내역에도 바로 적용돼요.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.Grey500
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KTextField(keyword, { keyword = it }, "키워드 (예: 스타벅스)", Modifier.fillMaxWidth())
            SheetLabel("카테고리")
            CategoryChips(category) { category = it }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KWeakButton("취소", onDismiss, Modifier.weight(1f))
            KFillButton(
                text = "추가",
                enabled = keyword.isNotBlank(),
                onClick = { onAdd(keyword.trim(), category) },
                modifier = Modifier.weight(2f)
            )
        }
    }
}
