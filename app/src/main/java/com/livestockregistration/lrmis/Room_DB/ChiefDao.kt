package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Chief
/**
 * Data Access Object (DAO) for interacting with the Chief table.
 */
@Dao
abstract class ChiefDao : BaseDao2<Chief>() {
    /**
     * Retrieves all active chiefs from the Chief table.
     * @return List of active chiefs.
     */
    @Query("SELECT * FROM Chief WHERE active = 1")
    abstract fun getAllChiefs(): List<Chief>
    /**
     * Deletes all records from the Chief table.
     */
    @Query("DELETE FROM Chief")
    abstract suspend fun deleteAllChiefs()

    /**
     * Retrieves the count of records in the Chief table.
     *
     * @return The count of records.
     */
    @Query("SELECT COUNT(*) FROM Chief")
    abstract suspend fun getCount(): Int
    /**
     * Deletes records from the Chief table based on the provided IDs.
     *
     * @param ids List of IDs to delete.
     */
    @Query("DELETE FROM Chief WHERE chiefId IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)

    /**
     * Retrieves chiefs based on district IDs.
     *
     * @param districtIds List of district IDs.
     * @return List of chiefs associated with the specified district IDs.
     */
    @Query("SELECT * FROM Chief WHERE districtId IN (:districtIds) AND active = 1")
    abstract suspend fun getDistrictNamesByIds(districtIds: List<Int>?): List<Chief>

    /**
     * Retrieves chiefs based on area IDs.
     *
     * @param areIds List of area IDs.
     * @return List of chiefs associated with the specified area IDs.
     */
    @Query("SELECT * FROM Chief WHERE areaID IN (:areIds) AND active = 1")
    abstract suspend fun getDistrictToWards(areIds: List<Int>?): List<Chief>
    /**
     * Retrieves chiefs based on area IDs.
     *
     * @param areaIds List of area IDs.
     * @return List of chiefs associated with the specified area IDs.
     */
    @Query("SELECT * FROM Chief WHERE areaID IN (:areaIds) AND active = 1")
    abstract suspend fun getAreaNamesByIds(areaIds: List<Int>?): List<Chief>
    /**
     * Retrieves chiefs based on ward ID.
     *
     * @param wardID The ward ID.
     * @return List of chiefs associated with the specified ward ID.
     */
    @Query("SELECT * FROM Chief WHERE wardID = :wardID AND active = 1")
    abstract suspend fun getWardTOAreas(wardID: Int): List<Chief>
    /**
     * Retrieves the LRMISS number associated with a specific area.
     *
     * @param areaID The area ID.
     * @return The LRMISS number associated with the specified area.
     */
    @Query("SELECT DISTINCT lrmisNumber FROM Chief WHERE areaID = :areaID AND active = 1")
    abstract suspend fun getAreaToChief(areaID: Int): String
    /**
     * Retrieves the area ID associated with a specific area name.
     *
     * @param areaName The area name.
     * @return The area ID associated with the specified area name.
     */
    @Query("SELECT DISTINCT areaID FROM Chief WHERE areaName = :areaName")
    abstract suspend fun getAreaToAreaID(areaName: String): Int
    /**
     * Retrieves the Chief associated with the given LRMISS number.
     * @param lrmisNumber The LRMISS number of the chief.
     * @return The chief with the specified LRMISS number.
     */
    @Query("SELECT * FROM Chief WHERE lrmisNumber = :lrmisNumber AND active = 1")
    abstract suspend fun getChiefByLrmisNumber(lrmisNumber: String): Chief
}
/**
 * Abstract base class for Data Access Objects (DAOs).
 * Provides common CRUD operations.
 * @param T The entity type.
 */
@Dao
abstract class BaseDao2<T> {
    /**
     * Inserts a list of entities into the database.
     * @param entity The list of entities to insert.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Chief>)
    /**
     * Updates an entity in the database.
     * @param entity The entity to update.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the database.
     * @param entity The entity to delete.
     */
    @Delete
    abstract fun delete(entity: T)
}

