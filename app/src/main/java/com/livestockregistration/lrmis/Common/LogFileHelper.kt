package com.livestockregistration.lrmis.Common

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.databinding.ItemUploadLogFileBinding
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale


class LogFileHelper(private val context: Context) {

    companion object {
        private const val TAG = "LogFileHelper"
    }

    fun writeToExternalStorage(text: String) {
        val subfolderName = Common_Fun.subfolderName
        val filecreateDate = Common_Fun.getCurrentDateForLogFile()
        val fileName = filecreateDate + Common_Fun.fileName
        val filePath =
            "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)}/$subfolderName/$fileName"

        Log.e(TAG, "writeToExternalStorage: $filecreateDate")

        if (doesFileExist(subfolderName, fileName)) {
            // File exists, open it and write data on the next line
            appendToFile(filePath, text)
        } else {
            // File does not exist, create a new file and write data
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                writeToExternalStorage12(text)
            } else {
                logToFile(text)
            }
        }
    }


    private fun appendToFile(filePath: String, text: String) {
        try {
            BufferedWriter(FileWriter(filePath, true)).use { writer ->
                writer.append("\n\n$text")
            }
            Log.e(TAG, "Data appended to existing file: $filePath")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e(TAG, "Error appending data to file: $filePath")
        }
    }

    private fun writeToExternalStorage12(text: String) {
        val subfolderName = Common_Fun.subfolderName
        val filecreateDate = Common_Fun.getCurrentDateForLogFile()
        val fileName = filecreateDate + Common_Fun.fileName
        //  val fileAlreadyExists = doesFileExist(subfolderName, fileName)
        Log.e(TAG, "writeToExternalStorage: $filecreateDate")

        if (isExternalStorageWritable()) {
            // ContentValues for MediaStore
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    "${Environment.DIRECTORY_DOCUMENTS}/$subfolderName"
                )
            }

            Log.e(TAG, "writeToExternalStorage: values: $values")
            val resolver = context.contentResolver

            // insert the file into the MediaStore.
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values)
            Log.e(TAG, "writeToExternalStorage: uri: $uri")

            // Write Data to File
            uri?.let { outputFileUri ->
                try {
                    resolver.openOutputStream(outputFileUri, "wa")?.use { outputStream ->
//                        if (!fileAlreadyExists) {
                        // File did not exist, write additional data
                        outputStream.write(text.toByteArray())
                        Log.e(TAG, "File did not exist")
//                        } else {
//                            Log.e(TAG, "File did exist")
//                            outputStream.write("\n$text".toByteArray())
//                        }
                        Log.e(TAG, "Data written to file: $fileName")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } ?: run {
                Log.e(TAG, "Failed to insert the file into MediaStore.")
            }
        } else {
            Log.e(TAG, "External storage is not writable.")
        }
    }


    private fun isExternalStorageWritable(): Boolean {
        val state = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == state
    }


    private fun doesFileExist(subfolderName: String, fileName: String): Boolean {
        val externalDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).absolutePath //Environment.getExternalStorageDirectory()
        val subfolder = File(externalDir, subfolderName)

        // Check if any file with the same name exists in the subfolder
        val files = subfolder.listFiles()
        if (files != null) {
            for (file in files) {
                if (file.name.equals(fileName)) {
                    return true
                }
            }
        }
        return false
    }


    private fun logToFile(message: String) {
        try {
            val logFile = getLogFile()
            val timestamp = Common_Fun.getCurrentDateForLogFile()
            val logLine = "\n[$timestamp] =>  $message\n"

            FileWriter(logFile, true).use {
                it.append(logLine)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error writing to log file: ${e.message}")
        }
    }

    private fun getLogFile(): File {
        val logDir = File(Environment.getExternalStorageDirectory(), Common_Fun.subfolderName)

        if (!logDir.exists()) {
            logDir.mkdir()
        }

        return File(logDir, Common_Fun.getCurrentDateForLogFile() + Common_Fun.fileName)
    }


    fun readFileFromCache(subfolderName: String, fileName: String): String {
        val externalDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).absolutePath //context.cacheDir
        val subfolder = File(externalDir, subfolderName)
        val file = File(subfolder, fileName)

        val fileContent = StringBuilder()

        try {
            BufferedReader(FileReader(file)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    fileContent.append(line).append("\n")
                    line = reader.readLine()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return fileContent.toString()
    }


    fun getAllFileNamesInSubfolder(subfolderName: String): List<String> {
        val externalDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).absolutePath
        val subfolder = File(externalDir, subfolderName)

        // Check if the subfolder exists
        if (subfolder.exists() && subfolder.isDirectory) {
            return subfolder.listFiles()?.map { it.name } ?: emptyList()
        }

        return emptyList()
    }

    fun getAllFileNamesInSubfolder_android9(subfolderName: String): List<String> {
        val externalDir =
            Environment.getExternalStorageDirectory()
        val subfolder = File(externalDir, subfolderName)

        // Check if the subfolder exists
        if (subfolder.exists() && subfolder.isDirectory) {
            return subfolder.listFiles()?.map { it.name } ?: emptyList()
        }

        return emptyList()
    }

}

class UploadLogFileAdapter(
    private val fileNames: List<String>,
    private val onItemClick: (String) -> Unit,
) : RecyclerView.Adapter<UploadLogFileAdapter.FileViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemUploadLogFileBinding.inflate(inflater, parent, false)
        return FileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(fileNames[position])
    }

    override fun getItemCount(): Int {
        return fileNames.size
    }

    inner class FileViewHolder(private val binding: ItemUploadLogFileBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(fileName: String) {
            binding.txtFileName.text = fileName
            val fileCreateDate = extractFileCreateDate(fileName)
            println("File Create Date: $fileCreateDate")

            binding.txtFileDate.text = fileCreateDate.toString()
//            binding.root.setOnClickListener {
//                onItemClick.invoke(fileName)
//
//            }
// Set item click listener
            binding.root.setOnClickListener {
                onItemClick(fileName)

            }
        }
    }


    fun extractFileCreateDate(fileName: String): String? {
        val parts = fileName.split("_")

        if (parts.size >= 3) {
            val createDate = "${parts[0]}_${parts[1]}_${parts[2]}"
            val inputFormat = SimpleDateFormat("dd_MM_yyyy", Locale.ENGLISH)
            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)

            try {
                val date = inputFormat.parse(createDate)
                return outputFormat.format(date!!)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return null
    }
}
