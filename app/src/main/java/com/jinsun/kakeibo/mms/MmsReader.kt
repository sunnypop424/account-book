package com.jinsun.kakeibo.mms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.parser.PaymentParser

/**
 * MMS 결제 메시지 수집기.
 *
 * 카드사 "[Web발신]" 승인 알림은 길이·제목(Subject) 때문에 SMS가 아니라 MMS로 온다.
 * MMS는 SMS_RECEIVED 브로드캐스트로 오지 않고, Android 15의 민감 알림 가림 때문에
 * 알림 리스너로도 본문을 못 읽는다. 그래서 문자 DB(content://mms)에서 직접 읽는다.
 *
 * 동작: 지난번에 처리한 시각(lastMmsDateSec) 이후의 수신함 MMS만 읽어,
 * 텍스트 파트를 합쳐 [PaymentParser]로 넘기고 [Graph].repository로 수집한다.
 * 수집은 중복 제거가 보장되므로 (WAP push / 앱 진입 등) 여러 번 호출돼도 안전하다.
 */
object MmsReader {

    private val MMS_URI: Uri = Uri.parse("content://mms")
    private val PART_URI: Uri = Uri.parse("content://mms/part")

    /** content://mms 를 읽으려면 READ_SMS 권한이 필요하다. */
    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

    /** 새 MMS를 스캔해 수집한다. @return 새로 저장된 건수. */
    suspend fun scan(context: Context): Int {
        if (!hasPermission(context)) return 0
        Graph.init(context)

        val resolver = context.contentResolver
        val lastSeen = Graph.settings.lastMmsDateSec
        var maxDate = lastSeen
        var ingested = 0

        // msg_box=1 (수신함), date(초)가 마지막 처리 시각 이후인 것만, 오래된 순으로
        resolver.query(
            MMS_URI,
            arrayOf("_id", "date", "sub"),
            "msg_box = 1 AND date > ?",
            arrayOf(lastSeen.toString()),
            "date ASC"
        )?.use { c ->
            val idIdx = c.getColumnIndexOrThrow("_id")
            val dateIdx = c.getColumnIndexOrThrow("date")
            val subIdx = c.getColumnIndex("sub")
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val dateSec = c.getLong(dateIdx)
                val subject = if (subIdx >= 0) c.getString(subIdx).orEmpty() else ""
                val body = readTextBody(context, id)
                val full = listOf(subject, body).filter { it.isNotBlank() }.joinToString("\n")

                if (full.isNotBlank()) {
                    // MMS date는 초 단위 → 파서/중복키는 millis 사용
                    val parsed = PaymentParser.parse(full, dateSec * 1000)
                    if (parsed != null && Graph.repository.ingest(parsed, full, source = "SMS")) {
                        ingested++
                    }
                }
                if (dateSec > maxDate) maxDate = dateSec
            }
        }

        if (maxDate > lastSeen) Graph.settings.lastMmsDateSec = maxDate
        return ingested
    }

    /** 한 MMS의 text/plain 파트를 모두 모아 본문 텍스트를 만든다. */
    private fun readTextBody(context: Context, mmsId: Long): String {
        val resolver = context.contentResolver
        val sb = StringBuilder()
        resolver.query(
            PART_URI,
            arrayOf("_id", "ct", "text"),
            "mid = ?",
            arrayOf(mmsId.toString()),
            null
        )?.use { p ->
            val partIdIdx = p.getColumnIndexOrThrow("_id")
            val ctIdx = p.getColumnIndexOrThrow("ct")
            val textIdx = p.getColumnIndexOrThrow("text")
            while (p.moveToNext()) {
                if (p.getString(ctIdx) != "text/plain") continue
                val inline = p.getString(textIdx)
                val text = if (!inline.isNullOrEmpty()) inline
                else readPartData(context, p.getLong(partIdIdx))
                if (!text.isNullOrEmpty()) {
                    if (sb.isNotEmpty()) sb.append('\n')
                    sb.append(text)
                }
            }
        }
        return sb.toString()
    }

    /** text 컬럼이 비어있고 본문이 파일로 저장된 경우 파트 스트림에서 직접 읽는다. */
    private fun readPartData(context: Context, partId: Long): String? = runCatching {
        context.contentResolver
            .openInputStream(Uri.withAppendedPath(PART_URI, partId.toString()))
            ?.use { it.readBytes().toString(Charsets.UTF_8) }
    }.getOrNull()
}
