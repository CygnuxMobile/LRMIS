package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.MarkingTransactions
/**
 * Data Access Object (DAO) for the Marking Transactions table.
 */
@Dao
abstract class MarkingTransactionsDao : BaseDao15<MarkingTransactions>() {

    /**
     * Get all marking update animals from the table.
     * @return List of [MarkingTransactions].
     */
    @Query("SELECT * FROM Marking_Update_Animal")
    abstract suspend fun getAllUpdateAnimals(): List<MarkingTransactions>

    /**
     * Delete all marking update animals from the table.
     */
    @Query("DELETE FROM Marking_Update_Animal")
    abstract suspend fun deleteAllUpdateAnimals()

    /**
     * Get the count of records in the table.
     * @return The number of records.
     */
    @Query("SELECT COUNT(*) FROM Marking_Update_Animal")
    abstract suspend fun getRowCount(): Int

    /**
     * Delete records by their IDs.
     * @param ids List of IDs to delete.
     */
    @Query("DELETE FROM Marking_Update_Animal WHERE LRMISNumberIdu IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<String?>)

    /**
     * Get records by their IDs.
     * @param ids List of IDs to retrieve.
     * @return List of [MarkingTransactions].
     */
    @Query("SELECT * FROM Marking_Update_Animal WHERE id IN (:ids)")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<MarkingTransactions>

    /**
     * Get marking update animals by LRMIS number and reference ID.
     * @param lrmisNumber LRMIS number to filter by.
     * @param refId Reference ID to filter by.
     * @return List of [MarkingTransactions].
     */
    @Query("SELECT * FROM Marking_Update_Animal WHERE LRMISNumberIdu = :lrmisNumber AND refId = :refId")
    abstract suspend fun getMarkingUpdateAnimalsByLRMISNumber(
        lrmisNumber: String,
        refId: Long,
    ): List<MarkingTransactions>

    /**
     * Get marking update animals by reference ID.
     * @param refId Reference ID to filter by.
     * @return List of [MarkingTransactions].
     */
    @Query("SELECT * FROM Marking_Update_Animal WHERE refId = :refId")
    abstract suspend fun getMarkingUpdateAnimalsByRefId(refId: Long): List<MarkingTransactions>

    /**
     * Get marking update animal by LRMIS number.
     * @param lrmisNumberOwner LRMIS number to filter by.
     * @return List of [MarkingTransactions].
     */
    @Query("SELECT * FROM Marking_Update_Animal WHERE LRMISNumberIdu = :lrmisNumberOwner")
    abstract suspend fun getMarkingUpdateAnimal(lrmisNumberOwner: String): List<MarkingTransactions>

    companion object {
        /**
         * Get unique LRMIS numbers from a list of marking transactions.
         * @param MarkingTransactions List of [MarkingTransactions].
         * @return List of unique LRMIS numbers.
         */
        fun getMarkingUpdate(MarkingTransactions: List<MarkingTransactions>?): List<String?> {
            return MarkingTransactions?.map { it.LRMISNumberIdu }?.distinct() ?: emptyList()
        }
    }
}

@Dao
abstract class BaseDao15<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<MarkingTransactions>)

    @Update
    abstract fun update(entity: T)

    @Delete
    abstract fun delete(entity: T)
}

