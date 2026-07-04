package com.livestockregistration.lrmis.Service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.activity.LoginActivity
open class MyBaseActivity : AppCompatActivity() {
    var receiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onResume() {
        super.onResume()

//        val filter = IntentFilter("com.livestockregistration.lrmis.LOG_OUT")
//        receiver = object : BroadcastReceiver() {
//            override fun onReceive(context: Context, intent: Intent) {
//                logout()
//            }
//        }
//        registerReceiver(receiver, filter, null, null, Context.RECEIVER_NOT_EXPORTED)


        try {
            val filter = IntentFilter("com.livestockregistration.lrmis.LOG_OUT")

            receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    logout()
                }
            }

            if (receiver != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    registerReceiver(receiver, filter, null, null, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    registerReceiver(receiver, filter)
                }
            }
        } catch (ex: Exception) {

        }


    }


    override fun onPause() {
        super.onPause()
        unregisterReceiver(receiver)
    }
    private fun logout() {
        SharedPref.write(SharedPref.Token, "")
        SharedPref.write(SharedPref.UserPassword, "")
        SharedPref.write(SharedPref.USER_Name, "")
        SharedPref.write(SharedPref.IS_LOGIN, false)

        val i = Intent(this@MyBaseActivity, LoginActivity::class.java)
        startActivity(i)
    }
}
