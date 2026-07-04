package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount
/**
 * Data Access Object (DAO) for the LSO_Update_Animal table.
 * Provides methods to perform CRUD operations on the LSO_Update_Animal table.
 */
@Dao
abstract class LSOUpdateAnimalCountDao : BaseDao8<LSOUpdateAnimalCount>() {
    /**
     * Retrieves all records from the LSO_Update_Animal table.
     * @return List of [LSOUpdateAnimalCount] objects.
     */
    @Query("SELECT * FROM LSO_Update_Animal")
    abstract suspend fun getAllUpdateAnimals(): List<LSOUpdateAnimalCount>

    /**
     * Deletes all records from the LSO_Update_Animal table.
     */
    @Query("DELETE FROM LSO_Update_Animal")
    abstract suspend fun deleteAllUpdateAnimals()

    /**
     * Gets the count of records in the LSO_Update_Animal table.
     * @return The number of records in the table.
     */
    @Query("SELECT COUNT(*) FROM LSO_Update_Animal")
    abstract suspend fun getRowCount(): Int

    /**
     * Deletes records from the LSO_Update_Animal table based on provided IDs.
     * @param ids List of LRMISNumberofLOS (IDs) to be deleted.
     */
    @Query("DELETE FROM LSO_Update_Animal WHERE LRMISNumberofLOS IN (:ids)")
    abstract suspend fun deleteRecordsByIds(ids: List<String?>)
    /**
     * Retrieves records from the LSO_Update_Animal table based on provided IDs.
     * @param ids List of record IDs to be retrieved.
     * @return List of [LSOUpdateAnimalCount] objects.
     */
    @Query("SELECT * FROM LSO_Update_Animal WHERE id IN (:ids)")
    abstract suspend fun getRecordsByIds(ids: List<Int>): List<LSOUpdateAnimalCount>

    /**
     * Retrieves records from the LSO_Update_Animal table based on LRMIS number and reference ID.
     * @param lrmisNumber LRMIS number of the livestock owner.
     * @param refId Reference ID.
     * @return List of [LSOUpdateAnimalCount] objects.
     */
    @Query("SELECT * FROM LSO_Update_Animal WHERE LRMISNumberofLOS = :lrmisNumber AND refId = :refId")
    abstract  fun getLSOUpdateAnimalsByLRMISNumber(
        lrmisNumber: String,
        refId: Long,
    ): List<LSOUpdateAnimalCount>

    /**
     * Retrieves records from the LSO_Update_Animal table based on reference ID.
     * @param refId Reference ID.
     * @return List of [LSOUpdateAnimalCount] objects.
     */
    @Query("SELECT * FROM LSO_Update_Animal WHERE refId = :refId")
    abstract suspend fun getLSOUpdateAnimalsByRefId(refId: Long): List<LSOUpdateAnimalCount>

    /**
     * Retrieves records from the LSO_Update_Animal table based on LRMIS number.
     * @param lrmisNumberOwner LRMIS number of the livestock owner.
     * @return List of [LSOUpdateAnimalCount] objects.
     */
    @Query("SELECT * FROM LSO_Update_Animal WHERE LRMISNumberofLOS = :lrmisNumberOwner")
    abstract suspend fun getLSOUpdateAnimal(lrmisNumberOwner: String): List<LSOUpdateAnimalCount>

    /**
     * Companion object containing a utility function to extract LRMIS numbers from a list of [LSOUpdateAnimalCount].
     */
    companion object {
        /**
         * Extracts LRMIS numbers from a list of [LSOUpdateAnimalCount].
         * @param lsoUpdateAnimalCount List of [LSOUpdateAnimalCount] objects.
         * @return List of LRMIS numbers.
         */
        fun getLSOUpdate(lsoUpdateAnimalCount: List<LSOUpdateAnimalCount>?): List<String?> {
            return lsoUpdateAnimalCount?.map { it.LRMISNumberofLOS }?.distinct() ?: emptyList()
        }
    }
}
/**
 * Base DAO class providing common operations for Room database entities.
 * @param T The type of the entity.
 */
@Dao
abstract class BaseDao8<T> {

    /**
     * Inserts a list of entities into the database table.
     * @param entity List of entities to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: List<LSOUpdateAnimalCount>)

    /**
     * Updates an entity in the database table.
     * @param entity The entity to be updated.
     */
    @Update
    abstract fun update(entity: T)

    /**
     * Deletes an entity from the database table.
     * @param entity The entity to be deleted.
     */
    @Delete
    abstract fun delete(entity: T)
}

