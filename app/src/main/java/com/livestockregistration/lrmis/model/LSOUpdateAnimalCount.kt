package com.livestockregistration.lrmis.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing the Live Stock Owner (LSO) update for animal count.
 *
 * @property Id Unique identifier for the LSO update.
 * @property refId Reference identifier.
 * @property AnimalKind Kind of the animal.
 * @property animalKindID ID of the animal kind.
 * @property categoryID ID of the category.
 * @property categoryName Name of the category.
 * @property CreatedDate Date when the record was created.
 * @property LastModifyDate Date when the record was last modified.
 * @property SerialNo Serial number.
 * @property MaleCount Count of male animals.
 * @property FemaleCount Count of female animals.
 * @property LRMISNumberofLOS LRMIS (Livestock Risk Management Information System) number of the Live Stock Owner.
 * @property IncreaseReason Reason for increase in count.
 * @property DecreaseReason Reason for decrease in count.
 * @property IncMale Increment in male count.
 * @property IncFemale Increment in female count.
 * @property DecMale Decrement in male count.
 * @property DecFemale Decrement in female count.
 * @property LastModifyby Last user who modified the record.
 */
@Entity(tableName = "LSO_Update_Animal")
data class LSOUpdateAnimalCount(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("refId") var refId: Long? = 0,
    @SerializedName("AnimalKind") var AnimalKind: String? = null,
    @SerializedName("animalKindID") var animalKindID: Int? = 0,
    @SerializedName("categoryID") var categoryID: Int? = 0,
    @SerializedName("categoryName") var categoryName: String? = null,
    @SerializedName("CreatedDate") var CreatedDate: String? = null,
    @SerializedName("LastModifyDate") var LastModifyDate: String? = null,
    @SerializedName("SerialNo") var SerialNo: String? = "0",
    @SerializedName("MaleCount") var MaleCount: String? = "0",
    @SerializedName("FemaleCount") var FemaleCount: String? = "0",
    @SerializedName("LRMISNumberofLOS") var LRMISNumberofLOS: String? = null,
    @SerializedName("IncreaseReason") var IncreaseReason: String? = null,
    @SerializedName("DecreaseReason") var DecreaseReason: String? = null,
    @SerializedName("IncMale") var IncMale: Int? = 0,
    @SerializedName("IncFemale") var IncFemale: Int? = 0,
    @SerializedName("DecMale") var DecMale: Int? = 0,
    @SerializedName("DecFemale") var DecFemale: Int? = 0,
    @SerializedName("LastModifyby") var LastModifyby: String? = null,
    ) : Serializable