package com.livestockregistration.lrmis.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing the Live Stock Owner (LSO) Update entity.
 *
 * @param Id The unique identifier for the LSO Update.
 * @param LRMISNumberofChief Number of Chiefs associated with the LSO Update.
 * @param LRMISNumberofLOS Number of Live Stock Owners (LSOs) associated with the LSO Update.
 * @param UpdateBy The user who performed the update.
 * @param LastUpdateDate The date of the last update.
 * @param PageNo The page number related to the update.
 * @param StockBookletNo The booklet number related to the update.
 * @param isChiefVerified Indicates whether the Chief has verified the update.
 * @param uploadStatus The status of the upload process.
 * @param whichModule The module type. 0 represents Livestock Update (First), and 1 represents Marking Transaction (Third).
 * @param areaID The ID of the area associated with the update.
 * @param categoryID The ID of the category associated with the update.
 * @param Photo The photo associated with the update.
 * @param LSUpdate List of Live Stock Owner Update Animal Count entities.
 */
@Entity(tableName = "LSO_Update")
data class LSOUpdate(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("LRMISNumberofChief") var LRMISNumberofChief: String? = null,
    @SerializedName("LRMISNumberofLOS") var LRMISNumberofLOS: String? = null,
    @SerializedName("UpdateBy") var UpdateBy: String? = null,
    @SerializedName("LastUpdateDate") var LastUpdateDate: String? = null,
    @SerializedName("Date") var Date: String? = null,
    @SerializedName("PageNo") var PageNo: String? = null,
    @SerializedName("StockBookletNo") var StockBookletNo: String? = null,
    @SerializedName("isChiefVerified") var isChiefVerified: Boolean? = false,
    @SerializedName("uploadStatus") var uploadStatus: Int? = 0,
    @SerializedName("whichModule") var whichModule: Int? = 0, // 0 -> Livestock Update(First) &&  1 -> Marking Transaction (Third)
    @SerializedName("areaID") var areaID: Int? = 0,
    @SerializedName("categoryID") var categoryID: Int? = 0,
    @SerializedName("Photo") var Photo: String? = null,
    @SerializedName("isPhotoUpload") var isPhotoUpload: Boolean? = false,
    @SerializedName("LSUpdate") var LSUpdate: List<LSOUpdateAnimalCount> = arrayListOf(),
) : Serializable {
    /**
     * Calculate the total decrease in animal count.
     *
     * @return The total decrease.
     */
    fun getTotalDecrease(): Int {
        var totalDecMale = 0
        var totalDecFemale = 0

        for (animalCount in LSUpdate) {
            totalDecMale += animalCount.DecMale ?: 0
            totalDecFemale += animalCount.DecFemale ?: 0
        }
        val totalDecrease = totalDecMale + totalDecFemale
        return totalDecrease;
    }
    /**
     * Calculate the total increase in animal count.
     *
     * @return The total increase.
     */
    fun getTotalIncrease(): Int {
        var totalIncMale = 0
        var totalIncFemale = 0

        for (animalCount in LSUpdate) {
            totalIncMale += animalCount.IncMale ?: 0
            totalIncFemale += animalCount.IncFemale ?: 0
        }
        val totalIncrease = totalIncMale + totalIncFemale
        return totalIncrease;
    }

    companion object {
        /**
         * Convert a list of LSO Updates to JSON format.
         *
         * @param lsoUpdateList The list of LSO Updates.
         * @return The JSON representation of the list.
         */
        fun getJSON(lsoUpdateList: List<LSOUpdate>): String {
            val gson = Gson()
            return try {
                gson.toJson(lsoUpdateList)
            } catch (e: Exception) {
                e.printStackTrace() // Handle the exception as needed
                ""
            }
        }
    }


}