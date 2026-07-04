package com.livestockregistration.lrmis

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.Service.UpdateService

class MyApp : Application() {

    private var myService: UpdateService? = null
    private var isBound = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        instance = this

        SharedPref.init(instance);
        bindUpdateService()

//        handler.postDelayed({
//            val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
//            if (areaCSV.isNotEmpty()) {
//                if (this.getUpdateService() != null) {
//                    this.getUpdateService()!!
//                        .runManualUpdate(Constants.Main.HOME,
//                            areaCSV,true,
//                            object : UpdateService.OnUpdateCompleteListener() {
//                                override fun onUpdateComplete(status: Int) {
//                                    if (status == 1) {
//                                        Log.e("TAG", "onUpdateComplete: status==> $status")
//                                    }
//                                }
//                            })
//                }
//            }
//        }, 1000)


    }

    companion object {
        lateinit var instance: MyApp
            private set
    }

    private fun bindUpdateService() {
        val serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as UpdateService.UpdateServiceBinder
                myService = binder.getService()
                isBound = true
                Log.e("TAG", "onService Connected=====> ")
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                myService = null
                isBound = false
                Log.e("TAG", "onService Disconnected=====> ")
            }
        }

        val serviceIntent = Intent(this, UpdateService::class.java)
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun getUpdateService(): UpdateService? {
        return myService
    }
}