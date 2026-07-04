package com.livestockregistration.lrmis.activity

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.CommonPopup
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.adapter.LSTransactionPreviewAdapter
import com.livestockregistration.lrmis.databinding.ActivityAnimalTransactionPreviewBinding
import com.livestockregistration.lrmis.model.LivestockSpecies
import com.livestockregistration.lrmis.model.LivestockTransactionModel
import com.yagmurerdogan.toastic.Toastic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AnimalTransactionPreviewActivity : MyBaseActivity() {
    private lateinit var binding: ActivityAnimalTransactionPreviewBinding
    private var livestockTransactionObject: LivestockTransactionModel? = null
    var lsTransactionList: MutableList<LivestockTransactionModel>? = null
    private lateinit var connectionHelper: ConnectionHelper
    private lateinit var database: AppDatabase
    private lateinit var loadingPopup: LoadingPopup
    private var animalWiseTransactionList: HashMap<String, List<LivestockSpecies>> = HashMap()
    var adapter: LSTransactionPreviewAdapter? = null
    var serialNo: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimalTransactionPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        loadingPopup = LoadingPopup(this@AnimalTransactionPreviewActivity)

        connectionHelper = ConnectionHelper(this)
        database = AppDatabase.getDatabase(this)

        init()
    }

    private fun init() {
        binding.toolbar.imgBack.setOnClickListener(View.OnClickListener { onBackPressed() })
        binding.toolbar.txtTitle.text = getString(R.string.livestock_transaction)
        binding.toolbar.txtSubTitle.setText(R.string.transaction_preview)
        livestockTransactionObject =
            intent.getSerializableExtra(Constants.Main.PASS_ANIMAL_TRANSACTION_LIST) as LivestockTransactionModel?

        val firstLSOCategory = intent.getStringExtra("firstLSOCategory")
        val secondLSOCategory = intent.getStringExtra("secondLSOCategory")
        val firstLSOArea = intent.getStringExtra("firstLSOArea")
        val secondLSOArea = intent.getStringExtra("secondLSOArea")

        GlobalScope.launch {
            serialNo = database.userDao().getIdNumberByUserId(SharedPref.read(SharedPref.USER_Name)!!)
            withContext(Dispatchers.Main) {
                Log.e("TAG", "init: serialNo==>"+serialNo)
            }
        }

        if (livestockTransactionObject != null) {
            livestockTransactionObject!!.verificationNumber = ""
            var livestockTransactionList: List<LivestockTransactionModel> = emptyList()
            lsTransactionList = livestockTransactionList.toMutableList()
            lsTransactionList!!.add(livestockTransactionObject!!)
            Log.e("TAG", "#live stock preview init" + Gson().toJson(livestockTransactionObject))

            try {
                binding.txtChiefIdu.text = livestockTransactionObject!!.ChiefLRMISIdu
                binding.txtFirstOwnerId.text = livestockTransactionObject!!.FirstOwnerLRMISIdu
                binding.txtFirstOwnerCategory.text = firstLSOCategory
//                binding.txtSecondOwnerCategory.text = secondLSOCategory
                binding.txtFirstOwnerArea.text = firstLSOArea
                binding.txtSecondOwnerArea.text = secondLSOArea

                GlobalScope.launch {
                    val firstOwnerLsoListObject = database.lsoListDao().getLrmisNumberIduForLrmisNumber(livestockTransactionObject!!.FirstOwnerLRMISIdu!!)
                    val selectedChief = database.chiefDao().getChiefByLrmisNumber(livestockTransactionObject!!.ChiefLRMISIdu!!)
                    withContext(Dispatchers.Main) {
                        if (firstOwnerLsoListObject != null) {
                            binding.txtFirstOwnerName.text = firstOwnerLsoListObject.name
                        }
                        if (selectedChief != null) {
                            binding.txtChiefName.text = selectedChief.chiefName.toString()
                        }
                    }
                }

                if (livestockTransactionObject!!.isNewUser!!) {
                    binding.txtSecondOwnerSurname.visibility = View.VISIBLE
                    binding.txtSecondOwnerPhoneNumber.visibility = View.VISIBLE
                    binding.txtSecondOwnerIdu.text = livestockTransactionObject!!.idNumber.toString()
                    binding.txtSecondOwnerName.text = livestockTransactionObject!!.name
                    binding.txtSecondOwnerSurname.text = livestockTransactionObject!!.surName
                    binding.txtSecondOwnerPhoneNumber.text = livestockTransactionObject!!.phone_number
                } else {
                    binding.txtSecondOwnerSurname.visibility = View.GONE
                    binding.txtSecondOwnerPhoneNumber.visibility = View.GONE
                    binding.txtSecondOwnerCategory.text = secondLSOCategory
                    binding.txtSecondOwnerIdu.text = livestockTransactionObject!!.SecondOwnerLRMISIdu
                    GlobalScope.launch {
                        val secondOwnerLsoListObject = database.lsoListDao().getLrmisNumberIduForLrmisNumber(livestockTransactionObject!!.SecondOwnerLRMISIdu!!)
                        withContext(Dispatchers.Main) {
                            if(secondOwnerLsoListObject != null) {
                                binding.txtSecondOwnerName.text = secondOwnerLsoListObject.name
                            }
                        }
                    }
                }
            } catch (e: Exception) {

            }

            setAdapter(livestockTransactionObject!!.LivestockSpecies)
        }


        binding.btnSave.setOnClickListener(View.OnClickListener
        {
            if (!checkPermission()) {
                try {
                    requestPermission()
                    if (Build.MANUFACTURER == "TECNO MOBILE LIMITED" && Build.BRAND == "TECNO" || Build.BRAND == "samsung" || Build.BRAND == "OPPO" || Build.BRAND == "vivo") {
                        Log.e("#brand", Build.BRAND)

                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        val uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }
                } catch (e: ActivityNotFoundException) {
                    val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                    startActivity(intent)
                }
            } else {
                Common_Fun.ChiefIDCardDialog(
                    this@AnimalTransactionPreviewActivity,"Verify with Babeisi Writer ID",
                    {
                        runOnUiThread(Runnable {
                            Log.e(
                                "TAG",
                                "Scanner Scan: " + it.text.toString().replace("\n", "").trim()
                            )
                            if (it.text.toString().replace("\n", "").trim().isNotEmpty()) {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                val scanNumber = it.text.toString().replace("\n", "").trim()
                                try {
                                    if (!serialNo!!.isNullOrEmpty()) {
                                        if (serialNo!! == scanNumber){
                                            lsTransactionList!!.first().verificationNumber =
                                                scanNumber
                                            transferLiveStock()
                                        } else {
                                            Toastic.toastic(
                                                context = this@AnimalTransactionPreviewActivity,
                                                message = getString(R.string.verification_donot_match),
                                                duration = Toastic.LENGTH_SHORT,
                                                type = Toastic.WARNING,
                                                isIconAnimated = false
                                            ).show()
                                        }
                                    } else {
                                        Toastic.toastic(
                                            context = this@AnimalTransactionPreviewActivity,
                                            message = getString(R.string.there_is_no_serial_number),
                                            duration = Toastic.LENGTH_SHORT,
                                            type = Toastic.WARNING,
                                            isIconAnimated = false
                                        ).show()
                                    }
                                } catch (E: Exception){

                                }

                            } else {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                Toastic.toastic(
                                    context = this@AnimalTransactionPreviewActivity,
                                    message = getString(R.string.verification_donot_match),
                                    duration = Toastic.LENGTH_SHORT,
                                    type = Toastic.WARNING,
                                    isIconAnimated = false
                                ).show()
                            }
                        })
                    },
                    {
                        runOnUiThread {
                            Log.e("TAG", "Camera initialization error: ${it.message}")
                            Common_Fun.snackBar(
                                binding.root,
                                it.message.toString()
                            )
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
                        }
                    },
                    object : Common_Fun.Companion.OnCloseBtnClickListener() {
                        override fun onUpdateComplete(status: Int) {
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
//                        startActivity(
//                            Intent(
//                                this@AnimalTransactionPreviewActivity,
//                                HomeActivity::class.java
//                            )
//                        )
                        }
                    })
            }
//            transferLiveStock()
        })
    }

    private fun babeisiNoVerifyApi(
        babeisiNo: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        connectionHelper.getVerifyBabeisiNoApi(babeisiNo, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                Log.d(
                    "TAG",
                    "onSuccess: response.getWardListRes() " + response.babeisiNoVerificationResponse
                )
                if (response.babeisiNoVerificationResponse!!.verified) {
                    callback.onUpdateComplete(1)
                } else {
                    callback.onUpdateComplete(0)
                }
            }

            override fun onFailure(error: String) {
                Log.e("TAG", "onFailure: Ward" + error)
                callback.onUpdateComplete(1)
            }
        })
    }

    private fun successPopUpDialog() {
        var pd = CommonPopup(this@AnimalTransactionPreviewActivity)
        var type = resources.getString(R.string.app_name)
        var msg = resources.getString(R.string.livestock_transfer_successfully)
        pd.setTitle(type)
        pd.setSubTitle(msg)
        pd.setCancelable(false)
        pd.setonAcceptButton(
            resources.getString(R.string.go_to_home),
            object : CommonPopup.OnAcceptClick {
                override fun onAccept() {
                    pd.dismiss()
                    startActivity(
                        Intent(
                            this@AnimalTransactionPreviewActivity,
                            HomeActivity::class.java
                        )
                    )
                }
            })
        pd.visibleGoneCancelButton()
        pd.show()
    }

    private fun transferLiveStock() {
        loadingPopup.show()
        GlobalScope.launch {
            Log.e("TAG", "findViewById: lsTransactionObj == > $lsTransactionList")
            connectionHelper.liveStockTransactionUpdateApi(lsTransactionList!!.first(), object :
                ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    loadingPopup.dismiss()
                    successPopUpDialog()
                    val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                    if (areaCSV.isNotEmpty()) {
                        val application: MyApp = application as MyApp
                        if (application.getUpdateService() != null) {
                            application.getUpdateService()!!
                                .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber,
                                    areaCSV, true,
                                    object : UpdateService.OnUpdateCompleteListener() {
                                        override fun onUpdateComplete(status: Int) {
                                            if (status == 1) {
                                                Log.e("TAG", "onUpdateComplete: status==> $status")
                                            }
                                        }
                                    })
                        }
                    }
                }

                override fun onFailure(error: String) {
                    loadingPopup.dismiss()
                    Log.e("TAG", "onfail callback : KKK ===> " + error)
                }
            })
        }
    }

    private fun setAdapter(lsoUpdates: List<LivestockSpecies>) {
        binding.livestockListRecycler.setHasFixedSize(true)
        binding.livestockListRecycler.layoutManager = LinearLayoutManager(this)
        animalWiseTransactionList = groupByLRMISNumberOfChief(lsoUpdates)
        val animalList = arrayListOf<String>()

        for (key in animalWiseTransactionList.keys) {
            animalList.add(key)
        }

        adapter = LSTransactionPreviewAdapter(
            this@AnimalTransactionPreviewActivity,
            animalWiseTransactionList,
            animalList
        )
        binding.livestockListRecycler.adapter = adapter
    }

    fun groupByLRMISNumberOfChief(getTransactionList: List<LivestockSpecies>): HashMap<String, List<LivestockSpecies>> {
        val animalWiseTransaction = HashMap<String, List<LivestockSpecies>>()
        for (transaction in getTransactionList) {
            val animalKind = transaction.livestockspecies
            if (animalKind != null) {
                val existingTransactions = animalWiseTransaction[animalKind]
                val newTransaction = if (existingTransactions == null) {
                    ArrayList<LivestockSpecies>()
                } else {
                    ArrayList(existingTransactions)
                }
                newTransaction.add(transaction)
                animalWiseTransaction[animalKind] = newTransaction
            }
        }

        return animalWiseTransaction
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
                    Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA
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
}