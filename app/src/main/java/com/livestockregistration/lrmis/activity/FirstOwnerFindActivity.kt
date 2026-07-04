package com.livestockregistration.lrmis.activity


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SpinnerClickListener
import com.livestockregistration.lrmis.Common.SpinnerDialog
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.databinding.ActivityFirstOwnerFindBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.GetTransaction
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Random

class FirstOwnerFindActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityFirstOwnerFindBinding
    private lateinit var loadingPopup: LoadingPopup
    lateinit var database: AppDatabase
    val TAG = "FirstOwnerFindActivity"
    var areaSelectedItemId: Int? = null
    var wardSelectedItemId: Int? = null
    var districtSelectedItemId: Int? = null
    var selectedCategory: NameIdBindModel? = null
    private var areaWiseChiefList: List<Chief>? = null
    private var areaWiseLSOList: List<LSO>? = null
    private val spinnerDialog = SpinnerDialog(this)
    private lateinit var connectionHelper: ConnectionHelper
    var wardWiseChiefHashMap: HashMap<Int, List<Chief>> = HashMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirstOwnerFindBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        iniastialize_fun()
        findViewById()

    }

    private fun iniastialize_fun() {
        loadingPopup = LoadingPopup(this)
        database = AppDatabase.getDatabase(this)
        connectionHelper = ConnectionHelper(this)
    }


    private fun findViewById() {
//        binding.txtTitle.setText(R.string.transaction_find_owner)
        binding.btnFindOwner.setOnClickListener(this)
        binding.imgBack.setOnClickListener(this)
        binding.txtSelectDistrict.setOnClickListener(this)
        binding.txtSelectWard.setOnClickListener(this)
        binding.txtSelectArea.setOnClickListener(this)
        binding.txtSelectCategory.setOnClickListener(this)
    }


    companion object {
        var getTransactionList: List<GetTransaction>? = null
    }


    private fun getDistrictDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val areas = database.districtDao().getAllDistricts().toTypedArray()
                for (area in areas) {
                    val areaId = area.id
                    if (areaId != null && uniqueWardsSet.add(areaId)) {
                        val customModel = NameIdBindModel(areaId, area.name!!)
                        nameIdBindModel.add(customModel)
                    }
                }
            } catch (e: Exception) {

            }
            runOnUiThread(Runnable {
                spinnerDialog.setDialogTitle(getString(R.string.select_district))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        hideKeyboard(this@FirstOwnerFindActivity)
                        val selectedItem = nameIdBindModel[position]
                        binding.txtSelectDistrict.text = selectedItem.name
                        districtSelectedItemId = selectedItem.id
                        wardSelectedItemId = 0
                        areaSelectedItemId = 0
                        binding.txtSelectWard.text = ""
                        binding.txtSelectArea.text = ""
                        binding.etNumberOfChief.text = ""
                        binding.etOwnerLrmis.text.clear()
                        binding.txtSelectCategory.text = ""
                        selectedCategory = null
                        Log.d(TAG, "onItemClick: selectedItem District = > $selectedItem")
                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
            })
        }
    }

    private fun getWardDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val areas =
                    database.wardDao().getWardsByDistrictId(districtSelectedItemId!!).toTypedArray()
                for (area in areas) {
                    val areaId = area.id
                    if (areaId != null && uniqueWardsSet.add(areaId)) {
                        val customModel = NameIdBindModel(areaId, area.name!!)
                        nameIdBindModel.add(customModel)
                    }
                }
            } catch (e: Exception) {

            }
            runOnUiThread(Runnable {
                spinnerDialog.setDialogTitle(getString(R.string.select_ward))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        val selectedItem = nameIdBindModel[position]
                        binding.txtSelectWard.text = selectedItem.name
                        wardSelectedItemId = selectedItem.id
                        areaSelectedItemId = 0
                        binding.txtSelectArea.text = ""
                        binding.etNumberOfChief.text = ""
                        binding.etOwnerLrmis.text.clear()
                        binding.txtSelectCategory.text = ""
                        selectedCategory = null
                        Log.d(TAG, "onItemClick: selectedItem Ward = > " + selectedItem)
                        hideKeyboard(this@FirstOwnerFindActivity)
                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
            })
        }
    }

    private fun getAreaDialog() {
        GlobalScope.launch(Dispatchers.IO) {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val areas = database.areaDao().getAreasByWardId(wardSelectedItemId!!).toTypedArray()
                for (area in areas) {
                    val areaID = area.id
                    if (areaID != null && uniqueWardsSet.add(areaID)) {
                        val customModel = NameIdBindModel(areaID, area.name!!)
                        nameIdBindModel.add(customModel)
                    }
                }
            } catch (e: Exception) {

            }

            withContext(Dispatchers.Main) {
                spinnerDialog.setDialogTitle(getString(R.string.select_area))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        loadingPopup.show()
                        hideKeyboard(this@FirstOwnerFindActivity)
                        binding.etNumberOfChief.text = ""
                        binding.etOwnerLrmis.text.clear()
                        binding.txtSelectCategory.text = ""
                        selectedCategory = null

                        // Use safe call operator ?. to check for null
                        val selectedItem = nameIdBindModel[position]
                        binding.txtSelectArea.text = selectedItem.name
                        areaSelectedItemId = selectedItem.id
                        Log.d(
                            TAG,
                            "###onItemClick: selectedItem Area = > $areaSelectedItemId"
                        )
                        if (Common_Fun.isNetworkConnected(this@FirstOwnerFindActivity)) {
                            val application: MyApp = application as MyApp
                            if (application.getUpdateService() != null) {
                                application.getUpdateService()!!
                                    .runManualUpdate(
                                        UpdateService.ApiEnum.OnlineSync.primeNumber,
                                        selectedItem.id.toString(),
                                        false,
                                        object : UpdateService.OnUpdateCompleteListener() {
                                            override fun onUpdateComplete(status: Int) {
                                                if (status == 1) {
                                                    loadingPopup.dismiss()
                                                    Log.e(
                                                        "Find Owner",
                                                        "onUpdateComplete: status ==> $status"
                                                    )
                                                    GlobalScope.launch(Dispatchers.IO) {
                                                        val chiefCount = database.chiefDao()
                                                            .getAreaToChief(areaSelectedItemId!!)
                                                        areaWiseLSOList = database.lsoListDao()
                                                            .getLSOsByCategoryIdAndAreaId(
                                                                areaSelectedItemId!!
                                                            )
                                                        withContext(Dispatchers.Main) {
                                                            binding.etNumberOfChief.text =
                                                                chiefCount
                                                            if (areaWiseLSOList!!.isEmpty()) {
                                                                Common_Fun.snackBar(
                                                                    binding.root,
                                                                    resources.getString(R.string.no_owner_list_found_in_this_area)
                                                                )
                                                                areaSelectedItemId = null
                                                                binding.txtSelectArea.text =
                                                                    ""
                                                                binding.txtSelectArea.hint =
                                                                    resources.getString(R.string.select_area)
                                                                binding.etOwnerLrmis.text.clear()
                                                            } else {
                                                                val lrmisNumberIduList =
                                                                    areaWiseLSOList?.distinctBy { it.lrmisNumberIdu.orEmpty() }
                                                                        ?.mapNotNull { it.lrmisNumberIdu }
                                                                        ?: emptyList()

                                                                val adapter = ArrayAdapter(
                                                                    applicationContext,
                                                                    R.layout.custom_dropdown_item,
                                                                    lrmisNumberIduList
                                                                )

                                                                binding.etOwnerLrmis.setAdapter(
                                                                    adapter
                                                                )
                                                                binding.etOwnerLrmis.setOnItemClickListener { parent, view, position, id ->
                                                                    hideKeyboard(this@FirstOwnerFindActivity)
                                                                    Log.e(
                                                                        TAG,
                                                                        "Auto select LRMIS No : " + lrmisNumberIduList[position]
                                                                    )
                                                                    binding.txtSelectCategory.text =
                                                                        ""
                                                                    selectedCategory = null
                                                                }
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    loadingPopup.dismiss()
                                                    Log.e(
                                                        "Find Owner",
                                                        "onUpdateComplete: status Else ==> $status"
                                                    )
                                                }
                                            }
                                        })
                            }
                        } else {
                            Common_Fun.snackBar(
                                binding.root,
                                "No internet connection"
                            )
                        }
                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
            }
        }
    }

    private fun getCategoryDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()

            val categories =
                areaWiseLSOList?.filter { it.lrmisNumberIdu == binding.etOwnerLrmis.text.toString().trim() }
                    ?: emptyList()

            try {
                for (category in categories) {
                    val categoryID = category.categoryID
                    if (categoryID != null && uniqueWardsSet.add(categoryID)) {
                        val customModel = NameIdBindModel(categoryID, category.categoryName!!)
                        nameIdBindModel.add(customModel)
                    }
                }
            } catch (e: Exception) {

            }

            runOnUiThread(Runnable {
                spinnerDialog.setDialogTitle(getString(R.string.select_category))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        val selectedItem = nameIdBindModel[position]
                        binding.txtSelectCategory.text = selectedItem.name
                        selectedCategory = selectedItem
                        hideKeyboard(this@FirstOwnerFindActivity)

                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
                Log.e(TAG, "getCategoryDialog: nameIdBindModel" + nameIdBindModel.size)
            })
        }
    }


    private fun validate(): Boolean {
        if (wardSelectedItemId == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_ward))
            return false
        } else if (areaSelectedItemId == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_area))
            return false
        } else if (binding.etOwnerLrmis.text.toString() == "") {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_LRMIS_no))
            return false
        } else if (selectedCategory == null || selectedCategory!!.id == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_category))
            return false
        }
        return true
    }

    private fun notNullValidate(): Boolean {
        val abc = listOf(
            binding.txtSelectDistrict,
            binding.txtSelectWard,
            binding.txtSelectArea,
            binding.etNumberOfChief,
            binding.txtSelectCategory
        ).all { it.text?.isNotBlank() == true }
        Log.e(TAG, "notNullValidate: $abc")
        return abc
    }

    fun generateUniqueNumber(): Long {
        val currentTime = System.currentTimeMillis()
        val random = Random()
        val randomComponent = random.nextInt(1000)

        return currentTime * 1000 + randomComponent
    }

    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.txt_select_district) {
            getDistrictDialog()
        } else if (getid == R.id.txt_select_ward) {
            getWardDialog()
        } else if (getid == R.id.txt_select_area) {
            getAreaDialog()
        } else if (getid == R.id.txt_select_category) {
            getCategoryDialog()
        } else if (getid == R.id.btn_find_owner) {
            if (validate()) {
                hideKeyboard(this@FirstOwnerFindActivity)
                Log.e(TAG, "onClick: wardWiseLSoHashMap" + Gson().toJson(wardWiseChiefHashMap))
                try {
                    loadingPopup.show()
                    connectionHelper.getTransactionApi(
                        binding.etOwnerLrmis.text.toString().trim(),
                        selectedCategory!!.id,
                        object : ApiCallInterface {
                            override fun onSuccess(response: Response_Model) {
                                loadingPopup.dismiss()
                                getTransactionList = response.getTransferList().filter { it.areaID == areaSelectedItemId } /*.map { getTransaction ->
                                        LivestockSpecies(
                                            Id = 0,
                                            livestockspecies = getTransaction.animalKind,
                                            AnimalKindID = getTransaction.animalKindID,
                                            gender = getTransaction.gender,
                                            ageDd = getTransaction.ageDD?.toString(),
                                            ageMm = getTransaction.ageMM?.toString(),
                                            ageYy = getTransaction.ageYY?.toString(),
                                            color = getTransaction.colorCode,
                                            babeisiNo = getTransaction.babeisiNo,
                                            description = getTransaction.descr,
                                            allowEdit = getTransaction.allowEdit,
                                            isSelected = false,
                                            timestamp = generateUniqueNumber()
                                        )
                                    }*/

                                if (getTransactionList!!.isNotEmpty()) {
                                    val intent = Intent(
                                        this@FirstOwnerFindActivity,
                                        FindNewOwnerActivity::class.java
                                    )
                                    intent.putExtra(
                                        Constants.Main.PASS_CHIEF_LRMIS,
                                        binding.etNumberOfChief.text.toString().trim()
                                    )
                                    intent.putExtra(
                                        Constants.Main.PASS_OWNER_LRMIS,
                                        binding.etOwnerLrmis.text.toString().trim()
                                    )
                                    intent.putExtra(
                                        Constants.Main.PASS_SELECT_CATEGORY,
                                        selectedCategory
                                    )
                                    intent.putExtra(
                                        Constants.Main.PASS_AREA_ID,
                                        areaSelectedItemId
                                    )
                                    startActivity(intent)
                                } else {
                                    loadingPopup.dismiss()
                                    Common_Fun.snackBar(
                                        binding.root,
                                        getString(R.string.not_found_livestock)
                                    )
                                }

                            }

                            override fun onFailure(error: String) {
                                loadingPopup.dismiss()
                                Common_Fun.snackBar(
                                    binding.root,
                                    getString(R.string.not_found_livestock)
                                )
                                Log.e(TAG, "onFailure: Get Transaction" + error)
                            }
                        })
                } catch (e: Exception) {
                    loadingPopup.dismiss()
                }
            }

        } else if (getid == R.id.img_back) {
            onBackPressed()
        }
    }
}
	