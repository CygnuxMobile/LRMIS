package com.livestockregistration.lrmis.model

import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing a Livestock Transaction model.
 *
 * @property Id The primary key for the transaction.
 * @property FirstOwnerLRMISIdu The LRMIS ID of the first owner.
 * @property FirstOwnerAreaId The area ID of the first owner.
 * @property FirstOwnerCategoryId The category ID of the first owner.
 * @property SecondOwnerLRMISIdu The LRMIS ID of the second owner.
 * @property SecondOwnerAreaId The area ID of the second owner.
 * @property SecondOwnerCategoryId The category ID of the second owner.
 * @property isNewUser A flag indicating whether the user is new.
 * @property name The name associated with the transaction.
 * @property districtID The district ID related to the transaction.
 * @property idNumber The ID number associated with the transaction.
 * @property ChiefLRMISIdu The LRMIS ID of the chief.
 * @property attachment The attachment related to the transaction.
 * @property verificationNumber The verification number associated with the transaction.
 * @property reasonForIssuing The reason for issuing the transaction.
 * @property LivestockSpecies The list of livestock species associated with the transaction.
 */
data class LivestockTransactionModel(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("FirstOwnerLRMISIdu") var FirstOwnerLRMISIdu: String? = null,
    @SerializedName("FirstOwnerAreaId") var FirstOwnerAreaId: Int? = null,
    @SerializedName("FirstOwnerCategoryId") var FirstOwnerCategoryId: Int? = null,
    @SerializedName("SecondOwnerLRMISIdu") var SecondOwnerLRMISIdu: String? = null,
    @SerializedName("SecondOwnerAreaId") var SecondOwnerAreaId: Int? = null,
    @SerializedName("SecondOwnerCategoryId") var SecondOwnerCategoryId: Int? = null,
    @SerializedName("isNewUser") var isNewUser: Boolean? = false,
    @SerializedName("name") var name: String? = "",
    @SerializedName("districtID") var districtID: Int? = 0,
    @SerializedName("idNumber") var idNumber: String? = "",
    @SerializedName("phone_number") var phone_number : String? = "",
    @SerializedName("age_above_16") var age_above_16 : Boolean? = false,
    @SerializedName("ttNumber") var ttNumber : String? = "",
    @SerializedName("surName") var surName : String? = "",
    @SerializedName("dateOfBirth") var dateOfBirth : String? = "",
    @SerializedName("gender") var gender : String? = "",
    @SerializedName("ChiefLRMISIdu") var ChiefLRMISIdu: String? = null,
    @SerializedName("attachment") var attachment: String? = null,
    @SerializedName("verificationNumber") var verificationNumber: String? = null,
    @SerializedName("reasonForIssuing") var reasonForIssuing: String? = null,
    @SerializedName("LivestockSpecies") var LivestockSpecies: List<LivestockSpecies> = arrayListOf(),
) : Serializable {

    companion object {
        /**
         * Get JSON representation of a list of LivestockTransactionModel.
         *
         * @param lsoUpdateTransactionList The list of LivestockTransactionModel to convert to JSON.
         * @return JSON representation of the input list.
         */
        fun getJSON(lsoUpdateTransactionList: List<LivestockTransactionModel>): String {
            val gson = Gson()
            return try {
                gson.toJson(lsoUpdateTransactionList)
            } catch (e: Exception) {
                e.printStackTrace() // Handle the exception as needed
                ""
            }
        }
    }

}