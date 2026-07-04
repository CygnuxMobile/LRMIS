package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.Common.SpinnerClickListener
import com.livestockregistration.lrmis.Common.SpinnerDialog
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.databinding.ActivityFindNewOwnerBinding
import com.livestockregistration.lrmis.model.Api_model.Category
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class FindNewOwnerActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityFindNewOwnerBinding
    private lateinit var connectionHelper: ConnectionHelper
    private var categoryList: List<Category>? = null
    private val spinnerDialog = SpinnerDialog(this)
    private val database: AppDatabase = AppDatabase.getDatabase(this)
    val TAG = "FindNewOwnerActivity"
    var selectedCategory: NameIdBindModel? = null
    private lateinit var loadingPopup: LoadingPopup
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectedAreaID: Int? = null
    private var selectCategory: NameIdBindModel? = null

    companion object {
        var lsoListResponse: List<LSO>? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFindNewOwnerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        findViewById()
    }

    private fun findViewById() {

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectedAreaID = intent.getIntExtra(Constants.Main.PASS_AREA_ID, 0)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        connectionHelper = ConnectionHelper(this)
        loadingPopup = LoadingPopup(this@FindNewOwnerActivity)

        GlobalScope.launch {
            categoryList = database.categoryDao().getAllCategories()
        }

        binding.toolbarLayout.txtTitle.setText(R.string.livestock_transaction)
        binding.toolbarLayout.txtSubTitle.setText(R.string.lbl_find_new_owner)

        binding.btnFindOwner.setOnClickListener(this)
        binding.btnAddNewOwner.setOnClickListener(this)
        binding.toolbarLayout.imgBack.setOnClickListener(this)
        binding.txtSelectCategory.setOnClickListener(this)
        binding.ivCloseCategory.setOnClickListener(this)

        categoeryImageChange()

    }

    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.btn_find_owner) {
            if (validation()) {
                hideKeyboard(this)
                if (binding.etLrmisNumberNewOwner.text.toString().trim() == ownerLRMISNo) {
                    Common_Fun.CustomSnackBar(
                        binding.root,
                        Constants.Main.FIRST_AND_SECOND_OWNER_SAME
                    )
                } else if (binding.etChiefLrmisNumber.text.toString().trim() == chiefLRMISNo) {
                    Common_Fun.CustomSnackBar(
                        binding.root,
                        Constants.Main.FIRST_AND_SECOND_CHIEF_SAME
                    )
                } else {
                    loadingPopup.show()
                    var categoryIdObj: String
                    if (selectedCategory == null) {
                        categoryIdObj = ""
                    } else {
                        categoryIdObj = selectedCategory!!.id.toString()
                    }
                    try {
                        val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                        val areaId = 0
                        connectionHelper.getLSOListtApi(
                            "0",
                            areaId,
                            Constants.Main.DEFAULT_DATE,
                            binding.etChiefLrmisNumber.text.toString(),
                            categoryIdObj,
                            binding.etLrmisNumberNewOwner.text.toString(),
                            object : ApiCallInterface {
                                override fun onSuccess(response: Response_Model) {
                                    hideKeyboard(this@FindNewOwnerActivity)
                                    loadingPopup.dismiss()
                                    Log.d(
                                        TAG,
                                        "onSuccess: LSO List API : " + response.lsoList.toString()
                                    )
                                    lsoListResponse = response.lsoList
                                    if (lsoListResponse!!.isNotEmpty()) {
                                        findOwnerIntent()
                                    }
                                }

                                override fun onFailure(error: String) {
                                    hideKeyboard(this@FindNewOwnerActivity)
                                    loadingPopup.dismiss()
                                    Common_Fun.CustomSnackBar(
                                        binding.root,
                                        resources.getString(R.string.no_data_found)
                                    )
                                    Log.e(TAG, "onFailure: LSO List API : $error")
                                }
                            })

                    } catch (e: Exception) {
                        hideKeyboard(this@FindNewOwnerActivity)
                        loadingPopup.dismiss()
                        Log.e(TAG, "LSO list api catch$e")
                    }
                }
                } else {
                    Common_Fun.snackBar(
                        binding.root,
                        getString(R.string.please_enter_only_one_value)
                    )
                }


        } else if (getid == R.id.btn_add_new_owner) {
//            startActivity(Intent(this, AddNewOwnerActivity::class.java))
            val intent = Intent(this, AddNewOwnerActivity::class.java)
            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
            intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
            startActivity(intent)
        } else if (getid == R.id.img_back) {
            onBackPressed()
        } else if (getid == R.id.txt_select_category) {
            getCategoryDialog()
        } else if (getid == R.id.iv_close_category) {
            selectedCategory = null
            binding.txtSelectCategory.text = ""
            binding.txtSelectCategory.hint = getString(R.string.select_category)
            categoeryImageChange()
        }
    }

    private fun findOwnerIntent() {
        val intent = Intent(this, FindOwnerListActivity::class.java)
        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
        intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
        intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
        intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
        startActivity(intent)
    }

    private fun getCategoryDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            for (category in categoryList!!.toTypedArray()) {
                val categoryCode = category.code
                if (categoryCode != null && uniqueWardsSet.add(categoryCode)) {
                    val customModel = NameIdBindModel(categoryCode, category.value!!)
                    nameIdBindModel.add(customModel)
                }
            }

            runOnUiThread(Runnable {
                spinnerDialog.setDialogTitle(getString(R.string.select_ward))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        val selectedItem = nameIdBindModel[position]
                        selectedCategory = selectedItem
                        binding.txtSelectCategory.text = selectedItem.name
                        categoeryImageChange()
                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
            })
        }
    }

    private fun validation(): Boolean {
        val viewsToValidate = listOf<CharSequence>(
            binding.etChiefLrmisNumber.text,
            binding.txtSelectCategory.text,
            binding.etLrmisNumberNewOwner.text
        )
        return viewsToValidate.any { it.isNotEmpty() }
    }

    fun categoeryImageChange() {
        if (binding.txtSelectCategory.text.isEmpty()) {
            binding.ivCloseCategory.setImageResource(R.drawable.ic_search_black_36dp)
        } else {
            binding.ivCloseCategory.setImageResource(R.drawable.ic_gray_close)
        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
    }
}