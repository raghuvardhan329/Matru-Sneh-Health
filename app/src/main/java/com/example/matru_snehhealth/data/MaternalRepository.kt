package com.example.matru_snehhealth.data

import kotlinx.coroutines.flow.Flow

class MaternalRepository(private val maternalDao: MaternalDao) {

    // Kicks
    fun getAllKicks(): Flow<List<KickEntry>> = maternalDao.getAllKicks()
    fun getKicksByDate(dateString: String): Flow<List<KickEntry>> = maternalDao.getKicksByDate(dateString)
    
    suspend fun insertKick(kickEntry: KickEntry) {
        maternalDao.insertKick(kickEntry)
    }
    
    suspend fun deleteKick(kickEntry: KickEntry) {
        maternalDao.deleteKick(kickEntry)
    }

    suspend fun deleteAllKicks() {
        maternalDao.deleteAllKicks()
    }

    // Nutrition
    fun getAllNutrition(): Flow<List<NutritionEntry>> = maternalDao.getAllNutrition()
    fun getNutritionByDate(dateString: String): Flow<List<NutritionEntry>> = maternalDao.getNutritionByDate(dateString)
    
    suspend fun insertNutrition(nutritionEntry: NutritionEntry) {
        maternalDao.insertNutrition(nutritionEntry)
    }
    
    suspend fun deleteNutrition(nutritionEntry: NutritionEntry) {
        maternalDao.deleteNutrition(nutritionEntry)
    }

    suspend fun deleteNutritionById(id: Long) {
        maternalDao.deleteNutritionById(id)
    }

    // Checkups
    fun getAllCheckups(): Flow<List<CheckupEntry>> = maternalDao.getAllCheckups()
    
    suspend fun insertCheckup(checkupEntry: CheckupEntry) {
        maternalDao.insertCheckup(checkupEntry)
    }
    
    suspend fun updateCheckup(checkupEntry: CheckupEntry) {
        maternalDao.updateCheckup(checkupEntry)
    }
    
    suspend fun deleteCheckup(checkupEntry: CheckupEntry) {
        maternalDao.deleteCheckup(checkupEntry)
    }

    // Health Alert Logs
    fun getAllAlertLogs(): Flow<List<HealthAlertLog>> = maternalDao.getAllAlertLogs()
    
    suspend fun insertAlertLog(healthAlertLog: HealthAlertLog) {
        maternalDao.insertAlertLog(healthAlertLog)
    }
    
    suspend fun deleteAlertLog(healthAlertLog: HealthAlertLog) {
        maternalDao.deleteAlertLog(healthAlertLog)
    }
}
