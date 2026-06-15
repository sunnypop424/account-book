package com.jinsun.kakeibo.data

import com.jinsun.kakeibo.data.model.Category
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class SharedGuessTest {

    private val seoul = ZoneId.of("Asia/Seoul")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, seoul).toInstant().toEpochMilli()

    @Test
    fun `평일 점심 식비는 개인(회사 점심)으로 추측`() {
        // 2026-06-08 = 월요일
        val ts = at(2026, 6, 8, 12, 30)
        assertFalse(SharedGuess.guess(Category.FOOD, "김밥천국", "승인 김밥천국", ts, seoul))
    }

    @Test
    fun `평일 저녁 식비는 공동으로 추측`() {
        val ts = at(2026, 6, 8, 19, 0)
        assertTrue(SharedGuess.guess(Category.FOOD, "삼겹살집", "승인 삼겹살집", ts, seoul))
    }

    @Test
    fun `주말 점심 식비는 공동으로 추측`() {
        // 2026-06-13 = 토요일
        val ts = at(2026, 6, 13, 12, 30)
        assertTrue(SharedGuess.guess(Category.FOOD, "파스타집", "승인 파스타집", ts, seoul))
    }

    @Test
    fun `배달앱은 평일 점심이어도 공동(집 배달)으로 추측`() {
        val ts = at(2026, 6, 8, 12, 30)
        assertTrue(SharedGuess.guess(Category.FOOD, "쿠팡이츠", "승인 쿠팡이츠", ts, seoul))
    }

    @Test
    fun `생활비는 공동, 기타는 개인이 기본`() {
        val ts = at(2026, 6, 8, 12, 30)
        assertTrue(SharedGuess.guess(Category.LIVING, "다이소", "승인 다이소", ts, seoul))
        assertFalse(SharedGuess.guess(Category.OTHER, "올리브영", "승인 올리브영", ts, seoul))
    }
}
