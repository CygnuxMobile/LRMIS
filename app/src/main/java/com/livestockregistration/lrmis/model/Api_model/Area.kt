package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
/**
 * Data class representing an area with associated information.
 *
 * @param DBId The auto-generated primary key for the area in the database.
 * @param id The unique identifier for the area.
 * @param name The name of the area.
 * @param districtId The unique identifier for the district to which the area belongs.
 * @param districtName The name of the district to which the area belongs.
 * @param wardId The unique identifier for the ward to which the area belongs.
 * @param wardName The name of the ward to which the area belongs.
 * @param code The area code.
 * @param active Indicates whether the area is currently active.
 * @param isChecked Indicates whether the area is checked (used in UI, not stored in the database).
 */
@Entity(tableName = "Area")
data class Area(
    @PrimaryKey(autoGenerate = true) val DBId: Long,
    @SerializedName("id"           ) var id           : Int?     = null,
    @SerializedName("name"         ) var name         : String?  = null,
    @SerializedName("districtId"   ) var districtId   : Int?     = null,
    @SerializedName("districtName" ) var districtName : String?  = null,
    @SerializedName("wardId"       ) var wardId       : Int?     = null,
    @SerializedName("wardName"     ) var wardName     : String?  = null,
    @SerializedName("code"         ) var code         : String?  = null,
    @SerializedName("active"       ) var active       : Boolean? = null,
    var isChecked: Boolean? = null,
)