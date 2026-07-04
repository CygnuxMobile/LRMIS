package com.livestockregistration.lrmis.Common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Build
import android.os.Vibrator
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.budiyev.android.codescanner.AutoFocusMode
import com.budiyev.android.codescanner.CodeScanner
import com.budiyev.android.codescanner.DecodeCallback
import com.budiyev.android.codescanner.ErrorCallback
import com.budiyev.android.codescanner.ScanMode
import com.google.android.material.snackbar.Snackbar
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.databinding.DialogChiefIdBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility class containing common functions and methods for the application.
 */
class Common_Fun {
    companion object {

        // Constants for date formatting
        val DISPLAY_DATE_FORMATE = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val PLogFormat = "dd-MM-yyyyy hh:mm:ss aa"

        private lateinit var codeScanner: CodeScanner
        private lateinit var mp: MediaPlayer;
        private lateinit var vibration: Vibrator

        val subfolderName = "LRMIS"
        val fileName = "log_LRMIS.txt"

        /**
         * Get the current date formatted for log files.
         *
         * @return The current date formatted as "dd_MM_yyyy".
         */
        fun getCurrentDateForLogFile(): String {
            val dateFormat = SimpleDateFormat("dd_MM_yyyy", Locale.ENGLISH)
            val currentDate = Date()
            return dateFormat.format(currentDate)
        }

        fun Context?.getAppLogDir(): File? {
            return this?.getExternalFilesDir("LRMIS")
        }

        /**
         * Hide the keyboard.
         *
         * @param view The view associated with the keyboard.
         */
        fun Fragment.hideKeyboard() {
            view?.let { activity?.hideKeyboard(it) }
        }

        /**
         * Hide the keyboard associated with the specified [context].
         *
         * @param context The context in which the keyboard is to be hidden.
         */
        fun Activity.hideKeyboard(context: Context) {
            hideKeyboard(currentFocus ?: View(context))
        }

        /**
         * Hide the keyboard associated with the specified [view].
         *
         * @param view The view associated with the keyboard.
         */
        fun Context.hideKeyboard(view: View) {
            val inputMethodManager =
                getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
        }

        /**
         * Display a simple Snackbar with the specified [text].
         *
         * @param view The view to which the Snackbar should be attached.
         * @param text The text to be displayed in the Snackbar.
         */
        fun snackBar(view: View, text: String) {
            val snackbar = Snackbar
                .make(
                    view,
                    text,
                    Snackbar.LENGTH_LONG
                )
            snackbar.show()
        }

        /**
         * Display a customized Snackbar with the specified [text].
         *
         * @param view The view to which the Snackbar should be attached.
         * @param text The text to be displayed in the Snackbar.
         */
        fun CustomSnackBar(view: View, text: String) {
            val snackbarLayout =
                LayoutInflater.from(view.context).inflate(R.layout.custom_snackbar_layout, null)
            val snackbarText = snackbarLayout.findViewById<TextView>(R.id.snackbar_text)
            snackbarText.text = text
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                snackbarText.setTextAppearance(R.style.CustomSnackbarText)
            }

            val snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG)
            snackbar.setDuration(5000)
            val snackbarView = snackbar.view as Snackbar.SnackbarLayout
            snackbarView.addView(snackbarLayout, 0)
            snackbar.show()
        }

        /**
         * Check if the device is connected to a network.
         *
         * @param context The context in which the check is performed.
         * @return `true` if connected, `false` otherwise.
         */
        fun isNetworkConnected(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val ni = cm.activeNetworkInfo
            // return true;
            // return isInternetAvailable(context);
            return ni != null
        }

        /**
         * Check if there is an internet connection.
         *
         * @param context The context in which the check is performed.
         * @return `true` if there is an internet connection, `false` otherwise.
         */
        fun getInternetConnection(context: Context): Boolean {
            val conMgr =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            var netInfo: NetworkInfo? = null
            if (conMgr != null) {
                netInfo = conMgr.activeNetworkInfo
            }
            return netInfo != null
        }

        /**
         * Toggle between showing and hiding the password in an [editText].
         *
         * @param view The [ImageView] associated with the password visibility toggle.
         * @param editText The [EditText] containing the password.
         */
        fun ShowHidePass(view: View, editText: EditText) {

            if (editText.getTransformationMethod()
                    .equals(PasswordTransformationMethod.getInstance())
            ) {
                (view as ImageView).setImageResource(R.drawable.ic_pass_visible_off)
                //Show Password
                editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance())
            } else {
                (view as ImageView).setImageResource(R.drawable.ic_pass_visible)
                //Hide Password
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance())
            }

        }

        fun SyncDialog(context: Context, activity: Class<out Activity>, sucess: Boolean) {
            val dialogBuilder = AlertDialog.Builder(
                context, R.style.CustomAlertDialog
            )
            val inflater = LayoutInflater.from(context)
            val dialogView = inflater.inflate(R.layout.dialog_sync_data, null)
            dialogBuilder.setView(dialogView)
            val btnSubmit = dialogView.findViewById<AppCompatButton>(R.id.btnSubmit)
            val iv_cattle_sync = dialogView.findViewById<ImageView>(R.id.iv_cattle_sync)
            val iv_chief_sync = dialogView.findViewById<ImageView>(R.id.iv_chief_sync)
            val iv_lso_sync = dialogView.findViewById<ImageView>(R.id.iv_lso_sync)
            val alertDialog = dialogBuilder.create()
            alertDialog.window!!.setLayout(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            alertDialog.show()

            if (sucess) {
                iv_cattle_sync.setImageResource(R.drawable.ic_right)
                iv_chief_sync.setImageResource(R.drawable.ic_right)
                iv_lso_sync.setImageResource(R.drawable.ic_right)
            } else {
                iv_cattle_sync.setImageResource(R.drawable.ic_close)
                iv_chief_sync.setImageResource(R.drawable.ic_close)
                iv_lso_sync.setImageResource(R.drawable.ic_close)
            }

            btnSubmit.setOnClickListener(View.OnClickListener {
                val intent = Intent(context, activity)
                context.startActivity(intent)
            })
        }

        fun getCurrentDate(): String {
            val currentDate = Date()
//            val currentDate = Calendar.getInstance()
//            currentDate.time = Date()
//            currentDate.add(Calendar.DAY_OF_MONTH, -1)
//            val updatedDate = currentDate.time
            return DISPLAY_DATE_FORMATE.format(currentDate)
        }

        fun getCurrentDateTime(): String {
            val currentDate = Date()
            return SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH).format(currentDate)
        }

        fun historyDateTimeFormat(dateString: String): String {
            val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH)
            val date = dateFormat.parse(dateString)

            val currentDate = Date()

            return when {
                isSameDay(date!!, currentDate) -> {
                    // If the date is the same as today, return only the time
                    SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(date)
                }

                date.before(currentDate) -> {
                    // If the date is before today, return only the date
                    SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date)
                }

                else -> {
                    // Handle other cases if needed
                    dateString
                }
            }
        }

        private fun isSameDay(date1: Date, date2: Date): Boolean {
            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
            return dateFormat.format(date1) == dateFormat.format(date2)
        }

        fun getDisplayDateFrom(date: Date): String {
            return DISPLAY_DATE_FORMATE.format(date.time)
        }

        var alertDialog: AlertDialog? = null
        fun ChiefIDCardDialog(
            context: Activity,
            title: String,
            decodeCallback: DecodeCallback,
            errorCallback: ErrorCallback,
            callback: OnCloseBtnClickListener,
        ) {
            val dialogBuilder = AlertDialog.Builder(context, R.style.CustomAlertDialog)
            val inflater = LayoutInflater.from(context)

            val binding = DialogChiefIdBinding.inflate(inflater)
            val root = binding.root

            dialogBuilder.setView(root)
            val ivClose = binding.ivClose
            val scannerView = binding.scannerView
            alertDialog = dialogBuilder.create()

            alertDialog!!.window!!.setLayout(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            codeScanner = CodeScanner(context, scannerView)
            vibration = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            Scanner(context, decodeCallback, errorCallback)
            binding.tvTitle.text = title
            ivClose.setOnClickListener {
                callback.onUpdateComplete(1)

            }

            alertDialog!!.show()
        }

        private fun Scanner(
            context: Activity,
            decodeCallback: DecodeCallback,
            errorCallback: ErrorCallback,
        ) {
            codeScanner.startPreview()

            codeScanner.camera = CodeScanner.CAMERA_BACK // or CAMERA_FRONT or specific camera id
            codeScanner.formats = CodeScanner.ALL_FORMATS // list of type BarcodeFormat,
            codeScanner.autoFocusMode = AutoFocusMode.CONTINUOUS // or CONTINUOUS
            codeScanner.scanMode = ScanMode.SINGLE // or CONTINUOUS or PREVIEW
            codeScanner.isAutoFocusEnabled = true // Whether to enable auto focus or not
            codeScanner.isFlashEnabled = false // Whether to enable flash or not
            codeScanner.setAutoFocusInterval(100)

            codeScanner.decodeCallback = decodeCallback

            codeScanner.errorCallback = errorCallback /*= ErrorCallback { // or ErrorCallback.SUPPRESS
                context.runOnUiThread {
                    Log.e("TAG", "Camera initialization error: ${it.message}")
                }
            }*/

        }

        /**
         * Converts an image file to a Base64-encoded string.
         *
         * @param filePath The path of the image file.
         * @return The Base64-encoded string representation of the image file, or null if an error occurs.
         */
        fun imageFileToBase64(filePath: String): String? {
            try {
                val file = File(filePath)
                val byteArrayOutputStream = ByteArrayOutputStream()
                val bufferSize = 1024
                val buffer = ByteArray(bufferSize)
                val fileInputStream = FileInputStream(file)
                var bytesRead: Int
                while (fileInputStream.read(buffer).also { bytesRead = it } != -1) {
                    byteArrayOutputStream.write(buffer, 0, bytesRead)
                }

                val byteArray = byteArrayOutputStream.toByteArray()
                val base64String = Base64.encodeToString(byteArray, Base64.DEFAULT)

                fileInputStream.close()

                return base64String
            } catch (e: IOException) {
                e.printStackTrace()
                return null
            }
        }

        /**
         * Converts the given [input] string to an integer or returns a default value of 0
         * if the input is not a valid integer.
         *
         * @param input The string to convert to an integer.
         * @return The integer value of the input string, or 0 if the input is not a valid integer.
         */
        fun convertToIntOrDefault(input: String): Int {
            return try {
                input.toInt()
            } catch (e: NumberFormatException) {
                // Handle the case where input is not a valid integer
                0
            }
        }
        /*     fun convertFileToBase64(file: File): String {
                 val inputStream = FileInputStream(file)
                 val buffer = ByteArray(file.length().toInt())
                 inputStream.read(buffer)
                 inputStream.close()
                 return Base64.encodeToString(buffer, Base64.DEFAULT)
             }

             fun base64ToImage(base64String: String): Bitmap? {
                 try {
                     val imageBytes: ByteArray = Base64.decode(base64String, Base64.DEFAULT)
                     val inputStream: InputStream = ByteArrayInputStream(imageBytes)
                     return BitmapFactory.decodeStream(inputStream)
                 } catch (e: Exception) {
                     e.printStackTrace()
                     return null
                 }
             }

             @RequiresApi(Build.VERSION_CODES.O)
             fun ageConvertToDate(years: Int, months: Int, days: Int): String {
                 val currentDate = LocalDate.now()
                 val birthDate = currentDate.minus(
                     Period.ofYears(years).plusMonths(months.toLong()).plusDays(
                         days.toLong()
                     )
                 )
                 return birthDate.toString()
             }

             @RequiresApi(Build.VERSION_CODES.O)
             fun convertDateToYearsMonthsDays(inputDate: String): Period? {
                 val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                 val date = LocalDate.parse(inputDate, formatter)
                 val today = LocalDate.now()
                 val period = Period.between(date, today)

                 return period
             }

             @RequiresApi(Build.VERSION_CODES.O)
             fun convertYearsMonthsDaysToDate(years: Int, months: Int, days: Int): String {
                 val resultDate = LocalDate.now().minusYears(years.toLong())
                     .minusMonths(months.toLong())
                     .minusDays(days.toLong())

                 val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                 return resultDate.format(formatter)
             }
             */

        /**
         * Converts a date-time string in the format "yyyy-MM-dd'T'HH:mm:ss.SSS" to a formatted date string "dd-MM-yyyy".
         *
         * @param inputDate The input date-time string to be converted.
         * @return A formatted date string in the format "dd-MM-yyyy", or the original input if parsing fails.
         * @throws ParseException If the input date-time string cannot be parsed.
         */
        fun convertDateTimeToDate(inputDate: String): String {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.ENGLISH)
            val outputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)

            return try {
                val date = inputFormat.parse(inputDate)
                outputFormat.format(date)
            } catch (e: ParseException) {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH)
                val outputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)

                return try {
                    val date = inputFormat.parse(inputDate)
                    outputFormat.format(date)
                } catch (e: ParseException) {
                    e.printStackTrace()
                    inputDate
                }
            }
        }

        fun liveStockSummaryWarning(context: Context, title: String) {
            val dialogBuilder = AlertDialog.Builder(
                context, R.style.CustomAlertDialog
            )
            val inflater = LayoutInflater.from(context)
            val dialogView = inflater.inflate(R.layout.dialog_livestock_summary_warning, null)
            dialogBuilder.setView(dialogView)
            val btn_close = dialogView.findViewById<AppCompatButton>(R.id.btn_close)
            val tvTitle = dialogView.findViewById<TextView>(R.id.tvTitle)
            val alertDialog = dialogBuilder.create()
            alertDialog.window!!.setLayout(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            alertDialog.show()

            tvTitle.text = title
            btn_close.setOnClickListener(View.OnClickListener {
                alertDialog.dismiss()
            })

        }


        abstract class OnCloseBtnClickListener {
            abstract fun onUpdateComplete(status: Int)
        }

    }
}