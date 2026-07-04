package com.livestockregistration.lrmis.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.NameIdBindModel

class CustomSpinnerAdapter(
    private val context: Context,
    private val data: List<NameIdBindModel>,
) : BaseAdapter() {
    override fun getCount(): Int = data.size
    override fun getItem(position: Int): Any = data[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = LayoutInflater.from(context).inflate(R.layout.custom_spinner_item_text, null)
        val item = data[position]
        val textView = view.findViewById<TextView>(R.id.spinner_text_view)
        textView.text = item.name
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = LayoutInflater.from(context).inflate(R.layout.custom_spinner_dropdown_item, null)
        val item = data[position]
        val textView = view.findViewById<TextView>(R.id.spinner_dropdown_text_view)
        textView.text = item.name
        return view
    }
}
