package com.livestockregistration.lrmis.adapter

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.activity.HomeActivity
import com.livestockregistration.lrmis.activity.LiveStockUpdateHistoryActivity
import com.livestockregistration.lrmis.model.HomeScreenRowModel

class HomeScreenAdapter(
    var contex: HomeActivity,
    var listdata: ArrayList<HomeScreenRowModel>,
    var menuClickOnClickListener: MenuClickOnClickListener,
) : RecyclerView.Adapter<HomeScreenAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val listItem =
            layoutInflater.inflate(R.layout.row_home_screen, parent, false)
        return ViewHolder(listItem)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val myListData = listdata[position]
        holder.txt_title.text = listdata[position].txt_Title
        holder.txt_subtitle.text = listdata[position].txt_subTitle
        holder.img_LivestockOne.setImageResource(listdata[position].imgId)
        holder.img_TimeMachine.setImageResource(listdata[position].imgIdTime)
        holder.itemView.setOnClickListener { view ->
            var view = view
            menuClickOnClickListener.onClick(null.also { view = it }, position)
        }
        holder.img_TimeMachine.setOnClickListener {
            if (position == 0) {
                val intent = Intent(contex, LiveStockUpdateHistoryActivity::class.java)
                intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_UPDATE)
                contex.startActivity(intent)
            } else if (position == 2) {
                val intent = Intent(contex, LiveStockUpdateHistoryActivity::class.java)
                intent.putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_MARKING)
                contex.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int {
        return listdata.size
    }

    interface MenuClickOnClickListener {
        fun onClick(view: View?, position: Int)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var img_LivestockOne: ImageView
        var img_TimeMachine: ImageView
        var txt_title: TextView
        var txt_subtitle: TextView

        init {
            img_LivestockOne = itemView.findViewById<View>(R.id.iv_first) as ImageView
            img_TimeMachine = itemView.findViewById<View>(R.id.img_TimeMachine) as ImageView
            txt_title = itemView.findViewById<View>(R.id.txt_title) as TextView
            txt_subtitle = itemView.findViewById<View>(R.id.txt_subtitle) as TextView
        }
    }
}