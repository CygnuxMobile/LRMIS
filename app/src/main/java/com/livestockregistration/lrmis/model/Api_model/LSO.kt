package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing a Live Stock Owner (LSO).
 *
 * @property Id The primary key and auto-generated ID for the LSO.
 * @property lsoId The LSO ID.
 * @property lrmisNumber The LRMIS number associated with the LSO.
 * @property lrmisNumberIdu The LRMIS number IDU associated with the LSO.
 * @property categoryID The category ID of the LSO.
 * @property name The name of the LSO.
 * @property districtID The district ID where the LSO is located.
 * @property districtName The name of the district where the LSO is located.
 * @property wardID The ward ID where the LSO is located.
 * @property wardName The name of the ward where the LSO is located.
 * @property areaID The area ID where the LSO is located.
 * @property areaName The name of the area where the LSO is located.
 * @property lsDistrictID The district ID specific to the LSO.
 * @property lsDistrictName The name of the district specific to the LSO.
 * @property lsWardID The ward ID specific to the LSO.
 * @property lsWardName The name of the ward specific to the LSO.
 * @property lsAreaID The area ID specific to the LSO.
 * @property lsAreaName The name of the area specific to the LSO.
 * @property createdBy The user who created the LSO.
 * @property createdDt The date when the LSO was created.
 * @property lastModifiedBy The user who last modified the LSO.
 * @property lastModifiedDt The date when the LSO was last modified.
 * @property active Indicates whether the LSO is active or not.
 * @property lrmisNumberChief The chief LRMIS number associated with the LSO.
 * @property categoryName The category name of the LSO.
 */
@Entity(tableName = "LSO")
data class LSO(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("lsoId"                      ) var lsoId                      : Int?     = null,
    @SerializedName("lrmisNumber"                ) var lrmisNumber                : String?  = null,
    @SerializedName("lrmisNumberIdu"             ) var lrmisNumberIdu             : String?  = null,
    @SerializedName("categoryID"                 ) var categoryID                 : Int?     = null,
    @SerializedName("name"                       ) var name                       : String?  = null,
    @SerializedName("districtID"                 ) var districtID                 : Int?     = null,
    @SerializedName("districtName"               ) var districtName               : String?  = null,
    @SerializedName("wardID"                     ) var wardID                     : Int?     = null,
    @SerializedName("wardName"                   ) var wardName                   : String?  = null,
    @SerializedName("areaID"                     ) var areaID                     : Int?     = null,
    @SerializedName("areaName"                   ) var areaName                   : String?  = null,
    @SerializedName("lsDistrictID"               ) var lsDistrictID               : Int?     = null,
    @SerializedName("lsDistrictName"             ) var lsDistrictName             : String?  = null,
    @SerializedName("lsWardID"                   ) var lsWardID                   : Int?     = null,
    @SerializedName("lsWardName"                 ) var lsWardName                 : String?  = null,
    @SerializedName("lsAreaID"                   ) var lsAreaID                   : Int?     = null,
    @SerializedName("lsAreaName"                 ) var lsAreaName                 : String?  = null,
    @SerializedName("createdBy"                  ) var createdBy                  : String?  = null,
    @SerializedName("createdDt"                  ) var createdDt                  : String?  = null,
    @SerializedName("lastModifiedBy"             ) var lastModifiedBy             : String?  = null,
    @SerializedName("lastModifiedDt"             ) var lastModifiedDt             : String?  = null,
    @SerializedName("active"                     ) var active                     : Boolean? = null,
    @SerializedName("lrmisNumberChief"           ) var lrmisNumberChief           : String?  = null,
    @SerializedName("categoryName"               ) var categoryName               : String?  = null
): Serializable