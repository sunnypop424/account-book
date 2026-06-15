package com.jinsun.kakeibo.data

import com.jinsun.kakeibo.data.db.RecurringDao
import com.jinsun.kakeibo.data.db.RuleDao
import com.jinsun.kakeibo.data.db.TransactionDao
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.RecurringEntity
import com.jinsun.kakeibo.data.model.RuleEntity
import com.jinsun.kakeibo.data.model.TransactionEntity
import com.jinsun.kakeibo.parser.ParsedPayment
import com.jinsun.kakeibo.parser.PaymentParser

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val ruleDao: RuleDao,
    private val recurringDao: RecurringDao
) {
    fun observeTransactions(from: Long, until: Long) = transactionDao.observeBetween(from, until)
    suspend fun getTransactions(from: Long, until: Long) = transactionDao.getBetween(from, until)
    fun observeRules() = ruleDao.observeAll()

    suspend fun update(tx: TransactionEntity) = transactionDao.update(tx)
    suspend fun delete(tx: TransactionEntity) = transactionDao.delete(tx)

    /** 규칙 추가 — 기존 미분류(기타) 내역에도 소급 적용한다. */
    suspend fun addRule(keyword: String, category: Category) {
        val kw = keyword.trim()
        ruleDao.insert(RuleEntity(keyword = kw, category = category.name))
        transactionDao.reclassifyOther(kw, category.name)
    }
    suspend fun deleteRule(rule: RuleEntity) = ruleDao.delete(rule)

    fun observeOtherSuggestions() = transactionDao.observeOtherSuggestions()
    fun observeFrequentMerchants() = transactionDao.observeFrequentMerchants()

    /** 통계/리포트 그룹핑용 규칙 키워드 (우선순위·길이 내림차순) */
    suspend fun ruleKeywords() = ruleDao.getAll().map { it.keyword }
    fun searchByMerchant(query: String) = transactionDao.searchByMerchant(query)
    suspend fun sumShared(from: Long, until: Long) = transactionDao.sumSharedIncluded(from, until)

    /** 공동 식비 합계 — 예산 추적 기준 (회사 점심 등 개인 식비는 제외) */
    suspend fun sumFood(from: Long, until: Long) =
        transactionDao.sumSharedByCategory(Category.FOOD.name, from, until)

    // ── 고정지출 ────────────────────────────────────────────────

    fun observeRecurring() = recurringDao.observeAll()

    suspend fun addRecurring(item: RecurringEntity) = recurringDao.insert(item)
    suspend fun deleteRecurring(item: RecurringEntity) = recurringDao.delete(item)

    /**
     * 이번 달에 기록일이 지난 고정지출을 내역에 기록한다.
     * dedupKey("recurring_<id>_<연-월>") UNIQUE 인덱스로 한 달에 한 번만 기록되므로
     * 앱 실행·일일 워커 어디서 몇 번을 불러도 안전하다 (놓친 날도 따라잡음).
     */
    suspend fun recordDueRecurring(today: java.time.LocalDate = java.time.LocalDate.now()) {
        val ym = java.time.YearMonth.from(today)
        val zone = java.time.ZoneId.systemDefault()
        recurringDao.getAll().forEach { item ->
            val day = minOf(item.dayOfMonth, ym.lengthOfMonth())
            if (day <= today.dayOfMonth) {
                val timestamp = ym.atDay(day).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
                transactionDao.insertIgnore(
                    TransactionEntity(
                        timestamp = timestamp,
                        amount = item.amount,
                        merchant = item.name,
                        rawText = "고정지출 (매달 ${item.dayOfMonth}일)",
                        source = "RECURRING",
                        category = item.category,
                        shared = item.shared,
                        payer = item.payer,
                        dedupKey = "recurring_${item.id}_${ym.year}-${ym.monthValue}"
                    )
                )
            }
        }
    }

    /** 백업 JSON 생성 */
    suspend fun exportJson(): String =
        Backup.toJson(transactionDao.getAll(), ruleDao.getAll())

    /** 백업 복원(병합) — 내역은 dedupKey, 규칙은 키워드 기준으로 중복을 건너뛴다. */
    suspend fun importJson(json: String): Backup.ImportResult {
        var txAdded = 0
        var txSkipped = 0
        Backup.parseTransactions(json).forEach { tx ->
            if (transactionDao.insertIgnore(tx.copy(id = 0)) != -1L) txAdded++ else txSkipped++
        }
        var rulesAdded = 0
        Backup.parseRules(json).forEach { rule ->
            if (ruleDao.countByKeyword(rule.keyword) == 0) {
                ruleDao.insert(rule.copy(id = 0))
                rulesAdded++
            }
        }
        return Backup.ImportResult(txAdded, txSkipped, rulesAdded)
    }

    suspend fun addManual(
        amount: Long,
        merchant: String,
        category: Category,
        timestamp: Long,
        shared: Boolean,
        payer: String
    ) {
        transactionDao.insertIgnore(
            TransactionEntity(
                timestamp = timestamp,
                amount = amount,
                merchant = merchant,
                rawText = "직접 입력",
                source = "MANUAL",
                category = category.name,
                shared = shared,
                payer = payer,
                dedupKey = "manual_${System.nanoTime()}"
            )
        )
    }

    /**
     * 수신한 결제 알림을 저장한다. 같은 결제가 문자/카카오톡/푸시로
     * 여러 번 들어와도 한 건만 저장된다.
     *
     * 중복 방어 2단계:
     *  1. dedupKey UNIQUE 인덱스 — 금액+가맹점+5분 버킷이 같으면 INSERT 자체가 무시됨
     *  2. 근접 검색 — 버킷 경계에 걸치거나 채널 간 가맹점 표기가 다른 경우,
     *     ±3분 내 같은 금액 거래의 정규화 가맹점명이 한쪽을 포함하면 중복으로 간주
     *
     * @return 새로 저장됐으면 true, 중복/취소 처리면 false
     */
    suspend fun ingest(parsed: ParsedPayment, rawText: String, source: String): Boolean {
        if (parsed.isCancel) {
            handleCancel(parsed)
            return false
        }

        // 2단계: 근접 중복 검사
        val windowMs = 3 * 60 * 1000L
        val nearby = transactionDao.findNearby(
            parsed.amount, parsed.timestamp - windowMs, parsed.timestamp + windowMs
        )
        val normNew = PaymentParser.normalizeMerchant(parsed.merchant)
        val duplicate = nearby.any { existing ->
            val normOld = PaymentParser.normalizeMerchant(existing.merchant)
            normNew == normOld ||
                (normNew.isNotEmpty() && normOld.isNotEmpty() &&
                    (normNew.contains(normOld) || normOld.contains(normNew))) ||
                // 한쪽이 가맹점 추출에 실패한 경우: 같은 금액·같은 시간대면 중복으로 간주
                parsed.merchant == "(미확인)" || existing.merchant == "(미확인)"
        }
        if (duplicate) return false

        val category = classify(parsed.merchant, rawText)
        val inserted = transactionDao.insertIgnore(
            TransactionEntity(
                timestamp = parsed.timestamp,
                amount = parsed.amount,
                merchant = parsed.merchant,
                rawText = rawText,
                source = source,
                category = category.name,
                shared = SharedGuess.guess(category, parsed.merchant, rawText, parsed.timestamp),
                dedupKey = PaymentParser.dedupKey(parsed.amount, parsed.merchant, parsed.timestamp)
            )
        )
        return inserted != -1L
    }

    /** 승인취소: 7일 내 같은 금액·유사 가맹점 거래를 찾아 취소 표시(합계 제외). */
    private suspend fun handleCancel(parsed: ParsedPayment) {
        val since = parsed.timestamp - 7L * 24 * 60 * 60 * 1000
        val candidates = transactionDao.findCancelCandidates(parsed.amount, since)
        val normCancel = PaymentParser.normalizeMerchant(parsed.merchant)
        val target = candidates.firstOrNull {
            val norm = PaymentParser.normalizeMerchant(it.merchant)
            normCancel.isEmpty() || norm.isEmpty() ||
                norm.contains(normCancel) || normCancel.contains(norm)
        } ?: return
        transactionDao.update(
            target.copy(canceled = true, included = false, memo = "승인취소")
        )
    }

    /** 규칙 매칭: 가맹점명 → 원문 순서로 검사. priority 높은 규칙(긴 키워드) 우선. */
    private suspend fun classify(merchant: String, rawText: String): Category {
        val rules = ruleDao.getAll()
        rules.firstOrNull { merchant.contains(it.keyword, ignoreCase = true) }
            ?.let { return Category.fromName(it.category) }
        rules.firstOrNull { rawText.contains(it.keyword, ignoreCase = true) }
            ?.let { return Category.fromName(it.category) }
        return Category.OTHER
    }

    suspend fun seedDefaultRulesIfEmpty() {
        if (ruleDao.count() > 0) return
        val defaults = listOf(
            "쿠팡이츠" to Category.FOOD,
            "배달의민족" to Category.FOOD,
            "배민" to Category.FOOD,
            "요기요" to Category.FOOD,
            "쿠팡" to Category.FOOD,
            "이마트" to Category.LIVING,
            "홈플러스" to Category.LIVING,
            "다이소" to Category.LIVING
        )
        defaults.forEachIndexed { i, (keyword, category) ->
            ruleDao.insert(
                RuleEntity(keyword = keyword, category = category.name, priority = defaults.size - i)
            )
        }
    }
}
