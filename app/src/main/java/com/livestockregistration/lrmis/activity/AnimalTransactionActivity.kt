package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.mahdiasd.filepicker.FileModel
import com.mahdiasd.filepicker.FilePicker
import com.mahdiasd.filepicker.FilePickerListener
import com.mahdiasd.filepicker.PickerMode
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.LSTransactionListAdapter
import com.livestockregistration.lrmis.databinding.ActivityAnimalTransactionBinding
import com.livestockregistration.lrmis.frgments.UpdateLiveStockFragment
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.LivestockSpecies
import com.livestockregistration.lrmis.model.LivestockTransactionModel
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Random

class AnimalTransactionActivity : MyBaseActivity(),
    View.OnClickListener,
    UpdateLiveStockFragment.OnFragmentInteractionListener {
    private var newUserIdNumber: String? = ""
    private var newUserName: String? = ""
    private var newUserPhoneNumber: String? = ""
    private var newUserGender: String? = ""
    private var newUserDOB: String? = ""
    private var newUserSurname: String? = ""
    private var newUserDistrictId: Int? = 0
    private var TAG = "AnimalTransactionActivity"
    private lateinit var binding: ActivityAnimalTransactionBinding
    private var firstChiefLRMISNo: String? = null
    private var firstOwnerLRMISNo: String? = null
    private var firstOwnerSelectedAreaID: Int? = null
    private var firstOwnerSelectCategory: NameIdBindModel? = null
    private var secondOwnerLsoListObject: LSO? = null
    private var firstOwnerLsoListObject: LSO? = null
    private val database: AppDatabase = AppDatabase.getDatabase(this)
    private var lsSpeciesModel: MutableList<NameIdBindModel>? = null
    private var livestockTransactionObject: LivestockTransactionModel? = null
    var adapter: LSTransactionListAdapter? = null
    private lateinit var connectionHelper: ConnectionHelper
    private var livestockSpeciesList: List<LivestockSpecies>? = null
    private var lsWiseLivestockMapping: HashMap<String, List<LivestockSpecies>> = HashMap()
    var selectedFileObject: File? = null
    private lateinit var loadingPopup: LoadingPopup
    var savePath = ""
    var age_above: Boolean? = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimalTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        connectionHelper = ConnectionHelper(this)
        loadingPopup = LoadingPopup(this@AnimalTransactionActivity)

        findViewById()
    }

    private fun findViewById() {
        val userStatus = intent.getBooleanExtra(Constants.Main.PASS_USER_STATUS, false)

        if (userStatus) {
            newUserDistrictId = intent.getIntExtra(Constants.Main.PASS_DISTRICT_ID, 0)
            newUserName = intent.getStringExtra(Constants.Main.PASS_NAME)
            newUserIdNumber = intent.getStringExtra(Constants.Main.PASS_ID_NUMBER)
            newUserPhoneNumber = intent.getStringExtra(Constants.Main.PASS_PHONE_NUMBER)
            newUserGender = intent.getStringExtra(Constants.Main.PASS_GENDER)
            newUserDOB = intent.getStringExtra(Constants.Main.PASS_DOB)
            newUserSurname = intent.getStringExtra(Constants.Main.PASS_SURNAME)
            age_above = intent.getBooleanExtra(Constants.Main.PASS_USER_AGE_STATUS, false)
        } else {
            secondOwnerLsoListObject =
                intent.getSerializableExtra(Constants.Main.PASS_LSO_RESPONSE) as? LSO
        }
        firstChiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        firstOwnerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        firstOwnerSelectedAreaID = intent.getIntExtra(Constants.Main.PASS_AREA_ID, 0)
        firstOwnerSelectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        try {

            livestockSpeciesList =
                FirstOwnerFindActivity.getTransactionList!!.map { getTransaction ->
                    LivestockSpecies(
                        Id = 0,
                        livestockspecies = getTransaction.animalKind,
                        AnimalKindID = getTransaction.animalKindID,
                        gender = getTransaction.gender,
                        ageDd = getTransaction.ageDD?.toString(),
                        ageMm = getTransaction.ageMM?.toString(),
                        ageYy = getTransaction.ageYY?.toString(),
                        babeisiNo = getTransaction.babeisiNo,
                        description = getTransaction.descr,
                        allowEdit = getTransaction.allowEdit,
                        isSelected = false,
                        timestamp = generateUniqueNumber(),
                        color = getTransaction.colorName!!.trim(),
                        markingStatus = getTransaction.markingStatus,
                        isColorValid = false
                    )
                }

            Log.d(TAG, "JK livestockSpeciesList => " + Gson().toJson(livestockSpeciesList))
            setAdapter(livestockSpeciesList!!)
        } catch (e: Exception) {
        }

        lsSpeciesModel = mutableListOf<NameIdBindModel>()
        val uniqueWardsSet = HashSet<Int>()
        lsSpeciesModel!!.add(NameIdBindModel(0, getString(R.string.lbl_select_animal)))
        GlobalScope.launch {
            val animals = database.cattleDao().getAllActiveCattle().toTypedArray()
            for (animal in animals) {
                val wardId = animal.animalKindID
                if (wardId != null && uniqueWardsSet.add(wardId)) {
                    val customModel = NameIdBindModel(wardId, animal.animalKind!!)
                    lsSpeciesModel!!.add(customModel)
                }
            }
        }
        binding.toolbar.txtTitle.visibility = View.GONE
        binding.toolbar.txtSubTitle.setText(R.string.livestock_transaction)
//        binding.toolbar.imageTimeMachine.setVisibility(View.VISIBLE)

        GlobalScope.launch {
            firstOwnerLsoListObject =
                database.lsoListDao().getLrmisNumberIduForLrmisNumber(firstOwnerLRMISNo!!)
            withContext(Dispatchers.Main) {
                if (firstOwnerLsoListObject != null) {
                    binding.txtFirstOwnerArea.text = firstOwnerLsoListObject!!.areaName
                    binding.txtFirstOwnerName.text = firstOwnerLsoListObject!!.name
                }
            }
        }

        binding.txtChiefIdu.text = firstChiefLRMISNo
        binding.txtFirstOwnerId.text = firstOwnerLRMISNo
        binding.txtFirstOwnerCategory.text = firstOwnerSelectCategory!!.name

        GlobalScope.launch {
            val selectedChief = database.chiefDao().getChiefByLrmisNumber(firstChiefLRMISNo!!)
            withContext(Dispatchers.Main) {
                binding.txtChiefName.text = selectedChief.chiefName.toString()
            }
        }

        if (userStatus) {
            GlobalScope.launch {
                val districtObject =
                    database.districtDao().getDistrictById(newUserDistrictId!!)
                binding.txtSecondOwnerIdu.text = newUserIdNumber
//                binding.txtSecondOwnerCategory.text = newUserName
                binding.txtSecondOwnerName.text = newUserName
                withContext(Dispatchers.Main) {
                    binding.txtSecondOwnerArea.text = districtObject!!.name
                }
            }

            livestockTransactionObject = LivestockTransactionModel(
                Id = 0,
                FirstOwnerLRMISIdu = firstOwnerLRMISNo,
                FirstOwnerAreaId = firstOwnerSelectedAreaID,
                FirstOwnerCategoryId = firstOwnerSelectCategory!!.id,
                SecondOwnerLRMISIdu = "",
                SecondOwnerAreaId = 0,
                SecondOwnerCategoryId = 0,
                isNewUser = userStatus,
                age_above_16 = age_above,
                phone_number = newUserPhoneNumber,
                gender = newUserGender,
                dateOfBirth = newUserDOB,
                surName = newUserSurname,
                ChiefLRMISIdu = firstChiefLRMISNo,
                name = newUserName,
                districtID = newUserDistrictId,
                idNumber = newUserIdNumber!!,
                attachment = "",
                reasonForIssuing = "",
            )

        } else {
            binding.txtSecondOwnerIdu.text = secondOwnerLsoListObject!!.lrmisNumberIdu
            binding.txtSecondOwnerCategory.text = secondOwnerLsoListObject!!.categoryName
            binding.txtSecondOwnerArea.text = secondOwnerLsoListObject!!.areaName
            binding.txtSecondOwnerName.text = secondOwnerLsoListObject!!.name

            livestockTransactionObject = LivestockTransactionModel(
                Id = 0,
                FirstOwnerLRMISIdu = firstOwnerLRMISNo,
                FirstOwnerAreaId = firstOwnerSelectedAreaID,
                FirstOwnerCategoryId = firstOwnerSelectCategory!!.id,
                SecondOwnerLRMISIdu = secondOwnerLsoListObject!!.lrmisNumberIdu,
                SecondOwnerAreaId = secondOwnerLsoListObject!!.areaID,
                SecondOwnerCategoryId = secondOwnerLsoListObject!!.categoryID,
                isNewUser = userStatus,
                age_above_16 = age_above,
                phone_number = newUserPhoneNumber,
                ChiefLRMISIdu = firstChiefLRMISNo,
                name = newUserName,
                districtID = newUserDistrictId,
                idNumber = "",
                attachment = "",
                reasonForIssuing = "",
                gender = "",
                dateOfBirth = "",
                surName = "",
            )
        }


        binding.ivAddLivestock.setOnClickListener(this)
        binding.toolbar.imgBack.setOnClickListener(this)
        binding.btnPreview.setOnClickListener(this)
        binding.btnAddLivestock.setOnClickListener(this)
        binding.rlAttachment.setOnClickListener(this)
        binding.ivRemoveAttachment.setOnClickListener(this)

    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.iv_add_livestock) {

        } else if (getid == R.id.img_back) {
            onBackPressed()
        } else if (getid == R.id.btn_add_livestock) {

        } else if (getid == R.id.btn_preview) {
            btnPreviewClick()
        } else if (getid == R.id.rl_attachment) {
            fileAttachmentDialog()
        } else if (getid == R.id.iv_remove_attachment) {
            selectedFileObject = null
            binding.tvAttachment.text = getString(R.string.select_attachment)
            isSelectedAttach(null)
        }
    }

    private fun openMyFragment(transactionList: List<LivestockSpecies>, livestockName: String) {
        val transaction = supportFragmentManager.beginTransaction()
        val fragment = UpdateLiveStockFragment(transactionList, livestockName)
        transaction.replace(R.id.fragmentContainer, fragment)
        transaction.addToBackStack(null)
        transaction.commit()
    }

    override fun onCloseFragment(tempUpdatedList: List<LivestockSpecies>?, livestockName: String) {
        supportFragmentManager.popBackStack()
        Log.e(TAG, "onCloseFragment: tempUpdatedList" + Gson().toJson(tempUpdatedList))
        adapter!!.notifyDataSetChangedwithScanApprove(lsWiseLivestockMapping)

        lsWiseLivestockMapping[livestockName] = tempUpdatedList!!

    }

    /**
     * Checks if the given file extension is valid for Live Stock Owner (LSO) documents.
     *
     * The valid extensions include "jpg", "jpeg", "png", "pdf", and "doc".
     *
     * @param extension The file extension to be validated.
     * @return `true` if the extension is valid, otherwise `false`.
     */
    private fun isValidFileExtension(extension: String?): Boolean {
        val validExtensions = listOf("jpg", "jpeg", "png", "pdf", "doc")
        return extension in validExtensions
    }

    private fun btnPreviewClick() {
        if (validate()) {
            loadingPopup.show()
            var image = false
            var doc = false
            var spreadsheet = false
            var video = false
            var audio = false


            if (selectedFileObject == null) {
                loadingPopup.dismiss()
                startIntent(null)
                return
            }
            if (selectedFileObject!!.extension.toLowerCase() in listOf("jpg", "jpeg", "png")) {
                image = true
                savePath = "/Image"
            } else if (selectedFileObject!!.extension.toLowerCase() in listOf("pdf", "doc")) {
                doc = true
                savePath = "/docs"
            } else {
                savePath = ""
            }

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
                                startIntent(savePath + "/" + response.getFileUploadResponse().fileName)
                            }

                        }

                        override fun onFailure(error: String) {
                            loadingPopup.dismiss()
                            Log.e("TAG", "onfail callback : KKK ===> " + error)
                            startIntent(null)
                        }
                    })
            }

        }
    }

    private fun startIntent(fileName: String?) {
        livestockTransactionObject!!.reasonForIssuing = binding.etReason.text.toString().trim()
        livestockTransactionObject!!.ttNumber = binding.etTtNumber.text.toString().trim()
        val transactionList = livestockSpeciesList!!.toMutableList()
        transactionList.removeAll { it.isSelected == false }
        transactionList.removeAll { it.babeisiNo.isNullOrBlank() && it.color.isNullOrBlank() && it.ageDd == "0" && it.ageMm == "0" && it.ageYy == "0" }
        livestockTransactionObject!!.LivestockSpecies = transactionList
        livestockTransactionObject!!.attachment = fileName

        Log.e(TAG, "btnPreviewClick: getTransactionList" + Gson().toJson(livestockSpeciesList))

        if (transactionList.isNotEmpty()) {
//            if (transactionList.any { it.babeisiNo.isNullOrBlank() }) {
//                Common_Fun.snackBar(binding.root, "Selected Livestock BabeisiNo Blank")
//            } else {
                val intent = Intent(
                    this@AnimalTransactionActivity,
                    AnimalTransactionPreviewActivity::class.java
                )
                intent.putExtra(
                    Constants.Main.PASS_ANIMAL_TRANSACTION_LIST,
                    livestockTransactionObject
                )
                intent.putExtra("firstLSOCategory", binding.txtFirstOwnerCategory.text)
                intent.putExtra("secondLSOCategory", binding.txtSecondOwnerCategory.text)
                intent.putExtra("firstLSOArea", binding.txtFirstOwnerArea.text)
                intent.putExtra("secondLSOArea", binding.txtSecondOwnerArea.text)
                startActivity(intent)
//            }
        } else {
            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_ANY_ONE_LIVESTOCK)
        }


    }

    /**
     * Validates the input for a specific purpose.
     *
     * This function checks if the reason field is empty. If it is empty, it sets an error on the
     * reason EditText and returns false. Otherwise, it returns true, indicating that the input is valid.
     *
     * @return True if the input is valid, false otherwise.
     */
    private fun validate(): Boolean {
        if (binding.etReason.text.toString().trim().isEmpty()) {
            binding.etReason.error = Constants.Main.PLEASE_ENTER_REASON
            return false;
        } /*else if (binding.etTtNumber.text.toString().trim().isEmpty()) {
            binding.etTtNumber.error = Constants.Main.PLEASE_ENTER_Tlakana_Tsooana_No
            return false;
        }*/
        return true;
    }

    fun generateUniqueNumber(): Long {
        val currentTime = System.currentTimeMillis()
        val random = Random()
        val randomComponent = random.nextInt(1000)

        return currentTime * 1000 + randomComponent
    }

    private fun fileAttachmentDialog() {
        FilePicker(this, supportFragmentManager)
            .setMode(PickerMode.File, PickerMode.Image, PickerMode.Camera)
            .setDefaultMode(PickerMode.Image)
            .setMaxSelection(1)
            .setMaxEachFileSize(5 * 1024) // mean -> 5 mb
            .setMaxTotalFileSize(5 * 1024) // mean -> 5 mb
            .setCustomText("storage", "image", "Storage")
            .setShowFileWhenClick(true)
            .setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
            .setDeActiveColor(ContextCompat.getColor(this, R.color.colorGrey))
            .setActiveColor(ContextCompat.getColor(this, R.color.teal_600))
            .setIcons(
                imageIcon = ContextCompat.getDrawable(this, R.drawable.gallary),
                fileManagerIcon = ContextCompat.getDrawable(this, R.drawable.ic_folder),
            )
            .setListener(object : FilePickerListener {
                override fun selectedFiles(files: List<FileModel>?, uris: List<Uri>?) {
                    if (files != null && files.isNotEmpty()) {
                        var selectedFile = files[0]
                        val fileExtension = selectedFile.file.extension.toLowerCase()

                        if (isValidFileExtension(fileExtension)) {
                            selectedFileObject = selectedFile.file
                            binding.tvAttachment.text = getString(R.string.tt_attached)
                            isSelectedAttach(fileExtension)
                        } else {
                            Common_Fun.snackBar(
                                binding.root,
                                "Unsupported file type. Please select a valid file."
                            )
                        }
                    }
                }
            })
            .show()
    }

    private fun isSelectedAttach(fileExtension: String?) {
//        if (attachmentBase64 == "" || attachmentBase64.isEmpty() || attachmentBase64 == null){
//            binding.ivRemoveAttachment.visibility = View.GONE
//            return
//        }

        if (fileExtension == "doc") {
            binding.ivAttachment.setImageDrawable(getDrawable(R.drawable.ic_doc_file))
            binding.ivRemoveAttachment.visibility = View.VISIBLE
        } else if (fileExtension == "pdf") {
            binding.ivAttachment.setImageDrawable(getDrawable(R.drawable.ic_pdf_file))
            binding.ivRemoveAttachment.visibility = View.VISIBLE
        } else if (fileExtension == "jpg" || fileExtension == "jpeg" || fileExtension == "png") {
            Glide.with(this)
                .load(selectedFileObject)
                .into(binding.ivAttachment)
            binding.ivRemoveAttachment.visibility = View.VISIBLE
        } else {
            binding.ivAttachment.setImageDrawable(getDrawable(R.drawable.ic_no_attachment))
            binding.ivRemoveAttachment.visibility = View.GONE
        }
    }

    private fun setAdapter(lsoUpdates: List<LivestockSpecies>) {
        binding.livestockListRecycler.setHasFixedSize(true)
        binding.livestockListRecycler.layoutManager = LinearLayoutManager(this)
        lsWiseLivestockMapping = groupByLRMISNumberofChief(lsoUpdates)
        val animalList = arrayListOf<String>()

        for (key in lsWiseLivestockMapping.keys) {
            animalList.add(key)
        }

        adapter = LSTransactionListAdapter(this,
            lsWiseLivestockMapping, animalList,
            object : LSTransactionListAdapter.livestockOnClickListener {
                override fun onClick(
                    view: View?,
                    position: Int,
                    getTransactions: List<LivestockSpecies>,
                    livestockName: String,
                ) {
                    openMyFragment(getTransactions, livestockName)
                }
            })
        binding.livestockListRecycler.adapter = adapter
        binding.txtLivestockSize.text = animalList.size.toString()
    }

    /**
     * Groups the given list of LivestockSpecies based on their livestock species (animal kind).
     *
     * @param getTransactionList List of LivestockSpecies to be grouped.
     * @return A HashMap where the key is the livestock species (animal kind) and the value is a list
     *         of LivestockSpecies belonging to that species.
     */
    fun groupByLRMISNumberofChief(getTransactionList: List<LivestockSpecies>): HashMap<String, List<LivestockSpecies>> {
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

}