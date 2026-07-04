package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.MarkingUpdate

/**
 * Data Access Object (DAO) for accessing and managing [MarkingUpdate] entities in the database.
 */
@Dao
abstract class MarkingUpdateDao : BaseDao14<MarkingUpdate>() {

    /**
     * Retrieves all [MarkingUpdate] entities from the "Marking_Update" table.
     *
     * @return List of all [MarkingUpdate] entities.
     */
    @Query("SELECT * FROM Marking_Update")
    abstract suspend fun getAllMarkingUpdates(): List<MarkingUpdate>

    /**
     * Deletes all records from the "Marking_Update" table.
     */
    @Query("DELETE FROM Marking_Update")
    abstract suspend fun deleteAllUpdates()

    /**
     * Retrieves the count of [MarkingUpdate] entities in the "Marking_Update" table.
     *
     * @return The number of [MarkingUpdate] entities.
     */
    @Query("SELECT COUNT(*) FROM Marking_Update")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes [MarkingUpdate] records with the specified IDs from the "Marking_Update" table.
     *
     * @param ids List of [MarkingUpdate] IDs to be deleted.
     */
    @Query("DELETE FROM Marking_Update WHERE LRMISNumberIdu IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<String?>)

    /**
     * Retrieves a [MarkingUpdate] entity by the Livestock Owner (LRMIS) number.
     *
     * @param lrmisNumberOwner The LRMIS number of the Livestock Owner.
     * @return The [MarkingUpdate] entity, or null if not found.
     */
    @Query("SELECT * FROM Marking_Update WHERE LRMISNumberIdu = :lrmisNumberOwner")
    abstract suspend fun getMarkingUpdateByLrmisNumber(lrmisNumberOwner: String): MarkingUpdate?

    /**
     * Retrieves all pending [MarkingUpdate] entities with upload status 0 from the "Marking_Update" table.
     *
     * @return List of pending [MarkingUpdate] entities.
     */
    @Query("SELECT * FROM Marking_Update WHERE uploadStatus = 0")
    abstract suspend fun getPendingMarkingUpdates(): List<MarkingUpdate>

    /**
     * Updates an existing [MarkingUpdate] entity in the "Marking_Update" table.
     *
     * @param MarkingUpdate The [MarkingUpdate] entity to be updated.
     */
    @Update
    abstract suspend fun updateMarkingUpdate(MarkingUpdate: MarkingUpdate)

    /**
     * Updates the upload status of a [MarkingUpdate] entity in the "Marking_Update" table.
     *
     * @param recordId The ID of the [MarkingUpdate] entity.
     * @param uploadStatus The new upload status to be set.
     */
    @Query("UPDATE Marking_Update SET uploadStatus = :uploadStatus WHERE Id = :recordId")
    abstract suspend fun updateUploadStatus(recordId: Long, uploadStatus: Int)

}

@Dao
abstract class BaseDao14<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: MarkingUpdate): Long

    @Update
    abstract fun update(entity: MarkingUpdate)

    @Delete
    abstract fun delete(entity: T)
}

