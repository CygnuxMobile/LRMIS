package com.livestockregistration.lrmis.model.Api_model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
/**
 * Represents a category with information such as code and value.
 *
 * @param DBId The database ID of the category (auto-generated).
 * @param code The code associated with the category.
 * @param value The value (name or description) of the category.
 */
@Entity(tableName = "Category")
data class Category(
    @PrimaryKey(autoGenerate = true) val DBId: Long,
    @SerializedName("code") var code: Int? = null,
    @SerializedName("value") var value: String? = null,
)