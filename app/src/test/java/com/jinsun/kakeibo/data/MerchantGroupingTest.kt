package com.jinsun.kakeibo.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MerchantGroupingTest {

    // RuleDao 정렬과 동일: 우선순위·길이 내림차순 (쿠팡이츠 > 쿠팡)
    private val keywords = listOf("쿠팡이츠", "배달의민족", "배민", "요기요", "쿠팡", "이마트")

    @Test
    fun `품목이 붙은 수기 입력을 키워드로 그룹핑`() {
        assertEquals("쿠팡이츠", MerchantGrouping.canonical("쿠팡이츠 햄버거", keywords))
        assertEquals("쿠팡이츠", MerchantGrouping.canonical("쿠팡이츠 치킨", keywords))
        assertEquals("쿠팡", MerchantGrouping.canonical("쿠팡 토마토, 김, 물, 발매트", keywords))
    }

    @Test
    fun `긴 키워드가 우선 - 쿠팡이츠-쿠팡은 쿠팡이츠로`() {
        assertEquals("쿠팡이츠", MerchantGrouping.canonical("쿠팡이츠-쿠팡", keywords))
    }

    @Test
    fun `규칙에 없는 사용처는 그대로`() {
        assertEquals("성대곱창", MerchantGrouping.canonical("성대곱창", keywords))
        assertEquals("더벤티 수원율전점", MerchantGrouping.canonical("더벤티 수원율전점", keywords))
    }

    @Test
    fun `편의점 브랜드는 편의점으로 묶임 - 이마트24는 이마트가 아니라 편의점`() {
        assertEquals("편의점", MerchantGrouping.canonical("GS25 율전성대점", keywords))
        assertEquals("편의점", MerchantGrouping.canonical("CU 성대점", keywords))
        assertEquals("편의점", MerchantGrouping.canonical("세븐일레븐 율전점", keywords))
        assertEquals("편의점", MerchantGrouping.canonical("이마트24 원앙부부율전점", keywords))
        // 일반 이마트는 여전히 이마트 그룹
        assertEquals("이마트", MerchantGrouping.canonical("이마트에브리데이 성대점", keywords))
    }

    @Test
    fun `대소문자 무시`() {
        assertEquals("쿠팡", MerchantGrouping.canonical("쿠팡 USB충전기", listOf("쿠팡")))
    }

    @Test
    fun `CU는 단어 경계로만 매칭 - CUCKOO는 편의점이 아님`() {
        assertEquals("편의점", MerchantGrouping.canonical("CU율전점", keywords))
        assertEquals("편의점", MerchantGrouping.canonical("cu 성대점", keywords))
        assertEquals("CUCKOO 서비스센터", MerchantGrouping.canonical("CUCKOO 서비스센터", keywords))
        assertEquals("Cucina 레스토랑", MerchantGrouping.canonical("Cucina 레스토랑", keywords))
    }

    @Test
    fun `키워드 순서가 뒤집혀도 긴 키워드 우선`() {
        // 우선순위 탓에 짧은 키워드가 앞에 와도 그룹핑은 길이 우선
        assertEquals(
            "쿠팡이츠",
            MerchantGrouping.canonical("쿠팡이츠 치킨", listOf("쿠팡", "쿠팡이츠"))
        )
    }
}
