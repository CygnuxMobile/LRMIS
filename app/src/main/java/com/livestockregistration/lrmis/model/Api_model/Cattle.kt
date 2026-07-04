package com.livestockregistration.lrmis.model.Api_model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
/**
 * Data class representing information about a Cattle.
 *
 * @property Id The unique identifier for the Cattle (auto-generated).
 * @property animalKindID The identifier for the animal kind associated with the Cattle.
 * @property animalKind The name or type of the animal associated with the Cattle.
 * @property createdBy The user who created the Cattle record.
 * @property createdDt The date and time when the Cattle record was created.
 * @property lastModifiedBy The user who last modified the Cattle record.
 * @property lastModifiedDt The date and time when the Cattle record was last modified.
 * @property active Indicates whether the Cattle is currently active or not.
 */
@Entity(tableName = "Cattle")
data class Cattle(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @ColumnInfo(name = "animalKindID")
    @SerializedName("animalKindID") var animalKindID: Int? = null,
    @SerializedName("animalKind") var animalKind: String? = null,
    @SerializedName("createdBy") var createdBy: String? = null,
    @SerializedName("createdDt") var createdDt: String? = null,
    @SerializedName("lastModifiedBy") var lastModifiedBy: String? = null,
    @SerializedName("lastModifiedDt") var lastModifiedDt: String? = null,
    @SerializedName("active") var active: Boolean? = null,
)
