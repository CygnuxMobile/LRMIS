package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing Livestock Summary.
 *
 * This class is used to store information related to livestock summary, including livestock numbers,
 * category details, transaction date, stock booklet number, and location details.
 *
 * @property Id Auto-generated primary key for the livestock summary.
 * @property lrmisNumber LRIMS number associated with the livestock summary.
 * @property lrmisNumberIdu LRIMS number IDU associated with the livestock summary.
 * @property categoryID ID of the category associated with the livestock summary.
 * @property categoryName Name of the category associated with the livestock summary.
 * @property animalKindID ID of the animal kind associated with the livestock summary.
 * @property animalKind Name of the animal kind associated with the livestock summary.
 * @property initCount Initial count of livestock.
 * @property maleCount Count of male livestock.
 * @property femaleCount Count of female livestock.
 * @property total Total count of livestock.
 * @property transactionDate Date of the livestock transaction.
 * @property stockBookletNumber Stock booklet number associated with the livestock summary.
 * @property pageNumber Page number associated with the livestock summary.
 * @property districtID ID of the district where the livestock transaction occurred.
 * @property wardID ID of the ward where the livestock transaction occurred.
 * @property areaID ID of the area where the livestock transaction occurred.
 */
@Entity(tableName = "Livestock_Summary")
data class LiveStockSummary(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("lrmisNumber") var lrmisNumber: String? = null,
    @SerializedName("lrmisNumberIdu") var lrmisNumberIdu: String? = null,
    @SerializedName("categoryID") var categoryID: Int? = null,
    @SerializedName("categoryName") var categoryName: String? = null,
    @SerializedName("animalKindID") var animalKindID: Int? = null,
    @SerializedName("animalKind") var animalKind: String? = null,
    @SerializedName("initCount") var initCount: Int? = 0,
    @SerializedName("maleCount") var maleCount: Int? = 0,
    @SerializedName("femaleCount") var femaleCount: Int? = 0,
    @SerializedName("total") var total: Int? = 0,
    @SerializedName("transactionDate") var transactionDate: String? = null,
    @SerializedName("stockBookletNumber") var stockBookletNumber: String? = null,
    @SerializedName("pageNumber") var pageNumber: String? = null,
    @SerializedName("districtID") var districtID: Int? = null,
    @SerializedName("wardID") var wardID: Int? = null,
    @SerializedName("areaID") var areaID: Int? = null,
) : Serializable