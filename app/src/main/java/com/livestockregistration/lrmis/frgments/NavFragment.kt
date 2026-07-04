package com.livestockregistration.lrmis.frgments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.livestockregistration.lrmis.BuildConfig
import com.livestockregistration.lrmis.Common.CommonPopup
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.activity.DistrictListActivity
import com.livestockregistration.lrmis.activity.LiveStockUpdateHistoryActivity
import com.livestockregistration.lrmis.activity.LogFileDownloadActivity
import com.livestockregistration.lrmis.activity.LoginActivity
import com.livestockregistration.lrmis.activity.PasswordChangeActivity
import com.livestockregistration.lrmis.databinding.FragmentNavBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.Exception

class NavFragment : Fragment(), View.OnClickListener {
    private lateinit var binding: FragmentNavBinding
    private lateinit var loadingPopup: LoadingPopup
    lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadingPopup = LoadingPopup(requireActivity())
        database = AppDatabase.getDatabase(requireContext())

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentNavBinding.inflate(inflater, container, false)
        val view = binding.root

        findView(view)
        val userID = SharedPref.read(SharedPref.USER_Name)
        binding.txtVersionname.text = "V : " + BuildConfig.VERSION_NAME
        try {
            if (userID != null && userID.isNotEmpty()) {
                binding.llDrawer.txtUserName.text = userID
                GlobalScope.launch {
                    val userDesignation = database.userDao().getUserByUserDesignation(userID.trim())
                    withContext(Dispatchers.Main) {
                        if (userDesignation != null && userDesignation.isNotEmpty()) {
                            binding.llDrawer.tvDesignation.text = userDesignation
                        }
                    }
                }
            }

        } catch (E: Exception) {

        }


        return view
    }

    private fun findView(view: View) {
        binding.llPasswordreset?.setOnClickListener(this)
        binding.llTxtLogout?.setOnClickListener(this)
        binding.llSync?.setOnClickListener(this)
        binding.llUpload?.setOnClickListener(this)
        binding.llLogfile?.setOnClickListener(this)
    }

    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.ll_passwordreset) {
            passwordChangeClick()
        } else if (getid == R.id.ll_txtLogout) {
            ShowLogOutDialog()
        } else if (getid == R.id.ll_Upload) {
            uploadRecordClick()
        } else if (getid == R.id.ll_logfile) {
            logFileReadClick()
        } else if (getid == R.id.ll_sync) {
            syncClick()
        }
    }

    private fun syncClick() {
        if (Common_Fun.isNetworkConnected(this.requireContext())) {
            GlobalScope.launch {
                val pendingLSO = database.lsoUpdateDao().getPendingLSOUpdates()
                val pendingMarking = database.markingUpdateDao().getPendingMarkingUpdates()
                if (pendingLSO.isEmpty() && pendingMarking.isEmpty()) {
                    SharedPref.write(SharedPref.District_Array, "")
                    SharedPref.write(SharedPref.Area_Array, "")
                    val intent = Intent(requireContext(), DistrictListActivity::class.java)
                    startActivity(intent)
                } else {
                    withContext(Dispatchers.Main) {
                        uploadAlertDialog()
                    }
                }
            }
        } else {
            Common_Fun.snackBar(binding.root, "No internet connection")
        }
    }

    private fun logFileReadClick() {
        val intent = Intent(requireContext(), LogFileDownloadActivity::class.java)
        intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_BOTH)
        startActivity(intent)
    }

    private fun uploadRecordClick() {
        val intent = Intent(requireContext(), LiveStockUpdateHistoryActivity::class.java)
        intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_BOTH)
        startActivity(intent)
    }

    fun passwordChangeClick() {
        if (Common_Fun.isNetworkConnected(this.requireContext())) {
            val intent = Intent(activity, PasswordChangeActivity::class.java)
            startActivity(intent)
        } else {
            Common_Fun.snackBar(binding.root, "No internet connection")
        }
    }

    private fun uploadAlertDialog() {
        val pd = CommonPopup(requireContext())
        val type = resources.getString(R.string.app_name)
        val msg = resources.getString(R.string.please_upload_livestock_first)
        pd.setTitle(type)
        pd.setSubTitle(msg)
        pd.setonAcceptButton(resources.getString(R.string.go_to_upload),
            object : CommonPopup.OnAcceptClick {
                override fun onAccept() {
                    val intent =
                        Intent(requireContext(), LiveStockUpdateHistoryActivity::class.java)
                    intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_BOTH)
                    startActivity(intent)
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
    var alertDialog: AlertDialog? = null
    private fun ShowLogOutDialog() {
        val dialogBuilder = AlertDialog.Builder(
            requireActivity(), R.style.CustomAlertDialog
        )
        val inflater = this.layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_log_out_box, null)
        dialogBuilder.setView(dialogView)
        val cancel = dialogView.findViewById<AppCompatButton>(R.id.btnCancel)
        val btnSubmit = dialogView.findViewById<AppCompatButton>(R.id.btnLogout)
        alertDialog = dialogBuilder.create()
        alertDialog!!.window!!.setLayout(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
        alertDialog!!.show()
        cancel.setOnClickListener { alertDialog!!.dismiss() }
        btnSubmit.setOnClickListener { logout() }
    }

    override fun onDestroy() {
        super.onDestroy()
        alertDialog?.dismiss()
    }
    private fun logout() {
        SharedPref.write(SharedPref.Token, "")
        SharedPref.write(SharedPref.UserPassword, "")
        SharedPref.write(SharedPref.USER_Name, "")
        SharedPref.write(SharedPref.IS_LOGIN, false)
        SharedPref.write(SharedPref.SYNC_DATE_USER, Constants.Main.DEFAULT_DATE);

        val i = Intent(activity, LoginActivity::class.java)
        startActivity(i)
        requireActivity().finish()
    }

}