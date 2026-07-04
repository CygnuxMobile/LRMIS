package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.LogFileHelper
import com.livestockregistration.lrmis.Common.UploadLogFileAdapter
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.databinding.ActivityLogFileDownloadBinding
import java.io.File

class LogFileDownloadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLogFileDownloadBinding
    private var uploadLogFileAdapter: UploadLogFileAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogFileDownloadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        binding.toolbar.txtTitle.setText(R.string.download_log_file)
        binding.toolbar.imgBack.setOnClickListener(View.OnClickListener { onBackPressed() })

        setAdapter()
    }

    private fun setAdapter() {
        val subfolderName = Common_Fun.subfolderName
        val fileNames: List<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LogFileHelper(this).getAllFileNamesInSubfolder(subfolderName)
        } else {
            LogFileHelper(this).getAllFileNamesInSubfolder_android9(subfolderName)
        }

        uploadLogFileAdapter = UploadLogFileAdapter(fileNames) { clickedFileName ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                openGmailWithAttachment(subfolderName, clickedFileName)
            } else {
                openGmailWithAttachment_android9(subfolderName, clickedFileName)
            }
        }

        binding.logFileRecyclerview?.layoutManager =
            LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        binding.logFileRecyclerview?.adapter = uploadLogFileAdapter

    }

    private fun openGmailWithAttachment_android9(subfolderName: String, fileName: String) {

        val filePath = "${Environment.getExternalStorageDirectory()}/$subfolderName/$fileName"

        val fileUri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            File(filePath)
        )

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Log File Attachment")
            putExtra(Intent.EXTRA_TEXT, "Please find attached log file.")
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("recipient@example.com"))

        if (emailIntent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(emailIntent, "Send email"))
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }


    private fun openGmailWithAttachment(subfolderName: String, fileName: String) {
        val fileHelper = LogFileHelper(this)
        val filePath =
            "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)}/$subfolderName/$fileName"

        val fileUri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            File(filePath)
        )

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Log File Attachment")
            putExtra(Intent.EXTRA_TEXT, "Please find attached log file.")
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("recipient@example.com"))

        if (emailIntent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(emailIntent, "Send email"))
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }

}
