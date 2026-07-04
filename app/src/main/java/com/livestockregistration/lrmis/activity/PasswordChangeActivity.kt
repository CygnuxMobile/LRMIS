package com.livestockregistration.lrmis.activity


import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.cardview.widget.CardView
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.ShowHidePass
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.databinding.ActivityPasswordChangeBinding

class PasswordChangeActivity : MyBaseActivity() {
    private lateinit var binding: ActivityPasswordChangeBinding
    private lateinit var connectionHelper: ConnectionHelper
    private lateinit var loadingPopup: LoadingPopup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasswordChangeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        loadingPopup = LoadingPopup(this)
        connectionHelper = ConnectionHelper(this)
        binding.toolbarLayout.imgBack?.setOnClickListener(View.OnClickListener { onBackPressed() })

        binding.btnResetPassword.setOnClickListener(View.OnClickListener {
            hideKeyboard(this)
            if (validate()) {
                val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%_!]).{7,15}$".toRegex()

                if (passwordPattern.matches(binding.etNewPassword.text)) {
                    loadingPopup.show()
                    connectionHelper.changePasswordApi(
                        SharedPref.read(SharedPref.USER_Name).toString(),
                        binding.etOldPassword.text.toString(),
                        binding.etConformPassword.text.toString()
                    ) { result ->
                        loadingPopup.dismiss()
                        if (result.isSuccess) {
                            val inflater = LayoutInflater.from(this)
                            val dialogView: View = inflater.inflate(R.layout.dialog_password_change_sucess, null)
                            val alertDialogBuilder = AlertDialog.Builder(this)
                            alertDialogBuilder.setView(dialogView)
                            val cardContinue = dialogView.findViewById<CardView>(R.id.card_continue)
                            cardContinue.setOnClickListener(View.OnClickListener { finish() })

                            val alertDialog: AlertDialog = alertDialogBuilder.create()
                            alertDialog.show()
                        } else {
                            Log.e("TAG", "change password : fail")
                        }
                    }
                } else {
                    hideKeyboard(this)
                    binding.etNewPassword.error = "Password should be 7-15 characters long, contain at least one numeric digit, one uppercase letter, one lowercase letter, and one special character."
                }


            } else {
                finish()
                Common_Fun.snackBar(
                    binding.changePasswordScreen,
                    getString(R.string.enter_valid_information)
                )
            }
        })

        binding.ivShowPass.setOnClickListener(View.OnClickListener {
            ShowHidePass(
                binding.ivShowPass,
                binding.etConformPassword
            )
        })

    }

    /**
     * Validates the entered passwords for password change.
     *
     * @return `true` if the passwords are valid, otherwise `false`.
     */
    private fun validate(): Boolean {
        if (binding.etOldPassword.text.toString().trim().isEmpty()) {
            binding.etOldPassword.error = getString(R.string.enter_old_password)
            return false;
        } else if (binding.etNewPassword.text.toString().trim().isEmpty()) {
            binding.etNewPassword.error = getString(R.string.enter_new_password)
            return false;
        } else if (binding.etConformPassword.text.toString().trim().isEmpty()) {
            binding.etConformPassword.error = getString(R.string.enter_conform_password)
            return false;
        } else if (binding.etNewPassword.text.toString() != binding.etConformPassword.text.toString()) {
            binding.etConformPassword.error = getString(R.string.password_do_not_match);
            return false;
        }
        return true;
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}