package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Cattle
/**
 * Data Access Object (DAO) for the 'Cattle' entity. This class provides methods to interact
 * with the underlying database table and perform CRUD operations for the 'Cattle' entity.
 */
@Dao
abstract class CattleDao : BaseDao1<Cattle>() {
    /**
     * Retrieves all cattle records from the 'Cattle' table.
     *
     * @return List of [Cattle] objects representing all cattle records.
     */
    @Query("SELECT * FROM Cattle")
    abstract fun getAllCattle(): List<Cattle>
    /**
     * Deletes all cattle records from the 'Cattle' table.
     */
    @Query("DELETE FROM Cattle")
    abstract suspend fun deleteAllCattle()
    /**
     * Retrieves the count of cattle records in the 'Cattle' table.
     *
     * @return The count of cattle records.
     */
    @Query("SELECT COUNT(*) FROM Cattle")
    abstract suspend fun getCount(): Int
    /**
     * Deletes cattle records with specified IDs from the 'Cattle' table.
     *
     * @param ids List of [Int] representing the IDs of cattle records to be deleted.
     */
    @Query("DELETE FROM Cattle WHERE animalKindID IN (:ids)")
    abstract fun deleteRecordsByIds(ids: List<Int?>)
    /**
     * Retrieves all active cattle records from the 'Cattle' table.
     *
     * @param isActive Flag indicating whether to retrieve active cattle records (default is true).
     * @return List of [Cattle] objects representing all active cattle records.
     */
    @Query("SELECT * FROM Cattle WHERE active = :isActive")
    abstract suspend fun getAllActiveCattle(isActive: Boolean = true): List<Cattle>


    @Query("SELECT * FROM Cattle WHERE animalKindID IN (:animalKindIds)")
    abstract suspend fun getCattleByAnimalKindIds(animalKindIds: List<Int?>): List<Cattle>
}
/**
 * Abstract base class for Data Access Objects (DAOs). It provides common methods for inserting,
 * updating, and deleting entities in the underlying database.
 *
 * @param T The type of entity for which the DAO is defined.
 */
@Dao
abstract class BaseDao1<T> {
    /**
     * Inserts a list of entities into the database table.
     *
     * @param entity List of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Cattle>)

    /**
     * Updates an entity in the database table.
     *
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the database table.
     *
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}