package com.guruapp.os

import com.guruapp.os.data.local.entities.WorkoutLogEntity
import com.guruapp.os.data.repository.GuruRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class GuruAppUnitTests {

    @Test
    fun bmiCalculationAndCategoryAreAccurate() {
        val bmi = GuruRepository.calculateBmi(weightKg = 70.0, heightCm = 175.0)
        assertEquals(22.86, bmi, 0.02)
        assertEquals("Healthy", GuruRepository.bmiCategory(bmi))
        assertEquals("Underweight", GuruRepository.bmiCategory(17.5))
        assertEquals("Overweight", GuruRepository.bmiCategory(27.0))
        assertEquals("Obese", GuruRepository.bmiCategory(32.0))
    }

    @Test
    fun challengeDayAutoProgressionClampsTo1Through100() {
        assertEquals(1, GuruRepository.currentChallengeDay(startEpochDay = 20_000, todayEpochDay = 20_000))
        assertEquals(24, GuruRepository.currentChallengeDay(startEpochDay = 20_000, todayEpochDay = 20_023))
        assertEquals(100, GuruRepository.currentChallengeDay(startEpochDay = 20_000, todayEpochDay = 20_250))
        assertEquals(1, GuruRepository.currentChallengeDay(startEpochDay = 20_050, todayEpochDay = 20_000))
    }

    @Test
    fun workoutStreakCountsConsecutiveDays() {
        val today = 20_100L
        val logs = listOf(
            WorkoutLogEntity(title = "Run", dateEpochDay = today),
            WorkoutLogEntity(title = "Lift", dateEpochDay = today - 1),
            WorkoutLogEntity(title = "HIIT", dateEpochDay = today - 2),
            WorkoutLogEntity(title = "Old", dateEpochDay = today - 5)
        )
        assertEquals(3, GuruRepository.calculateWorkoutStreak(logs, todayEpochDay = today))
    }

    @Test
    fun inrFormattingHandlesLakhsAndCrores() {
        assertEquals("₹24.50L", GuruRepository.formatInr(2_450_000.0))
        assertEquals("₹1.25Cr", GuruRepository.formatInr(12_500_000.0))
        assertEquals("₹15.0K", GuruRepository.formatInr(15_000.0))
        assertEquals("₹750", GuruRepository.formatInr(750.0))
    }
}
