package com.example.water_prep.ui

import com.example.water_prep.domain.WaterPrepCalculator
import com.example.water_prep.domain.model.LastSubmission
import com.example.water_prep.domain.model.Reminder
import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.domain.model.WaterPrepResult
import com.example.water_prep.domain.repository.ReminderRepository
import com.example.water_prep.domain.repository.SubmissionRepository
import com.example.water_prep.ui.main.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSubmissionRepository(var last: LastSubmission? = null) : SubmissionRepository {
    val saved = mutableListOf<LastSubmission>()
    override suspend fun getLast() = last
    override suspend fun save(submission: LastSubmission) { saved += submission }
}

private class FakeReminderRepository : ReminderRepository {
    val state = MutableStateFlow<List<Reminder>>(emptyList())
    override val reminders: Flow<List<Reminder>> = state
    val scheduled = mutableListOf<WaterPrepResult>()
    var clearCount = 0
    var pruneCount = 0

    override suspend fun scheduleDayTwoAndThree(result: WaterPrepResult) {
        scheduled += result
        state.value = listOf(Reminder("reminder_day2", "Day 2", 1L, result.dayTwoMl))
    }
    override suspend fun clearAll() { clearCount++; state.value = emptyList() }
    override suspend fun pruneExpired() { pruneCount++ }
    override suspend fun markFired(id: String) {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val submissions = FakeSubmissionRepository()
    private val reminders = FakeReminderRepository()
    private val calculator = WaterPrepCalculator()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = MainViewModel(calculator, submissions, reminders)

    private fun MainViewModel.enter(w: String, l: String, h: String) {
        onWidthChange(w); onLengthChange(l); onHeightChange(h)
    }

    @Test
    fun loadsLastSubmissionOnStart() {
        val dims = TankDimensions(33, 48, 8)
        submissions.last = LastSubmission(dims, calculator.calculate(dims))
        val state = viewModel().uiState.value
        assertEquals("33", state.width)
        assertEquals("48", state.length)
        assertEquals("8", state.height)
        assertNotNull(state.result)
        assertTrue(state.resultIsCurrent)
        assertEquals(1, reminders.pruneCount)
    }

    @Test
    fun invalidInputSetsErrorAndDoesNotSave() {
        val vm = viewModel()
        vm.enter("33", "", "8")
        vm.calculate()
        assertNotNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.result)
        assertTrue(submissions.saved.isEmpty())
    }

    @Test
    fun zeroInputIsRejected() {
        val vm = viewModel()
        vm.enter("33", "0", "8")
        vm.calculate()
        assertNotNull(vm.uiState.value.error)
        assertTrue(submissions.saved.isEmpty())
    }

    @Test
    fun validInputCalculatesAndSaves() {
        val vm = viewModel()
        vm.enter("100", "50", "40")
        vm.calculate()
        val state = vm.uiState.value
        assertNull(state.error)
        assertEquals(239.85, state.result!!.litres, 0.005)
        assertTrue(state.resultIsCurrent)
        assertEquals(1, submissions.saved.size)
        assertEquals(TankDimensions(100, 50, 40), submissions.saved[0].dimensions)
    }

    @Test
    fun nonDigitInputIsFilteredOut() {
        val vm = viewModel()
        vm.onWidthChange("3a3.")
        assertEquals("33", vm.uiState.value.width)
    }

    @Test
    fun editingAFieldMakesResultStaleAndBlocksScheduling() {
        val vm = viewModel()
        vm.enter("33", "48", "8")
        vm.calculate()
        vm.onWidthChange("50")
        assertFalse(vm.uiState.value.resultIsCurrent)
        vm.scheduleReminders()
        assertTrue(reminders.scheduled.isEmpty())
    }

    @Test
    fun schedulingUsesCurrentResultAndClearsMessage() {
        val vm = viewModel()
        vm.enter("33", "48", "8")
        vm.calculate()
        vm.onNotificationPermissionDenied()
        vm.scheduleReminders()
        assertEquals(1, reminders.scheduled.size)
        assertNull(vm.uiState.value.reminderMessage)
        assertEquals(1, vm.uiState.value.reminders.size)
    }

    @Test
    fun permissionDeniedShowsMessageAndSchedulesNothing() {
        val vm = viewModel()
        vm.enter("33", "48", "8")
        vm.calculate()
        vm.onNotificationPermissionDenied()
        assertNotNull(vm.uiState.value.reminderMessage)
        assertTrue(reminders.scheduled.isEmpty())
    }

    @Test
    fun clearRemindersDelegatesToRepository() {
        val vm = viewModel()
        vm.enter("33", "48", "8")
        vm.calculate()
        vm.scheduleReminders()
        vm.clearReminders()
        assertEquals(1, reminders.clearCount)
        assertTrue(vm.uiState.value.reminders.isEmpty())
    }
}
