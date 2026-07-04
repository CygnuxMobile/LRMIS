package com.livestockregistration.lrmis.activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.DatePicker
import android.widget.RadioButton
import androidx.annotation.RequiresApi
import com.google.gson.Gson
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
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.databinding.ActivityAddNewOwnerBinding
import com.livestockregistration.lrmis.model.Api_model.VerifyUserRequestModel
import com.livestockregistration.lrmis.model.NameIdBindModel
import com.yagmurerdogan.toastic.Toastic
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddNewOwnerActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityAddNewOwnerBinding
    private val spinnerDialog = SpinnerDialog(this)
    lateinit var database: AppDatabase
    private lateinit var connectionHelper: ConnectionHelper
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectedAreaID: Int? = null
    private var selectCategory: NameIdBindModel? = null
    private var selectDistrictId: Int? = 0
    private lateinit var loadingPopup: LoadingPopup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNewOwnerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        findViewById()
    }

    private fun findViewById() {
        database = AppDatabase.getDatabase(this)
        connectionHelper = ConnectionHelper(this)
        loadingPopup = LoadingPopup(this@AddNewOwnerActivity)

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectedAreaID = intent.getIntExtra(Constants.Main.PASS_AREA_ID, 0)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        binding.toolbar.txtTitle.setText(R.string.livestock_transaction)
        binding.toolbar.txtSubTitle.setText(R.string.lbl_add_new_owner)
        binding.btnAddOwner.setOnClickListener(this)
        binding.toolbar.imgBack.setOnClickListener(this)
        binding.txtDistrict.setOnClickListener(this)
        binding.rlDatePicker.setOnClickListener(this)

//        getDistrictListApi()
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.btn_add_owner) {
            if (validate()) {
                var age_above = false
//                if (binding.ageCheckbox.isChecked) {
//                    age_above = true

//                }
                val isValid = isDateAtLeast16YearsOld(binding.txtSelectDate.text.trim().toString())
                if (isValid) {
                    val selectedGenderId = binding.radioGroupGender.checkedRadioButtonId

                    val selectedRadioButton: RadioButton = findViewById(selectedGenderId)
                    val selectedGender = selectedRadioButton.text.toString()

                    hideKeyboard(this@AddNewOwnerActivity)
                    citizenApi(binding.etIdNumber.text.trim().toString(),selectedGender,object : OnUpdateCompleteListener() {
                        override fun onUpdateComplete(status: Int, message: String?) {
                            if (status == 0){
                                val requestBody = VerifyUserRequestModel(
                                    dateOfBirth = binding.txtSelectDate.text.trim().toString(),
                                    idNumber = binding.etIdNumber.text.trim().toString(),
                                    name = binding.etOwnerName.text.trim().toString(),
                                    surname = binding.etOwnerSurname.text.trim().toString(),
                                    gender = selectedGender
                                )

                                userVerifyApi(requestBody,
                                    object : UpdateService.OnUpdateCompleteListener() {
                                        override fun onUpdateComplete(status: Int) {
                                            if (status == 0) {
                                                val intent = Intent(this@AddNewOwnerActivity, AnimalTransactionActivity::class.java)
                                                intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
                                                intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
                                                intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
                                                intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
                                                intent.putExtra(Constants.Main.PASS_USER_STATUS, true)
                                                intent.putExtra(Constants.Main.PASS_USER_AGE_STATUS, true)
                                                intent.putExtra(Constants.Main.PASS_DISTRICT_ID, selectDistrictId)
                                                intent.putExtra(Constants.Main.PASS_NAME, binding.etOwnerName.text.toString())
                                                intent.putExtra(Constants.Main.PASS_ID_NUMBER, binding.etIdNumber.text.toString())
                                                intent.putExtra(Constants.Main.PASS_PHONE_NUMBER, binding.etPhoneNumber.text.toString())
                                                intent.putExtra(Constants.Main.PASS_GENDER, selectedGender)
                                                intent.putExtra(Constants.Main.PASS_DOB, binding.txtSelectDate.text.trim().toString())
                                                intent.putExtra(Constants.Main.PASS_SURNAME, binding.etOwnerSurname.text.trim().toString())
                                                startActivity(intent)
                                            } else if (status == 1) {
                                                Toastic.toastic(
                                                    context = this@AddNewOwnerActivity,
                                                    message = getString(R.string.user_exists),
                                                    duration = Toastic.LENGTH_LONG,
                                                    type = Toastic.WARNING,
                                                    isIconAnimated = false
                                                ).show()
                                              finish()
                                            }

                                        }
                                    })

                            } else if (status == -1) {
                                Common_Fun.snackBar(binding.root, message!!)
                            }
                        }
                    })
                } else {
                    Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_AGE)
                }
                //  ID Number verification
             /*   idNumberVerifyApi(binding.etIdNumber.text.toString(),object : UpdateService.OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        if (status == 0){
                            val intent = Intent(this@AddNewOwnerActivity, AnimalTransactionActivity::class.java)
                            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
                            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
                            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
                            intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
                            intent.putExtra(Constants.Main.PASS_USER_STATUS, true)
                            intent.putExtra(Constants.Main.PASS_USER_AGE_STATUS, age_above)
                            intent.putExtra(Constants.Main.PASS_DISTRICT_ID, selectDistrictId)
                            intent.putExtra(Constants.Main.PASS_NAME, binding.etOwnerName.text.toString())
                            intent.putExtra(Constants.Main.PASS_ID_NUMBER, binding.etIdNumber.text.toString())
                            intent.putExtra(Constants.Main.PASS_PHONE_NUMBER, binding.etPhoneNumber.text.toString())
                            startActivity(intent)
                        } else if (status == 1) {
                            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_AGE)
                        } else if (status == 2) {
                            Common_Fun.snackBar(binding.root, Constants.Main.ID_NUMBER_NOT_VERIFY)
                        }

                    }
                })*/


            }
        } else if (getid == R.id.txt_district) {
            getDistrictDailog()
        }else if (getid == R.id.rl_date_picker) {
            rlDatePicker()
        } else if (getid == R.id.img_back) {
            onBackPressed()
        }
    }
    private fun rlDatePicker() {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                val formattedDate = dateFormat.format(calendar.time)

                binding.txtSelectDate.text = formattedDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.maxDate  = System.currentTimeMillis()

        datePickerDialog.show()


    }
    fun mapGenderToSexCode(gender: String): String {
        return when (gender) {
            "Male" -> "M"
            "Female" -> "F"
            else -> ""
        }
    }
    fun isDateAtLeast16YearsOld(selectedDateString: String): Boolean {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

        // Parse the selected date
        val selectedDate: Date?
        try {
            selectedDate = dateFormat.parse(selectedDateString)
        } catch (e: Exception) {
            e.printStackTrace()
            return false // or handle the exception as needed
        }

        // Get the current date
        val today = Calendar.getInstance()

        // Subtract 16 years from today
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            today.add(Calendar.YEAR, -16)
        } else {
            // Handling for older versions (if needed)
            today.add(Calendar.YEAR, -16)
        }

        // Compare the selected date with the date 16 years ago
        return selectedDate.before(today.time)
    }


    fun areDatesSame(selectedDateString: String, birthDateString: String): Boolean {
        // Date formats for parsing
        val selectedDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val birthDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        // Parse the dates
        val selectedDate: Date?
        val birthDate: Date?
        try {
            selectedDate = selectedDateFormat.parse(selectedDateString)
            val cleanBirthDate = birthDateString.substringBefore("T")
            birthDate = birthDateFormat.parse(cleanBirthDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return false // or handle the exception as needed
        }

        // Check if the parsed dates are the same day
        return selectedDate == birthDate
    }


    private fun getDistrictDailog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val districts = database.districtDao().getAllDistricts().toTypedArray()
                for (district in districts) {
                    val districtId = district.id
                    if (districtId != null && uniqueWardsSet.add(districtId)) {
                        val customModel = NameIdBindModel(districtId, district.name!!)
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
                        hideKeyboard(this@AddNewOwnerActivity)
                        val selectedItem = nameIdBindModel[position]
                        binding.txtDistrict.text = selectedItem.name
                        selectDistrictId = selectedItem.id
                        Log.d("TAG", "onItemClick: selectedItem District = > " + selectedItem)
                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
            })
        }

    }

    /**
     * Validates the user input.
     *
     * @return `true` if input is valid, `false` otherwise.
     */
    private fun validate(): Boolean {
        if (binding.etOwnerName.text.toString().trim().isEmpty()) {
            binding.etOwnerName.error = Constants.Main.PLEASE_ENTER_NAME
            return false;
        } else if (binding.etIdNumber.text.toString().trim().isEmpty()) {
            binding.etIdNumber.error = Constants.Main.PLEASE_ENTER_ID_NUMBER
            return false;
        } else if (binding.etIdNumber.text.toString().length < 12 || binding.etIdNumber.text.toString().length > 12) {
            binding.etIdNumber.error = Constants.Main.PLEASE_ENTER_VALID_ID_NUMBER
            return false;
        }  else if (binding.etPhoneNumber.text.toString().trim().isEmpty()) {
            binding.etPhoneNumber.error = Constants.Main.PLEASE_ENTER_PHONE_NUMBER
            return false;
        } else if (binding.etPhoneNumber.text.toString().length < 8 || binding.etPhoneNumber.text.toString().length > 8) {
            binding.etPhoneNumber.error = Constants.Main.PLEASE_ENTER_VALID_PHONE_NUMBER
            return false;
        } else if (selectDistrictId == 0) {
            hideKeyboard(this@AddNewOwnerActivity)
            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_DISTRICT)
            return false;
        } /*else if (!binding.ageCheckbox.isChecked) {
            hideKeyboard(this@AddNewOwnerActivity)
            Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_AGE)
            return false;
        }*/
        return true;
    }

   /* private fun idNumberVerifyApi(
        idNumber: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        loadingPopup.show()
        connectionHelper.getVerifyIdNumberApi(idNumber, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                Log.d(
                    "TAG",
                    "onSuccess: response Id Number Verify " + response.idVerifyResponse
                )
                loadingPopup.dismiss()
                if (response.idVerifyResponse!!.isAdult && response.idVerifyResponse!!.isVerified) {
                    callback.onUpdateComplete(0)
                } else if (!response.idVerifyResponse!!.isVerified) {
                    callback.onUpdateComplete(2)
                } else if (!response.idVerifyResponse!!.isAdult) {
                    callback.onUpdateComplete(1)
                } else {
                    callback.onUpdateComplete(3)
                }
            }

            override fun onFailure(error: String) {
                loadingPopup.dismiss()
                Log.e("TAG", "onFailure: Id number" + error)
                callback.onUpdateComplete(3)
            }
        })
    }
*/
    private fun userVerifyApi(
        verifyUserRequestModel: VerifyUserRequestModel,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        loadingPopup.show()
        val userName = SharedPref.read(SharedPref.USER_Name).toString()
        connectionHelper.getVerifyUserApi(userName, verifyUserRequestModel, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                Log.d(
                    "TAG",
                    "onSuccess: response user Verify " + response.verifyUserResponse
                )
                loadingPopup.dismiss()
                if (response.verifyUserResponse!!.exists) {
                    callback.onUpdateComplete(1)
                } else {
                    callback.onUpdateComplete(0)
                }
            }

            override fun onFailure(error: String) {
                loadingPopup.dismiss()
                Log.e("TAG", "onFailure: User" + error)
                callback.onUpdateComplete(0)
            }
        })
    }
    private fun citizenApi(
       idNumber: String,
       selectedGender: String,
       callback: OnUpdateCompleteListener,
    ) {
        loadingPopup.show()
        connectionHelper.getCitizenApi(idNumber, object : ApiCallInterface {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onSuccess(response: Response_Model) {
                Log.d(
                    "TAG",
                    "onSuccess: response Id Number Verify " + Gson().toJson(response.citizenResponse)
                )
                loadingPopup.dismiss()
                val citizenObject = response.citizenResponse!!
                if (citizenObject.isNotEmpty()) {
                    if (citizenObject.first().status == "Active") {
                        val firstCitizen = citizenObject.first()

                        val differences = mutableListOf<String>()

                        if (firstCitizen.firstName.toLowerCase() != binding.etOwnerName.text.trim().toString().toLowerCase()) {
                            differences.add("first name")
                        }
                        if (firstCitizen.surname.toLowerCase() != binding.etOwnerSurname.text.trim().toString().toLowerCase()) {
                            differences.add("surname")
                        }
                        if (mapGenderToSexCode(selectedGender) != firstCitizen.sexCode) {
                            differences.add("gender")
                        }
                        if (!areDatesSame(binding.txtSelectDate.text.trim().toString(), firstCitizen.birthDate)) {
                            differences.add("birth date")
                        }

                        if (differences.isNotEmpty()) {
                            val message = "Data is not verified"
                            callback.onUpdateComplete(-1, message)
                        } else {
                            callback.onUpdateComplete(0)
                        }

                      /*  if (firstCitizen.firstName != binding.etOwnerName.text.trim().toString()) {
                            callback.onUpdateComplete(1)
                        } else if (firstCitizen.surname != binding.etOwnerSurname.text.trim().toString()) {
                            callback.onUpdateComplete(2)
                        } else if (mapGenderToSexCode(selectedGender) != firstCitizen.sexCode){
                            callback.onUpdateComplete(3)
                        } else if (!areDatesSame(binding.txtSelectDate.text.trim().toString(), firstCitizen.birthDate)){
                            callback.onUpdateComplete(4)
                        } else {
                            callback.onUpdateComplete(0)
                        }*/
                    } else {
                        Toastic.toastic(
                            context = this@AddNewOwnerActivity,
                            message = citizenObject.first().status,
                            duration = Toastic.LENGTH_LONG,
                            type = Toastic.WARNING,
                            isIconAnimated = false
                        ).show()
                        callback.onUpdateComplete(2)
                        binding.etOwnerName.text.clear()
                        binding.etOwnerSurname.text.clear()
                        binding.txtSelectDate.text = ""
                        binding.txtDistrict.text = ""
                        binding.etIdNumber.text.clear()
                        binding.etPhoneNumber.text.clear()
                    }
                } else {
                    callback.onUpdateComplete(3)
                }
            }

            override fun onFailure(error: String) {
                loadingPopup.dismiss()
                binding.etOwnerName.text.clear()
                binding.etOwnerSurname.text.clear()
                binding.txtSelectDate.text = ""
                binding.txtDistrict.text = ""
                binding.etIdNumber.text.clear()
                binding.etPhoneNumber.text.clear()

                Log.e("TAG", "onFailure: Id number" + error)
                callback.onUpdateComplete(3)
            }
        })
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateAge(birthDate: String): Int {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val dateOfBirth = LocalDate.parse(birthDate, formatter)
        val currentDate = LocalDate.now()
        return currentDate.year - dateOfBirth.year
    }

    abstract class OnUpdateCompleteListener {
        abstract fun onUpdateComplete(code: Int, message: String? = null)
    }
}