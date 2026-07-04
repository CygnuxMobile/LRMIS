package com.livestockregistration.lrmis.Room_DB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.livestockregistration.lrmis.model.Api_model.User
/**
 * Data Access Object (DAO) for managing User entities in the database.
 *
 * This class provides methods for performing CRUD operations on the User table.
 */
@Dao
abstract class UserDao : BaseDao<User?>() {
    /**
     * Retrieves all users from the User table.
     *
     * @return A list of all users in the table.
     */
    @Query("SELECT * FROM User")
    abstract fun getAllUsers(): List<User>
    /**
     * Checks if a user with the given [userName] and [password] exists in the User table.
     *
     * @param userName The username of the user.
     * @param password The password of the user.
     * @return The user entity if found, null otherwise.
     */
    @Query("SELECT * FROM User WHERE userID = :userName AND password = :password AND active == 1")
    abstract fun check_User_Pass_inTB(userName: String, password: String): User?
    /**
     * Inserts or replaces users in the User table.
     *
     * @param user The list of users to be inserted or replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertUser(user: List<User>)
    /**
     * Updates users in the User table.
     *
     * @param user The list of users to be updated.
     */
    @Update
    abstract fun updateUser(user: List<User>)
    /**
     * Deletes users from the User table.
     *
     * @param user The list of users to be deleted.
     */
    @Delete
    abstract fun deleteUser(user: List<User>)
    /**
     * Deletes records from the User table based on a list of user IDs.
     *
     * @param ids The list of user IDs to be deleted.
     */
    @Query("DELETE FROM User WHERE userID IN (:ids)")
    abstract fun deleteRecordsByIds(ids: List<String?>)
    /**
     * Checks if there is any data in the User table.
     *
     * @return The count of records in the User table.
     */
    // count data in table for table empty or not
    @Query("SELECT COUNT(*) FROM User")
    abstract fun hasData(): Int
    /**
     * Checks if there is any data in the User table.
     *
     * @return `true` if there is data, `false` otherwise.
     */
    fun isDataAvailable(): Boolean {
        return hasData() > 0
    }

    /**
     * Retrieves a user from the database based on the provided userID.
     *
     * @param userID The unique identifier of the user to retrieve.
     * @return The User object corresponding to the given userID, or null if not found.
     */

    @Query("SELECT serialNo FROM User WHERE userID = :userID")
    abstract suspend fun  getIdNumberByUserId(userID: String): String
    @Query("SELECT designation FROM User WHERE userID = :userID")
    abstract suspend fun  getUserByUserDesignation(userID: String): String

    @Query("SELECT * FROM User WHERE userID = :userID")
    abstract suspend fun getUserByUserID(userID: String): User?
}

@Dao
abstract class BaseDao<T> {
    @Update
    abstract fun update(entity: T)

    @Delete
    abstract fun delete(entity: T)
}
