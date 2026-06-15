package com.jinsun.kakeibo.data

import android.content.Context
import android.content.SharedPreferences

/** 가벼운 앱 설정 — 식비 예산과 예산 알림 상태. */
class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("kakeibo_settings", Context.MODE_PRIVATE)

    /** 월 식비 예산(원). 0이면 미설정. */
    var foodBudget: Long
        get() = prefs.getLong(KEY_FOOD_BUDGET, 0L)
        set(value) = prefs.edit().putLong(KEY_FOOD_BUDGET, value).apply()

    /** 이번 달에 이미 알린 예산 단계(0/80/100) — 같은 알림 반복 방지. */
    fun notifiedLevel(monthKey: String): Int =
        if (prefs.getString(KEY_NOTIFIED_MONTH, "") == monthKey)
            prefs.getInt(KEY_NOTIFIED_LEVEL, 0) else 0

    fun setNotifiedLevel(monthKey: String, level: Int) {
        prefs.edit()
            .putString(KEY_NOTIFIED_MONTH, monthKey)
            .putInt(KEY_NOTIFIED_LEVEL, level)
            .apply()
    }

    /**
     * 마지막으로 처리한 수신 MMS의 date(초 단위). MMS는 SMS_RECEIVED로 오지 않아
     * content://mms를 스캔해 수집하는데, 이미 본 것을 다시 읽지 않도록 커서로 쓴다.
     */
    var lastMmsDateSec: Long
        get() = prefs.getLong(KEY_LAST_MMS_DATE, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_MMS_DATE, value).apply()

    companion object {
        private const val KEY_FOOD_BUDGET = "food_budget"
        private const val KEY_NOTIFIED_MONTH = "budget_notified_month"
        private const val KEY_NOTIFIED_LEVEL = "budget_notified_level"
        private const val KEY_LAST_MMS_DATE = "last_mms_date_sec"
    }
}
