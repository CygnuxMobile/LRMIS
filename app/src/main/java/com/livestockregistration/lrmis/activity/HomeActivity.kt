package com.livestockregistration.lrmis.activity


import android.Manifest
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.CommonPopup
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.adapter.HomeScreenAdapter
import com.livestockregistration.lrmis.databinding.ActivityHomeBinding
import com.livestockregistration.lrmis.databinding.LoadingPopupBinding
import com.livestockregistration.lrmis.frgments.NavFragment
import com.livestockregistration.lrmis.model.Api_model.MenuAccessForMob
import com.livestockregistration.lrmis.model.HomeScreenRowModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : MyBaseActivity() {
    private var img_drawer_layout_menu: ImageView? = null
    var toolbar: Toolbar? = null
    private var drawer: DrawerLayout? = null
    private var recyclerView: RecyclerView? = null
    private var myListData: ArrayList<HomeScreenRowModel>? = null
    var adapter: HomeScreenAdapter? = null
    private var fragmentManager: FragmentManager? = null
    private var fragmentTransaction: FragmentTransaction? = null
    private var networkChangeReceiver: NetworkChangeReceiver? = null
    private lateinit var binding: ActivityHomeBinding
    private lateinit var syncPopup: SYNC_Popup
    lateinit var database: AppDatabase
    private var menuAccessObject: List<MenuAccessForMob>? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        checkAccess()
        database = AppDatabase.getDatabase(this)
        syncPopup = SYNC_Popup(this)

        if (!Constants.Main.IS_HOME_SCREEN_FIRST_TIME) {
            val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
            if (areaCSV.isNotEmpty()) {
                if (Common_Fun.isNetworkConnected(this)) {
                    syncPopup.show()
                    val application: MyApp = application as MyApp
                    if (application.getUpdateService() != null) {
                        application.getUpdateService()!!
                            .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber, areaCSV, true,
                                object : UpdateService.OnUpdateCompleteListener() {
                                    override fun onUpdateComplete(status: Int) {
                                        if (status == 1) {
                                            Log.e("TAG", "onUpdateComplete: status==> $status")
                                        }
                                        syncPopup.dismiss()
                                        Constants.Main.IS_HOME_SCREEN_FIRST_TIME = true
                                    }
                                })
                    } else {
                        syncPopup.dismiss()
                    }
                }
            }
        }
        findViewById()
    }

    private fun isSubModuleIdExists(subModuleId: Int): Boolean {
        return menuAccessObject?.any { it.subModuleId == subModuleId } ?: false
    }

    private fun findViewById() {
        fragmentManager = supportFragmentManager
        fragmentTransaction = fragmentManager!!.beginTransaction()

        img_drawer_layout_menu = findViewById(R.id.img_drawer_layout_menu)
        toolbar = findViewById(R.id.ll_toolbar)

        try {
            val userID = SharedPref.read(SharedPref.USER_Name)

            if (!userID.isNullOrBlank()) {
                GlobalScope.launch {
                    val user = database.userDao().getUserByUserID(userID.trim())
                    user?.let {
                        menuAccessObject = it.menuAccessForMob
                        withContext(Dispatchers.Main) {
                            setrecyclerView()
                        }
                    }
                }
            }


        } catch (E: Exception) {

        }


//        setrecyclerView()
        setdrawer()
        img_drawer_layout_menu?.setOnClickListener(View.OnClickListener {
            drawer!!.openDrawer(
                GravityCompat.START
            )
        })

        networkChangeReceiver = NetworkChangeReceiver()
        val intentFilter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(networkChangeReceiver, intentFilter)
    }


    private fun setdrawer() {
        drawer = findViewById<View>(R.id.drawer_layout) as DrawerLayout
        val actionBarDrawerToggle =
            ActionBarDrawerToggle(this, drawer, toolbar, R.string.app_name, R.string.app_name)
        drawer!!.addDrawerListener(actionBarDrawerToggle)
        actionBarDrawerToggle.syncState()
        val mNavFragment = NavFragment()
        fragmentTransaction!!.add(R.id.navframeLayout, mNavFragment)
        fragmentTransaction!!.commit()
    }

    /*
    * 23 - LiveStock Update
    * 22 - LiveStock Transactions
    * 21 - Marking Transactions
    * */


    private fun setrecyclerView() {
        data
        recyclerView = findViewById<View>(R.id.recyclerHomeScreen) as RecyclerView
        recyclerView!!.setHasFixedSize(true)
        recyclerView!!.layoutManager = LinearLayoutManager(this)
        adapter = HomeScreenAdapter(this@HomeActivity,
            myListData!!,
            object : HomeScreenAdapter.MenuClickOnClickListener {
                override fun onClick(view: View?, position: Int) {
                    if (position == 0) {
                        if (isSubModuleIdExists(23)) {
                            val intent = Intent(this@HomeActivity, FindOwnerActivity::class.java)
                            intent.putExtra("Live stock", "0")
                            startActivity(intent)
                        } else {
                            Common_Fun.liveStockSummaryWarning(
                                this@HomeActivity,
                                getString(R.string.not_access_module)
                            )
                        }
                    } else if (position == 1) {
                        if (isSubModuleIdExists(22)) {
                            if (Common_Fun.isNetworkConnected(this@HomeActivity)) {
                                val intent =
                                    Intent(this@HomeActivity, FirstOwnerFindActivity::class.java)
                                intent.putExtra("Live stock", "1")
                                startActivity(intent)
                            } else {
                                Common_Fun.snackBar(binding.root, "No internet connection")
                            }
                        } else {
                            Common_Fun.liveStockSummaryWarning(
                                this@HomeActivity,
                                getString(R.string.not_access_module)
                            )
                        }
                    } else if (position == 2) {
                        if (isSubModuleIdExists(21)) {
                            val intent = Intent(this@HomeActivity, FindOwnerActivity::class.java)
                            intent.putExtra("Live stock", "2")
                            startActivity(intent)
                        } else {
                            Common_Fun.liveStockSummaryWarning(
                                this@HomeActivity,
                                getString(R.string.not_access_module)
                            )
                        }
                    }
                }
            })
        recyclerView!!.adapter = adapter
    }

    private val data: ArrayList<HomeScreenRowModel>
        private get() {
            myListData = ArrayList()
            myListData!!.add(
                HomeScreenRowModel(
                    R.drawable.img_livestock_animal,
                    this.resources.getString(R.string.msg_livestock_updat),
                    this.resources.getString(R.string.msg_get_all_the_lat),
                    R.drawable.img_timemachine
                )
            )
            myListData!!.add(
                HomeScreenRowModel(
                    R.drawable.img_livestock_animal_transaction,
                    this.resources.getString(R.string.msg_change_of_ownership_transaction),
                    this.resources.getString(R.string.msg_get_all_animal),
                    R.drawable.img_timemachine
                )
            )
            myListData!!.add(
                HomeScreenRowModel(
                    R.drawable.img_livestock_marking_transaction,
                    this.resources.getString(R.string.msg_Marking_Transaction),
                    this.resources.getString(R.string.msg_get_all_the_mar),
                    R.drawable.img_timemachine
                )
            )
            return myListData!!
        }

    override fun onBackPressed() {
        exitPopUpDialog()
    }

    private fun exitPopUpDialog() {
        var pd = CommonPopup(this@HomeActivity)
        var type = resources.getString(R.string.app_name)
        var msg = resources.getString(R.string.msg_do_you_exit)
        pd.setTitle(type)
        pd.setSubTitle(msg)
        pd.setonAcceptButton(resources.getString(R.string.msg_exit),
            object : CommonPopup.OnAcceptClick {
                override fun onAccept() {
                    finishAffinity()
                    pd.dismiss()
                }
            })
        pd.setonDeclineButton("Cancel", object : CommonPopup.OnDeclineClick {
            override fun onDecline() {
                pd.dismiss()
            }
        })
        pd.show()
    }

    fun updateImageViews(isConnected: Boolean) {
        if (isConnected) {
            binding.toolbar.imgOnline!!.setImageResource(R.drawable.img_online1)
        } else {
            binding.toolbar.imgOnline!!.setImageResource(R.drawable.ic_offline)
        }
    }

    private inner class NetworkChangeReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val connectivityManager =
                getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

            val networkInfo: NetworkInfo? = connectivityManager.activeNetworkInfo
            val isConnected: Boolean = networkInfo != null && networkInfo.isConnected

            updateImageViews(isConnected)
        }
    }

    private fun checkAccess() {
        if (Build.VERSION.SDK_INT > 21 && !checkPermission()) {
            requestPermission()
        } else {
        }
    }

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.CAMERA
                ), 1
            )
        } else {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.CAMERA
                ), 1
            )
        }
    }

    private fun checkPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val result1 =
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
            val result2 = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            if (result1 == 0 && result2 == 0) {
                return true
            }
        } else {
            val result =
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            val result1 =
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            val result2 = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            if (result == 0 && result1 == 0 && result2 == 0) {
                return true
            }
        }
        return false
    }


    class SYNC_Popup : AlertDialog {
        private var syncBinding: LoadingPopupBinding

        constructor(context: Context?) : super(context) {
            syncBinding = LoadingPopupBinding.inflate(layoutInflater)
        }

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(syncBinding.root)
            getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));
            syncBinding.tvTitle.text = "Sync offline Data"
            setCanceledOnTouchOutside(false)
        }

        override fun isShowing(): Boolean {
            return super.isShowing()
        }
    }

}