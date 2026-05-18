package com.example.matru_snehhealth.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.matru_snehhealth.data.*
import com.example.matru_snehhealth.worker.MaternalReminderWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MaternalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaternalRepository
    private val sharedPrefs: SharedPreferences =
        application.getSharedPreferences("matru_sneh_prefs", Context.MODE_PRIVATE)

    // Current selected tab
    private val _currentTab = MutableStateFlow(0)
    val currentTab = _currentTab.asStateFlow()

    // Date formatting helper
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDateString: String
        get() = dateFormat.format(Date())

    // Profile States
    private val _motherName = MutableStateFlow(sharedPrefs.getString("mother_name", "") ?: "")
    val motherName = _motherName.asStateFlow()

    private val _lmpDate = MutableStateFlow(sharedPrefs.getLong("lmp_date", 0L))
    val lmpDate = _lmpDate.asStateFlow()

    // Kicks Flow
    val allKicks: StateFlow<List<KickEntry>>
    val kicksToday: StateFlow<List<KickEntry>>

    // Nutrition Flow
    val allNutrition: StateFlow<List<NutritionEntry>>
    val nutritionToday: StateFlow<List<NutritionEntry>>

    // Checkups Flow
    val allCheckups: StateFlow<List<CheckupEntry>>

    // Health Alerts Flow
    val allAlertLogs: StateFlow<List<HealthAlertLog>>

    // Kick Session Variables
    private val _isKickSessionActive = MutableStateFlow(false)
    val isKickSessionActive = _isKickSessionActive.asStateFlow()

    private val _kickSessionCount = MutableStateFlow(0)
    val kickSessionCount = _kickSessionCount.asStateFlow()

    private val _kickSessionSeconds = MutableStateFlow(0)
    val kickSessionSeconds = _kickSessionSeconds.asStateFlow()

    private var timerJob: Job? = null

    init {
        val database = MaternalDatabase.getDatabase(application)
        val dao = database.maternalDao()
        repository = MaternalRepository(dao)

        // Read all flows
        allKicks = repository.getAllKicks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        kicksToday = repository.getKicksByDate(todayDateString)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allNutrition = repository.getAllNutrition()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        nutritionToday = repository.getNutritionByDate(todayDateString)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCheckups = repository.getAllCheckups()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allAlertLogs = repository.getAllAlertLogs()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Schedule notification reminders using WorkManager
        scheduleDailyReminders()
    }

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    // Save profile data
    fun saveProfile(name: String, lmpTimestamp: Long) {
        sharedPrefs.edit().apply {
            putString("mother_name", name)
            putLong("lmp_date", lmpTimestamp)
            apply()
        }
        _motherName.value = name
        _lmpDate.value = lmpTimestamp
    }

    // Get weeks along from LMP
    fun getGestationalWeeksAndDays(): Pair<Int, Int> {
        val lmp = lmpDate.value
        if (lmp == 0L) return Pair(0, 0)
        val diffMs = System.currentTimeMillis() - lmp
        if (diffMs < 0L) return Pair(0, 0)
        val days = TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        val weeks = days / 7
        val remainingDays = days % 7
        return Pair(weeks, remainingDays)
    }

    // Get Estimated Due Date (EDD)
    fun getEstimatedDueDateString(): String {
        val lmp = lmpDate.value
        if (lmp == 0L) return "Not Set"
        val calendar = Calendar.getInstance().apply {
            timeInMillis = lmp
            add(Calendar.DAY_OF_YEAR, 280) // 40 weeks
        }
        val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return outputFormat.format(calendar.time)
    }

    // ----------------------------------------------------
    // KICK COUNTER LOGIC
    // ----------------------------------------------------
    fun startKickSession() {
        if (_isKickSessionActive.value) return
        _isKickSessionActive.value = true
        _kickSessionCount.value = 0
        _kickSessionSeconds.value = 0

        timerJob = viewModelScope.launch {
            while (_isKickSessionActive.value) {
                delay(1000)
                _kickSessionSeconds.value += 1
            }
        }
    }

    fun incrementKick() {
        if (!_isKickSessionActive.value) {
            startKickSession()
        }
        _kickSessionCount.value += 1
    }

    fun saveKickSession() {
        val count = _kickSessionCount.value
        viewModelScope.launch {
            repository.insertKick(
                KickEntry(
                    timestamp = System.currentTimeMillis(),
                    kickCount = count,
                    dateString = todayDateString
                )
            )
            // Stop and reset session
            stopKickSession(resetOnly = true)
        }
    }

    fun stopKickSession(resetOnly: Boolean = false) {
        _isKickSessionActive.value = false
        timerJob?.cancel()
        timerJob = null
        if (resetOnly) {
            _kickSessionCount.value = 0
            _kickSessionSeconds.value = 0
        }
    }

    fun deleteKick(entry: KickEntry) {
        viewModelScope.launch {
            repository.deleteKick(entry)
        }
    }

    // ----------------------------------------------------
    // NUTRITION LOGIC
    // ----------------------------------------------------
    fun logNutrition(type: String, quantity: Float) {
        viewModelScope.launch {
            repository.insertNutrition(
                NutritionEntry(
                    mealType = type,
                    quantity = quantity,
                    timestamp = System.currentTimeMillis(),
                    dateString = todayDateString
                )
            )
        }
    }

    fun deleteNutrition(entry: NutritionEntry) {
        viewModelScope.launch {
            repository.deleteNutrition(entry)
        }
    }

    // Compute sums of tracked categories for today
    fun getTodayNutritionProgress(): Map<String, Float> {
        val progress = mutableMapOf(
            "WATER" to 0f,
            "IRON" to 0f,
            "CALCIUM" to 0f,
            "PROTEIN" to 0f,
            "FRUITS_VEG" to 0f
        )
        nutritionToday.value.forEach { entry ->
            val current = progress[entry.mealType] ?: 0f
            progress[entry.mealType] = current + entry.quantity
        }
        return progress
    }

    // ----------------------------------------------------
    // CHECKUP LOGIC
    // ----------------------------------------------------
    fun addCheckup(dateMs: Long, doctorName: String, weight: Double, systolic: Int, diastolic: Int, notes: String) {
        viewModelScope.launch {
            val week = getGestationalWeeksAndDays().first
            repository.insertCheckup(
                CheckupEntry(
                    date = dateMs,
                    gestationalWeek = if (week > 0) week else 12, // Default to 12 if LMP is not set
                    doctorName = doctorName,
                    weightKg = weight,
                    systolicBp = systolic,
                    diastolicBp = diastolic,
                    notes = notes
                )
            )
        }
    }

    fun toggleCheckupCompletion(checkup: CheckupEntry) {
        viewModelScope.launch {
            repository.updateCheckup(checkup.copy(isCompleted = !checkup.isCompleted))
        }
    }

    fun deleteCheckup(checkup: CheckupEntry) {
        viewModelScope.launch {
            repository.deleteCheckup(checkup)
        }
    }

    // ----------------------------------------------------
    // HEALTH ALERT LOGIC
    // ----------------------------------------------------
    fun assessAndLogWarningSigns(
        hasHeadache: Boolean,
        hasBlurryVision: Boolean,
        hasBleeding: Boolean,
        hasSwelling: Boolean,
        hasLowKicks: Boolean,
        systolic: Int,
        diastolic: Int
    ): HealthAlertLog? {
        val warningSigns = mutableListOf<String>()
        var severity = "MEDIUM"

        if (systolic >= 140 || diastolic >= 90) {
            warningSigns.add("High Blood Pressure ($systolic/$diastolic mmHg)")
            severity = "HIGH"
        }
        if (hasHeadache || hasBlurryVision) {
            warningSigns.add("Severe Headache / Blurred Vision")
            severity = "HIGH"
        }
        if (hasBleeding) {
            warningSigns.add("Vaginal Bleeding / Leakage")
            severity = "HIGH"
        }
        if (hasSwelling) {
            warningSigns.add("Swelling in Face / Hands")
            if (systolic >= 135) severity = "HIGH"
        }
        if (hasLowKicks) {
            warningSigns.add("Low Fetal Kicks")
            severity = "HIGH"
        }

        if (warningSigns.isEmpty()) return null

        val signText = warningSigns.joinToString(", ")
        val recommendation = if (severity == "HIGH") {
            "🔴 URGENT: High-risk symptoms detected. Please contact your nearest health center (Asha Worker or CHC/PHC) immediately, or call 108/102."
        } else {
            "⚠️ WARNING: Moderate symptoms noticed. Monitor closely, drink water, take rest, and arrange a medical checkup within 24 hours."
        }

        val log = HealthAlertLog(
            warningSign = signText,
            severity = severity,
            timestamp = System.currentTimeMillis(),
            recommendation = recommendation
        )

        viewModelScope.launch {
            repository.insertAlertLog(log)
        }

        return log
    }

    fun deleteAlertLog(log: HealthAlertLog) {
        viewModelScope.launch {
            repository.deleteAlertLog(log)
        }
    }

    // ----------------------------------------------------
    // WORKMANAGER SETUP
    // ----------------------------------------------------
    private fun scheduleDailyReminders() {
        val workRequest = PeriodicWorkRequestBuilder<MaternalReminderWorker>(
            12, TimeUnit.HOURS // Repeat twice a day to ensure reminder reaches the user
        )
            .setInitialDelay(2, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork(
            "MaternalHealthDailyReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
