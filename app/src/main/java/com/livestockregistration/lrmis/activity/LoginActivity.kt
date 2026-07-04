package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.BuildConfig
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.getCurrentDate
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.data.DbContext
import com.livestockregistration.lrmis.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("KotlinConstantConditions")
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var loadingPopup: LoadingPopup
    lateinit var database: AppDatabase
    val TAG = "LoginActivity"
    val dbContext = DbContext(this)
    private lateinit var connectionHelper: ConnectionHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        SharedPref.init(this)

        iniastialize_fun()

        if (SharedPref.read(SharedPref.IS_LOGIN, false) == true) {
            loadingPopup.show()
            val syncDate = SharedPref.read(SharedPref.SYNC_DATE_USER, "10 OCT 1900").toString()
            val userList =
                getUserListApis(syncDate, object : UpdateService.OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        districtListApi()
                    }
                })
            Log.e(TAG, "GetUserList:KKK===> " + userList)
        }

        binding.txtVersionName.setText("2023 | Build : " + BuildConfig.VERSION_NAME)

        binding.btnSignUp!!.setOnClickListener {
            hideKeyboard(this)
            if (validate()) {
                processLogin();
            } else {
                Toast.makeText(
                    this@LoginActivity,
                    "Please enter username and password.",
                    Toast.LENGTH_SHORT
                ).show();
            }
        }
        binding.cbRememberPass!!.setOnCheckedChangeListener { compoundButton, b ->

        }
        binding.ivShowPass.setOnClickListener(View.OnClickListener {
            Common_Fun.ShowHidePass(
                binding.ivShowPass,
                binding.etPassword
            )
        })

    }

    private fun iniastialize_fun() {
        loadingPopup = LoadingPopup(this)
        database = AppDatabase.getDatabase(this)
        connectionHelper = ConnectionHelper(this@LoginActivity)
    }


    private fun validate(): Boolean {
        if (binding.etUserId.text.toString().trim().isEmpty()) {
            binding.etUserId.error = "Enter User Name"
            return false;
        } else if (binding.etPassword.text.toString().trim().isEmpty()) {
            binding.etPassword.error = "Enter Password";
            return false;
        }
        return true;
    }

    override fun onBackPressed() {
        finishAffinity()
    }

    private fun processLogin() {
        loadingPopup.show()
        if (Common_Fun.isNetworkConnected(this@LoginActivity)) {
            handleLoginResponse()
        } else {
            GlobalScope.launch {
                val userDao = database.userDao()
                val AllUsersisDataAvailable = userDao.isDataAvailable()

                Log.e(TAG, "processLogin: " + AllUsersisDataAvailable)

                if (AllUsersisDataAvailable) {
                    val userID = binding.etUserId.text.toString().trim()
                    val password = binding.etPassword.text.toString().trim()
                    GlobalScope.launch {
                        UserList_tb_checkIfDataExists(userID, password);
                    }
                } else {
                    loadingPopup.dismiss()
                    Common_Fun.snackBar(
                        binding.linearLoginScreen,
                        "OOps,internet Connection Failed...!!Please check your internet connection"
                    )
                }
            }
        }
    }

    private fun UserList_tb_checkIfDataExists(userID: String, password: String) {
        val userDao = database.userDao()
        val users = userDao.check_User_Pass_inTB(userID, password)
        if (users != null) {

            loadingPopup.dismiss()
            SharedPref.write(SharedPref.USER_Name, binding.etUserId.text.toString().trim());
            SharedPref.write(SharedPref.UserPassword, binding.etPassword.text.toString().trim());
            val intent = Intent(this@LoginActivity, HomeActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            loadingPopup.dismiss()
            Log.e(TAG, "UserList_tb_checkIfDataExists: " + "OOps!User data is empty")
            Common_Fun.snackBar(binding.linearLoginScreen, "OOps!User data mismatch")
        }
    }

    private fun handleLoginResponse() {
        lifecycleScope.launch {
            val result = connectionHelper.getLogin_response_Api(
                binding.etUserId.text.toString().trim(),
                binding.etPassword.text.toString().trim()
            )
            if (result.isSuccess) {
                val token = result.getOrNull()
                SharedPref.write(SharedPref.Token, token)
                SharedPref.write(SharedPref.USER_Name, binding?.etUserId?.text.toString().trim());
                SharedPref.write(SharedPref.UserPassword, binding?.etPassword?.text.toString().trim());
                SharedPref.write(SharedPref.IS_LOGIN, true);

                Log.e(TAG, "Token: " + SharedPref.read(SharedPref.Token, ""))
                Log.e(TAG, "Token: def" + token)

                val syncDate = SharedPref.read(SharedPref.SYNC_DATE_USER, "10 OCT 1900").toString()
                getUserListApis(syncDate, object : UpdateService.OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        districtListApi()
                    }
                })

            } else if (result.isFailure) {
                binding.etUserId.text.clear()
                binding.etPassword.text.clear()
                loadingPopup.dismiss()
                val exception = result.exceptionOrNull()
                if (exception != null) {
                    Log.e("Error", exception.localizedMessage)
                    Common_Fun.snackBar(
                        binding.linearLoginScreen,
                        "Invalid login!"
                    );
                }
            }
        }
    }

    fun districtListApi() {
        GlobalScope.launch {

            if (database.districtDao().getRowCount() > 0 && database.wardDao()
                    .getRowCount() > 0 && database.areaDao().getRowCount() > 0
            ) {
                this@LoginActivity.runOnUiThread(Runnable {
                    loadingPopup.dismiss()
                })
                val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Log.e(TAG, "districtListApi: size " + dbContext.DistrictDataArrayList().isEmpty())
                GlobalScope.launch {
                    val userName = SharedPref.read(SharedPref.USER_Name).toString()
                    connectionHelper.getDistrictListApi(userName, object :
                        ApiCallInterface {
                        override fun onSuccess(response: Response_Model) {
                            GlobalScope.launch {
                                if (database.districtDao().getRowCount() > 0) {
                                    database.districtDao()
                                        .deleteRecordsByIds(response.getDistrictList())
                                }
                                response.districtList?.let { database.districtDao().insert(it) }
                            }

                            connectionHelper.getWardListApi(userName, object : ApiCallInterface {
                                override fun onSuccess(response: Response_Model) {
                                    GlobalScope.launch {
                                        if (database!!.wardDao().getRowCount() > 0) {
                                            database!!.wardDao()
                                                .deleteRecordsByIds(response.getWardList())
                                        }
                                        response.wardList?.let { database!!.wardDao().insert(it) }
                                    }

                                    connectionHelper.getAreaListApi(userName, object :
                                        ApiCallInterface {
                                        override fun onSuccess(response: Response_Model) {
                                            GlobalScope.launch {
                                                if (database.areaDao().getRowCount() > 0) {
                                                    database.areaDao()
                                                        .deleteRecordsByIds(response.getAreaList())
                                                }
                                                response.areaList?.let { database.areaDao().insert(it) }
                                                withContext(Dispatchers.Main) {

                                                    val intent =
                                                        Intent(
                                                            this@LoginActivity,
                                                            HomeActivity::class.java
                                                        )
                                                    startActivity(intent)
                                                    loadingPopup.dismiss()
                                                    finish()
                                                }
                                            }
                                        }

                                        override fun onFailure(error: String) {
                                            loadingPopup.dismiss()
                                        }
                                    })
                                }

                                override fun onFailure(error: String) {
                                    loadingPopup.dismiss()
                                    Log.e(TAG, "onFailure: Ward" + error)
                                }
                            })
                        }

                        override fun onFailure(error: String) {
                            loadingPopup.dismiss()
                        }
                    })
                }
            }
        }
    }

    private fun getUserListApis(
        syncDate: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        return connectionHelper.getUserListApi(syncDate, object : ApiCallInterface {
            override fun onSuccess(response: Response_Model) {
                GlobalScope.launch {
                    try {
                        database!!.userDao().deleteRecordsByIds(response.getUserList())
                    } catch (e: Exception) {
                        Log.e(TAG, "Error deleting records: ${e.localizedMessage}")
                    }
                    response.userList?.let { database!!.userDao().insertUser(it) }
                    withContext(Dispatchers.Main) {
                        SharedPref.write(SharedPref.SYNC_DATE_USER, getCurrentDate())
                        callback.onUpdateComplete(1)
                    }
                }
            }

            override fun onFailure(error: String) {
                val exception = error
                callback.onUpdateComplete(0)
                if (exception != null) {
                    Log.e("Error", exception)
                    Common_Fun.snackBar(
                        binding.linearLoginScreen,
                        "Invalid login!"
                    );
                }
            }
        })
    }


}
