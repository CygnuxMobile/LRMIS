package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Ward
/**
 * Data Access Object (DAO) for the Ward entity.
 */
@Dao
abstract class WardDao : BaseDao16<Ward>() {

    /**
     * Retrieves all wards from the database.
     * @return A list of all wards.
     */
    @Query("SELECT * FROM Ward")
    abstract suspend fun getAllWards(): List<Ward>

    /**
     * Deletes all wards from the database.
     */
    @Query("DELETE FROM Ward")
    abstract suspend fun deleteAllWards()

    /**
     * Gets the total number of records in the Ward table.
     * @return The number of records in the Ward table.
     */
    @Query("SELECT COUNT(*) FROM Ward")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes records from the Ward table by their IDs.
     * @param ids The list of Ward IDs to be deleted.
     */
    @Query("DELETE FROM Ward WHERE id IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)

    /**
     * Retrieves records from the Ward table based on their IDs.
     * @param ids The list of Ward IDs to be retrieved.
     * @return A list of Ward entities corresponding to the given IDs.
     */
    @Query("SELECT * FROM Ward WHERE id IN (:ids)")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<Ward>

    /**
     * Retrieves all active wards from the database.
     * @param isActive Flag to filter active or inactive wards. Default is true for active wards.
     * @return A list of active wards.
     */
    @Query("SELECT * FROM Ward WHERE active = :isActive")
    abstract suspend fun getAllActiveWards(isActive: Boolean = true): List<Ward>

    /**
     * Retrieves wards based on the district ID.
     * @param districtId The ID of the district to filter wards.
     * @return A list of wards in the specified district that are active.
     */
    @Query("SELECT * FROM Ward WHERE districtId = :districtId AND active = 1")
    abstract suspend fun getWardsByDistrictId(districtId: Int): List<Ward>
}
/**
 * Base Data Access Object (DAO) providing common CRUD operations.
 * @param T The type of entity.
 */
@Dao
abstract class BaseDao16<T> {
    /**
     * Inserts or replaces a list of entities into the database.
     * @param entity The list of entities to be inserted or replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Ward>)

    /**
     * Updates an entity in the database.
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the database.
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}

