package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Represents a Ward entity.
 *
 * @property DBId The auto-generated primary key for the database.
 * @property id The unique identifier for the ward.
 * @property name The name of the ward.
 * @property districtId The unique identifier of the district to which the ward belongs.
 * @property districtName The name of the district to which the ward belongs.
 * @property code The code associated with the ward.
 * @property active Indicates whether the ward is active or not.
 */
@Entity(tableName = "Ward")
data class Ward(
    @PrimaryKey(autoGenerate = true) val DBId: Long,
    @SerializedName("id"           ) var id           : Int?     = null,
    @SerializedName("name"         ) var name         : String?  = null,
    @SerializedName("districtId"   ) var districtId   : Int?     = null,
    @SerializedName("districtName" ) var districtName : String?  = null,
    @SerializedName("code"         ) var code         : String?  = null,
    @SerializedName("active"       ) var active       : Boolean? = null
)