package com.example.water_prep.data.local

import android.content.SharedPreferences
import com.example.water_prep.domain.model.LastSubmission
import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.domain.model.WaterPrepResult
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** Text format of a saved submission (unchanged from earlier versions, so saved data still loads). */
object SubmissionCodec {
    fun encode(s: LastSubmission): String = listOf(
        s.dimensions.widthCm, s.dimensions.lengthCm, s.dimensions.heightCm,
        s.result.gallons, s.result.litres, s.result.dayOneMl,
        s.result.dayTwoMl, s.result.dayThreeMl, s.result.conditionerMl,
    ).joinToString(",")

    fun decode(text: String?): LastSubmission? {
        val p = text?.split(",") ?: return null
        if (p.size != 9) return null
        return try {
            LastSubmission(
                TankDimensions(p[0].toInt(), p[1].toInt(), p[2].toInt()),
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

@Singleton
class SubmissionStorage @Inject constructor(
    @Named(PREFS_SUBMISSION) private val prefs: SharedPreferences,
) {
    fun save(submission: LastSubmission) {
        prefs.edit().putString(KEY, SubmissionCodec.encode(submission)).apply()
    }

    fun load(): LastSubmission? = SubmissionCodec.decode(prefs.getString(KEY, null))

    private companion object {
        const val KEY = "last"
    }
}

const val PREFS_SUBMISSION = "last_submission"
