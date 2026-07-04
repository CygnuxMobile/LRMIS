package com.livestockregistration.lrmis.Common

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.livestockregistration.lrmis.model.Api_model.User


object SharedPref {
    private var mSharedPref: SharedPreferences? = null
    const val Token = "Token"
    const val UserPassword = "UserPassword"
    const val USER_Name = "USER_Name"
    const val IS_LOGIN = "IS_LOGIN"
    const val District_Array = "District"
    const val Area_Array = "Area"
    const val SYNC_DATE_USER = "USER_DATE"
    const val SYNC_DATE_CATTLE = "CATTLE_DATE"
    const val SYNC_DATE_CHIEF = "CHIEF_DATE"
    const val SYNC_DATE_LOS = "LSO_DATE"
    const val SYNC_DATE_LIVE_STOCK = "LIVE_STOCK"
    const val SYNC_DATE_LIVE_STOCK_SUMMARY = "LIVE_STOCK_SUMMARY"
    const val SYNC_DATE_MARKING_SUMMARY = "MARKING_SUMMARY"
    const val SYNC_DATE_MARKING = "MARKING"
    const val SYNC_DATE_WARD = "WARD"
    const val Login_User = "Login_User"
    fun init(context: Context) {
        if (mSharedPref == null) mSharedPref =
            context.getSharedPreferences(context.getPackageName(), Activity.MODE_PRIVATE)
    }

    fun read(key: String?, defValue: String?): String? {
        return mSharedPref!!.getString(key, defValue)
    }

    fun write(key: String?, value: String?) {
        val prefsEditor = mSharedPref!!.edit()
        prefsEditor.putString(key, value)
        prefsEditor.commit()
    }

    fun read(key: String?, defValue: Boolean): Boolean {
        return mSharedPref!!.getBoolean(key, defValue)
    }

    fun write(key: String?, value: Boolean) {
        val prefsEditor = mSharedPref!!.edit()
        prefsEditor.putBoolean(key, value)
        prefsEditor.commit()
    }

    fun read(key: String?, defValue: Int): Int {
        return mSharedPref!!.getInt(key, defValue)
    }

    fun write(key: String?, value: Int?) {
        val prefsEditor = mSharedPref!!.edit()
        prefsEditor.putInt(key, value!!).commit()
    }

    fun write(key: String?, value: User?) {
        val prefsEditor = mSharedPref!!.edit()
        prefsEditor.putString(key, value?.toJson(value))
        prefsEditor.commit()
    }

    fun read(key: String?): String? {
        return mSharedPref?.getString(key, "")
    }

}