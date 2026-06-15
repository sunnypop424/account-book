package com.jinsun.kakeibo.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.composables.icons.lucide.ListChecks
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.ReceiptText
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.ui.screens.AddRuleDialog
import com.jinsun.kakeibo.ui.screens.AddTransactionDialog
import com.jinsun.kakeibo.ui.screens.HomeScreen
import com.jinsun.kakeibo.ui.screens.ReportShareDialog
import com.jinsun.kakeibo.ui.screens.RulesScreen
import com.jinsun.kakeibo.ui.screens.SettingsScreen
import com.jinsun.kakeibo.ui.screens.StatsScreen
import com.jinsun.kakeibo.ui.theme.KColors
import com.jinsun.kakeibo.ui.theme.KakeiboTheme
import java.time.YearMonth

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory(Graph.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 매달 1일 알림에서 진입한 경우 지난달 리포트 공유를 바로 연다
        val reportMonth = intent.getStringExtra(EXTRA_REPORT_MONTH)?.let { raw ->
            raw.split("-").takeIf { it.size == 2 }?.let { (y, m) ->
                runCatching { YearMonth.of(y.toInt(), m.toInt()) }.getOrNull()
            }
        }
        setContent {
            KakeiboTheme {
                MainScreen(viewModel, initialReportMonth = reportMonth)
            }
        }
    }

    companion object {
        const val EXTRA_REPORT_MONTH = "report_month"
    }
}

@Composable
private fun MainScreen(viewModel: MainViewModel, initialReportMonth: YearMonth?) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showAddTx by remember { mutableStateOf(false) }
    var showAddRule by remember { mutableStateOf(false) }
    var reportMonth by remember { mutableStateOf(initialReportMonth) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // DESIGN.md §4 Tabs — 흰 배경, 상단 1px 보더, 섀도 없음, 토스 높이(60dp)
            Column(Modifier.background(Color.White)) {
                HorizontalDivider(color = KColors.Grey200)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(68.dp)
                ) {
                    TabItem(tab == 0, { tab = 0 }, Lucide.ReceiptText, "내역", Modifier.weight(1f))
                    TabItem(tab == 1, { tab = 1 }, Lucide.TrendingUp, "통계", Modifier.weight(1f))
                    TabItem(tab == 2, { tab = 2 }, Lucide.ListChecks, "규칙", Modifier.weight(1f))
                    TabItem(tab == 3, { tab = 3 }, Lucide.Settings, "설정", Modifier.weight(1f))
                }
            }
        },
        floatingActionButton = {
            when (tab) {
                0 -> FloatingActionButton(
                    onClick = { showAddTx = true },
                    containerColor = KColors.Blue500,
                    contentColor = Color.White
                ) { Icon(Lucide.Plus, contentDescription = "내역 추가") }
                2 -> FloatingActionButton(
                    onClick = { showAddRule = true },
                    containerColor = KColors.Blue500,
                    contentColor = Color.White
                ) { Icon(Lucide.Plus, contentDescription = "규칙 추가") }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onShareMonth = { reportMonth = viewModel.month.value },
                    onGoSettings = { tab = 3 }
                )
                1 -> StatsScreen(viewModel)
                2 -> RulesScreen(viewModel)
                3 -> SettingsScreen(viewModel)
            }
        }
    }

    if (showAddTx) {
        val frequentMerchants by viewModel.frequentMerchants.collectAsState()
        val rules by viewModel.rules.collectAsState()
        AddTransactionDialog(
            onDismiss = { showAddTx = false },
            onAdd = { amount, merchant, category, shared, payer, timestamp ->
                viewModel.addManual(amount, merchant, category, shared, payer, timestamp)
                showAddTx = false
            },
            frequentMerchants = frequentMerchants,
            rules = rules
        )
    }
    if (showAddRule) {
        AddRuleDialog(
            onDismiss = { showAddRule = false },
            onAdd = { keyword, category ->
                viewModel.addRule(keyword, category)
                showAddRule = false
            }
        )
    }
    reportMonth?.let { month ->
        ReportShareDialog(
            month = month,
            viewModel = viewModel,
            onDismiss = { reportMonth = null }
        )
    }
}

/** TDS Bottom Tab — 아이콘 24 + 라벨 11/500, 활성 = blue 아이콘 + 차콜 라벨 */
@Composable
private fun TabItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) KColors.Blue500 else KColors.Grey400,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = com.jinsun.kakeibo.ui.theme.Pretendard,
            color = if (selected) KColors.Grey900 else KColors.Grey500
        )
    }
}
