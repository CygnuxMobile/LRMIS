package com.livestockregistration.lrmis.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Represents a marking transaction for animals.
 *
 * @property Id The unique identifier for the marking transaction.
 * @property refId The reference identifier for the marking transaction.
 * @property AnimalKindID The identifier for the type of animal.
 * @property AnimalKind The description of the type of animal.
 * @property MaleMarkedCount The count of male animals marked in the transaction.
 * @property FemaleMarkedCount The count of female animals marked in the transaction.
 * @property oldMaleCount The count of old male animals in the previous state.
 * @property oldMaleMarkedCount The count of old male animals marked in the previous state.
 * @property oldFemaleCount The count of old female animals in the previous state.
 * @property oldFemaleMarkedCount The count of old female animals marked in the previous state.
 * @property LRMISNumberIdu The LRMIS (Livestock and Rural Management Information System) number identifier.
 * @property areaID The identifier for the area where the marking transaction occurred.
 * @property Reason The reason for the marking transaction.
 */
@Entity(tableName = "Marking_Update_Animal")
data class MarkingTransactions(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("refId") var refId: Long? = 0,
    @SerializedName("AnimalKindID") var AnimalKindID: Int? = null,
    @SerializedName("AnimalKind") var AnimalKind: String? = null,
    @SerializedName("MaleMarkedCount") var MaleMarkedCount: Int? = 0,
    @SerializedName("FemaleMarkedCount") var FemaleMarkedCount: Int? = 0,
    @SerializedName("oldMaleCount"         ) var oldMaleCount         : Int?    = 0,
    @SerializedName("oldMaleMarkedCount"   ) var oldMaleMarkedCount   : Int?    = 0,
    @SerializedName("oldFemaleCount"       ) var oldFemaleCount       : Int?    = 0,
    @SerializedName("oldFemaleMarkedCount" ) var oldFemaleMarkedCount : Int?    = 0,
    @SerializedName("LRMISNumberIdu") var LRMISNumberIdu: String? = null,
    @SerializedName("areaID") var areaID: Int? = 0,
    @SerializedName("Reason") var Reason: String? = null,
): Serializable