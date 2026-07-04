package com.livestockregistration.lrmis.model.Api_model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing information about a Chief.
 *
 * @property Id The unique identifier for the Chief (auto-generated).
 * @property chiefId The Chief's ID.
 * @property lrmisNumber The LRMIS number associated with the Chief.
 * @property districtID The ID of the district where the Chief is located.
 * @property districtName The name of the district where the Chief is located.
 * @property wardID The ID of the ward where the Chief is located.
 * @property wardName The name of the ward where the Chief is located.
 * @property areaID The ID of the area where the Chief is located.
 * @property areaName The name of the area where the Chief is located.
 * @property createdBy The username of the person who created the Chief entry.
 * @property createdDt The date and time when the Chief entry was created.
 * @property lastModifiedBy The username of the person who last modified the Chief entry.
 * @property lastModifiedDt The date and time when the Chief entry was last modified.
 * @property active Indicates whether the Chief is active or not.
 * @property offlineRegistrationNo The offline registration number associated with the Chief.
 * @property offlineRegistrationNoIdu The offline registration number IDU associated with the Chief.
 * @property identificationTypeId The type of identification used for the Chief.
 * @property identificationNumber The identification number associated with the Chief.
 */
@Entity(tableName = "Chief")
class Chief (
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @ColumnInfo(name = "chiefId")
    @SerializedName("chiefId"                  ) var chiefId                  : Int?     = null,
    @SerializedName("lrmisNumber"              ) var lrmisNumber              : String?  = null,
    @SerializedName("districtID"               ) var districtID               : Int?     = null,
    @SerializedName("districtName"             ) var districtName             : String?  = null,
    @SerializedName("wardID"                   ) var wardID                   : Int?     = null,
    @SerializedName("wardName"                 ) var wardName                 : String?  = null,
    @SerializedName("areaID"                   ) var areaID                   : Int?     = null,
    @SerializedName("areaName"                 ) var areaName                 : String?  = null,
    @SerializedName("createdBy"                ) var createdBy                : String?  = null,
    @SerializedName("createdDt"                ) var createdDt                : String?  = null,
    @SerializedName("lastModifiedBy"           ) var lastModifiedBy           : String?  = null,
    @SerializedName("lastModifiedDt"           ) var lastModifiedDt           : String?  = null,
    @SerializedName("active"                   ) var active                   : Boolean? = null,
    @SerializedName("offlineRegistrationNo"    ) var offlineRegistrationNo    : String?  = null,
    @SerializedName("offlineRegistrationNoIdu" ) var offlineRegistrationNoIdu : String?  = null,
    @SerializedName("identificationTypeId"     ) var identificationTypeId     : String?  = null,
    @SerializedName("identificationNumber"     ) var identificationNumber     : String?  = null,
    @SerializedName("chiefName"                ) var chiefName                : String?  = null,
    @SerializedName("serialNo"                 ) var serialNo                 : String?  = null
): Serializable