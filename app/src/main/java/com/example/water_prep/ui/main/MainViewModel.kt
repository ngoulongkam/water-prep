package com.example.water_prep.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.water_prep.domain.WaterPrepCalculator
import com.example.water_prep.domain.model.LastSubmission
import com.example.water_prep.domain.repository.ReminderRepository
import com.example.water_prep.domain.repository.SubmissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val calculator: WaterPrepCalculator,
    private val submissions: SubmissionRepository,
    private val reminderRepository: ReminderRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reminderRepository.reminders.collect { list ->
                _uiState.update { it.copy(reminders = list) }
            }
        }
        viewModelScope.launch {
            reminderRepository.pruneExpired()
            submissions.getLast()?.let { last ->
                _uiState.update {
                    it.copy(
                        width = last.dimensions.widthCm.toString(),
                        length = last.dimensions.lengthCm.toString(),
                        height = last.dimensions.heightCm.toString(),
                        result = last.result,
                        calculatedFor = last.dimensions,
                    )
                }
            }
        }
    }

    fun onWidthChange(value: String) = _uiState.update { it.copy(width = value.filter(Char::isDigit)) }
    fun onLengthChange(value: String) = _uiState.update { it.copy(length = value.filter(Char::isDigit)) }
    fun onHeightChange(value: String) = _uiState.update { it.copy(height = value.filter(Char::isDigit)) }

    fun calculate() {
        val dimensions = _uiState.value.enteredDimensions
        if (dimensions == null || dimensions.widthCm <= 0 || dimensions.lengthCm <= 0 || dimensions.heightCm <= 0) {
            _uiState.update {
                it.copy(error = "Enter width, length and height as whole numbers above 0.")
            }
            return
        }
        val result = calculator.calculate(dimensions)
        _uiState.update { it.copy(error = null, result = result, calculatedFor = dimensions) }
        viewModelScope.launch { submissions.save(LastSubmission(dimensions, result)) }
    }

    fun scheduleReminders() {
        val state = _uiState.value
        val result = state.result
        if (!state.resultIsCurrent || result == null) return
        viewModelScope.launch {
            reminderRepository.scheduleDayTwoAndThree(result)
            _uiState.update { it.copy(reminderMessage = null) }
        }
    }

    fun onNotificationPermissionDenied() {
        _uiState.update {
            it.copy(
                reminderMessage = "Notifications are blocked, so no reminders were set. " +
                    "Allow notifications for Water Prep in Android settings, then try again.",
            )
        }
    }

    fun clearReminders() {
        viewModelScope.launch { reminderRepository.clearAll() }
    }
}
