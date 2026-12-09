package com.guruapp.os.data.backup

import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.guruapp.os.data.local.GuruDatabase
import com.guruapp.os.data.local.entities.BodyMetricEntity
import com.guruapp.os.data.local.entities.ChallengeDayEntity
import com.guruapp.os.data.local.entities.ChallengeTaskEntity
import com.guruapp.os.data.local.entities.DailyFitnessSummaryEntity
import com.guruapp.os.data.local.entities.DailyTaskEntity
import com.guruapp.os.data.local.entities.FarmActivityEntity
import com.guruapp.os.data.local.entities.FarmFieldEntity
import com.guruapp.os.data.local.entities.SolarInventoryEntity
import com.guruapp.os.data.local.entities.SolarLeadEntity
import com.guruapp.os.data.local.entities.SolarProjectEntity
import com.guruapp.os.data.local.entities.SolarQuotationEntity
import com.guruapp.os.data.local.entities.SolarTransactionEntity
import com.guruapp.os.data.local.entities.WorkoutLogEntity
import com.guruapp.os.data.local.entities.YouTubeContentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class GuruBackupPayload(
    val version: Int = 2,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val challengeDays: List<ChallengeDayEntity> = emptyList(),
    val challengeTasks: List<ChallengeTaskEntity> = emptyList(),
    val solarLeads: List<SolarLeadEntity> = emptyList(),
    val solarProjects: List<SolarProjectEntity> = emptyList(),
    val solarQuotations: List<SolarQuotationEntity> = emptyList(),
    val solarTransactions: List<SolarTransactionEntity> = emptyList(),
    val solarInventory: List<SolarInventoryEntity> = emptyList(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val bodyMetrics: List<BodyMetricEntity> = emptyList(),
    val dailyFitnessSummaries: List<DailyFitnessSummaryEntity> = emptyList(),
    val youtubeContent: List<YouTubeContentEntity> = emptyList(),
    val farmFields: List<FarmFieldEntity> = emptyList(),
    val farmActivities: List<FarmActivityEntity> = emptyList(),
    val dailyTasks: List<DailyTaskEntity> = emptyList()
)

@Singleton
class DataBackupManager @Inject constructor(
    private val db: GuruDatabase
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportFullJson(): String = withContext(Dispatchers.IO) {
        val payload = GuruBackupPayload(
            challengeDays = db.challengeDao().getAllDaysOnce(),
            challengeTasks = db.challengeDao().getAllTasksOnce(),
            solarLeads = db.solarDao().getAllLeadsOnce(),
            solarProjects = db.solarDao().getAllProjectsOnce(),
            solarQuotations = db.solarDao().getAllQuotationsOnce(),
            solarTransactions = db.solarDao().getAllTransactionsOnce(),
            solarInventory = db.solarDao().getAllInventoryOnce(),
            workoutLogs = db.fitnessDao().getAllWorkoutsOnce(),
            bodyMetrics = db.fitnessDao().getAllBodyMetricsOnce(),
            dailyFitnessSummaries = db.fitnessDao().getAllDailySummariesOnce(),
            youtubeContent = db.youTubeDao().getAllContentOnce(),
            farmFields = db.farmDao().getAllFieldsOnce(),
            farmActivities = db.farmDao().getAllActivitiesOnce(),
            dailyTasks = db.taskDao().getAllTasksOnce()
        )
        gson.toJson(payload)
    }

    suspend fun restoreFromJson(jsonContent: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = gson.fromJson(jsonContent, GuruBackupPayload::class.java)
                ?: throw IllegalArgumentException("Invalid backup file format.")

            db.withTransaction {
                db.challengeDao().clearTasks()
                db.challengeDao().clearDays()
                db.solarDao().clearLeads()
                db.solarDao().clearProjects()
                db.solarDao().clearQuotations()
                db.solarDao().clearTransactions()
                db.solarDao().clearInventory()
                db.fitnessDao().clearWorkouts()
                db.fitnessDao().clearBodyMetrics()
                db.fitnessDao().clearDailySummaries()
                db.youTubeDao().clearAll()
                db.farmDao().clearActivities()
                db.farmDao().clearFields()
                db.taskDao().clearAll()

                if (payload.challengeDays.isNotEmpty()) db.challengeDao().insertAllDays(payload.challengeDays)
                if (payload.challengeTasks.isNotEmpty()) db.challengeDao().insertAllTasks(payload.challengeTasks)
                if (payload.solarLeads.isNotEmpty()) db.solarDao().insertAllLeads(payload.solarLeads)
                if (payload.solarProjects.isNotEmpty()) db.solarDao().insertAllProjects(payload.solarProjects)
                if (payload.solarQuotations.isNotEmpty()) db.solarDao().insertAllQuotations(payload.solarQuotations)
                if (payload.solarTransactions.isNotEmpty()) db.solarDao().insertAllTransactions(payload.solarTransactions)
                if (payload.solarInventory.isNotEmpty()) db.solarDao().insertAllInventory(payload.solarInventory)
                if (payload.workoutLogs.isNotEmpty()) db.fitnessDao().insertAllWorkouts(payload.workoutLogs)
                if (payload.bodyMetrics.isNotEmpty()) db.fitnessDao().insertAllBodyMetrics(payload.bodyMetrics)
                if (payload.dailyFitnessSummaries.isNotEmpty()) db.fitnessDao().insertAllDailySummaries(payload.dailyFitnessSummaries)
                if (payload.youtubeContent.isNotEmpty()) db.youTubeDao().insertAllContent(payload.youtubeContent)
                if (payload.farmFields.isNotEmpty()) db.farmDao().insertAllFields(payload.farmFields)
                if (payload.farmActivities.isNotEmpty()) db.farmDao().insertAllActivities(payload.farmActivities)
                if (payload.dailyTasks.isNotEmpty()) db.taskDao().insertAllTasks(payload.dailyTasks)
            }

            payload.challengeDays.size + payload.challengeTasks.size + payload.solarLeads.size +
                payload.solarProjects.size + payload.solarQuotations.size + payload.solarTransactions.size +
                payload.solarInventory.size + payload.workoutLogs.size + payload.bodyMetrics.size +
                payload.youtubeContent.size + payload.farmFields.size + payload.farmActivities.size +
                payload.dailyTasks.size
        }
    }

    suspend fun exportSummaryCsv(): String = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        sb.appendLine("Module,RecordType,TitleOrName,CategoryOrStatus,NumericValue,SecondaryInfo,Notes")

        db.challengeDao().getAllDaysOnce().forEach {
            sb.appendLine(csvRow("100-Day Planner", "Day", "Day ${it.dayNumber}", if (it.isCompleted) "Completed" else "Pending", it.dayNumber.toString(), "", it.notes))
        }
        db.solarDao().getAllLeadsOnce().forEach {
            sb.appendLine(csvRow("Solar EPC", "Lead", it.customerName, it.status, "${it.systemSizeKw} kW", it.phone, it.notes))
        }
        db.solarDao().getAllProjectsOnce().forEach {
            sb.appendLine(csvRow("Solar EPC", "Project", it.projectName, "${it.status}/${it.installationStage}", it.totalValue.toString(), "Paid:${it.amountPaid}", "${it.panelDetails} | ${it.inverterDetails}"))
        }
        db.solarDao().getAllTransactionsOnce().forEach {
            sb.appendLine(csvRow("Solar EPC", it.type, it.title, it.category, it.amount.toString(), "", it.notes))
        }
        db.fitnessDao().getAllWorkoutsOnce().forEach {
            sb.appendLine(csvRow("Fitness", "Workout", it.title, it.workoutType, "${it.durationMinutes} min", "${it.caloriesBurned} kcal", it.notes))
        }
        db.fitnessDao().getAllBodyMetricsOnce().forEach {
            sb.appendLine(csvRow("Fitness", "BodyMetric", "Weight/BMI", "BMI ${"%.1f".format(it.bmi)}", "${it.weightKg} kg", "${it.heightCm} cm", it.notes))
        }
        db.youTubeDao().getAllContentOnce().forEach {
            sb.appendLine(csvRow("YouTube Studio", it.format, it.title, "${it.language}/${it.stage}", it.views.toString(), it.videoId, it.notes))
        }
        db.farmDao().getAllFieldsOnce().forEach {
            sb.appendLine(csvRow("Farm", "Field", it.fieldName, "${it.currentCrop}/${it.growthStage}", "${it.areaAcres} acres", it.soilType, it.notes))
        }
        db.farmDao().getAllActivitiesOnce().forEach {
            sb.appendLine(csvRow("Farm", it.activityType, it.title, it.fieldName, "Cost:${it.costAmount} Income:${it.incomeAmount}", it.productOrMethod, it.notes))
        }
        db.taskDao().getAllTasksOnce().forEach {
            sb.appendLine(csvRow("Daily Routine", it.routineType, it.title, "${it.priority}/${if (it.isCompleted) "Done" else "Pending"}", "${it.startTime}-${it.endTime}", it.category, it.description))
        }
        sb.toString()
    }

    private fun csvRow(vararg fields: String): String =
        fields.joinToString(",") { value ->
            val escaped = value.replace("\"", "\"\"")
            "\"$escaped\""
        }
}
