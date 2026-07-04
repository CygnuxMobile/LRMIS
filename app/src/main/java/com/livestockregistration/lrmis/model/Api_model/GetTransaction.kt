package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Represents a transaction for getting information about an animal.
 *
 * @property animalKindID The ID of the animal kind.
 * @property animalKind The type or species of the animal.
 * @property gender The gender of the animal.
 * @property ageDD The day component of the animal's age.
 * @property ageMM The month component of the animal's age.
 * @property ageYY The year component of the animal's age.
// * @property color The color code of the animal.
 * @property babeisiNo The unique identifier for the animal.
 * @property descr A description or additional information about the animal.
 * @property allowEdit A flag indicating whether editing is allowed for this transaction.
 */
class GetTransaction(
    @SerializedName("animalKindID") var animalKindID: Int? = null,
    @SerializedName("animalKind") var animalKind: String? = null,
    @SerializedName("gender") var gender: String? = null,
    @SerializedName("age_DD") var ageDD: Int? = null,
    @SerializedName("age_MM") var ageMM: Int? = null,
    @SerializedName("age_YY") var ageYY: Int? = null,
    @SerializedName("areaID") var areaID: Int? = 0,
//    @SerializedName("colorCode") var colorCode: String? = null,
    @SerializedName("babeisiNo") var babeisiNo: String? = null,
    @SerializedName("descr") var descr: String? = null,
    @SerializedName("allowEdit") var allowEdit: Boolean? = null,
    @SerializedName("colorName") var colorName: String? = null,
    @SerializedName("markingStatus"   ) var markingStatus   : Boolean? = null,
    @SerializedName("lastMarkingDate" ) var lastMarkingDate : String?  = null
) : Serializable