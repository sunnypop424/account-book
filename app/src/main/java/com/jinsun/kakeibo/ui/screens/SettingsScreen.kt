package com.jinsun.kakeibo.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.RecurringEntity
import com.jinsun.kakeibo.data.model.TransactionEntity
import com.jinsun.kakeibo.ui.MainViewModel
import androidx.compose.material3.IconButton
import com.jinsun.kakeibo.ui.components.KBottomSheet
import com.jinsun.kakeibo.ui.components.KFillButton
import com.jinsun.kakeibo.ui.components.KWeakButton
import com.jinsun.kakeibo.ui.components.MerchantIcon
import com.jinsun.kakeibo.ui.components.SheetTitle
import com.jinsun.kakeibo.ui.components.won
import com.jinsun.kakeibo.ui.theme.KColors
import com.jinsun.kakeibo.ui.theme.Tossface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 토스식 설정 — 카드 없이 섹션 헤더 + 리스트 행 */
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val foodBudget by viewModel.foodBudget.collectAsState()
    val recurring by viewModel.recurring.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    var showBudgetSheet by remember { mutableStateOf(false) }
    var showRecurringSheet by remember { mutableStateOf(false) }

    var notificationAccess by remember { mutableStateOf(false) }
    var smsGranted by remember { mutableStateOf(false) }
    var postNotifGranted by remember { mutableStateOf(false) }
    var batteryExempt by remember { mutableStateOf(false) }

    fun refresh() {
        notificationAccess = NotificationManagerCompat
            .getEnabledListenerPackages(context)
            .contains(context.packageName)
        // 문자 수집엔 SMS 수신(RECEIVE_SMS)과 MMS 읽기(READ_SMS) 둘 다 필요
        smsGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_SMS
            ) == PackageManager.PERMISSION_GRANTED
        postNotifGranted = if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
        val pm = context.getSystemService(android.os.PowerManager::class.java)
        batteryExempt = pm?.isIgnoringBatteryOptimizations(context.packageName) == true
    }

    LaunchedEffect(Unit) { refresh() }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { refresh() }

    // 문자(SMS+MMS) 권한은 한 번에 함께 요청
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { refresh() }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = viewModel.exportJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }.onSuccess { message = "백업 파일을 저장했어요" }
                .onFailure { message = "백업에 실패했어요 — 다시 시도해주세요" }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                } ?: error("empty")
                viewModel.importJson(json)
            }.onSuccess { r ->
                message = "내역 ${r.txAdded}건 추가, 중복 ${r.txSkipped}건 건너뜀, 규칙 ${r.rulesAdded}개 추가"
            }.onFailure { message = "복원에 실패했어요 — 백업 파일이 맞는지 확인해주세요" }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SectionHeader("권한")
        SettingRow(
            emoji = "🔔",
            title = "알림 접근",
            subtitle = "카카오톡·카드·페이 앱 결제 알림 수집",
            status = if (notificationAccess) Status.GRANTED else Status.NEEDED,
            onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        )
        SettingRow(
            emoji = "💬",
            title = "문자 수신",
            subtitle = "카드사 결제 문자·MMS 수집",
            status = if (smsGranted) Status.GRANTED else Status.NEEDED,
            onClick = {
                smsPermissionLauncher.launch(
                    arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
                )
            }
        )
        if (Build.VERSION.SDK_INT >= 33) {
            SettingRow(
                emoji = "📅",
                title = "리포트 알림",
                subtitle = "매달 1일 지난달 리포트 안내",
                status = if (postNotifGranted) Status.GRANTED else Status.NEEDED,
                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            )
        }
        SettingRow(
            emoji = "🔋",
            title = "배터리 최적화 제외",
            subtitle = "절전 기능이 알림 수집을 멈추지 않게 해요",
            status = if (batteryExempt) Status.GRANTED else Status.NEEDED,
            onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        android.net.Uri.parse("package:${context.packageName}")
                    )
                )
            }
        )

        SectionHeader("가계부")
        SettingRow(
            emoji = "🍚",
            title = "공동 식비 예산",
            subtitle = "80%·100% 도달 시 알림 · 개인 식비는 제외",
            trailing = if (foodBudget > 0) won(foodBudget) else "미설정",
            onClick = { showBudgetSheet = true }
        )
        SettingRow(
            emoji = "🔁",
            title = "고정지출",
            subtitle = "월세·구독처럼 매달 나가는 지출을 자동 기록",
            trailing = if (recurring.isEmpty()) "없음" else "${recurring.size}개",
            onClick = { showRecurringSheet = true }
        )

        SectionHeader("데이터")
        SettingRow(
            emoji = "📤",
            title = "백업 내보내기",
            subtitle = "내역·규칙을 파일로 저장",
            onClick = {
                val today = java.time.LocalDate.now()
                exportLauncher.launch("kakeibo-backup-$today.json")
            }
        )
        SettingRow(
            emoji = "📥",
            title = "백업 가져오기",
            subtitle = "중복은 자동으로 건너뛰어요",
            onClick = { importLauncher.launch(arrayOf("application/json", "text/*", "*/*")) }
        )
        SettingRow(
            emoji = "⏰",
            title = "자동 백업",
            subtitle = "매주 Downloads 폴더에 저장 · 탭하면 지금 바로 백업",
            trailing = "매주",
            onClick = {
                com.jinsun.kakeibo.worker.AutoBackupWorker.runNow(context)
                message = "백업을 시작했어요 — Downloads 폴더를 확인해 보세요"
            }
        )

        message?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = KColors.Blue600,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
        Text(
            "같은 결제가 문자·카카오톡·앱 푸시로 여러 번 와도 한 건만 기록돼요. " +
                "월간 리포트에는 공동으로 표시한 내역만 들어가요.",
            style = MaterialTheme.typography.labelSmall,
            color = KColors.Grey400,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }

    if (showBudgetSheet) {
        BudgetSheet(
            current = foodBudget,
            onDismiss = { showBudgetSheet = false },
            onSave = {
                viewModel.setFoodBudget(it)
                showBudgetSheet = false
                message = if (it > 0) "공동 식비 예산을 저장했어요" else "예산을 해제했어요"
            }
        )
    }

    if (showRecurringSheet) {
        RecurringSheet(
            items = recurring,
            onDismiss = { showRecurringSheet = false },
            onAdd = { viewModel.addRecurring(it) },
            onDelete = { viewModel.deleteRecurring(it) }
        )
    }
}

/** 고정지출 관리 시트 — 목록 + 인라인 추가 폼 */
@Composable
private fun RecurringSheet(
    items: List<RecurringEntity>,
    onDismiss: () -> Unit,
    onAdd: (RecurringEntity) -> Unit,
    onDelete: (RecurringEntity) -> Unit
) {
    var adding by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("1") }
    var category by remember { mutableStateOf(Category.LIVING) }
    var shared by remember { mutableStateOf(true) }
    var payer by remember { mutableStateOf(TransactionEntity.PAYER_ME) }
    val amount = amountText.toLongOrNull() ?: 0L
    val day = dayText.toIntOrNull() ?: 0
    val valid = name.isNotBlank() && amount > 0 && day in 1..28

    KBottomSheet(onDismiss = onDismiss) {
        SheetTitle("고정지출")
        Spacer(Modifier.height(4.dp))
        Text(
            "매달 정한 날짜에 자동으로 내역에 기록돼요. 기록일이 지나 등록해도 이번 달 치는 바로 기록돼요.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.Grey500
        )
        Spacer(Modifier.height(12.dp))

        if (items.isEmpty() && !adding) {
            Text(
                "아직 등록한 고정지출이 없어요",
                style = MaterialTheme.typography.bodySmall,
                color = KColors.Grey400,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
        items.forEach { item ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MerchantIcon(item.name, Category.fromName(item.category), size = 36.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = KColors.Grey900
                    )
                    Text(
                        "매달 ${item.dayOfMonth}일 · ${Category.fromName(item.category).label}" +
                            if (!item.shared) " · 개인" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = KColors.Grey500
                    )
                }
                Text(
                    won(item.amount),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = KColors.Grey900
                )
                IconButton(onClick = { onDelete(item) }) {
                    Icon(
                        Lucide.Trash2, contentDescription = "삭제",
                        tint = KColors.Grey400,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (adding) {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KTextField(name, { name = it }, "이름 (예: 월세, 넷플릭스)", Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KTextField(
                        amountText,
                        { input -> amountText = input.filter { it.isDigit() } },
                        "금액 (원)",
                        Modifier.weight(2f)
                    )
                    KTextField(
                        dayText,
                        { input -> dayText = input.filter { it.isDigit() }.take(2) },
                        "기록일 (1~28)",
                        Modifier.weight(1f)
                    )
                }
                com.jinsun.kakeibo.ui.components.SheetLabel("카테고리")
                CategoryChips(category) { category = it }
                com.jinsun.kakeibo.ui.components.SheetLabel("구분 · 결제")
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SharedChips(shared) { shared = it }
                    PayerChips(payer) { payer = it }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KWeakButton("취소", { adding = false }, Modifier.weight(1f))
                KFillButton(
                    "추가",
                    onClick = {
                        if (valid) {
                            onAdd(
                                RecurringEntity(
                                    name = name.trim(),
                                    amount = amount,
                                    category = category.name,
                                    dayOfMonth = day,
                                    shared = shared,
                                    payer = payer
                                )
                            )
                            name = ""; amountText = ""; dayText = "1"; adding = false
                        }
                    },
                    enabled = valid,
                    modifier = Modifier.weight(2f)
                )
            }
        } else {
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KWeakButton("닫기", onDismiss, Modifier.weight(1f))
                KFillButton("고정지출 추가", { adding = true }, Modifier.weight(2f))
            }
        }
    }
}

private enum class Status { GRANTED, NEEDED }

@Composable
private fun SectionHeader(text: String) {
    com.jinsun.kakeibo.ui.components.SectionLabel(text)
}

/** 토스식 설정 행 — 이모지 서클 + 타이틀/설명 + 상태/값 + 셰브론 */
@Composable
private fun SettingRow(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    status: Status? = null,
    trailing: String? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 60.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).background(KColors.Grey100, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 18.sp, fontFamily = Tossface)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = KColors.Grey900
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = KColors.Grey500
            )
        }
        when {
            status == Status.GRANTED -> Text(
                "허용됨",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = KColors.Green500
            )
            status == Status.NEEDED -> Text(
                "필요",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = KColors.Red500
            )
            trailing != null -> Text(
                trailing,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = KColors.Grey600
            )
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            Lucide.ChevronRight,
            contentDescription = null,
            tint = KColors.Grey300,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun BudgetSheet(
    current: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var text by remember { mutableStateOf(if (current > 0) current.toString() else "") }
    val parsed = text.toLongOrNull() ?: 0L

    KBottomSheet(onDismiss = onDismiss) {
        SheetTitle("공동 식비 예산")
        Spacer(Modifier.height(4.dp))
        Text(
            "예산을 정하면 합계 카드에 진행률이 보이고, 80%와 100%에 도달하면 알려드려요. " +
                "개인 식비(회사 점심 등)는 집계에서 빠져요.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.Grey500
        )
        Spacer(Modifier.height(12.dp))
        KTextField(
            value = text,
            onValueChange = { input -> text = input.filter { it.isDigit() } },
            label = "월 예산 (원, 비우면 해제)",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KWeakButton("취소", onDismiss, Modifier.weight(1f))
            KFillButton("저장", { onSave(parsed) }, Modifier.weight(2f))
        }
    }
}
