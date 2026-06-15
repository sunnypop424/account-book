package com.jinsun.kakeibo.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jinsun.kakeibo.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    /** dedupKey 충돌 시 무시 → 동일 결제 중복 저장 방지. 무시되면 -1 반환. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tx: TransactionEntity): Long

    @Update
    suspend fun update(tx: TransactionEntity)

    @Delete
    suspend fun delete(tx: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE timestamp >= :from AND timestamp < :until ORDER BY timestamp DESC")
    fun observeBetween(from: Long, until: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :from AND timestamp < :until ORDER BY timestamp ASC")
    suspend fun getBetween(from: Long, until: Long): List<TransactionEntity>

    /** 시간 버킷 경계에 걸친 중복을 잡기 위한 근접 검색. */
    @Query("SELECT * FROM transactions WHERE amount = :amount AND timestamp BETWEEN :from AND :until")
    suspend fun findNearby(amount: Long, from: Long, until: Long): List<TransactionEntity>

    /** 승인취소 매칭: 같은 금액의 최근 거래. */
    @Query("SELECT * FROM transactions WHERE amount = :amount AND canceled = 0 AND timestamp >= :since ORDER BY timestamp DESC")
    suspend fun findCancelCandidates(amount: Long, since: Long): List<TransactionEntity>

    /** 백업용 전체 조회 */
    @Query("SELECT * FROM transactions ORDER BY timestamp ASC")
    suspend fun getAll(): List<TransactionEntity>

    /** 사용처 검색 — 전체 기간 대상 */
    @Query("SELECT * FROM transactions WHERE merchant LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT 300")
    fun searchByMerchant(query: String): Flow<List<TransactionEntity>>

    /** 자주 쓰는 사용처 — 직접 입력 빠른 선택용 (그룹핑은 ViewModel에서) */
    @Query(
        "SELECT merchant, COUNT(*) AS cnt FROM transactions " +
            "GROUP BY merchant ORDER BY cnt DESC LIMIT 50"
    )
    fun observeFrequentMerchants(): Flow<List<MerchantCount>>

    /** 미분류(기타)로 반복 수집된 사용처 — 규칙 만들기 제안용 */
    @Query(
        "SELECT merchant, COUNT(*) AS cnt FROM transactions " +
            "WHERE category = 'OTHER' AND merchant != '(미확인)' " +
            "GROUP BY merchant HAVING cnt >= 2 ORDER BY cnt DESC LIMIT 5"
    )
    fun observeOtherSuggestions(): Flow<List<MerchantCount>>

    /** 규칙 추가 시 기존 미분류 내역에 소급 적용 (기타만 건드림) */
    @Query(
        "UPDATE transactions SET category = :category " +
            "WHERE category = 'OTHER' AND (merchant LIKE '%' || :keyword || '%' OR rawText LIKE '%' || :keyword || '%')"
    )
    suspend fun reclassifyOther(keyword: String, category: String)

    /** 기간 내 합계 (포함·미취소) */
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE included = 1 AND canceled = 0 AND timestamp >= :from AND timestamp < :until"
    )
    suspend fun sumIncluded(from: Long, until: Long): Long

    /** 기간 내 공동 지출 합계 (포함·미취소·공동) — 이 앱의 핵심 지표 */
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE included = 1 AND canceled = 0 AND shared = 1 " +
            "AND timestamp >= :from AND timestamp < :until"
    )
    suspend fun sumSharedIncluded(from: Long, until: Long): Long

    /** 기간 내 공동 카테고리 합계 (포함·미취소·공동) */
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE included = 1 AND canceled = 0 AND shared = 1 AND category = :category " +
            "AND timestamp >= :from AND timestamp < :until"
    )
    suspend fun sumSharedByCategory(category: String, from: Long, until: Long): Long
}

/** observeOtherSuggestions 결과 행 */
data class MerchantCount(
    val merchant: String,
    val cnt: Int
)
