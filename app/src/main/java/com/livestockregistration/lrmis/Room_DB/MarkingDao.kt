package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Marking
/**
 * Data Access Object (DAO) for the 'Marking' table.
 * Provides methods to perform CRUD operations on the 'Marking' table.
 */
@Dao
abstract class MarkingDao : BaseDao13<Marking>() {

    /**
     * Retrieves all the records from the 'Marking' table.
     *
     * @return A list of [Marking] objects representing all records in the table.
     */
    @Query("SELECT * FROM Marking")
    abstract suspend fun getAllMarking(): List<Marking>

    /**
     * Deletes all records from the 'Marking' table.
     */
    @Query("DELETE FROM Marking")
    abstract suspend fun deleteAllMarking()

    /**
     * Retrieves the count of records in the 'Marking' table.
     *
     * @return The number of records in the table.
     */
    @Query("SELECT COUNT(*) FROM Marking")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes records from the 'Marking' table based on a list of IDs.
     *
     * @param ids List of IDs to delete.
     */
    @Query("DELETE FROM Marking WHERE id IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)

    /**
     * Retrieves a [Marking] object from the 'Marking' table based on a single ID.
     *
     * @param ids The ID to search for.
     * @return The [Marking] object with the specified ID.
     */
    @Query("SELECT * FROM Marking WHERE id IN (:ids)")
    abstract suspend fun getMarkingByIds(ids: Int): Marking
    /**
     * Deletes a specific record from the 'Marking' table based on the provided parameters.
     *
     * @param lrmisNumberIdu The LRMIS number IDU to match.
     * @param areaID The area ID to match.
     * @param categoryID The category ID to match.
     * @param anilkindID The animal kind ID to match.
     */
    @Query("DELETE FROM Marking WHERE lrmisNumberIdu = :lrmisNumberIdu AND categoryID = :categoryID AND areaID = :areaID AND animalKindID = :anilkindID")
    abstract suspend fun deleteSpecificRecord(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
        anilkindID: Int,
    )

    /**
     * Retrieves a list of [Marking] objects from the 'Marking' table based on the provided parameters.
     *
     * @param lrmisNumberIdu The LRMIS number IDU to match.
     * @param areaID The area ID to match.
     * @param categoryID The category ID to match.
     * @return A list of [Marking] objects matching the specified parameters.
     */
    @Query("SELECT * FROM Marking WHERE lrmisNumberIdu = :lrmisNumberIdu AND areaID = :areaID AND categoryID = :categoryID")
    abstract suspend fun getMarkingByLRMIS_Area_Category(
        lrmisNumberIdu: String,
        areaID: Int,
        categoryID: Int,
    ): List<Marking>
}

/**
 * Base Data Access Object (DAO) class providing common CRUD operations.
 *
 * @param T The type of entity.
 */
@Dao
abstract class BaseDao13<T> {
    /**
     * Inserts a list of entities into the corresponding table.
     *
     * @param entity List of entities to insert.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Marking>)

    /**
     * Updates an entity in the corresponding table.
     *
     * @param entity The entity to update.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the corresponding table.
     *
     * @param entity The entity to delete.
     */
    @Delete
    abstract fun delete(entity: T)
}

