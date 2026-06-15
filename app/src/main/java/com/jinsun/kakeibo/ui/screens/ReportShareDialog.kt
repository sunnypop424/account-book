package com.jinsun.kakeibo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jinsun.kakeibo.report.MonthlyReport
import com.jinsun.kakeibo.report.ReportShare
import com.jinsun.kakeibo.ui.MainViewModel
import com.jinsun.kakeibo.ui.components.AmountText
import com.jinsun.kakeibo.ui.components.KBottomSheet
import com.jinsun.kakeibo.ui.components.KFillButton
import com.jinsun.kakeibo.ui.components.KSelectPill
import com.jinsun.kakeibo.ui.components.KWeakButton
import com.jinsun.kakeibo.ui.components.SheetTitle
import com.jinsun.kakeibo.ui.theme.KColors
import java.time.YearMonth

/**
 * 월간 리포트 공유 미리보기.
 * 식비·생활비(포함, 미취소)만 들어가며, 그 외 내역은 어떤 형식으로도 공유되지 않는다.
 */
@Composable
fun ReportShareDialog(
    month: YearMonth,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var report by remember { mutableStateOf<MonthlyReport?>(null) }
    var asImage by remember { mutableStateOf(true) }

    LaunchedEffect(month) { report = viewModel.buildReport(month) }

    KBottomSheet(onDismiss = onDismiss) {
        SheetTitle("${month.monthValue}월 리포트 공유")
        Spacer(Modifier.height(12.dp))
        val r = report
        if (r == null) {
            Text("--", style = MaterialTheme.typography.bodyMedium, color = KColors.Grey500)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(KColors.Grey50, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryLine("식비 ${r.foodItems.size}건", r.foodTotal, KColors.FoodBadgeText)
                    SummaryLine("생활비 ${r.livingItems.size}건", r.livingTotal, KColors.LivingBadgeText)
                    if (r.otherItems.isNotEmpty()) {
                        SummaryLine("기타 ${r.otherItems.size}건", r.otherTotal, KColors.Grey700)
                    }
                    HorizontalDivider(color = KColors.Grey200)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("합계", style = MaterialTheme.typography.titleMedium)
                        AmountText(r.total, style = MaterialTheme.typography.titleMedium)
                    }
                }
                Text(
                    "공동으로 표시한 내역만 들어가요 (기타 포함). 개인 지출은 공유되지 않아요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.Grey500
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KSelectPill("이미지", asImage, { asImage = true })
                    KSelectPill("텍스트", !asImage, { asImage = false })
                }
                if (r.isEmpty) {
                    Text(
                        "이 달에는 공유할 식비·생활비 내역이 없어요",
                        style = MaterialTheme.typography.bodySmall,
                        color = KColors.Grey500
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KWeakButton(text = "닫기", onClick = onDismiss, modifier = Modifier.weight(1f))
                KFillButton(
                    text = "공유",
                    enabled = !r.isEmpty,
                    onClick = {
                        if (asImage) ReportShare.shareImage(context, r)
                        else ReportShare.shareText(context, r)
                        onDismiss()
                    },
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, amount: Long, color: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color)
        AmountText(amount)
    }
}

