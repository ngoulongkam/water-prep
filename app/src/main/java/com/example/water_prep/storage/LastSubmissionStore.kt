package com.example.water_prep.storage

import android.content.Context
import com.example.water_prep.logic.WaterPrepResult

data class LastSubmission(
    val widthCm: Int,
    val lengthCm: Int,
    val heightCm: Int,
    val result: WaterPrepResult,
) {
    fun encode(): String = listOf(
        widthCm, lengthCm, heightCm,
        result.gallons, result.litres, result.dayOneMl,
        result.dayTwoMl, result.dayThreeMl, result.conditionerMl,
    ).joinToString(",")

    companion object {
        fun decode(text: String?): LastSubmission? {
            val p = text?.split(",") ?: return null
            if (p.size != 9) return null
            return try {
                LastSubmission(
                    p[0].toInt(), p[1].toInt(), p[2].toInt(),
                    WaterPrepResult(
                        p[3].toDouble(), p[4].toDouble(), p[5].toDouble(),
                        p[6].toDouble(), p[7].toDouble(), p[8].toDouble(),
                    ),
                )
            } catch (e: NumberFormatException) {
                null
            }
        }
    }
}

/** Persists only the most recent successful submission. */
class LastSubmissionStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("last_submission", Context.MODE_PRIVATE)

    fun save(submission: LastSubmission) {
        prefs.edit().putString(KEY, submission.encode()).apply()
    }

    fun load(): LastSubmission? = LastSubmission.decode(prefs.getString(KEY, null))

    private companion object {
        const val KEY = "last"
    }
}
