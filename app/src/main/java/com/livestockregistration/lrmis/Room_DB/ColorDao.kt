package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Color
/**
 * Data Access Object (DAO) for the Color table.
 *
 * This class provides methods to interact with the Color table in the database.
 */
@Dao
abstract class ColorDao : BaseDao10<Color>() {
    /**
     * Retrieves all colors from the Color table.
     *
     * @return List of [Color] objects representing all colors in the table.
     */
    @Query("SELECT * FROM Color")
    abstract suspend fun getAllColors(): List<Color>

    /**
     * Deletes all records from the Color table.
     */
    @Query("DELETE FROM Color")
    abstract suspend fun deleteAllColors()

    /**
     * Retrieves the number of rows in the Color table.
     *
     * @return The count of rows in the Color table.
     */
    @Query("SELECT COUNT(*) FROM Color")
    abstract suspend fun getRowCount(): Int
    /**
     * Deletes records from the Color table by their IDs.
     *
     * @param ids List of [Int] representing the IDs of the records to be deleted.
     */
    @Query("DELETE FROM Color WHERE id IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)
    /**
     * Retrieves records from the Color table by their IDs.
     *
     * @param ids List of [Int] representing the IDs of the records to be retrieved.
     * @return List of [Color] objects representing the records with the specified IDs.
     */
    @Query("SELECT * FROM Color WHERE id IN (:ids)")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<Color>
}

/**
 * Base Data Access Object (DAO) class.
 *
 * This class provides common CRUD operations for database entities.
 *
 * @param T The type of the entity.
 */
@Dao
abstract class BaseDao10<T> {
    /**
     * Inserts a list of entities into the database.
     *
     * @param entity List of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Color>)

    /**
     * Updates an entity in the database.
     *
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the database.
     *
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}

