package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.Category
/**
 * Data Access Object (DAO) for accessing and managing [Category] entities in the database.
 */
@Dao
abstract class CategoryDao : BaseDao9<Category>() {
    /**
     * Retrieves all categories from the database.
     *
     * @return List of [Category] objects.
     */
    @Query("SELECT * FROM Category")
    abstract suspend fun getAllCategories(): List<Category>
    /**
     * Deletes all categories from the database.
     */
    @Query("DELETE FROM Category")
    abstract suspend fun deleteAllCategories()
    /**
     * Retrieves the number of rows in the Category table.
     *
     * @return The number of rows in the Category table.
     */
    @Query("SELECT COUNT(*) FROM Category")
    abstract suspend fun getRowCount(): Int
    /**
     * Deletes records with the specified IDs from the Category table.
     *
     * @param ids List of category IDs to be deleted.
     */
    @Query("DELETE FROM Category WHERE code IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<Int?>)
    /**
     * Retrieves a category by its ID from the Category table.
     *
     * @param ids The ID of the category to retrieve.
     * @return The [Category] object with the specified ID.
     */
    @Query("SELECT * FROM Category WHERE code IN (:ids)")
    abstract suspend fun getCategoryByIds(ids: Int): Category
}
/**
 * Base Data Access Object (DAO) providing common CRUD operations.
 */
@Dao
abstract class BaseDao9<T> {
    /**
     * Inserts a list of entities into the database.
     *
     * @param entity List of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<Category>)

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

