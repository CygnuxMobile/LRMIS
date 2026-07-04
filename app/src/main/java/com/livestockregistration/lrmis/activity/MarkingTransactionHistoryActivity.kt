package com.livestockregistration.lrmis.activity

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Service.MyBaseActivity

class MarkingTransactionHistoryActivity : MyBaseActivity() {
    var txt_Title: TextView? = null
    var txt_sub_title: TextView? = null
    var img_back: ImageView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_marking_transaction_history)
        supportActionBar!!.hide()
        findViewById()
    }

    private fun findViewById() {
        txt_Title = findViewById(R.id.txt_Title)
        txt_sub_title = findViewById(R.id.txt_sub_title)
        img_back = findViewById(R.id.img_back)
        txt_Title?.setText(R.string.livestock_marking)
        txt_sub_title?.setText(R.string.history)
        img_back?.setOnClickListener(View.OnClickListener { onBackPressed() })
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}