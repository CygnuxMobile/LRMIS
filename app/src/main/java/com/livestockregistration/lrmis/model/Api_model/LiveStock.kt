package com.livestockregistration.lrmis.model.Api_model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing information about live stock.
 *
 * @property Id Unique identifier for the live stock entry.
 * @property serialNo Serial number of the live stock.
 * @property lrmisNumber LRIMS number associated with the live stock.
 * @property lrmisNumberIdu LRIMS number IDU associated with the live stock.
 * @property categoryID ID of the category to which the live stock belongs.
 * @property categoryName Name of the category to which the live stock belongs.
 * @property animalKindID ID of the animal kind.
 * @property animalKind Name of the animal kind.
 * @property maleCount Number of male live stock.
 * @property femaleCount Number of female live stock.
 * @property lastModifiedDt Last modified date of the live stock entry.
 * @property districtID ID of the district where the live stock is located.
 * @property wardID ID of the ward where the live stock is located.
 * @property areaID ID of the area where the live stock is located.
 */
@Entity(tableName = "live_stock")
data class LiveStock(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @ColumnInfo(name = "serialNo")
    @SerializedName("serialNo") var serialNo: Int? = null,
    @SerializedName("lrmisNumber") var lrmisNumber: String? = null,
    @SerializedName("lrmisNumberIdu") var lrmisNumberIdu: String? = null,
    @SerializedName("categoryID") var categoryID: Int? = null,
    @SerializedName("categoryName") var categoryName: String? = null,
    @SerializedName("animalKindID") var animalKindID: Int? = null,
    @SerializedName("animalKind") var animalKind: String? = null,
    @SerializedName("maleCount") var maleCount: Int? = null,
    @SerializedName("femaleCount") var femaleCount: Int? = null,
    @SerializedName("lastModifiedDt") var lastModifiedDt: String? = null,
    @SerializedName("districtID") var districtID: Int? = null,
    @SerializedName("wardID") var wardID: Int? = null,
    @SerializedName("areaID") var areaID: Int? = null,
) :
    Serializable