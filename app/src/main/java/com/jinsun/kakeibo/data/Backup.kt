package com.jinsun.kakeibo.data

import com.jinsun.kakeibo.data.model.RuleEntity
import com.jinsun.kakeibo.data.model.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * 백업/복원 — 전체 내역과 규칙을 JSON으로.
 * 복원은 병합 방식: 내역은 dedupKey 기준으로 중복을 건너뛰고,
 * 규칙은 같은 키워드가 이미 있으면 건너뛴다.
 */
object Backup {

    data class ImportResult(val txAdded: Int, val txSkipped: Int, val rulesAdded: Int)

    fun toJson(transactions: List<TransactionEntity>, rules: List<RuleEntity>): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("app", "kakeibo")
        root.put("transactions", JSONArray().apply {
            transactions.forEach { tx ->
                put(JSONObject().apply {
                    put("timestamp", tx.timestamp)
                    put("amount", tx.amount)
                    put("merchant", tx.merchant)
                    put("rawText", tx.rawText)
                    put("source", tx.source)
                    put("category", tx.category)
                    put("included", tx.included)
                    put("canceled", tx.canceled)
                    put("shared", tx.shared)
                    put("payer", tx.payer)
                    put("memo", tx.memo)
                    put("dedupKey", tx.dedupKey)
                })
            }
        })
        root.put("rules", JSONArray().apply {
            rules.forEach { rule ->
                put(JSONObject().apply {
                    put("keyword", rule.keyword)
                    put("category", rule.category)
                    put("priority", rule.priority)
                })
            }
        })
        return root.toString(2)
    }

    fun parseTransactions(json: String): List<TransactionEntity> {
        val arr = JSONObject(json).optJSONArray("transactions") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            TransactionEntity(
                timestamp = o.optLong("timestamp"),
                amount = o.optLong("amount"),
                merchant = o.optString("merchant"),
                rawText = o.optString("rawText"),
                source = o.optString("source", "MANUAL"),
                category = o.optString("category", "OTHER"),
                included = o.optBoolean("included", true),
                canceled = o.optBoolean("canceled", false),
                shared = o.optBoolean("shared", true),
                payer = o.optString("payer", TransactionEntity.PAYER_ME),
                memo = o.optString("memo", ""),
                dedupKey = o.optString("dedupKey", "import_${o.optLong("timestamp")}_${o.optLong("amount")}")
            )
        }
    }

    fun parseRules(json: String): List<RuleEntity> {
        val arr = JSONObject(json).optJSONArray("rules") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val keyword = o.optString("keyword")
            if (keyword.isBlank()) return@mapNotNull null
            RuleEntity(
                keyword = keyword,
                category = o.optString("category", "OTHER"),
                priority = o.optInt("priority", 0)
            )
        }
    }
}
