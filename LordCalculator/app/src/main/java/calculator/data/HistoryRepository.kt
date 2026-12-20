package calculator.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: HistoryDao) {

    fun observe(): Flow<List<HistoryEntity>> = dao.observeAll()

    suspend fun add(expression: String, displayResult: String, value: Double) {
        dao.insert(
            HistoryEntity(
                expression = expression,
                displayResult = displayResult,
                value = value,
                timestamp = System.currentTimeMillis()
            )
        )
        dao.trim(MAX_ENTRIES)
    }

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun clear() = dao.clear()

    companion object {
        const val MAX_ENTRIES = 500
    }
}
