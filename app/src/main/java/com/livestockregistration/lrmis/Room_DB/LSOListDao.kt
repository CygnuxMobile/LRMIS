package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.LSO
/**
 * Data Access Object (DAO) for the LSO (Livestock Owner) table.
 * Provides methods to interact with the LSO table in the database.
 */
@Dao
abstract class LSOListDao : BaseDao4<LSO>() {

    /**
     * Retrieves all LSO records from the database.
     * @return List of all LSO records.
     */
    @Query("SELECT * FROM LSO")
    abstract fun getAllLSOList(): List<LSO>

    /**
     * Deletes all LSO records from the database.
     */
    @Query("DELETE FROM LSO")
    abstract suspend fun deleteAllLSOList()

    /**
     * Retrieves the count of LSO records in the database.
     * @return The count of LSO records.
     */
    @Query("SELECT COUNT(*) FROM LSO")
    abstract suspend fun getCount(): Int

    /**
     * Deletes LSO records from the database based on the provided list of IDs.
     * @param ids List of LSO IDs to be deleted.
     */
    @Query("DELETE FROM LSO WHERE lsoId IN (:ids)")
    abstract fun deleteRecordsByIds(ids: List<Int?>)

    /**
     * Retrieves the chief's LRMIS number for a specific area.
     * @param areaName The name of the area.
     * @return The LRMIS number of the chief in the specified area.
     */
    @Query("SELECT DISTINCT lrmisNumberChief FROM LSO WHERE areaName = :areaName AND active = 1" )
    abstract suspend fun getAreaToChief(areaName: String): String

    /**
     * Retrieves a list of LSO records for a specific area based on the area ID.
     * @param areaID The ID of the area.
     * @return List of LSO records in the specified area.
     */
    @Query("SELECT * FROM LSO WHERE areaID = :areaID")
    abstract suspend fun getAreaToOwner(areaID: Int): List<LSO>

    /**
     * Retrieves the count of distinct category names in the LSO table.
     * @return The count of distinct category names.
     */
    @Query("SELECT DISTINCT categoryID FROM LSO")
    abstract suspend fun getCategoryNames(): Int

    /**
     * Retrieves a list of LSO records for a specific area based on the area ID and category ID.
     * @param areaID The ID of the area.
     * @return List of LSO records in the specified area and category.
     */
    @Query("SELECT * FROM LSO WHERE areaID = :areaID")
    abstract suspend fun getLSOsCategoryByAreaID(areaID: Int): List<LSO>

    /**
     * Retrieves a list of LSO records for a specific area based on the area ID and category ID.
     * @param areaID The ID of the area.
     * @return List of LSO records in the specified area and category.
     */
    @Query("SELECT * FROM LSO WHERE areaID = :areaID  AND active = 1")
    abstract suspend fun getLSOsByCategoryIdAndAreaId(areaID: Int): List<LSO>

    /**
     * Retrieves an LSO record for a specific chief's LRMIS number.
     * @param lrmisNumberIdu The LRMIS number of the chief.
     * @return The LSO record for the specified chief's LRMIS number.
     */
    @Query("SELECT * FROM LSO WHERE lrmisNumberIdu = :lrmisNumberIdu AND active = 1")
    abstract suspend fun getLrmisNumberIduForLrmisNumber(lrmisNumberIdu: String): LSO

    /**
     * Retrieves an LSO record for a specific chief's LRMIS number.
     * @param lrmisNumberIdu The LRMIS number of the chief.
     * @return The LSO record for the specified chief's LRMIS number.
     */
    @Query("SELECT * FROM LSO WHERE lrmisNumberIdu = :lrmisNumberIdu AND active = 1")
    abstract suspend fun getLSOByChiefLRMISNumber(lrmisNumberIdu: String): LSO

    /**
     * Retrieves the distinct LRMIS number for a specific chief's LRMIS number.
     * @param lrmisNumberIdu The LRMIS number of the chief.
     * @return The distinct LRMIS number for the specified chief's LRMIS number.
     */
    @Query("SELECT DISTINCT lrmisNumber FROM LSO WHERE lrmisNumberIdu = :lrmisNumberIdu AND active = 1")
    abstract suspend fun getLrmisNumberForLrmisNumberIdu(lrmisNumberIdu: String): String
}

@Dao
abstract class BaseDao4<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<LSO>)

    @Update
    abstract fun update(entity: T)

    @Delete
    abstract fun delete(entity: T)
}