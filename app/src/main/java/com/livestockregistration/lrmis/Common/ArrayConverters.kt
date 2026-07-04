package com.livestockregistration.lrmis.Common

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount

class ArrayConverters {
    @TypeConverter
    fun fromArrayList(value: ArrayList<LSOUpdateAnimalCount>?): String? {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toArrayList(value: String?): ArrayList<LSOUpdateAnimalCount>? {
        val gson = Gson()
        return gson.fromJson(value, object : TypeToken<ArrayList<LSOUpdateAnimalCount>>() {}.type)
    }
}
