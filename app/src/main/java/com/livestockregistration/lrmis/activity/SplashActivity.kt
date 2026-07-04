package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SplashActivity : AppCompatActivity() {
    private lateinit var connectionHelper: ConnectionHelper
    lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        supportActionBar!!.hide()

        SharedPref.init(this)
        connectionHelper = ConnectionHelper(this)
        database = AppDatabase.getDatabase(this)

        checkVersion()
    }

    private fun checkVersion() {
        connectionHelper.getAppVersionApi(object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                val apiVersionCode = response.appVersion?.get(0)?.versionCode ?: 0
                val packageInfo = packageManager.getPackageInfo(packageName, 0)
                val currentVersionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode.toInt()
                } else {
                    @Suppress("DEPRECATION")
                    packageInfo.versionCode
                }

                if (apiVersionCode > currentVersionCode) {
                    startActivity(Intent(this@SplashActivity, ForceUpdateActivity::class.java))
                    finish()
                } else {
                    next()
                }
            }

            override fun onFailure(error: String) {
                next()
            }
        })
    }

    operator fun next() {
        Handler().postDelayed({ startIntent() }, 3000)
    }

    fun startToMainActivity() {
        GlobalScope.launch {
            if (database.districtDao().getRowCount() > 0 && database.wardDao().getRowCount() > 0 && database.areaDao().getRowCount() > 0) {
                val intent = Intent(this@SplashActivity, HomeActivity::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this@SplashActivity, LoginActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun startIntent() {
        if (SharedPref.read(SharedPref.IS_LOGIN, false) == true) {
            val syncDate = SharedPref.read(SharedPref.SYNC_DATE_USER, "10 OCT 1900").toString()

            connectionHelper.getUserListApi(syncDate, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        database.userDao().deleteRecordsByIds(response.getUserList())
                        response.userList?.let { database.userDao().insertUser(it) }
                        Log.d("TAG", "onSuccess: USERR " +Gson().toJson(response.userList))
                        withContext(Dispatchers.Main) {
                            SharedPref.write(SharedPref.SYNC_DATE_USER, Common_Fun.getCurrentDate())
                            startToMainActivity()
                        }
                    }
                }

                override fun onFailure(error: String) {
                    Log.e("TAG", "onFailure: User" + error)
                    startToMainActivity()
                }
            })

        } else {
            val intent = Intent(this@SplashActivity, LoginActivity::class.java)
            startActivity(intent)
        }
    }

}