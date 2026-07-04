package com.livestockregistration.lrmis.model

import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing information about livestock species.
 *
 * @param Id The unique identifier for the livestock species.
 * @param livestockspecies The name of the livestock species.
 * @param AnimalKindID The identifier for the animal kind associated with the species.
 * @param gender The gender of the livestock.
 * @param ageDd The age of the livestock in days.
 * @param ageMm The age of the livestock in months.
 * @param ageYy The age of the livestock in years.
 * @param color The color of the livestock.
 * @param babeisiNo The Babeisi number associated with the livestock.
 * @param description Additional description or information about the livestock.
 * @param isSelected Flag indicating whether the livestock is selected.
 * @param timestamp The timestamp representing the time of creation or last modification.
 * @param allowEdit Flag indicating whether editing is allowed for the livestock.
 */
data class LivestockSpecies(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("livestockspecies") var livestockspecies: String? = null,
    @SerializedName("AnimalKindID") var AnimalKindID: Int? = null,
    @SerializedName("gender") var gender: String? = null,
    @SerializedName("age_dd") var ageDd: String? = null,
    @SerializedName("age_mm") var ageMm: String? = null,
    @SerializedName("age_yy") var ageYy: String? = null,
//    @SerializedName("color") var color: String? = null,
    @SerializedName("babeisiNo") var babeisiNo: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("isSelected") var isSelected: Boolean? = false,
    @SerializedName("timestamp") var timestamp: Long? = null,
    @SerializedName("allowEdit") var allowEdit: Boolean? = null,
    @SerializedName("color") var color: String? = null,
    @SerializedName("isColorValid") var isColorValid: Boolean? = false,
    @SerializedName("markingStatus") var markingStatus: Boolean? = null,

    ) : Serializable {

    constructor(original: LivestockSpecies) : this(
        original.Id,
        original.livestockspecies,
        original.AnimalKindID,
        original.gender,
        original.ageDd,
        original.ageMm,
        original.ageYy,
//        original.color,
        original.babeisiNo,
        original.description,
        original.isSelected,
        original.timestamp,
        original.allowEdit,
        original.color,
        original.isColorValid,
        original.markingStatus
    )
    }