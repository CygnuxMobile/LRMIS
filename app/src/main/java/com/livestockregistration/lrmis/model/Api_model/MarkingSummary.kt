package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing a summary of marking information.
 *
 * @property Id The unique identifier of the marking summary.
 * @property id The ID of the marking summary.
 * @property markingDate The date of the marking.
 * @property lrmisNumber The LRMIS number associated with the marking summary.
 * @property lrmisNumberIdu The LRMIS number IDU associated with the marking summary.
 * @property categoryID The category ID associated with the marking summary.
 * @property categoryName The name of the category associated with the marking summary.
 * @property animalKindID The animal kind ID associated with the marking summary.
 * @property animalKind The name of the animal kind associated with the marking summary.
 * @property maleCount The count of male animals in the marking summary.
 * @property maleMarkedCount The count of male animals marked in the marking summary.
 * @property femaleCount The count of female animals in the marking summary.
 * @property femaleMarkedCount The count of female animals marked in the marking summary.
 * @property markedBy The name of the person who marked the animals.
 * @property areaID The area ID associated with the marking summary.
 * @property wardID The ward ID associated with the marking summary.
 * @property districtID The district ID associated with the marking summary.
 * @property reason The reason for marking the animals.
 */
@Entity(tableName = "Marking_Summary")
data class MarkingSummary(
    @PrimaryKey(autoGenerate = true) val DBId: Long,
    @SerializedName("id"                ) var id                : Int?    = null,
    @SerializedName("markingDate"       ) var markingDate       : String? = null,
    @SerializedName("lrmisNumber"       ) var lrmisNumber       : String? = null,
    @SerializedName("lrmisNumberIdu"    ) var lrmisNumberIdu    : String? = null,
    @SerializedName("categoryID"        ) var categoryID        : Int?    = null,
    @SerializedName("categoryName"      ) var categoryName      : String? = null,
    @SerializedName("animalKindID"      ) var animalKindID      : Int?    = null,
    @SerializedName("animalKind"        ) var animalKind        : String? = null,
    @SerializedName("maleCount"         ) var maleCount         : Int?    = null,
    @SerializedName("maleMarkedCount"   ) var maleMarkedCount   : Int?    = null,
    @SerializedName("femaleCount"       ) var femaleCount       : Int?    = null,
    @SerializedName("femaleMarkedCount" ) var femaleMarkedCount : Int?    = null,
    @SerializedName("markedBy"          ) var markedBy          : String? = null,
    @SerializedName("areaID"            ) var areaID            : Int?    = null,
    @SerializedName("wardID"            ) var wardID            : Int?    = null,
    @SerializedName("districtID"        ) var districtID        : Int?    = null,
    @SerializedName("reason"            ) var reason            : String? = null
) : Serializable