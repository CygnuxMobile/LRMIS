package com.livestockregistration.lrmis.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.livestockregistration.lrmis.R
//import com.stfalcon.imageviewer.StfalconImageViewer


class StockImagesAdapter(
    stringArrayList: ArrayList<String>,
    context: Context,
    listener: OnViewClickPhysicalImage,
    which: Int,
) : RecyclerView.Adapter<StockImagesAdapter.ViewHolder?>() {
    var context: Context
    var listener: OnViewClickPhysicalImage
    var which: Int
    private var physicalImagesArrayList = ArrayList<String>()

    init {
        physicalImagesArrayList = stringArrayList
        this.context = context
        this.listener = listener
        this.which = which
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view: View = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.list_item_physical_image, parent, false)
        return ViewHolder(view)
    }


    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        Glide.with(context).load(physicalImagesArrayList[position])
            .placeholder(R.mipmap.ic_launcher).error(R.drawable.ic_close)
            .into(holder.img_stock_report)
        holder.itemView.setOnClickListener(View.OnClickListener { v: View? ->
//            listener.onViewClickDelete(
//                position
//            )
        })
        holder.ivItemDeletePhysicalImage.setOnClickListener(View.OnClickListener {
            listener.onViewClickDelete(
                position
            )
        })
        if (which == 1) {
            holder.ivItemDeletePhysicalImage.visibility = View.GONE
        } else {
            holder.ivItemDeletePhysicalImage.visibility = View.VISIBLE
        }
        holder.rlPhysicalItem.setOnClickListener(View.OnClickListener { view: View? ->
//            StfalconImageViewer.Builder(
//                context,
//                physicalImagesArrayList
//            ) { imageView, image -> Glide.with(context).load(image).into(imageView) }.show()
//                .setCurrentPosition(position)
        })
    }

    override fun getItemCount(): Int {
        return physicalImagesArrayList.size

    }


    interface OnViewClickPhysicalImage {
        fun onViewClickDelete(position: Int)
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var img_stock_report: ImageView
        var ivItemDeletePhysicalImage: ImageView
        var mLayoutCardView: CardView
        var rlPhysicalItem: RelativeLayout

        init {
            img_stock_report = itemView.findViewById<ImageView>(R.id.img_stock_report)
            ivItemDeletePhysicalImage =
                itemView.findViewById<ImageView>(R.id.ivItemDeletePhysicalImage)
            mLayoutCardView = itemView.findViewById<CardView>(R.id.mLayoutCardView)
            rlPhysicalItem = itemView.findViewById<RelativeLayout>(R.id.rlPhysicalItem)
        }
    }
}

