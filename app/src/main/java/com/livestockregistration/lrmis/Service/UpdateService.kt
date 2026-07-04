package com.livestockregistration.lrmis.Service

import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.preference.PreferenceManager
import android.text.format.DateFormat
import android.util.Log
import android.widget.Toast
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.getCurrentDate
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LogFileHelper
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.MarkingUpdate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class UpdateService : Service() {

    private var isServiceRunning = false

    //    private var database: AppDatabase? = null
    lateinit var database: AppDatabase
    private val binder = UpdateServiceBinder()
    private var sp: SharedPreferences? = null
    val STATUS_FAILURE = 0
    val STATUS_SUCCESS = 1
    private var isUpdating = false
    private lateinit var connectionHelper: ConnectionHelper
    val TAG = "UpdateService"
    private val listeners = ArrayList<OnUpdateCompleteListener>()
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

//    private var timeTrace: Long = 0

    var isLogoutBroadcastRunning: Boolean? = false

    companion object {
        var isUploadProcessRunning = false
    }

    val toastRunnable = object : Runnable {
        override fun run() {
            try {
                pendingRecordUpload()
                Log.e(TAG, "run: Handler Run")
            } catch (e: Exception) {
                Log.e(TAG, "run11: " + e.message.toString())
            }
            handler.postDelayed(this, 10000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        connectionHelper = ConnectionHelper(this)
        sp = PreferenceManager.getDefaultSharedPreferences(this)
        database = AppDatabase.getDatabase(this)

        startPeriodicTask()
    }

    fun showToast() {
        Toast.makeText(this, "Hello", Toast.LENGTH_SHORT).show()
    }

    private fun startPeriodicTask() {
        if (!isRunning) {
            isRunning = true

            // Schedule the initial task to run immediately
            handler.post(toastRunnable)
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        // Remove the callback when the activity is destroyed to avoid memory leaks
        handler.removeCallbacks(toastRunnable)
    }


    inner class UpdateServiceBinder : Binder() {
        fun getService(): UpdateService {
            return this@UpdateService
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isServiceRunning) {
            isServiceRunning = true

            // Perform some background task
            GlobalScope.launch {
                repeat(10) {
                    // Simulate a long-running task
                    delay(1000)
                    Log.e("TAG", "onService:" + delay(1000))
                }
                stopSelf()
            }
        }
        return START_STICKY
    }

    enum class ApiEnum(val primeNumber: Long) {
        CATTLE_LIST(3),
        CHIEF_LIST_API(5),
        DISTRICT_LIST_API(7),
        WARD_LIST_API(11),
        CATEGORY_API(13),
        LSO_LIST_API(17),
        USER_LIST_API(19),
        AREA_LIST_API(23),
        GET_LIVESTOCK_API(29),
        GET_MARKING_API(31),
        LIVESTOCK_SUMMARY_API(37),
        MARKING_SUMMARY_API(41),
        COLOR_LIST_API(43),
        ALL(6541380665835015), // 3 * 5 * 7 * 11 * 13 * 17 * 19 * 23 * 29 * 31 * 37 * 41 * 43
        ManualSync(252447195), // 3 * 5 * 7 * 11 * 13 * 17 * 23 * 43           // with 19 = 4796496705
        OnlineSync(3655) // 5 * 17 * 43   For, Second Module
    }


    fun runManualUpdate(
        syncCallType: Long,
        area: String,
        isSyncDate: Boolean,
        callback: OnUpdateCompleteListener,
    ) {
        Log.d(TAG, "runManualUpdate: Area List = > $area")
        val workerThread = Thread(
            { workUpdate(isSyncDate, area, syncCallType, callback) },
            "UPDATE_SERVICE_WORKER"
        )
        workerThread.start()


    }

    var calledSyncValue: Long = 1

    private fun syncsCompleteCheck(
        manualSync: Long,
        success: Boolean,
        callback: OnUpdateCompleteListener,
        timeoutHandler: Handler,
    ) {
        if (calledSyncValue == manualSync) {
            Log.e(TAG, "syncsCompleteCheck:manual sync start....")
            if (success) {
                if (callback != null) {
                    val intent = Intent("com.livestockregistration.lrmis.LSUPDATE")
                    sendBroadcast(intent)
                    callback.onUpdateComplete(STATUS_SUCCESS)
                    calledSyncValue = 1

                    Log.e(TAG, "syncsCompleteCheck:manual sync success.... " )
                } else {
                    Log.d(TAG, "syncsCompleteCheck: Else ")
                }
            } else {
                if (callback != null) {
                    callback.onUpdateComplete(
                        STATUS_FAILURE
                    )
                    Log.e(TAG, "syncsCompleteCheck:manual sync Fail.... " )
                }
            }

            timeoutHandler.removeCallbacksAndMessages(null)
            isUpdating = false
        }
    }

    private fun workUpdate(
        isSyncDate: Boolean,
        area: String,
        syncCallType: Long,
        callback: OnUpdateCompleteListener,
    ) {
        try {

            if (isUpdating) {
                if (callback != null) {
                    callback.onUpdateComplete(STATUS_FAILURE)
                }
                Log.e("UPDATE_SERVICE", "Sync running...")
                return
            }

            // This will represent the time of the current Sync time. Do this as early as possible to avoid possible missed data.

            val newSyncTime = System.currentTimeMillis()

            val timeoutHandler = Handler(Looper.getMainLooper())
            timeoutHandler.postDelayed({
                if (isUpdating) {
                    // Network request is still in progress, so consider it a timeout
                    isUpdating = false
                    if (callback != null) {
                        callback.onUpdateComplete(STATUS_FAILURE)
                    }
                    Log.e("UPDATE_SERVICE", "Network request timeout")
                }
            }, 60000)

            try {
                if (!Common_Fun.isNetworkConnected(this)) {
                    timeoutHandler.removeCallbacksAndMessages(null)

                    if (callback != null) {
                        callback.onUpdateComplete(STATUS_FAILURE)
                    }
                    Log.e("UPDATE_SERVICE", "no internet...")
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            isUpdating = true

            val success = true
//         

//            val manualSync = 15L


            if (syncCallType % ApiEnum.CATTLE_LIST.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getCattleList(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 1: getCattleList = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.CATTLE_LIST.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.CHIEF_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getChiefListApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 2: getChiefListApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.CHIEF_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.DISTRICT_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getDistrictListApi(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 3: getDistrictListApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.DISTRICT_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.WARD_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getWardListApi(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 4: getWardListApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.WARD_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.LSO_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getLSOListtApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 5: getLSOListtApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.LSO_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.LIVESTOCK_SUMMARY_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getLiveStockSummaryApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 6: getLiveStockSummaryApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue =
                            calledSyncValue * ApiEnum.LIVESTOCK_SUMMARY_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.GET_LIVESTOCK_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getLiveStockApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 7: getLiveStockApi = " + (System.currentTimeMillis() - timeTrace)
                        )

                        calledSyncValue =
                            calledSyncValue * ApiEnum.GET_LIVESTOCK_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.GET_MARKING_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getMarkingApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 8: getMarkingApi = " + (System.currentTimeMillis() - timeTrace)
                        )

                        calledSyncValue =
                            calledSyncValue * ApiEnum.GET_MARKING_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.USER_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getUserListApi(isSyncDate, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 9: getUserListApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue =
                            calledSyncValue * ApiEnum.USER_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.CATEGORY_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getCategoryApi(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 10: getCategoryApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue =
                            calledSyncValue * ApiEnum.CATEGORY_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.AREA_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getAreaListApi(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 11: getAreaListApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue = calledSyncValue * ApiEnum.AREA_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.MARKING_SUMMARY_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getMarkingSummaryApi(isSyncDate, area, object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 12: getMarkingSummaryApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue =
                            calledSyncValue * ApiEnum.MARKING_SUMMARY_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }

            if (syncCallType % ApiEnum.COLOR_LIST_API.primeNumber == 0L) {
                val timeTrace = System.currentTimeMillis()
                getColorApi(object : OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        Log.d(
                            TAG,
                            "workUpdate: TimeTrace 13: getColorApi = " + (System.currentTimeMillis() - timeTrace)
                        )
                        calledSyncValue =
                            calledSyncValue * ApiEnum.COLOR_LIST_API.primeNumber;
                        syncsCompleteCheck(syncCallType, success, callback, timeoutHandler)
                    }
                })
            }


        } catch (e: Exception) {
            Log.d(TAG, "workUpdate: Catch = > $e")
        }
    }

    private fun getLSOListtApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate = SharedPref.read(SharedPref.SYNC_DATE_LOS, "10 OCT 1900").toString()
            }
//            val AreaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
            val areaId = 0
            val LSOList = connectionHelper.getLSOListtApi(AreaCSV,
                areaId,
                syncDate,
                "",
                "",
                "",
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database!!.lsoListDao().getCount() > 0) {
                                database!!.lsoListDao().deleteRecordsByIds(response.getLsoList())
                            }
                            response.lsoList?.let { database!!.lsoListDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                if (isSyncDate) {
                                    SharedPref.write(SharedPref.SYNC_DATE_LOS, getCurrentDate())
                                }
                                callback.onUpdateComplete(1)
                            }
                        }

                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: chief" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
            Log.e(TAG, "GetLSOList:KKK===> " + LSOList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getCategoryApi(callback: OnUpdateCompleteListener) {
        try {
            connectionHelper.getCategoryListApi(object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        database!!.categoryDao().deleteRecordsByIds(response.geCategory())
                        response.categoryList?.let { database!!.categoryDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            callback.onUpdateComplete(1)
                        }
                    }

                }

                override fun onFailure(error: String) {
                    Log.e("TAG", "onfail Category list : KKK ===> $error")
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getMarkingApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate = SharedPref.read(SharedPref.SYNC_DATE_MARKING, "01 JAN 1900").toString()
            }
            connectionHelper.getMarkingApi(AreaCSV, syncDate, "",0, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {

                    GlobalScope.launch {
                        if (database.markingDao().getRowCount() != 0) {
                            val distinctRecords = response.markingList!!.distinctBy {
                                Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                            }
                            try {
                                for (record in distinctRecords) {
                                    database.markingDao().deleteSpecificRecord(
                                        record.lrmisNumberIdu!!,
                                        record.areaID!!,
                                        record.categoryID!!,
                                        record.animalKindID!!
                                    )
                                }

                            } catch (e: java.lang.Exception) {
                                Log.d("TAG", "## delete data catch" + e)
                            }
                        }
                        response.markingList?.let { database.markingDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            if (isSyncDate) {
                                SharedPref.write(SharedPref.SYNC_DATE_MARKING, getCurrentDate())
                            }
                            callback.onUpdateComplete(1)
                        }
                    }

                }

                override fun onFailure(error: String) {
                    Log.e("TAG", "onfail Category list : KKK ===> " + error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getColorApi(callback: OnUpdateCompleteListener) {
        try {
            connectionHelper.getColorListApi(object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        database!!.colorDao().deleteRecordsByIds(response.getColor())
                        response.colorList?.let { database!!.colorDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            callback.onUpdateComplete(1)
                        }
                    }
                }

                override fun onFailure(error: String) {
                    Log.e("TAG", "onfail Color list : KKK ===> " + error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getUserListApi(isSyncDate: Boolean, callback: OnUpdateCompleteListener) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate = SharedPref.read(SharedPref.SYNC_DATE_USER, "10 OCT 1900").toString()
            }

            val userList = connectionHelper.getUserListApi(syncDate, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        database.userDao().deleteRecordsByIds(response.getUserList())
                        response.userList?.let { database.userDao().insertUser(it) }
                        withContext(Dispatchers.Main) {
                            if (isSyncDate) {
                                SharedPref.write(SharedPref.SYNC_DATE_USER, getCurrentDate())
                            }
                            callback.onUpdateComplete(1)
                        }
                    }
                }

                override fun onFailure(error: String) {
                    Log.e(TAG, "onFailure: User" + error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
            Log.e(TAG, "GetUserList:KKK===> " + userList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getLiveStockApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
//            val AreaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
//            Log.e(TAG, "getLiveStockApi: AreaCSV " + AreaCSV)
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate =
                    SharedPref.read(SharedPref.SYNC_DATE_LIVE_STOCK, "10 OCT 1900").toString()
            }


            val liveStockList =
                connectionHelper.getLiveStockApi(AreaCSV, syncDate, "", object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            Log.d(
                                TAG,
                                "response.getCsvOfAnimalKind() = " + response.getLiveStock().size
                            )
                            if (database!!.liveStockDao().getRowCount() != 0) {

                                val distinctRecords = response.liveStockList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database!!.liveStockDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## delete data try" + deletedRecords)
                                    }

                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }
                            }
                            response.liveStockList?.let { database!!.liveStockDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                if (isSyncDate) {
                                    SharedPref.write(
                                        SharedPref.SYNC_DATE_LIVE_STOCK,
                                        getCurrentDate()
                                    )
                                }
                                callback.onUpdateComplete(1)
                            }
                            Log.d(
                                TAG,
                                "response.getCsvOfAnimalKind() = db data : " + database!!.liveStockDao()
                                    .getAllLiveStock().size
                            )

                        }

                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: chief" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
            Log.e(TAG, "GetLiveStockList:KKK===> " + liveStockList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getLiveStockSummaryApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
//            val AreaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate =
                    SharedPref.read(SharedPref.SYNC_DATE_LIVE_STOCK_SUMMARY, "10 OCT 1900")
                        .toString()
            }
            connectionHelper.getLiveStockSummaryApi(
                AreaCSV,
                syncDate,
                "",
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.liveStockSummaryDao().getRowCount() != 0) {
                                val distinctRecords = response.liveStockSummaryList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database.liveStockSummaryDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## delete data try" + deletedRecords)
                                    }

                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }

                            }
                            response.liveStockSummaryList?.let { database!!.liveStockSummaryDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                if (isSyncDate) {
                                    SharedPref.write(
                                        SharedPref.SYNC_DATE_LIVE_STOCK_SUMMARY,
                                        getCurrentDate()
                                    )
                                }
                                callback.onUpdateComplete(1)
                            }
                        }

                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: live stock summary" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getMarkingSummaryApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate =
                    SharedPref.read(SharedPref.SYNC_DATE_MARKING_SUMMARY, "10 OCT 1900")
                        .toString()
            }

            connectionHelper.getMarkingSummaryApi(
                AreaCSV,
                "",
                0,
                syncDate,
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.markingSummaryDao().getRowCount() != 0) {
                                val distinctRecords = response.markingSummaryList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database.markingSummaryDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## Marking delete data try" + deletedRecords)
                                    }

                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## Marking delete data catch" + e)
                                }

                            }
                            response.markingSummaryList?.let { database.markingSummaryDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                if (isSyncDate) {
                                    SharedPref.write(
                                        SharedPref.SYNC_DATE_MARKING_SUMMARY,
                                        getCurrentDate()
                                    )
                                }
                                callback.onUpdateComplete(1)
                            }
                        }

                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: Marking summary" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getChiefListApi(
        isSyncDate: Boolean,
        AreaCSV: String,
        callback: OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            if (isSyncDate) {
                syncDate = SharedPref.read(SharedPref.SYNC_DATE_CHIEF, "10 OCT 1900").toString()
//            val AreaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
            }
            val chiefList =
                connectionHelper.getChiefListApi(AreaCSV, syncDate, object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        Log.d(
                            TAG,
                            "onSuccess: response.getChiefListRes() " + response.getChiefListRes()
                        )
                        GlobalScope.launch {
                            if (database!!.chiefDao().getCount() > 0) {
                                database!!.chiefDao().deleteRecordsByIds(response.getChiefListRes())
                            }
                            response.chiefList?.let { database!!.chiefDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                if (isSyncDate) {
                                    SharedPref.write(SharedPref.SYNC_DATE_CHIEF, getCurrentDate())
                                }
                                callback.onUpdateComplete(1)
                            }
                        }

                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: chief" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
            Log.e(TAG, "GetChiefList:KKK===> " + chiefList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getWardListApi(callback: OnUpdateCompleteListener) {
        try {
            val userName = SharedPref.read(SharedPref.USER_Name).toString()
            val wardList = connectionHelper.getWardListApi(userName, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    Log.d(
                        TAG, "onSuccess: response.getWardListRes() " + response.getWardList()
                    )
                    GlobalScope.launch {
                        if (database!!.wardDao().getRowCount() > 0) {
                            database!!.wardDao().deleteRecordsByIds(response.getWardList())
                        }
                        response.wardList?.let { database!!.wardDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            callback.onUpdateComplete(1)
                        }
                    }
                }

                override fun onFailure(error: String) {
                    Log.e(TAG, "onFailure: Ward" + error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
            Log.e(TAG, "GetWardList:KKK===> " + wardList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getAreaListApi(callback: OnUpdateCompleteListener) {
        try {
            val userName = SharedPref.read(SharedPref.USER_Name).toString()
            val areaList = connectionHelper.getAreaListApi(userName, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    Log.d(
                        TAG, "onSuccess: response.getAreaListRes() " + response.getAreaList()
                    )
                    GlobalScope.launch {
                        if (database!!.areaDao().getRowCount() > 0) {
                            database!!.areaDao().deleteAllAreas()
                        }
                        response.areaList?.let { database!!.areaDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            callback.onUpdateComplete(1)
                        }
                    }
                }

                override fun onFailure(error: String) {
                    Log.e(TAG, "onFailure: Area" + error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
            Log.e(TAG, "GetAreaList:KKK===> " + areaList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getDistrictListApi(callback: OnUpdateCompleteListener) {
        try {
            val userName = SharedPref.read(SharedPref.USER_Name).toString()
            val districtList =
                connectionHelper.getDistrictListApi(userName, object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        Log.d(
                            TAG,
                            "onSuccess: response.getDistrictListRes() " + response.getDistrictList()
                        )
                        GlobalScope.launch {
                            if (database!!.districtDao().getRowCount() > 0) {
                                database!!.districtDao()
                                    .deleteRecordsByIds(response.getDistrictList())
                            }
                            response.districtList?.let { database!!.districtDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                callback.onUpdateComplete(1)
                            }
                        }
                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: District" + error)
                        if (error == "401") {
                            loginApi()
                        }
                        callback.onUpdateComplete(0)
                    }
                })
            Log.e(TAG, "GetDistrictList:KKK===> " + districtList)
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }


    private fun getCattleList(callback: OnUpdateCompleteListener) {
        try {
            val syncDate = SharedPref.read(SharedPref.SYNC_DATE_CATTLE, "10 OCT 1900").toString()
            val cattleList = connectionHelper.getCattleListApi(syncDate, object : ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        database!!.cattleDao().deleteRecordsByIds(response.getCattleKindList())
                        response.cattleList?.let { database!!.cattleDao().insert(it) }
                        withContext(Dispatchers.Main) {
                            SharedPref.write(SharedPref.SYNC_DATE_CATTLE, getCurrentDate())
                            callback.onUpdateComplete(1)
                        }
                    }
                    Log.d(TAG, "#getCattleList onSuccess: "+Gson().toJson(response.cattleList))

                }

                override fun onFailure(error: String) {
                    Log.d(TAG, "#getCattleList onFailure: "+ error)
                    if (error == "401") {
                        loginApi()
                    }
                    callback.onUpdateComplete(0)
                }
            })
            Log.e(TAG, "GetCattleList:KKK===> " + cattleList)
        } catch (e: Exception) {
            Log.d(TAG, "#getCattleList onFailure: catch "+ e)
            callback.onUpdateComplete(0)
        }
    }

    fun pendingRecordUpload() {
        if (!Common_Fun.isNetworkConnected(this)) return

        synchronized(UpdateService::class.java) {
            if (isUploadProcessRunning) {
                Log.e(TAG, "Upload already running... skipping")
                return
            }
            isUploadProcessRunning = true
        }

        if (SharedPref.read(SharedPref.IS_LOGIN, false) == false) {
            synchronized(UpdateService::class.java) { isUploadProcessRunning = false }
            return
        }

        GlobalScope.launch(Dispatchers.IO) {
            try {
                var anyRecordUploaded = false

                // 1. Process LSO Updates
                val pendingLSO = database.lsoUpdateDao().getPendingLSOUpdates()
                for (lsoUpdate in pendingLSO) {
                    val animalObj = database.lsoUpdateAnimalCountDao().getLSOUpdateAnimalsByLRMISNumber(
                        lsoUpdate.LRMISNumberofLOS!!, refId = lsoUpdate.Id
                    )
                    lsoUpdate.LSUpdate = animalObj
                    
                    database.lsoUpdateDao().updateUploadStatus(lsoUpdate.Id, Constants.Main.IN_UPLOADING)

                    if (lsoUpdate.isPhotoUpload == false && !lsoUpdate.Photo.isNullOrEmpty()) {
                        val photoFile = File(lsoUpdate.Photo!!)
                        if (photoFile.exists()) {
                            val uploadedFileName = uploadFileSync(photoFile)
                            if (uploadedFileName != null) {
                                lsoUpdate.Photo = uploadedFileName
                                database.lsoUpdateDao().updatePhotoName(lsoUpdate.Id, uploadedFileName, true)
                            }
                        }
                    }

                    val response = liveStockUpdateSync(lsoUpdate)
                    if (response != null) {
                        database.lsoUpdateDao().updateUploadStatus(lsoUpdate.Id, Constants.Main.UPLOADED)
                        submitLogFile(true, response.toString(), listOf(lsoUpdate))
                        anyRecordUploaded = true
                    } else {
                        database.lsoUpdateDao().updateUploadStatus(lsoUpdate.Id, Constants.Main.PENDING)
                        submitLogFile(false, "Upload Failed", listOf(lsoUpdate))
                    }
                }

                // 2. Process Marking Updates
                val markingPending = database.markingUpdateDao().getPendingMarkingUpdates()
                for (markingUpdate in markingPending) {
                    val animalObj = database.markingTransactionDao().getMarkingUpdateAnimalsByLRMISNumber(
                        markingUpdate.LRMISNumberIdu!!, refId = markingUpdate.Id
                    )
                    markingUpdate.MarkingTransactions = animalObj

                    database.markingUpdateDao().updateUploadStatus(markingUpdate.Id, Constants.Main.IN_UPLOADING)

                    val response = markingUpdateSync(markingUpdate)
                    if (response != null) {
                        database.markingUpdateDao().updateUploadStatus(markingUpdate.Id, Constants.Main.UPLOADED)
                        markingSubmitLogFile(true, response.toString(), listOf(markingUpdate))
                        anyRecordUploaded = true
                    } else {
                        database.markingUpdateDao().updateUploadStatus(markingUpdate.Id, Constants.Main.PENDING)
                        markingSubmitLogFile(false, "Upload Failed", listOf(markingUpdate))
                    }
                }

                if (anyRecordUploaded) {
                    withContext(Dispatchers.Main) {
                        val intent = Intent("com.livestockregistration.lrmis.LSUPDATE_FIRST")
                        sendBroadcast(intent)
                        val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                        if (areaCSV.isNotEmpty()) {
                            runManualUpdate(ApiEnum.ALL.primeNumber, areaCSV, true, object : OnUpdateCompleteListener() {
                                override fun onUpdateComplete(status: Int) {}
                            })
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "Sync error: ${e.message}")
            } finally {
                synchronized(UpdateService::class.java) { isUploadProcessRunning = false }
            }
        }
    }

    private suspend fun uploadFileSync(file: File): String? = suspendCoroutine { continuation ->
        var image = false
        var doc = false
        var savePath = ""
        val extension = file.extension.lowercase(Locale.ENGLISH)

        if (extension in listOf("jpg", "jpeg", "png")) {
            image = true
            savePath = "/Image"
        } else if (extension in listOf("pdf", "doc")) {
            doc = true
            savePath = "/docs"
        }

        connectionHelper.fileUploadApi(file, image, doc, false, false, false, savePath, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                continuation.resume(response.getFileUploadResponse().fileName)
            }
            override fun onFailure(error: String) {
                continuation.resume(null)
            }
        })
    }

    private suspend fun liveStockUpdateSync(lsoUpdate: LSOUpdate): Response_Model? = suspendCoroutine { continuation ->
        connectionHelper.liveStockUpdateApi(lsoUpdate, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                continuation.resume(response)
            }
            override fun onFailure(error: String) {
                if (error == "401") loginApi()
                continuation.resume(null)
            }
        })
    }

    private suspend fun markingUpdateSync(markingUpdate: MarkingUpdate): Response_Model? = suspendCoroutine { continuation ->
        connectionHelper.markingTransactionUpdateApi(markingUpdate, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                continuation.resume(response)
            }
            override fun onFailure(error: String) {
                if (error == "401") loginApi()
                continuation.resume(null)
            }
        })
    }


    private fun loginApi() {
        GlobalScope.launch {
            val result = connectionHelper.getLogin_response_Api(
                SharedPref.read(SharedPref.USER_Name)!!, SharedPref.read(SharedPref.UserPassword)!!
            )
            if (result.isSuccess) {
                val token = result.getOrNull()
                SharedPref.write(SharedPref.Token, token)
                SharedPref.write(SharedPref.IS_LOGIN, true);

            } else if (result.isFailure) {
                if (!isLogoutBroadcastRunning!!) {
                    val intent = Intent("com.livestockregistration.lrmis.LOG_OUT")
                    sendBroadcast(intent)
                    isLogoutBroadcastRunning = true
                }
                val exception = result.exceptionOrNull()
                if (exception != null) {
                    Log.e("Error", exception.localizedMessage)
                }
            }
        }
    }

    private fun submitLogFile(boolean: Boolean, response: String, pendingLSO: List<LSOUpdate>) {
        val logFileHelper = LogFileHelper(this)

        val logDate =
            DateFormat.format(Common_Fun.PLogFormat, System.currentTimeMillis()).toString()
        var jsonObject: JSONObject? = null
        for (lso in pendingLSO) {
            jsonObject = JSONObject().apply {
                put("MODULE", "LIVE STOCK UPDATE")
                put("logDate", logDate)
                put("LRMISNumberofLOS", lso.LRMISNumberofLOS)
                put("LRMISNumberofChief", lso.LRMISNumberofChief)
                put("areaID", lso.areaID)
                put("categoryID", lso.categoryID)
                put("StockBookletNo", lso.StockBookletNo)
                put("uploadStatus", lso.uploadStatus)
                put("isUpload", boolean)
                put("response", response)
            }
        }

        logFileHelper.writeToExternalStorage(jsonObject.toString())
    }


    private fun markingSubmitLogFile(
        boolean: Boolean,
        response: String,
        pendingLSO: List<MarkingUpdate>,
    ) {
        val logFileHelper = LogFileHelper(this)

        val logDate =
            DateFormat.format(Common_Fun.PLogFormat, System.currentTimeMillis()).toString()
        var jsonObject: JSONObject? = null
        for (lso in pendingLSO) {
            jsonObject = JSONObject().apply {
                put("MODULE", "MARKING TRANSACTION")
                put("logDate", logDate)
                put("LRMISNumberofLOS", lso.LRMISNumberIdu)
                put("areaID", lso.areaID)
                put("categoryID", lso.CategoryID)
                put("uploadStatus", lso.uploadStatus)
                put("isUpload", boolean)
                put("response", response)
            }
        }

        logFileHelper.writeToExternalStorage(jsonObject.toString())
    }


    abstract class OnUpdateCompleteListener {
        abstract fun onUpdateComplete(status: Int)
    }

}