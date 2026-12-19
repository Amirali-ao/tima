package com.tima.app.domain.priority
import com.tima.app.domain.model.Priority
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
class SmartPriorityEngineTest {
 private val today = LocalDate.of(2026, 12, 19)
 @Test fun overdue() { val r = SmartPriorityEngine.recommend(PriorityInput("Task", date=today.minusDays(1)), today); assertTrue(r.priority == Priority.HIGH || r.priority == Priority.CRITICAL) }
 @Test fun approachingDeadlineOutranksDistant() { val a=SmartPriorityEngine.recommend(PriorityInput("Submit",date=today.plusDays(1)),today); val b=SmartPriorityEngine.recommend(PriorityInput("Read",date=today.plusDays(20)),today); assertTrue(a.score>b.score) }
 @Test fun noDeadlineContextIsLow() { assertEquals(Priority.LOW,SmartPriorityEngine.recommend(PriorityInput("Routine",date=today.plusDays(30)),today).priority) }
 @Test fun manualPriorityInfluencesScore() { assertTrue(SmartPriorityEngine.recommend(PriorityInput("Task",date=today.plusDays(30),currentPriority=Priority.CRITICAL),today).score>0) }
 @Test fun completedExcluded() { assertEquals(0,SmartPriorityEngine.recommend(PriorityInput("Done",date=today.minusDays(2),isCompleted=true),today).score) }
 @Test fun incompleteInformationSafe() { assertEquals(Priority.MEDIUM,SmartPriorityEngine.recommend(PriorityInput("",date=today),today).priority) }
 @Test fun tiesUseStableIdOrder() { val r=SmartPriorityEngine.recommend(PriorityInput("Task",date=today),today); assertEquals(listOf(2L,4L,9L),SmartPriorityEngine.rankUnscheduled(listOf(9L to r,2L to r,4L to r))) }
 @Test fun timeConstraintRaisesScore() { val a=SmartPriorityEngine.recommend(PriorityInput("Task",date=today.plusDays(5)),today); val b=SmartPriorityEngine.recommend(PriorityInput("Task",date=today.plusDays(5),startMinute=600,endMinute=660),today); assertTrue(b.score>a.score) }
}