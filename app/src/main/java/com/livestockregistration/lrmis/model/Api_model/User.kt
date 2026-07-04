package com.livestockregistration.lrmis.model.Api_model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.livestockregistration.lrmis.Common.MenuAccessForMobConverter

/**
 * Data class representing a user.
 *
 * @property Id Auto-generated primary key for the user.
 * @property userID Unique identifier for the user.
 * @property password User's password.
 * @property isPasswordChanged Indicates whether the user has changed their password.
 * @property createdBy The creator of the user.
 * @property createdDt The timestamp when the user was created.
 * @property lastModifiedBy The last person who modified the user.
 * @property lastModifiedDt The timestamp of the last modification to the user.
 * @property active Indicates whether the user is active.
 */

@Entity(tableName = "User")
@TypeConverters(MenuAccessForMobConverter::class)
data class User(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @ColumnInfo(name = "userID")
    @SerializedName("userID"                 ) var userID: String?  = null,
    @SerializedName("password"               ) var password: String?  = null,
    @SerializedName("isPasswordChanged"      ) var isPasswordChanged: Boolean? = null,
    @SerializedName("createdBy"              ) var createdBy: String?  = null,
    @SerializedName("createdDt"              ) var createdDt: String?  = null,
    @SerializedName("lastModifiedBy"         ) var lastModifiedBy: String?  = null,
    @SerializedName("lastModifiedDt"         ) var lastModifiedDt: String?  = null,
    @SerializedName("active"                 ) var active: Boolean? = null,
    @SerializedName("designation"            ) var designation: String?  = null,
    @SerializedName("identificationNumber"   ) var identificationNumber: String?  = null,
    @SerializedName("babeisiNumber"          ) var babeisiNumber: String?  = null,
    @SerializedName("menuAccessForMob"       ) var menuAccessForMob: List<MenuAccessForMob>? = listOf(),
    @SerializedName("serialNo"               ) var serialNo: String?  = null,
) {
    /**
     * Convert [User] object to JSON string.
     *
     * @param value The [User] object to convert.
     * @return JSON string representation of the [User].
     */
    @TypeConverter
    fun toJson(value: User): String? {
        val gson = Gson()
        return gson.toJson(value)
    }
    /**
     * Convert JSON string to [User] object.
     *
     * @param value The JSON string to convert.
     * @return [User] object parsed from the JSON string.
     */
    @TypeConverter
    fun fromJson(value: String?): User {
        val gson = Gson()
        return gson.fromJson(value, object : TypeToken<User>() {}.type)
    }
}