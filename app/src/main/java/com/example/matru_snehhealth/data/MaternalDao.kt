package com.example.matru_snehhealth.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MaternalDao {

    // Kick Tracker
    @Query("SELECT * FROM kick_entries ORDER BY timestamp DESC")
    fun getAllKicks(): Flow<List<KickEntry>>

    @Query("SELECT * FROM kick_entries WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getKicksByDate(dateString: String): Flow<List<KickEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKick(kickEntry: KickEntry)

    @Delete
    suspend fun deleteKick(kickEntry: KickEntry)

    @Query("DELETE FROM kick_entries")
    suspend fun deleteAllKicks()

    // Nutrition Tracker
    @Query("SELECT * FROM nutrition_entries ORDER BY timestamp DESC")
    fun getAllNutrition(): Flow<List<NutritionEntry>>

    @Query("SELECT * FROM nutrition_entries WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getNutritionByDate(dateString: String): Flow<List<NutritionEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNutrition(nutritionEntry: NutritionEntry)

    @Delete
    suspend fun deleteNutrition(nutritionEntry: NutritionEntry)

    @Query("DELETE FROM nutrition_entries WHERE id = :id")
    suspend fun deleteNutritionById(id: Long)

    // Checkup Reminders
    @Query("SELECT * FROM checkup_entries ORDER BY date ASC")
    fun getAllCheckups(): Flow<List<CheckupEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckup(checkupEntry: CheckupEntry)

    @Update
    suspend fun updateCheckup(checkupEntry: CheckupEntry)

    @Delete
    suspend fun deleteCheckup(checkupEntry: CheckupEntry)

    // Health Alert System
    @Query("SELECT * FROM health_alert_logs ORDER BY timestamp DESC")
    fun getAllAlertLogs(): Flow<List<HealthAlertLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertLog(healthAlertLog: HealthAlertLog)

    @Delete
    suspend fun deleteAlertLog(healthAlertLog: HealthAlertLog)
}
