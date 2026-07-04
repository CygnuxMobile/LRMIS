package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.District
/**
 * Data Access Object (DAO) for the District entity. This class provides methods to perform CRUD
 * operations on the District table in the database.
 */
@Dao
abstract class DistrictDao : BaseDao3<District>() {
    /**
     * Retrieves all active districts from the District table.
     *
     * @return List of active districts.
     */
    @Query("SELECT * FROM District WHERE active = 1")
    abstract suspend fun getAllDistricts(): List<District>

    /**
     * Deletes all records from the District table.
     */
    @Query("DELETE FROM District")
    abstract suspend fun deleteAllDistricts()
    /**
     * Retrieves the total number of records in the District table.
     *
     * @return The total number of records.
     */
    @Query("SELECT COUNT(*) FROM District")
    abstract suspend fun getRowCount(): Int
    /**
     * Deletes records from the District table based on the provided list of IDs.
     *
     * @param ids List of district IDs to be deleted.
     */
    @Query("DELETE FROM District WHERE id IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)
    /**
     * Retrieves records from the District table based on the provided list of IDs.
     *
     * @param ids List of district IDs to be retrieved.
     * @return List of districts corresponding to the given IDs.
     */
    @Query("SELECT * FROM District WHERE id IN (:ids) AND active = 1")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<District>
    /**
     * Retrieves a district from the District table based on the provided district ID.
     *
     * @param districtId The ID of the district to be retrieved.
     * @return The district corresponding to the given ID.
     */
    @Query("SELECT * FROM District WHERE id = :districtId AND active = 1")
    abstract suspend fun getDistrictById(districtId: Int): District?
}

@Dao
abstract class BaseDao3<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<District>)

    @Update
    abstract fun update(entity: T)

    @Delete
    abstract fun delete(entity: T)
}

