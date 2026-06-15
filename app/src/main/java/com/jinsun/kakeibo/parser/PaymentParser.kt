package com.jinsun.kakeibo.parser

/** 파싱 결과. 결제 메시지가 아니면 null을 반환한다. */
data class ParsedPayment(
    val amount: Long,
    val merchant: String,
    val isCancel: Boolean,
    val timestamp: Long
)

/**
 * 카드사 문자 / 카카오톡 알림톡 / 페이 앱 푸시의 결제 메시지를 파싱한다.
 *
 * 형식이 카드사마다 달라서 완벽한 파싱 대신 다음 전략을 쓴다:
 *  1. 결제 메시지인지 판별 (승인/결제/출금 키워드 + 금액 존재, 광고 제외)
 *  2. 금액 추출
 *  3. 가맹점명은 휴리스틱으로 추출하고, 실패하면 "(미확인)"으로 두어 사용자가 수정
 *  4. 분류 규칙은 가맹점명뿐 아니라 원문 전체에 대해 매칭하므로
 *     가맹점 추출이 실패해도 자동 분류는 동작한다.
 */
object PaymentParser {

    private val AMOUNT = Regex("""([0-9][0-9,]{2,})\s*원""")
    private val PAY_KEYWORDS = listOf("승인", "결제", "출금", "사용")
    private val CANCEL_KEYWORDS = listOf("승인취소", "결제취소", "취소", "환불")
    private val AD_MARKERS = listOf("(광고)", "[광고]", "무료수신거부", "수신거부")
    // 결제 메시지처럼 보이지만 지출이 아닌 것들
    private val NOT_EXPENSE = listOf("입금", "급여", "이자", "캐시백 지급", "포인트 적립")

    // "06/12 13:45 쿠팡" 또는 "06/12 13:45:22 쿠팡" 형태에서 가맹점 추출
    private val AFTER_DATETIME = Regex("""\d{1,2}/\d{1,2}\s+\d{1,2}:\d{2}(?::\d{2})?\s+(.+)""")
    // 가맹점명 뒤에 따라붙는 군더더기 제거
    private val TRAILERS = Regex("""(누적|잔액|총\s?누적|사용액|한도).*$""")

    fun parse(text: String, receivedAt: Long = System.currentTimeMillis()): ParsedPayment? {
        val body = text.trim()
        if (body.isEmpty()) return null
        if (AD_MARKERS.any { body.contains(it) }) return null

        val amountMatch = AMOUNT.find(body) ?: return null
        val amount = amountMatch.groupValues[1].replace(",", "").toLongOrNull() ?: return null
        if (amount <= 0) return null

        val isCancel = CANCEL_KEYWORDS.any { body.contains(it) }
        val isPayment = PAY_KEYWORDS.any { body.contains(it) }
        if (!isPayment && !isCancel) return null
        if (!isCancel && NOT_EXPENSE.any { body.contains(it) }) return null

        return ParsedPayment(
            amount = amount,
            merchant = extractMerchant(body),
            isCancel = isCancel,
            timestamp = receivedAt
        )
    }

    private fun extractMerchant(body: String): String {
        // 1순위: "MM/DD HH:mm 가맹점" 패턴 (카드사 문자의 표준 형태)
        for (line in body.lines()) {
            val m = AFTER_DATETIME.find(line) ?: continue
            val candidate = clean(m.groupValues[1])
            if (candidate.isNotBlank()) return candidate
        }
        // 2순위: 금액 바로 다음 줄이 가맹점인 형태 (일부 알림톡)
        val lines = body.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val amountLineIdx = lines.indexOfFirst { AMOUNT.containsMatchIn(it) }
        if (amountLineIdx >= 0 && amountLineIdx + 1 < lines.size) {
            val next = lines[amountLineIdx + 1]
            if (!next.contains("원") && looksLikeMerchant(next)) return clean(next)
        }
        // 3순위: 금액 앞 토큰이 가맹점인 형태 ("쿠팡 12,340원 결제 완료")
        val beforeAmount = AMOUNT.find(body)?.let { body.substring(0, it.range.first).trim() }
        if (!beforeAmount.isNullOrBlank()) {
            val token = beforeAmount.lines().last().trim()
                .substringAfterLast("님")
                .trim(' ', ',', ':', '-')
            if (looksLikeMerchant(token)) return clean(token)
        }
        return "(미확인)"
    }

    private fun clean(s: String): String =
        TRAILERS.replace(s, "")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', ',', '-', '(', ')')

    private fun looksLikeMerchant(s: String): Boolean {
        if (s.isBlank() || s.length > 30) return false
        val noise = listOf("승인", "결제", "취소", "일시불", "할부", "체크", "신용", "카드", "Web발신", "국외")
        return noise.none { s == it } && !s.matches(Regex("""[\d/,:.\s]+"""))
    }

    /** 중복 판정용 가맹점명 정규화: 공백/특수문자 제거 후 소문자화 */
    fun normalizeMerchant(merchant: String): String =
        merchant.lowercase().replace(Regex("""[^가-힣a-z0-9]"""), "")

    /**
     * 중복 제거 키. 같은 결제가 문자/카톡/푸시로 동시에 와도 같은 키가 되도록
     * (금액 + 정규화 가맹점 + 5분 버킷)을 사용한다.
     * 채널마다 가맹점 표기가 다른 경우는 Repository의 근접 검색이 한 번 더 거른다.
     */
    fun dedupKey(amount: Long, merchant: String, timestamp: Long): String {
        val bucket = timestamp / (5 * 60 * 1000)
        return "${amount}_${normalizeMerchant(merchant)}_$bucket"
    }
}
