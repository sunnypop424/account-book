package com.jinsun.kakeibo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.data.MerchantGrouping
import com.jinsun.kakeibo.data.TransactionRepository
import com.jinsun.kakeibo.data.db.MerchantCount
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.RecurringEntity
import com.jinsun.kakeibo.data.model.RuleEntity
import com.jinsun.kakeibo.data.model.TransactionEntity
import com.jinsun.kakeibo.report.MonthlyReport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** 지난달 비교 기준 — 이번 달을 보고 있으면 "지난달 이맘때까지"와 비교한다. */
data class Comparison(val baseline: Long, val toDate: Boolean)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repo: TransactionRepository) : ViewModel() {

    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month

    /** 검색어 — 비어있지 않으면 전체 기간에서 사용처 검색 */
    val searchQuery = MutableStateFlow("")

    /** 표시 필터 (null = 전체) */
    val categoryFilter = MutableStateFlow<Category?>(null)
    val sharedFilter = MutableStateFlow<Boolean?>(null)

    private fun monthRange(ym: YearMonth): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val from = ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val until = ym.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return from to until
    }

    /** 이번 달 전체 내역 (필터 없이) — 합계 카드용 */
    val monthTransactions: StateFlow<List<TransactionEntity>> = _month
        .flatMapLatest { ym ->
            val (from, until) = monthRange(ym)
            repo.observeTransactions(from, until)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 리스트에 표시할 내역 — 검색·필터 적용 */
    val transactions: StateFlow<List<TransactionEntity>> =
        combine(
            searchQuery.flatMapLatest { q ->
                if (q.isBlank()) monthTransactions else repo.searchByMerchant(q.trim())
            },
            categoryFilter,
            sharedFilter
        ) { list, cat, shared ->
            list.filter {
                (cat == null || it.category == cat.name) &&
                    (shared == null || it.shared == shared)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<RuleEntity>> = repo.observeRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 미분류(기타)로 반복 수집된 사용처 → 규칙 만들기 제안 */
    val ruleSuggestions: StateFlow<List<MerchantCount>> = repo.observeOtherSuggestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 자주 쓰는 사용처 — 직접 입력 빠른 선택 칩. 3회 이상 쓴 곳만 자동 노출. */
    val frequentMerchants: StateFlow<List<String>> =
        combine(repo.observeFrequentMerchants(), rules) { freq, ruleList ->
            val keywords = ruleList.map { it.keyword }
            freq.groupBy { MerchantGrouping.canonical(it.merchant, keywords) }
                .map { (name, items) -> name to items.sumOf { it.cnt } }
                .filter { it.second >= FREQUENT_MIN_COUNT }
                .sortedByDescending { it.second }
                .map { it.first }
                .take(10)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 지난달 비교 기준 금액 — 공동 지출 기준 (이 앱의 핵심 지표) */
    val comparison: StateFlow<Comparison?> = combine(_month, monthTransactions) { ym, _ -> ym }
        .flatMapLatest { ym ->
            flow {
                val zone = ZoneId.systemDefault()
                val prev = ym.minusMonths(1)
                val isCurrent = ym == YearMonth.now()
                val baseline = if (isCurrent) {
                    // 지난달 1일 ~ 지난달의 "오늘과 같은 날" 끝까지
                    val day = minOf(LocalDate.now().dayOfMonth, prev.lengthOfMonth())
                    val from = prev.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
                    val until = prev.atDay(day).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
                    repo.sumShared(from, until)
                } else {
                    val (from, until) = monthRange(prev)
                    repo.sumShared(from, until)
                }
                emit(Comparison(baseline, toDate = isCurrent))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** 최근 6개월 공동 지출 추이 (선택한 달 기준, 과거 5개월 + 해당 월) */
    val monthlyTrend: StateFlow<List<Pair<YearMonth, Long>>> =
        combine(_month, monthTransactions) { ym, _ -> ym }
            .flatMapLatest { ym ->
                flow {
                    val list = (5 downTo 0).map { back ->
                        val m = ym.minusMonths(back.toLong())
                        val (from, until) = monthRange(m)
                        m to repo.sumShared(from, until)
                    }
                    emit(list)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 고정지출 목록 */
    val recurring: StateFlow<List<RecurringEntity>> = repo.observeRecurring()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addRecurring(item: RecurringEntity) = viewModelScope.launch {
        repo.addRecurring(item)
        repo.recordDueRecurring()   // 이번 달 기록일이 이미 지났으면 바로 기록
    }

    fun deleteRecurring(item: RecurringEntity) = viewModelScope.launch {
        repo.deleteRecurring(item)
    }

    /** 식비 예산 (0 = 미설정) */
    private val _foodBudget = MutableStateFlow(0L)
    val foodBudget: StateFlow<Long> = _foodBudget

    init {
        _foodBudget.value = Graph.settings.foodBudget
    }

    fun setFoodBudget(value: Long) {
        Graph.settings.foodBudget = value
        _foodBudget.value = value
    }

    fun prevMonth() { _month.value = _month.value.minusMonths(1) }
    fun nextMonth() { _month.value = _month.value.plusMonths(1) }
    fun setMonth(ym: YearMonth) { _month.value = ym }

    fun setIncluded(tx: TransactionEntity, included: Boolean) = viewModelScope.launch {
        repo.update(tx.copy(included = included))
    }

    fun setCategory(tx: TransactionEntity, category: Category) = viewModelScope.launch {
        repo.update(tx.copy(category = category.name))
    }

    /** 공동↔개인 원탭 전환 */
    fun toggleShared(tx: TransactionEntity) = viewModelScope.launch {
        repo.update(tx.copy(shared = !tx.shared))
    }

    fun updateTransaction(tx: TransactionEntity) = viewModelScope.launch { repo.update(tx) }
    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch { repo.delete(tx) }

    fun addManual(
        amount: Long,
        merchant: String,
        category: Category,
        shared: Boolean,
        payer: String,
        timestamp: Long
    ) = viewModelScope.launch {
        repo.addManual(amount, merchant, category, timestamp, shared, payer)
    }

    fun addRule(keyword: String, category: Category) = viewModelScope.launch {
        if (keyword.isNotBlank()) repo.addRule(keyword, category)
    }

    fun deleteRule(rule: RuleEntity) = viewModelScope.launch { repo.deleteRule(rule) }

    /** 공유용 월간 리포트 — 공동(포함, 미취소)만 담긴다. TOP5는 통계와 같은 그룹핑. */
    suspend fun buildReport(month: YearMonth): MonthlyReport {
        val (from, until) = monthRange(month)
        return MonthlyReport.from(month, repo.getTransactions(from, until), repo.ruleKeywords())
    }

    suspend fun exportJson(): String = repo.exportJson()
    suspend fun importJson(json: String) = repo.importJson(json)

    companion object {
        /** 자주 쓰는 사용처 칩 노출 최소 사용 횟수 */
        private const val FREQUENT_MIN_COUNT = 3

        fun factory(repo: TransactionRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MainViewModel(repo) as T
        }
    }
}
