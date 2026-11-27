package com.alchemist.detailing.repository

import com.alchemist.detailing.data.ChemicalDao
import com.alchemist.detailing.data.ChemicalEntity
import com.alchemist.detailing.data.HistoryDao
import com.alchemist.detailing.data.HistoryEntity
import kotlinx.coroutines.flow.Flow

class AlchemistRepository(
    private val chemicalDao: ChemicalDao,
    private val historyDao: HistoryDao
) {
    val chemicals: Flow<List<ChemicalEntity>> = chemicalDao.observeAll()
    val history: Flow<List<HistoryEntity>> = historyDao.observeAll()

    suspend fun getChemical(id: Long): ChemicalEntity? = chemicalDao.getById(id)
    suspend fun addChemical(entity: ChemicalEntity) { chemicalDao.insert(entity) }
    suspend fun updateChemical(entity: ChemicalEntity) { chemicalDao.update(entity) }
    suspend fun deleteChemical(entity: ChemicalEntity) { chemicalDao.delete(entity) }
    suspend fun addHistory(entity: HistoryEntity) { historyDao.insert(entity) }
    suspend fun clearHistory() { historyDao.clear() }

    suspend fun consumeFromChemical(chemicalId: Long, usedMl: Double, history: HistoryEntity) {
        val chemical = chemicalDao.getById(chemicalId) ?: return
        val newRemaining = (chemical.remainingMl - usedMl).coerceAtLeast(0.0)
        chemicalDao.updateRemaining(chemicalId, newRemaining)
        historyDao.insert(history)
    }
}
