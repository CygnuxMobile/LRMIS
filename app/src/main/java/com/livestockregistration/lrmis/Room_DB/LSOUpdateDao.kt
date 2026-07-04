package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.LSOUpdate
/**
 * Data Access Object (DAO) for the LSO_Update table.
 */
@Dao
abstract class LSOUpdateDao : BaseDao7<LSOUpdate>() {

    /**
     * Retrieves all LSO updates from the LSO_Update table.
     * @return List of all LSO updates.
     */
    @Query("SELECT * FROM LSO_Update")
    abstract suspend fun getAllLSOUpdates(): List<LSOUpdate>

    /**
     * Deletes all records from the LSO_Update table.
     */
    @Query("DELETE FROM LSO_Update")
    abstract suspend fun deleteAllUpdates()

    /**
     * Retrieves the count of records in the LSO_Update table.
     * @return The number of records in the table.
     */
    @Query("SELECT COUNT(*) FROM LSO_Update")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes records from the LSO_Update table by their IDs.
     * @param ids List of IDs to be deleted.
     */
    @Query("DELETE FROM LSO_Update WHERE LRMISNumberofLOS IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<String?>)

    /**
     * Retrieves an LSO update by its Livestock Owner's LRMIS number.
     * @param lrmisNumberOwner LRMIS number of the Livestock Owner.
     * @return The corresponding LSO update, or null if not found.
     */
    @Query("SELECT * FROM LSO_Update WHERE LRMISNumberofLOS = :lrmisNumberOwner")
    abstract suspend fun getLSOUpdateByLrmisNumber(lrmisNumberOwner: String): LSOUpdate?

    /**
     * Retrieves pending LSO updates with Chief verification.
     * @return List of pending LSO updates with Chief verification.
     */
    @Query("SELECT * FROM LSO_Update WHERE uploadStatus = 0 AND isChiefVerified = 1 AND whichModule = 0")
    abstract suspend fun getPendingLSOUpdatesWithChiefVerify(): List<LSOUpdate>

    /**
     * Retrieves all pending LSO updates.
     * @return List of all pending LSO updates.
     */
    @Query("SELECT * FROM LSO_Update WHERE uploadStatus = 0")
    abstract suspend fun getPendingLSOUpdates(): List<LSOUpdate>

    /**
     * Retrieves all LSO updates for the first module.
     * @return List of all LSO updates for the first module.
     */
    @Query("SELECT * FROM LSO_Update WHERE whichModule = 0")
    abstract suspend fun getAllFirstModuleLSOUpdates(): List<LSOUpdate>

    /**
     * Retrieves all LSO updates for the third module.
     * @return List of all LSO updates for the third module.
     */
    @Query("SELECT * FROM LSO_Update WHERE whichModule = 1")
    abstract suspend fun getAllThirdModuleLSOUpdates(): List<LSOUpdate>

    /**
     * Companion object with utility methods related to LSO updates.
     */
    companion object {
        /**
         * Extracts LRMIS numbers from a list of LSO updates.
         * @param lsoUpdate List of LSO updates.
         * @return List of unique LRMIS numbers.
         */
        fun getLSOUpdate(lsoUpdate: List<LSOUpdate>?): List<String?> {
            return lsoUpdate?.map { it.LRMISNumberofLOS }?.distinct() ?: emptyList()
        }
    }
    /**
     * Updates an existing LSO update record in the database.
     * @param lsoUpdate The LSO update to be updated.
     */
    @Update
    abstract suspend fun updateLSOUpdate(lsoUpdate: LSOUpdate)

    /**
     * Updates the upload status of an LSO update record.
     * @param recordId ID of the record to be updated.
     * @param uploadStatus The new upload status.
     */
    @Query("UPDATE LSO_Update SET uploadStatus = :uploadStatus WHERE Id = :recordId")
    abstract suspend fun updateUploadStatus(recordId: Long, uploadStatus: Int)

    /**
     * Updates the verification status of an LSO update record by Chief.
     * @param chiefLRMISNumber LRMIS number of the Chief.
     * @param isVerification The new verification status.
     */
    @Query("UPDATE LSO_Update SET isChiefVerified = :isVerification WHERE LRMISNumberofChief = :chiefLRMISNumber")
    abstract suspend fun updateIsVerification(chiefLRMISNumber: String, isVerification: Boolean)

    /**
     * Retrieves LSO updates by the Livestock Owner's LRMIS number for the first module.
     * @param lrmisNumberOwner LRMIS number of the Livestock Owner.
     * @return List of LSO updates for the first module.
     */
    @Query("SELECT * FROM LSO_Update WHERE LRMISNumberofLOS = :lrmisNumberOwner AND whichModule = 0")
    abstract suspend fun getLSOUpdatesByLRMISNumberofLOS(lrmisNumberOwner: String): List<LSOUpdate>

    @Query("UPDATE LSO_Update SET Photo = :photoName, isPhotoUpload = :isPhotoUpload WHERE Id = :recordId")
    abstract suspend fun updatePhotoName(recordId: Long, photoName: String, isPhotoUpload: Boolean)

}

/**
 * Base DAO class with common operations for entity types.
 */
@Dao
abstract class BaseDao7<T> {
    /**
     * Inserts or replaces an entity in the database.
     * @param entity The entity to be inserted or replaced.
     * @return The ID of the inserted or replaced entity.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: LSOUpdate): Long

    /**
     * Updates an existing entity in the database.
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: LSOUpdate)

    /**
     * Deletes an entity from the database.
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}

