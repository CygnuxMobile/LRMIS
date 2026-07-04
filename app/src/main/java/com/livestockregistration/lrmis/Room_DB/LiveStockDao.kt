package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.LiveStock
/**
 * Data Access Object (DAO) for the LiveStock table.
 * Handles database operations related to LiveStock entities.
 */
@Dao
abstract class LiveStockDao : BaseDao5<LiveStock>() {
    /**
     * Retrieves all LiveStock records from the database.
     * @return List of LiveStock entities.
     */
    @Query("SELECT * FROM live_stock")
    abstract fun getAllLiveStock(): List<LiveStock>
    /**
     * Deletes all LiveStock records from the database.
     */
    @Query("DELETE FROM live_stock")
    abstract suspend fun deleteAllLiveStock()
    /**
     * Gets the total number of LiveStock records in the database.
     * @return Total number of LiveStock records.
     */
    @Query("SELECT COUNT(*) FROM live_stock")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes LiveStock records based on their IDs.
     * @param ids List of LiveStock IDs to be deleted.
     */
    @Query("DELETE FROM live_stock WHERE serialNo IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)

    /**
     * Deletes LiveStock records based on a custom condition.
     * @param whereConditions Custom SQL condition for deleting records.
     */
    @Query("DELETE FROM live_stock WHERE (:whereConditions)")
    abstract suspend fun deleteOldRecord(whereConditions: String)

    /**
     * Retrieves unique category names from LiveStock records.
     * @return String containing distinct category names.
     */
    @Query("SELECT DISTINCT categoryName FROM live_stock")
    abstract suspend fun getCategoryNames(): String
    /**
     * Retrieves LiveStock records based on the given LRMIS number.
     * @param lrmisNumberIdu LRMIS number to filter records.
     * @return List of LiveStock entities matching the LRMIS number.
     */
    @Query("SELECT * FROM live_stock WHERE lrmisNumberIdu = :lrmisNumberIdu")
    abstract suspend fun getLiveStocksByLrmisNumber(lrmisNumberIdu: String): List<LiveStock>

    /**
     * Retrieves LiveStock records based on LRMIS number, area ID, and category ID.
     * @param lrmisNumberIdu LRMIS number to filter records.
     * @param areaID Area ID to filter records.
     * @param categoryID Category ID to filter records.
     * @return List of LiveStock entities matching the criteria.
     */
    // change query categoryID - areaID
    @Query("SELECT * FROM live_stock WHERE lrmisNumberIdu = :lrmisNumberIdu AND areaID = :areaID AND categoryID = :categoryID")
    abstract suspend fun getLiveStocksByLRMIS_Area_Category(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
    ): List<LiveStock>
    /**
     * Deletes a specific LiveStock record based on LRMIS number, area ID, category ID, and animal kind ID.
     * @param lrmisNumberIdu LRMIS number to identify the record.
     * @param areaID Area ID to identify the record.
     * @param categoryID Category ID to identify the record.
     * @param anilkindID Animal kind ID to identify the record.
     */
    @Query("DELETE FROM live_stock WHERE lrmisNumberIdu = :lrmisNumberIdu AND categoryID = :categoryID AND areaID = :areaID AND animalKindID = :anilkindID")
    abstract suspend fun deleteSpecificRecord(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
        anilkindID: Int,
    )

}

@Dao
abstract class BaseDao5<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<LiveStock>)

    @Update
    abstract fun update(entity: T)

    @Delete
    abstract fun delete(entity: T)
}

