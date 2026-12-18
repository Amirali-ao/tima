package com.tima.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.DailyTaskStats
import com.tima.app.data.db.TaskCounts
import com.tima.app.domain.model.DateRange
import com.tima.app.domain.model.ProductivityMath
import com.tima.app.domain.model.ProductivityPeriod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class ProductivityUiState(
    val period: ProductivityPeriod,
    val selectedDate: LocalDate,
    val range: DateRange,
    val counts: TaskCounts,
    val history: List<DailyTaskStats>,
) {
    val progress: Float get() = ProductivityMath.progress(counts.completed, counts.total)
}

class ProductivityViewModel(
    private val app: TimaApp,
) : ViewModel() {
    private val period = MutableStateFlow(ProductivityPeriod.WEEK)
    private val selectedDate = MutableStateFlow(LocalDate.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProductivityUiState> = combine(period, selectedDate) { p, date ->
        val range = ProductivityMath.range(date, p)
        Triple(p, date, range)
    }.flatMapLatest { (p, date, range) ->
        val historyStart = if (p == ProductivityPeriod.MONTH) range.start else date.minusDays(13)
        combine(
            app.productivityRepository.observeCounts(range.start, range.end),
            app.productivityRepository.observeDailyStats(historyStart, date),
        ) { counts, daily ->
            ProductivityUiState(
                period = p,
                selectedDate = date,
                range = range,
                counts = counts,
                history = ProductivityMath.fillHistory(daily, historyStart, date),
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        run {
            val date = LocalDate.now()
            val range = ProductivityMath.range(date, ProductivityPeriod.WEEK)
            ProductivityUiState(ProductivityPeriod.WEEK, date, range, TaskCounts(0, 0, 0), emptyList())
        },
    )

    fun setPeriod(value: ProductivityPeriod) { period.value = value }

    fun shiftDate(amount: Long) {
        selectedDate.value = when (period.value) {
            ProductivityPeriod.DAY -> selectedDate.value.plusDays(amount)
            ProductivityPeriod.WEEK -> selectedDate.value.plusWeeks(amount)
            ProductivityPeriod.MONTH -> selectedDate.value.plusMonths(amount)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                ProductivityViewModel(app)
            }
        }
    }
}
