package com.livestockregistration.lrmis.activity

import android.app.Activity
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.InputFilter
import android.text.Spanned
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.getCurrentDate
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.getCurrentDateTime
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.DatePickerFragment
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.CustomSpinnerAdapter
import com.livestockregistration.lrmis.data.DbContext
import com.livestockregistration.lrmis.databinding.ActivityLiveStockUpdateBinding
import com.livestockregistration.lrmis.dialog.ImagePikerDialouge
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.Api_model.LiveStock
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount
import com.livestockregistration.lrmis.model.NameIdBindModel
//import com.stfalcon.imageviewer.StfalconImageViewer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class LiveStockUpdateActivity : MyBaseActivity(), DatePickerFragment.OnDateSetListener,
    View.OnClickListener/*,
    StockImagesAdapter.OnViewClickPhysicalImage */{
    private lateinit var binding: ActivityLiveStockUpdateBinding
    private lateinit var database: AppDatabase // Declare AppDatabase instance
    private lateinit var dbContext: DbContext
//    private val database: AppDatabase = AppDatabase.getDatabase(this)
    var chiefLRMISNo: String? = null
    var ownerLRMISNo: String? = null
    var selectCategory: NameIdBindModel? = null
//    val dbContext = DbContext(this)
    var selectedChief: Chief? = null
    var lsoUpdateObject: LSOUpdate? = null
    var orignalLsoUpdateList: LSOUpdate? = null
    var selectedAnimalKindObject: LSOUpdateAnimalCount? = null

    var LSOUpdateAnimalCount: ArrayList<LSOUpdateAnimalCount> = arrayListOf()
    var count: Long = 0
    var selectedAnimal: NameIdBindModel? = null
    var lsoUpdateAnimalCountList: List<LSOUpdateAnimalCount>? = null
    var lsoObj: LSO? = null
    var selectAnimalSpinner: Int? = null
    var nameIdBindModel: MutableList<NameIdBindModel>? = null
//    var imagesArrayList = ArrayList<String>()
//    private var stockImagesAdapter: StockImagesAdapter? = null
    private val PICK_IMAGE_REQUEST = 1
    private val REQUEST_CAMERA_AND_STORAGE_PERMISSION = 100
    var CAMERA_REQUEST_CODE = 101
    var GALLERY_REQUEST_CODE = 102
    var selectImgBase64: String? = null
    var isFirst: Boolean = false
    val REQUEST_CODE_REGISTERED_LIVESTOCK = 100
    var selectedFileObject: File? = null
    private lateinit var loadingPopup: LoadingPopup
    private lateinit var connectionHelper: ConnectionHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiveStockUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        database = AppDatabase.getDatabase(applicationContext)
        dbContext = DbContext(this)
        loadingPopup = LoadingPopup(this@LiveStockUpdateActivity)
        connectionHelper = ConnectionHelper(this)

        init()
    }

    private fun init() {

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?


        binding.toolbar.txtTitle.setText(R.string.msg_livestock_updat)
        binding.toolbar.imageTimeMachine.setVisibility(View.VISIBLE)
        binding.txtChiefNumber.text = chiefLRMISNo
        binding.txtOwnerNumber.text = ownerLRMISNo
//        binding.txtChiefCategory.text = selectCategory!!.name
        if (selectCategory != null) {
            binding.txtChiefCategory.text = selectCategory!!.name
        } else {
            Log.e("LiveStockUpdateActivity", "selectCategory is null")
            binding.txtChiefCategory.text = getString(R.string.select_category)  // Provide a default value or handle as needed
        }
        try {
            GlobalScope.launch {
                lsoObj = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
                withContext(Dispatchers.Main) {
                    binding.txtLsoName.text = lsoObj!!.name
                    binding.txtLsoName.isSelected = true
                }

                binding.etIncreaseMale.addTextChangedListener(totalIncreaseWatcher)
                binding.etIncreaseFemale.addTextChangedListener(totalIncreaseWatcher)

                binding.etDecreaseMale.addTextChangedListener(totalDecreaseWatcher)
                binding.etDecreaseFemale.addTextChangedListener(totalDecreaseWatcher)

//                binding.txtTotalAnimalNumber.addTextChangedListener(totalAnimalWatcher)

                val animalKindIds: List<Int?> =
                    FindOwnerActivity.removedLiveStockList?.distinctBy { it.animalKindID }
                        ?.map { it.animalKindID } ?: emptyList()
                Log.e(
                    "TAG",
                    "init: Exist AnimalID List => " + Gson().toJson(animalKindIds)
                )
                if (animalKindIds.isNotEmpty()) {
                    nameIdBindModel = mutableListOf<NameIdBindModel>()
                    val uniqueWardsSet = HashSet<Int>()
                    nameIdBindModel!!.add(NameIdBindModel(0, getString(R.string.lbl_select_animal)))
                    val animals =
                        database.cattleDao().getCattleByAnimalKindIds(animalKindIds).toTypedArray()
                    for (animal in animals) {
                        val wardId = animal.animalKindID
                        if (wardId != null && uniqueWardsSet.add(wardId)) {
                            val customModel = NameIdBindModel(wardId, animal.animalKind!!)
                            nameIdBindModel!!.add(customModel)
                        }
                    }
                }
                selectedChief = database.chiefDao().getChiefByLrmisNumber(chiefLRMISNo.toString())

                withContext(Dispatchers.Main) {
                    binding.txtChiefDistrict.text = selectedChief!!.districtName
                    binding.txtChiefArea.text = selectedChief!!.areaName
                    binding.txtChiefWard.text = selectedChief!!.wardName
                    binding.txtChiefName.text = selectedChief!!.chiefName.toString()
                    binding.txtChiefName.isSelected = true

                    Log.e(
                        "TAG",
                        "###init: Oncrate GET Data : = " + ownerLRMISNo.toString() + " $$ Area ID " + selectedChief!!.areaID!! + " $$ " + selectCategory!!.id
                    )
                    val liveStockList: List<LiveStock> =
                        database.liveStockDao().getLiveStocksByLRMIS_Area_Category(
                            ownerLRMISNo.toString(),
                            /*selectCategory!!.id*/selectedChief!!.areaID!!,
                            selectCategory!!.id
                        )
                    Log.e("TAG", "init: liveStockList" + liveStockList)


                    lsoUpdateAnimalCountList = liveStockList.map { liveStock ->
                        LSOUpdateAnimalCount(
                            liveStock.Id,
                            AnimalKind = liveStock.animalKind,
                            animalKindID = liveStock.animalKindID,
                            categoryID = liveStock.categoryID,
                            categoryName = liveStock.categoryName,
                            LastModifyDate = getCurrentDate(),
                            SerialNo = liveStock.serialNo.toString(),
                            MaleCount = liveStock.maleCount.toString(),
                            FemaleCount = liveStock.femaleCount.toString(),
                            LRMISNumberofLOS = liveStock.lrmisNumber
                        )
                    }

                    lsoUpdateObject = LSOUpdate(
                        0,
                        chiefLRMISNo,
                        lsoObj!!.lrmisNumberIdu,
                        SharedPref.read(SharedPref.USER_Name),
                        "",
                        "",
                        "",
                        "",
                        false,
                        0,
                        0,
                        selectedChief!!.areaID!!,
                        selectCategory!!.id,
                        "",
                        false,
                        lsoUpdateAnimalCountList!!,
                    )
                    if (!isFirst) {
                        orignalLsoUpdateList = lsoUpdateObject
                        isFirst = true
                    }
                }
                animalKindSpinner()

                Log.e("TAG", "init: lsoUpdateAnimalCountList" + lsoUpdateAnimalCountList)
            }

        } catch (e: Exception) {

        }
        binding?.btnUpdate?.setOnClickListener(this)
        binding?.btnPreview?.setOnClickListener(this)
        binding?.toolbar?.imageTimeMachine?.setOnClickListener(this)
        binding?.toolbar?.imgBack?.setOnClickListener(this)
        binding?.rlDatePicker?.setOnClickListener(this)
        binding?.rlSelectImage?.setOnClickListener(this)
        binding?.imgBtnPicture?.setOnClickListener(this)
        binding?.ivInfo?.setOnClickListener(this)
        binding?.ivSelectedAttachment?.setOnClickListener(this)
        binding?.ivRemoveAttachment?.setOnClickListener(this)


//        binding.etPageNumber.filters = arrayOf<InputFilter>(RangeInputFilter(1, 100,binding))

        binding.etPageNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        binding.etStockBookletNumber.filters = arrayOf(AlphanumericInputFilter())

    }

    class RangeInputFilter(
        private val min: Int,
        private val max: Int,
        val binding: ActivityLiveStockUpdateBinding
    ) : InputFilter {
        override fun filter(
            source: CharSequence?,
            start: Int,
            end: Int,
            dest: Spanned?,
            dstart: Int,
            dend: Int
        ): CharSequence? {
            try {
                val input = (dest.toString() + source.toString()).toInt()
                if (isInRange(min, max, input)) {
                    return null
                }
            } catch (e: NumberFormatException) {
            }
            binding.etPageNumber.error = "enter a value between $min and $max"
            return ""
        }

        private fun isInRange(a: Int, b: Int, c: Int): Boolean {
            return if (b > a) c in a..b else c in b..a
        }
    }

    private fun animalKindSpinner() {
        runOnUiThread {
            onSelectAnimalSpinner(nameIdBindModel!!.get(0))
            val customAdapter =
                CustomSpinnerAdapter(this@LiveStockUpdateActivity, nameIdBindModel!!)
            binding.animalKindSpinner.adapter = customAdapter

            binding.animalKindSpinner.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long,
                    ) {
                        val selectedItem = nameIdBindModel!![position]
                        selectAnimalSpinner = selectedItem.id
                        binding.etIncreaseReason.text.clear()
                        binding.etDecreaseReason.text.clear()
                        if (selectAnimalSpinner == 0) {
                            binding.llAnimalIncDec.visibility = View.GONE
                            binding.btnUpdate.isEnabled = false
                            binding.btnUpdate.background = resources.getDrawable(R.drawable.rectangle_bg_grey_radius_)
                            binding.btnUpdate.setTextColor(resources.getColor(R.color.black))
                        } else {
                            binding.llAnimalIncDec.visibility = View.VISIBLE
                            binding.btnUpdate.isEnabled = true
                            binding.btnUpdate.background = resources.getDrawable(R.drawable.rectangle_bg_teal_600_radius_24)
                            binding.btnUpdate.setTextColor(resources.getColor(R.color.white))
                        }
                        onSelectAnimalSpinner(nameIdBindModel!![position])
                        Log.e("TAG", "onItemSelected: Name Animal ====>" + selectedAnimal!!.name)
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }
                }

        }
    }
    private fun setEditTextValue(editText: EditText, value: Int, hint: String) {
        if (value == 0) {
            editText.hint = hint
            editText.setText("")
        } else {
            editText.setText(value.toString())
        }
    }
    fun onSelectAnimalSpinner(nameIdBindModel: NameIdBindModel) {

        selectedAnimal = nameIdBindModel

        selectedAnimalKindObject = null
        for (select in orignalLsoUpdateList!!.LSUpdate) {
            if (select.animalKindID == selectedAnimal!!.id) {

                Log.e("TAG", "onSelectAnimalSpinner: select.IncreaseReason = "+select.IncreaseReason )
                binding.etIncreaseReason.setText(select.IncreaseReason ?: "")
                binding.etDecreaseReason.setText(select.DecreaseReason ?: "")
                setEditTextValue(binding.etIncreaseMale, select.IncMale!!, "Enter Male Count")
                setEditTextValue(binding.etDecreaseMale, select.DecMale!!, "Enter Male Count")
                setEditTextValue(binding.etIncreaseFemale, select.IncFemale!!, "Enter Female Count")
                setEditTextValue(binding.etDecreaseFemale, select.DecFemale!!, "Enter Female Count")
//                binding.etIncreaseMale.setText(select.IncMale.toString())
//                binding.etDecreaseMale.setText(select.DecMale.toString())
//                binding.etIncreaseFemale.setText(select.IncFemale.toString())
//                binding.etDecreaseFemale.setText(select.DecFemale.toString())
//                selectedAnimalKindObject = select

                binding.txtTotalAnimalDecrease.text = getAddition(
                    binding.txtIncMaleTotal.text.toString(),
                    binding.txtIncFemaleTotal.text.toString()
                )
                binding.txtTotalAnimalIncrease.text = getAddition(
                    binding.txtIncMaleTotal.text.toString(),
                    binding.txtIncFemaleTotal.text.toString()
                )
                break
            } else {
                binding.etIncreaseMale.text = null
                binding.etDecreaseMale.text = null
                binding.etIncreaseFemale.text = null
                binding.etDecreaseFemale.text = null
                binding.txtTotalAnimalIncrease.text = null
                binding.txtTotalAnimalDecrease.text = null
                binding.etIncreaseReason.setText("")
                binding.etDecreaseReason.setText("")
                binding.etIncreaseMale.hint = getString(R.string.lbl_0)
                binding.etDecreaseMale.hint = getString(R.string.lbl_0)
                binding.etIncreaseFemale.hint = getString(R.string.lbl_0)
                binding.etDecreaseFemale.hint = getString(R.string.lbl_0)
                binding.txtTotalAnimalIncrease.hint = getString(R.string.lbl_0)
                binding.txtTotalAnimalDecrease.hint = getString(R.string.lbl_0)
                binding.etIncreaseReason.hint = getString(R.string.msg_increase_due_to)
                binding.etDecreaseReason.hint = getString(R.string.msg_decrease_due_to)
            }
        }
        for (select in lsoUpdateAnimalCountList!!) {
            if (select.animalKindID == selectedAnimal!!.id) {
                binding.txtIncMaleTotal.setText(select.MaleCount.toString())
                binding.txtIncFemaleTotal.setText(select.FemaleCount.toString())
                binding.txtDecMaleTotal.setText(select.MaleCount.toString())
                binding.txtDecFemaleTotal.setText(select.FemaleCount.toString())
//                binding.etIncreaseReason.setText("")
//                binding.etDecreaseReason.setText("")
//                binding.etIncreaseReason.hint = getString(R.string.msg_increase_due_to)
//                binding.etDecreaseReason.hint = getString(R.string.msg_decrease_due_to)
                decreasePartDisable()
                binding.txtTotalAnimalDecrease.text = getAddition(
                    binding.txtIncMaleTotal.text.toString(),
                    binding.txtIncFemaleTotal.text.toString()
                )
                binding.txtTotalAnimalIncrease.text = getAddition(
                    binding.txtIncMaleTotal.text.toString(),
                    binding.txtIncFemaleTotal.text.toString()
                )
                break
            } else {
                binding.txtIncMaleTotal.text = getString(R.string.lbl_0)
                binding.txtIncFemaleTotal.text = getString(R.string.lbl_0)
                binding.txtDecMaleTotal.text = getString(R.string.lbl_0)
                binding.txtDecFemaleTotal.text = getString(R.string.lbl_0)
//                binding.etIncreaseReason.setText("")
//                binding.etDecreaseReason.setText("")
//                binding.etIncreaseReason.hint = getString(R.string.msg_increase_due_to)
//                binding.etDecreaseReason.hint = getString(R.string.msg_decrease_due_to)
                decreasePartDisable()
            }
        }
        if (selectedAnimalKindObject == null) {
            selectedAnimalKindObject = LSOUpdateAnimalCount(
                0,
                AnimalKind = selectedAnimal!!.name,
                categoryName = selectCategory!!.name,
                LastModifyDate = getCurrentDate(),
                SerialNo = "0",
                MaleCount = "0",
                FemaleCount = "0",
                LRMISNumberofLOS = lsoObj!!.lrmisNumberIdu,
                IncreaseReason = "",
                DecreaseReason = "",
                DecMale = 0,
                DecFemale = 0,
                IncFemale = 0,
                IncMale = 0
            )
            selectedAnimalKindObject!!.animalKindID = selectedAnimal!!.id
            selectedAnimalKindObject!!.categoryID = selectCategory!!.id
        }
        decreasePartDisable()
    }

    fun decreasePartDisable() {
        if (binding.txtDecMaleTotal.text == "0" && binding.txtDecFemaleTotal.text == "0") {
            binding.etDecreaseFemale.isEnabled = false
            binding.etDecreaseMale.isEnabled = false
            binding.etDecreaseReason.isEnabled = false
        } else {
            binding.etDecreaseFemale.isEnabled = true
            binding.etDecreaseMale.isEnabled = true
            binding.etDecreaseReason.isEnabled = true
        }
    }

    private fun btnUpdateClick() {
        if (binding.animalKindSpinner.selectedItemPosition == 0){
            Log.e("TAG", "btnUpdateClick: Zero Position"+ binding.animalKindSpinner.selectedItemPosition)
            return
        }
        if (isInputValid()) {
            if (validate()) {
                val incMaleObj =
                    Common_Fun.convertToIntOrDefault(binding.etIncreaseMale.text.toString())
                val decMaleObj =
                    Common_Fun.convertToIntOrDefault(binding.etDecreaseMale.text.toString())
                val incFemaleObj =
                    Common_Fun.convertToIntOrDefault(binding.etIncreaseFemale.text.toString())
                val decFemaleObj =
                    Common_Fun.convertToIntOrDefault(binding.etDecreaseFemale.text.toString())

                val male_count = getSubtract(
                    incMaleObj,
                    decMaleObj,
                    Common_Fun.convertToIntOrDefault(binding.txtIncMaleTotal.text.toString())
                )
                val female_count = getSubtract(
                    incFemaleObj,
                    decFemaleObj,
                    Common_Fun.convertToIntOrDefault(binding.txtDecFemaleTotal.text.toString())
                )

                selectedAnimalKindObject!!.FemaleCount = female_count
                selectedAnimalKindObject!!.MaleCount = male_count
                selectedAnimalKindObject!!.IncreaseReason = binding.etIncreaseReason.text.toString()
                selectedAnimalKindObject!!.DecreaseReason = binding.etDecreaseReason.text.toString()
                selectedAnimalKindObject!!.IncMale = incMaleObj
                selectedAnimalKindObject!!.IncFemale = incFemaleObj
                selectedAnimalKindObject!!.DecMale = decMaleObj
                selectedAnimalKindObject!!.DecFemale = decFemaleObj
                selectedAnimalKindObject!!.LastModifyby = SharedPref.read(SharedPref.USER_Name)
                selectedAnimalKindObject!!.CreatedDate = getCurrentDate()


                val index =
                    lsoUpdateObject!!.LSUpdate.indexOfFirst { it.AnimalKind == selectedAnimalKindObject!!.AnimalKind }
                val currentList = lsoUpdateObject!!.LSUpdate.toMutableList()

                if (index != -1) {
                    currentList[index] = selectedAnimalKindObject!!
                } else {
                    currentList.add(selectedAnimalKindObject!!)
                }
                lsoUpdateObject!!.LSUpdate = currentList

                animalKindSpinner()
                selectAnimalSpinner = 0
                binding.btnPreview.background = resources.getDrawable(R.drawable.rectangle_bg_teal_600_radius_24)
                binding.btnPreview.setTextColor(resources.getColor(R.color.white))
                Log.e("TAG", "Update lsoUpdateAnimalCountList" + lsoUpdateAnimalCountList)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.btn_preview) {
            btnPreview();
        } else if (getid == R.id.btn_update) {
            btnUpdateClick();
        } else if (getid == R.id.img_back) {
            onBackPressed()
        } else if (getid == R.id.rl_date_picker) {
            rlDatePicker()
        } else if (getid == R.id.imageTimeMachine) {
            imageTimeMachineOnclick()
        } else if (getid == R.id.iv_remove_attachment) {
//            selectImgBase64 = null
            selectedFileObject = null
            binding.ivSelectedAttachment.setImageDrawable(null)
            binding.rlAttachedImg.visibility = View.GONE
            binding.imgBtnPicture.visibility = View.VISIBLE
        } else if (getid == R.id.iv_selected_attachment) {
            val tempDrawable = binding.ivSelectedAttachment.drawable
            if (tempDrawable != null) {
                if (tempDrawable is BitmapDrawable) {
                    val imageBitmap = tempDrawable.bitmap
//                    StfalconImageViewer.Builder(
//                        this,
//                        listOf(imageBitmap)
//                    ) { view, image ->
//                        view.setImageBitmap(image)
//                    }.show()
                }
            }
        } else if (getid == R.id.iv_info) {
            val intent =
                Intent(this@LiveStockUpdateActivity, MasterStockRegisterActivity::class.java)
            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
            startActivityForResult(intent, REQUEST_CODE_REGISTERED_LIVESTOCK)
        } else if (getid == R.id.rl_select_image) {
            val imagePikerDialouge = ImagePikerDialouge(this@LiveStockUpdateActivity)
            if (!checkPermission()) {

                Toast.makeText(
                    this@LiveStockUpdateActivity,
                    "Please,Grant Camera and Gallery Permission",
                    Toast.LENGTH_SHORT
                ).show()
                requestPermission()

            } else {
                imagePikerDialouge.show()
//                initImageAdapter()
            }

        } else if (getid == R.id.img_btn_picture) {
            val imagePikerDialouge = ImagePikerDialouge(this@LiveStockUpdateActivity)
            if (!checkPermission()) {

                Toast.makeText(
                    this@LiveStockUpdateActivity,
                    "Please,Grant Camera and Gallary Permission",
                    Toast.LENGTH_SHORT
                ).show()
                requestPermission()

            } else {
                imagePikerDialouge.show()
//                initImageAdapter()
            }

        }
    }

    private fun checkPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val resultREAD_MEDIA_IMAGES =
                ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_MEDIA_IMAGES
                )
            val resultCamera =
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)

            return (resultCamera == PackageManager.PERMISSION_GRANTED
                    && resultREAD_MEDIA_IMAGES == PackageManager.PERMISSION_GRANTED)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val resultReadStorage =
                ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                )
            val resultWriteStorage =
                ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            val resultCamera =
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)

            return (resultReadStorage == PackageManager.PERMISSION_GRANTED
                    && resultWriteStorage == PackageManager.PERMISSION_GRANTED
                    && resultCamera == PackageManager.PERMISSION_GRANTED)
        } else {
            return true
        }
        return false
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.CAMERA
                ), REQUEST_CAMERA_AND_STORAGE_PERMISSION
            )
        } else {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.CAMERA
                ), REQUEST_CAMERA_AND_STORAGE_PERMISSION
            )
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_REGISTERED_LIVESTOCK) {
            if (resultCode == Activity.RESULT_OK) {

            } else if (resultCode == Activity.RESULT_CANCELED) {

            }
        }
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == CAMERA_REQUEST_CODE) {
                val finalUri = ImagePikerDialouge.cameraImageUri
                if (finalUri != null) {
                    binding.imgBtnPicture.visibility = View.GONE
                    binding.rlAttachedImg.visibility = View.VISIBLE
                    binding.txtSelectImage.text = getString(R.string.stock_report_selected)

                    try {
                        val outFile = File(cacheDir, "captured_${System.currentTimeMillis()}.jpg")
                        contentResolver.openInputStream(finalUri)?.use { input ->
                            outFile.outputStream().use { output -> input.copyTo(output) }
                        }

                        selectedFileObject = outFile

                        Log.e(
                            "TAG",
                            "onActivityResult: saved captured image = ${outFile.absolutePath}, size=${outFile.length()}"
                        )

                    Glide.with(this)
                            .load(outFile)
                            .into(binding.ivSelectedAttachment)

                    } catch (e: Exception) {
                        Log.e("TAG", "Error processing captured image", e)
                    }
                }

//                val photo: Bitmap = data.getExtras()?.get("data") as Bitmap;
//                val imagePath: String =
//                    saveImageToInternalStorage(photo)!!; // Save the image and get its path
//                binding.imgBtnPicture.visibility = View.GONE
//                binding.rlAttachedImg.visibility = View.VISIBLE
//                if (imagePath != null) {
//                    selectedFileObject = File(imagePath)
//                    binding.txtSelectImage.text = getString(R.string.stock_report_selected)
////                    selectImgBase64 = Common_Fun.imageFileToBase64(imagePath)
//                    Glide.with(this)
//                        .load(imagePath)
//                        .into(binding.ivSelectedAttachment)
//                }

//                imagesArrayList.add(imagePath)
//                stockImagesAdapter!!.notifyDataSetChanged()
//                if (File(imagePath).exists()) {
//                    Handler(Looper.getMainLooper()).postDelayed(
//                        { stockImagesAdapter!!.notifyDataSetChanged() },
//                        200
//                    )
//                }
            } else if (requestCode == GALLERY_REQUEST_CODE && data != null) {
                val selectedImageUri = data?.data!!
                val imagePath: String = getRealPathFromURI(selectedImageUri)!!;
                binding.imgBtnPicture.visibility = View.GONE
                binding.rlAttachedImg.visibility = View.VISIBLE
//                if (selectedImageUri != null) {
//                    binding.txtSelectImage.text = getString(R.string.stock_report_selected)
//                }
                if (imagePath != null) {
                    selectedFileObject = File(imagePath)
                    binding.txtSelectImage.text = getString(R.string.stock_report_selected)
//                    selectImgBase64 = Common_Fun.imageFileToBase64(imagePath)
                    Glide.with(this)
                        .load(imagePath)
                        .into(binding.ivSelectedAttachment)
                }
//                imagesArrayList.add(imagePath)
//                stockImagesAdapter!!.notifyDataSetChanged()
//                if (File(imagePath).exists()) {
//                    Handler(Looper.getMainLooper()).postDelayed(
//                        { stockImagesAdapter!!.notifyDataSetChanged() },
//                        200
//                    )
//                }
            }
        }
    }

    private fun getRealPathFromURI(uri: Uri): String? {
        var filePath = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        if (cursor != null) {
            val column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            filePath = cursor.getString(column_index)
            cursor.close()
        }
        return filePath
    }

    private fun saveImageToInternalStorage(bitmapImage: Bitmap): String? {
        val cw = ContextWrapper(applicationContext)
        val directory = cw.getDir("imageDir", MODE_PRIVATE)
        // Create imageDir if it doesn't exist
        if (!directory.exists()) {
            directory.mkdir()
        }

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"
        val file = File(directory, "$imageFileName.jpg")
        var fos: FileOutputStream? = null
        try {
            fos = FileOutputStream(file)
            bitmapImage.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            fos.flush()
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            try {
                fos?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return file.absolutePath
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"
        val storageDir = getExternalFilesDir("Pictures")
        val image = File.createTempFile(imageFileName, ".jpg", storageDir)
        return image
    }

    private fun rlDatePicker() {
        val datePickerFragment = DatePickerFragment()
        datePickerFragment.show(supportFragmentManager, "datePicker")
    }

    private fun imageTimeMachineOnclick() {
        val intent =
            Intent(this@LiveStockUpdateActivity, LiveStockUpdateHistoryActivity::class.java)
//        intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.STOCK_UPDATE)
        intent.putExtra(Constants.Main.PASS_LSOUPDATE_OBJ, lsoUpdateObject)
        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
        intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
        intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
        intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_UPDATE)
        startActivity(intent)
    }

//    private fun initImageAdapter() {
//        stockImagesAdapter =
//            StockImagesAdapter(imagesArrayList, this@LiveStockUpdateActivity, this, 2)
//        val gridLayoutManager: GridLayoutManager =
//            GridLayoutManager(this@LiveStockUpdateActivity, 3, LinearLayoutManager.VERTICAL, false)
//        binding.rvStockPhotos.setLayoutManager(gridLayoutManager)
//        binding.rvStockPhotos.setAdapter(stockImagesAdapter)
//    }

//    override fun onViewClickDelete(position: Int) {
//        //Common_Fun.deleteImageFromFolder(imagesArrayList.get(position))
//        binding.rvStockPhotos.visibility = View.GONE
//        binding.imgBtnPicture.visibility = View.VISIBLE
//
//        binding.txtSelectImage.text = getString(R.string.select_stock_report)
//        imagesArrayList.removeAt(position)
//        selectImgBase64 = null
//        stockImagesAdapter!!.notifyDataSetChanged()
//    }

    private fun btnPreview() {
        val currentList = lsoUpdateObject!!.LSUpdate.toMutableList()
        currentList.removeAll { it.IncreaseReason == null && it.DecreaseReason == null && it.IncFemale == 0 && it.DecFemale == 0 && it.IncMale == 0 && it.DecMale == 0 }
        if (currentList.isEmpty()) {
            Common_Fun.snackBar(binding.root, Constants.Main.UPDATE_ANY_ONE_LIVESTOCK_RECORD)
            return
        }
        for (item in currentList) {
            if ((item.IncFemale!! > 0 || item.IncMale!! > 0) && item.IncreaseReason.isNullOrBlank()) {
                Common_Fun.snackBar(binding.root, "Please enter Increase Reason for ${item.AnimalKind}")
                return
            }
            if ((item.DecFemale!! > 0 || item.DecMale!! > 0) && item.DecreaseReason.isNullOrBlank()) {
                Common_Fun.snackBar(binding.root, "Please enter Decrease Reason for ${item.AnimalKind}")
                return
            }
        }

//        if (selectImgBase64 == null) {
//            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_MASTER_STOCK_REPORT)
//            return
//        }
        if (binding.txtSelectDate.text.trim().toString().isEmpty()){
            Common_Fun.snackBar(binding.root, Constants.Main.SELECT_DATE)
            return
        }
        if (binding.etPageNumber.text.trim().toString().isEmpty()){
            Common_Fun.snackBar(binding.root, Constants.Main.ENTER_PAGE_NO)
            return
        }
        if (binding.etStockBookletNumber.text.trim().toString().isEmpty()) {
            Common_Fun.snackBar(binding.root, Constants.Main.ENTER_STOCK_BOOKLET_NO)
            return
        }
        if (selectedFileObject == null) {
            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_MASTER_STOCK_REPORT)
            return
        }

        Log.e("TAG", "btnPreview: currentList = "+ Gson().toJson(currentList))
        loadingPopup.show()
        var image = false
        var doc = false
        var spreadsheet = false
        var video = false
        var audio = false
        var savePath = ""

        if (selectedFileObject!!.extension.toLowerCase() in listOf("jpg", "jpeg", "png")) {
            image = true
            savePath = "/Image"
        } else if (selectedFileObject!!.extension.toLowerCase() in listOf("pdf", "doc")) {
            doc = true
            savePath = "/docs"
        } else {
            savePath = ""
        }

        Log.e("TAG", "##btnPreview: savePath=" + savePath + " == IMAGE == "+ image + " == DOC == " + doc)

        GlobalScope.launch {
            connectionHelper.fileUploadApi(
                selectedFileObject!!,
                image,
                doc,
                spreadsheet,
                video,
                audio,
                savePath,
                object :
                    ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            Log.e(
                                "TAG",
                                "File Upload Response : " + Gson().toJson(response.getFileUploadResponse())
                            )
                            loadingPopup.dismiss()
                            previewStartActivity(currentList, response.getFileUploadResponse().fileName!!,true)
                        }

                    }

                    override fun onFailure(error: String) {
                        loadingPopup.dismiss()
                        Log.e("TAG", "onfail callback : KKK ===> " + error)
                        previewStartActivity(currentList, selectedFileObject.toString(), false)
                    }
                })
        }

    }

    private fun previewStartActivity(
        currentList: MutableList<LSOUpdateAnimalCount>,
        fileName: String,
        uploadStatus: Boolean
    ) {

        lsoUpdateObject!!.LSUpdate = currentList

        lsoUpdateObject!!.PageNo = binding.etPageNumber.text.toString()
        lsoUpdateObject!!.Date = binding.txtSelectDate.text.toString()
        lsoUpdateObject!!.LastUpdateDate = getCurrentDateTime()
        lsoUpdateObject!!.StockBookletNo = binding.etStockBookletNumber.text.toString()
        lsoUpdateObject!!.Photo = fileName
        lsoUpdateObject!!.whichModule = 0
        lsoUpdateObject!!.isPhotoUpload = uploadStatus
        passLsoUpdateList = lsoUpdateObject
        val intent =
            Intent(this@LiveStockUpdateActivity, LiveStockUpdatePreviewActivity::class.java)
//        intent.putExtra(Constants.Main.PASS_LSO_UPDATE_LIST, lsoUpdateObject)
        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, selectedChief)
        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER, chiefLRMISNo)
        intent.putExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER, ownerLRMISNo)
        intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
        intent.putExtra(Constants.Main.PASS_VISIBILITY, Constants.Main.SAVE)
        startActivity(intent)
    }

    /**
     * Calculates the subtraction of [incMale] from [decMale] and subtracts the result from [totalStr].
     *
     * @param incMale The value to be added.
     * @param decMale The value to be subtracted.
     * @param totalStr The total value from which the subtraction is performed.
     * @return The result of subtracting [incMale] from [decMale] and then subtracting the result from [totalStr].
     * If the input is not valid, returns "Invalid input".
     */
    fun getSubtract(incMale: Int, decMale: Int, totalStr: Int): String {
        try {
            val total = totalStr
            val result: Int?
            val finalTotal: Int?

            result = decMale - incMale
            finalTotal = total - result

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "Invalid input"
        }
    }

    /**
     * Adds two strings representing numbers and returns the result as a string.
     *
     * @param string1 The first string representing a number.
     * @param string2 The second string representing a number.
     * @return The sum of the two input numbers as a string. If the input strings are not valid numbers,
     * it returns "Invalid input".
     * @throws NumberFormatException If the input strings cannot be parsed as numbers.
     */
    fun getAddition(string1: String, string2: String): String {
        try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 + value2

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "Invalid input"
        }
    }

    private val totalIncreaseWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(editable: Editable?) {
            val value1 = binding.etIncreaseMale.text.toString().toIntOrNull() ?: 0
            val value2 = binding.etIncreaseFemale.text.toString().toIntOrNull() ?: 0
            val value3 = binding.txtIncMaleTotal.text.toString().toIntOrNull() ?: 0
            val value4 = binding.txtIncFemaleTotal.text.toString().toIntOrNull() ?: 0
            val result = value1 + value2
            val total_inc = value1 + value2 + value3 + value4
            binding.txtTotalIncrease.text = result.toString()
            binding.etTotalIncrease.text = result.toString()
            binding.txtTotalAnimalIncrease.text = total_inc.toString()
        }
    }
    private val totalDecreaseWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(editable: Editable?) {
            val value1 = binding.etDecreaseMale.text.toString().toIntOrNull() ?: 0
            val value2 = binding.etDecreaseFemale.text.toString().toIntOrNull() ?: 0
            val value3 = binding.txtDecMaleTotal.text.toString().toIntOrNull() ?: 0
            val value4 = binding.txtDecFemaleTotal.text.toString().toIntOrNull() ?: 0

            hideKeyboard(this@LiveStockUpdateActivity)
            // Ensure value1 is less than or equal to value3
            if (value1 <= value3 && value2 <= value4) {

                val total_animal = value3 + value4
                val dec_animal = value1 + value2
                val total_dec = total_animal - dec_animal

                binding.etTotalDecrease.text = dec_animal.toString()
                binding.txtTotalDecrease.text = dec_animal.toString()
                binding.txtTotalAnimalDecrease.text = total_dec.toString()

            } /*else {
                val dec_animal = 0
                val total_dec = 0

                binding.etTotalDecrease.text = dec_animal.toString()
                binding.txtTotalDecrease.text = dec_animal.toString()
                binding.txtTotalAnimalDecrease.text = total_dec.toString()

                val text: String =
                    "OOps! Wrong data Enter"
                Common_Fun.snackBar(binding.lLiveStockUpdateActivity, text)

            }*/
        }
    }
    private val totalAnimalWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(editable: Editable?) {

            val male_count = getSubtract(
                Common_Fun.convertToIntOrDefault(binding.etIncreaseMale.text.toString()),
                Common_Fun.convertToIntOrDefault(binding.etDecreaseMale.text.toString()),
                Common_Fun.convertToIntOrDefault(binding.txtIncMaleTotal.text.toString())
            )
            val female_count = getSubtract(
                Common_Fun.convertToIntOrDefault(binding.etIncreaseFemale.text.toString()),
                Common_Fun.convertToIntOrDefault(binding.etDecreaseFemale.text.toString()),
                Common_Fun.convertToIntOrDefault(binding.txtIncMaleTotal.text.toString())
            )
            val result = male_count + female_count
//            binding.txtTotalAnimalNumber.text = result
        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onDateSet(date: Date) {
        binding.txtSelectDate.setText(Common_Fun.getDisplayDateFrom(date))
    }

    private fun validate(): Boolean {
        val value1 = binding.etDecreaseMale.text.toString().toIntOrNull() ?: 0
        val value2 = binding.etDecreaseFemale.text.toString().toIntOrNull() ?: 0
        val value3 = binding.txtDecMaleTotal.text.toString().toIntOrNull() ?: 0
        val value4 = binding.txtDecFemaleTotal.text.toString().toIntOrNull() ?: 0
        if (value1 > value3) {
            Common_Fun.snackBar(binding.root, getString(R.string.decrease_male_count_invalid))
            return false;
        } else if (value2 > value4) {
            Common_Fun.snackBar(binding.root, getString(R.string.decrease_female_count_invalid))
            return false;
        } /*else if (binding.etDecreaseReason.text.toString().trim().isEmpty()) {
            if (value1 > 0 || value2 > 0) {
                Common_Fun.snackBar(binding.root, getString(R.string.please_enter_decrease_reason))
                return false;
            }
        } else if (binding.etIncreaseReason.text.toString().trim().isNotEmpty()) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_enter_increase_reason))
            return false;
        }*/
        return true;
    }

    /**
     * Checks whether the input values are valid.
     *
     * @return `true` if at least one of the input values is not empty or zero; `false` otherwise.
     */
    fun isInputValid(): Boolean {
        val etList = listOf(binding.etIncreaseMale, binding.etIncreaseFemale,
            binding.etDecreaseMale, binding.etDecreaseFemale)

        var isAnyEditTextFilled = false

        for (editText in etList) {
            val text = editText.text.toString().trim()
            if (text.isNotEmpty() && text != "0") {
                isAnyEditTextFilled = true
                break
            }
        }

        if (!isAnyEditTextFilled) {
            Common_Fun.snackBar(binding.root, Constants.Main.ENTER_ANY_ONE_NUMBER)
        }

        return isAnyEditTextFilled
    }


    companion object {
        var passLsoUpdateList: LSOUpdate? = null
    }

    class AlphanumericInputFilter : InputFilter {
        override fun filter(
            source: CharSequence,
            start: Int,
            end: Int,
            dest: Spanned,
            dstart: Int,
            dend: Int
        ): CharSequence? {
            for (i in start until end) {
                if (!Character.isLetterOrDigit(source[i])) {
                    return ""
                }
            }
            return null
        }
    }

}