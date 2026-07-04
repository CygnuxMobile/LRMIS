package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
/**
 * Data Access Object (DAO) for accessing and managing LiveStockSummary entities in the database.
 */
@Dao
abstract class LiveStockSummaryDao : BaseDao12<LiveStockSummary>() {
    /**
     * Retrieves all LiveStockSummary records from the Livestock_Summary table.
     *
     * @return A list of LiveStockSummary objects.
     */
    @Query("SELECT * FROM Livestock_Summary")
    abstract fun getAllLiveStockSummary(): List<LiveStockSummary>

    /**
     * Deletes all records from the Livestock_Summary table.
     */
    @Query("DELETE FROM Livestock_Summary")
    abstract suspend fun deleteAllLiveStockSummary()

    /**
     * Retrieves the count of records in the Livestock_Summary table.
     *
     * @return The count of records in the Livestock_Summary table.
     */
    @Query("SELECT COUNT(*) FROM Livestock_Summary")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes records from the Livestock_Summary table based on the provided WHERE conditions.
     *
     * @param whereConditions The WHERE conditions for record deletion.
     */
    @Query("DELETE FROM Livestock_Summary WHERE (:whereConditions)")
    abstract suspend fun deleteOldRecord(whereConditions: String)

    /**
     * Retrieves distinct category names from the Livestock_Summary table.
     *
     * @return A string containing distinct category names.
     */
    @Query("SELECT DISTINCT categoryName FROM Livestock_Summary")
    abstract suspend fun getCategoryNames(): String

    /**
     * Retrieves LiveStockSummary records from the Livestock_Summary table based on the provided LRMIS number.
     *
     * @param lrmisNumberIdu The LRMIS number to filter records.
     * @return A list of LiveStockSummary objects matching the provided LRMIS number.
     */
    @Query("SELECT * FROM Livestock_Summary WHERE lrmisNumberIdu = :lrmisNumberIdu")
    abstract suspend fun getLiveStockSummarysByLrmisNumber(lrmisNumberIdu: String): List<LiveStockSummary>

    /**
     * Retrieves LiveStockSummary records from the Livestock_Summary table based on LRMIS number, area ID, and category ID.
     *
     * @param lrmisNumberIdu The LRMIS number to filter records.
     * @param areaID The area ID to filter records.
     * @param categoryID The category ID to filter records.
     * @return A list of LiveStockSummary objects matching the provided criteria.
     */
    @Query("SELECT * FROM Livestock_Summary WHERE lrmisNumberIdu = :lrmisNumberIdu AND areaID = :areaID AND categoryID = :categoryID")
    abstract suspend fun getLiveStockSummariesByLRMIS_Area_Category(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
    ): List<LiveStockSummary>
    /**
     * Deletes a specific LiveStockSummary record from the Livestock_Summary table based on LRMIS number, area ID, category ID, and animal kind ID.
     *
     * @param lrmisNumberIdu The LRMIS number to identify the record.
     * @param areaID The area ID to identify the record.
     * @param categoryID The category ID to identify the record.
     * @param anilkindID The animal kind ID to identify the record.
     */
    @Query("DELETE FROM Livestock_Summary WHERE lrmisNumberIdu = :lrmisNumberIdu AND categoryID = :categoryID AND areaID = :areaID AND animalKindID = :anilkindID")
    abstract suspend fun deleteSpecificRecord(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
        anilkindID: Int,
    )

}
/**
 * Base Data Access Object (DAO) class providing common database operations.
 *
 * @param T The type of entity for the DAO.
 */
@Dao
abstract class
BaseDao12<T> {

    /**
     * Inserts a list of entities into the corresponding table.
     *
     * @param entity The list of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<LiveStockSummary>)

    /**
     * Updates an entity in the corresponding table.
     *
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the corresponding table.
     *
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}

