package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MeowCareAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class BehaviorAnalysisResult(
    val statusLevel: String,
    val summary: String,
    val possibleCause: String,
    val consequence: String,
    val recommendations: List<String>
)

class MeowCareAiService {

    private val behaviorSchema = Schema.obj(
        properties = mapOf(
            "statusLevel" to Schema.enumeration(
                values = listOf("ปกติ", "ควรสังเกต", "ควรพบสัตวแพทย์"),
                description = "ระดับความเร่งด่วนของอาการแมว"
            ),
            "summary" to Schema.string(description = "สรุปลักษณะอาการโดยรวมแบบกระชับเข้าใจง่ายเป็นภาษาไทย"),
            "possibleCause" to Schema.string(description = "สาเหตุที่เป็นไปได้จากพฤติกรรมที่ระบุ"),
            "consequence" to Schema.string(description = "ผลสืบเนื่องที่อาจเกิดขึ้นหากปล่อยไว้หรือไม่ดูแล"),
            "recommendations" to Schema.array(
                items = Schema.string(),
                description = "คำแนะนำการดูแลเบื้องต้น 2-4 ข้อ และสัญญาณที่ควรพาพบสัตวแพทย์"
            )
        )
    )

    private val behaviorSystemInstruction = content {
        text(
            """
            คุณคือผู้เชี่ยวชาญด้านการสังเกตพฤติกรรมและสุขภาพแมวเบื้องต้น
            วิเคราะห์ข้อมูลพฤติกรรมที่เจ้าของสังเกตได้ (การกินอาหาร การดื่มน้ำ ความสดใส/การเล่น การนอน และรายละเอียดเพิ่มเติม)
            ตอบเป็นภาษาไทยที่สุภาพ อ่อนโยน ชัดเจน และอิงหลักสัตวแพทย์เบื้องต้น
            ห้ามวินิจฉัยฟันธงแทนสัตวแพทย์ หากอาการดูรุนแรง (เช่น ไม่กินไม่ดื่มเกิน 24 ชั่วโมง ซึมมาก หายใจลำบาก อาเจียน/ท้องเสียถี่) ให้ระบุ statusLevel เป็น "ควรพบสัตวแพทย์"
            """.trimIndent()
        )
    }

    private fun behaviorConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = behaviorSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBehaviorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = behaviorConfig(ThinkingLevel.LOW),
            systemInstruction = behaviorSystemInstruction
        )
    }

    private val fallbackBehaviorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = behaviorConfig(ThinkingLevel.MINIMAL),
            systemInstruction = behaviorSystemInstruction
        )
    }

    private val qaSystemInstruction = content {
        text(
            """
            คุณคือผู้ช่วยตอบคำถามสุขภาพแมวของแอป MeowCare
            ตอบคำถามเป็นภาษาไทยที่เข้าใจง่าย อบอุ่น เป็นระเบียบ (ใช้หัวข้อย่อยสั้นๆ ได้) และอ้างอิงหลักการดูแลแมวที่เป็นมาตรฐาน
            ให้คำแนะนำเบื้องต้นอย่างปลอดภัย ไม่สั่งยาอันตรายหรือโดสยาแทนสัตวแพทย์ และเตือนให้พาพบสัตวแพทย์เมื่อมีอาการฉุกเฉิน
            ตอบกระชับ ชัดเจน อ่านสบายบนหน้าจอมือถือ
            """.trimIndent()
        )
    }

    private fun qaConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQaModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = qaConfig(ThinkingLevel.LOW),
            systemInstruction = qaSystemInstruction
        )
    }

    private val fallbackQaModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = qaConfig(ThinkingLevel.MINIMAL),
            systemInstruction = qaSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeBehavior(
        catInfo: String,
        eatingStatus: String,
        drinkingStatus: String,
        playfulness: String,
        sleepStatus: String,
        notes: String
    ): BehaviorAnalysisResult {
        val prompt = buildString {
            appendLine("ข้อมูลแมว: $catInfo")
            appendLine("การกินอาหาร: $eatingStatus")
            appendLine("การดื่มน้ำ: $drinkingStatus")
            appendLine("ความสดใส/การเล่น: $playfulness")
            appendLine("การนอนพักผ่อน: $sleepStatus")
            if (notes.isNotBlank()) {
                appendLine("รายละเอียดเพิ่มเติมจากเจ้าของ: $notes")
            }
            appendLine("ช่วยสรุปลักษณะอาการว่าเป็นผลสืบเนื่องหรือสาเหตุจากอะไร และแนะนำการดูแลต่อไป")
        }

        val jsonString = runWithFallback(
            primary = primaryBehaviorModel,
            fallback = fallbackBehaviorModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI ไม่ได้ส่งผลการวิเคราะห์กลับมา กรุณาลองใหม่อีกครั้ง")
        }

        val json = JSONObject(jsonString)
        val recArray = json.optJSONArray("recommendations")
        val recommendations = buildList {
            if (recArray != null) {
                for (i in 0 until recArray.length()) {
                    add(recArray.getString(i))
                }
            }
        }

        return BehaviorAnalysisResult(
            statusLevel = json.optString("statusLevel", "ควรสังเกต"),
            summary = json.optString("summary", ""),
            possibleCause = json.optString("possibleCause", ""),
            consequence = json.optString("consequence", ""),
            recommendations = recommendations
        )
    }

    suspend fun sendQaMessageStream(
        history: List<QaMessage>,
        userMessage: String,
        catContext: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            content(role = msg.role) { text(msg.text) }
        }
        val contextualMessage = if (catContext.isNotBlank()) {
            "[บริบทแมวของฉัน: $catContext]\nคำถาม: $userMessage"
        } else {
            userMessage
        }

        return runWithFallback(
            primary = primaryQaModel,
            fallback = fallbackQaModel
        ) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
