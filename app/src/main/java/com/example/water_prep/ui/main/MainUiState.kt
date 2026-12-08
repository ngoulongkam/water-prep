package com.example.water_prep.ui.main

import com.example.water_prep.domain.model.Reminder
import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.domain.model.WaterPrepResult

/** Everything the main screen renders. Immutable; the ViewModel replaces it on every change. */
data class MainUiState(
    val width: String = "",
    val length: String = "",
    val height: String = "",
    val result: WaterPrepResult? = null,
    /** The dimensions [result] was calculated from. */
    val calculatedFor: TankDimensions? = null,
    val error: String? = null,
    val reminderMessage: String? = null,
    val reminders: List<Reminder> = emptyList(),
) {
    /** The dimensions currently typed in, or null if they aren't all valid numbers. */
    val enteredDimensions: TankDimensions?
        get() {
            val w = width.toIntOrNull()
            val l = length.toIntOrNull()
            val h = height.toIntOrNull()
            return if (w == null || l == null || h == null) null else TankDimensions(w, l, h)
        }

    /** True only while the fields still match the displayed result. */
    val resultIsCurrent: Boolean
        get() = result != null && calculatedFor != null && calculatedFor == enteredDimensions
}
