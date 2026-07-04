package com.livestockregistration.lrmis.Common

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount

class LSOUpdateAnimalCountConverter {
    @TypeConverter
    fun fromString(value: String): List<LSOUpdateAnimalCount> {
        val listType = object : TypeToken<List<LSOUpdateAnimalCount>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun toString(list: List<LSOUpdateAnimalCount>): String {
        return Gson().toJson(list)
    }
}
