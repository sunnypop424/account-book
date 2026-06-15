package com.jinsun.kakeibo.data

/**
 * 통계 표시용 사용처 그룹핑.
 * 수기 입력은 "쿠팡이츠 햄버거, 치킨"처럼 사용처+품목이 한 필드에 들어오므로,
 * 분류 규칙 키워드가 포함되어 있으면 그 키워드를 그룹명으로 쓴다.
 * 데이터는 건드리지 않는다 — 내역·리포트에는 원문(품목 포함)이 그대로 보인다.
 */
object MerchantGrouping {

    /** 편의점 브랜드 — 규칙 키워드보다 먼저 검사 (이마트24가 "이마트"로 묶이지 않게) */
    private val CONVENIENCE_BRANDS = listOf("GS25", "세븐일레븐", "이마트24", "미니스톱")

    /**
     * "CU"는 두 글자 영문이라 CUCKOO·Cucina 같은 상호에 오탐된다 —
     * 앞뒤가 영문자가 아닐 때만 매칭 ("CU율전점" O, "CUCKOO" X).
     */
    private val CU_PATTERN = Regex("(?<![A-Za-z])CU(?![A-Za-z])", RegexOption.IGNORE_CASE)

    const val CONVENIENCE_GROUP = "편의점"

    /** 키워드 순서와 무관하게 긴 키워드가 먼저 매칭되도록 내부에서 방어 정렬한다. */
    fun canonical(merchant: String, keywords: List<String>): String {
        if (CONVENIENCE_BRANDS.any { merchant.contains(it, ignoreCase = true) } ||
            CU_PATTERN.containsMatchIn(merchant)
        ) {
            return CONVENIENCE_GROUP
        }
        return keywords
            .sortedByDescending { it.length }
            .firstOrNull { merchant.contains(it, ignoreCase = true) }
            ?: merchant
    }
}
