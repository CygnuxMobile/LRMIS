package com.livestockregistration.lrmis.Common

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class CheckPermission {
    companion object {
        fun requestPermission(activity: Activity) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ActivityCompat.requestPermissions(
                    activity, arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.CAMERA
                    ), 1
                )
            } else {
                ActivityCompat.requestPermissions(
                    activity, arrayOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA
                    ), 1
                )
            }
        }

        fun checkPermission(activity: Activity): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val result1 =
                    ContextCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                val result2 =
                    ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                if (result1 == 0 && result2 == 0) {
                    return true
                }
            } else {
                val result = ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
                val result1 = ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )
                val result2 =
                    ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
                if (result == 0 && result1 == 0 && result2 == 0) {
                    return true
                }
            }
            return false
        }
    }
}