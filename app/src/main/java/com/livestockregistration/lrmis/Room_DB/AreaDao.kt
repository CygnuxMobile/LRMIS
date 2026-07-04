package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Area
/**
 * Data Access Object (DAO) for interacting with the "Area" table.
 */
@Dao
abstract class AreaDao : BaseDao11<Area>() {
    /**
     * Retrieves all areas from the "Area" table.
     *
     * @return List of all areas.
     */
    @Query("SELECT * FROM Area")
    abstract suspend fun getAllAreas(): List<Area>

    /**
     * Deletes all records from the "Area" table.
     */
    @Query("DELETE FROM Area")
    abstract suspend fun deleteAllAreas()
    /**
     * Retrieves the total number of rows in the "Area" table.
     *
     * @return The count of rows in the table.
     */
    @Query("SELECT COUNT(*) FROM Area")
    abstract suspend fun getRowCount(): Int
    /**
     * Deletes records from the "Area" table based on the provided list of IDs.
     *
     * @param ids List of IDs to be deleted.
     */
    @Query("DELETE FROM Area WHERE id IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)
    /**
     * Retrieves records from the "Area" table based on the provided list of IDs.
     *
     * @param ids List of IDs to retrieve records for.
     * @return List of areas corresponding to the provided IDs.
     */
    @Query("SELECT * FROM Area WHERE id IN (:ids)")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<Area>
    /**
     * Retrieves all active areas from the "Area" table.
     *
     * @param isActive Boolean flag indicating whether to retrieve active areas. Default is true.
     * @return List of active areas.
     */
    @Query("SELECT * FROM Area WHERE active = :isActive")
    abstract suspend fun getAllActiveAreas(isActive: Boolean = true): List<Area>
    /**
     * Retrieves areas from the "Area" table based on the provided ward ID.
     *
     * @param wardId Ward ID to retrieve areas for.
     * @return List of areas for the specified ward.
     */
    @Query("SELECT * FROM Area WHERE wardId = :wardId AND active = 1")
    abstract suspend fun getAreasByWardId(wardId: Int): List<Area>
    /**
     * Retrieves areas from the "Area" table based on the provided district ID.
     *
     * @param districtId District ID to retrieve areas for.
     * @return List of areas for the specified district.
     */
    @Query("SELECT * FROM Area WHERE districtId = :districtId AND active = 1")
    abstract suspend fun getAreasByDistrictId(districtId: Int): List<Area>
    /**
     * Retrieves area IDs from the "Area" table based on the provided district ID.
     *
     * @param districtId District ID to retrieve area IDs for.
     * @return List of area IDs for the specified district.
     */
    @Query("SELECT id FROM Area WHERE wardId = :districtId")
    abstract suspend fun getAreasIdByDistrictId(districtId: Int): List<Long>
    /**
     * Retrieves an area from the "Area" table based on the provided area ID.
     *
     * @param areaId Area ID to retrieve the area for.
     * @return The area corresponding to the provided area ID.
     */
    @Query("SELECT * FROM Area WHERE id = :areaId  AND active = 1")
    abstract suspend fun getAreasByAreaId(areaId: Int): Area
}
/**
 * Base Data Access Object (DAO) class for common operations.
 */
@Dao
abstract class BaseDao11<T> {
    /**
     * Inserts a list of entities into the corresponding table.
     *
     * @param entity List of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Area>)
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

