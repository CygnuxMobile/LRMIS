package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.CheckPermission
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.activity.LiveStockUpdatePreviewActivity
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.NameIdBindModel
import com.yagmurerdogan.toastic.Toastic
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class OuterLiveStockHistoryAdapter(
    private val context: Activity,
    private val chiefWiseLSOUpdate: HashMap<String, List<LSOUpdate>>,
    private val chiefList: ArrayList<String>,
    private val livestockOnClickListener: OuterLivestockOnClickListener,
) : RecyclerView.Adapter<OuterLiveStockHistoryAdapter.ViewHolder>() {
    private val database: AppDatabase = AppDatabase.getDatabase(context)
    var chiefNationalID: Chief? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txt_chief_number = itemView.findViewById<TextView>(R.id.txt_chief_number)
        val lso_sub_recyclerview = itemView.findViewById<RecyclerView>(R.id.lso_sub_recyclerview)
        val iv_profile_verify = itemView.findViewById<ImageView>(R.id.iv_profile_verify)
        val txt_tap_to_verify = itemView.findViewById<TextView>(R.id.txt_tap_to_verify)
        var adapter: InnerLiveStockHistoryAdapter? = null

        fun bind(position: Int) {
            val chiefNumber = chiefList[position]
            txt_chief_number.text = chiefNumber

            var isChiefVerificationStatus =
                getVerificationStatusFrom(chiefWiseLSOUpdate.get(chiefList[position])!!)

            if (isChiefVerificationStatus == 0) {
                iv_profile_verify.visibility = View.GONE
                txt_tap_to_verify.visibility = View.GONE
            } else if (isChiefVerificationStatus == 1) {
                iv_profile_verify.setImageResource(R.drawable.img_not_verified)
                txt_tap_to_verify.visibility = View.VISIBLE
            } else if (isChiefVerificationStatus == 2) {
                iv_profile_verify.setImageResource(R.drawable.img_verified)
                txt_tap_to_verify.visibility = View.GONE
            }

            iv_profile_verify.setOnClickListener(View.OnClickListener {
                GlobalScope.launch {
                    chiefNationalID = database.chiefDao().getChiefByLrmisNumber(chiefNumber)
                    Log.d(
                        "TAG",
                        "bind: chiefNationalID" + chiefNationalID!!.lrmisNumber + " IDU " + chiefNationalID!!.serialNo
                    )
                }
                if (!CheckPermission.checkPermission(context)) {
                    try {
                        CheckPermission.requestPermission(context)
                        if (Build.MANUFACTURER == "TECNO MOBILE LIMITED" && Build.BRAND == "TECNO" || Build.BRAND == "samsung" || Build.BRAND == "OPPO" || Build.BRAND == "vivo") {
                            Log.e("#brand", Build.BRAND)

                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            val uri = Uri.fromParts("package", context.packageName, null)
                            intent.data = uri
                            context.startActivity(intent)
                        }
                    } catch (e: ActivityNotFoundException) {
                        val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                        context.startActivity(intent)
                    }
                } else {
                    Common_Fun.ChiefIDCardDialog(context, "Verify Chief ID Card", {
                        context.runOnUiThread(Runnable {
                            Log.e(
                                "TAG",
                                "Scanner Scan: " + it.text.toString().replace("\n", "").trim()
                            )
                            Log.e("TAG", "Scanner Scan: LRMIS" + chiefNumber)
                            if (chiefNationalID!!.serialNo == it.text.toString()
                                    .replace("\n", "")
                                    .trim()
                            ) {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                Toastic.toastic(
                                    context = context,
                                    message = context.getString(R.string.verification_successfully_completed),
                                    duration = Toastic.LENGTH_LONG,
                                    type = Toastic.SUCCESS,
                                    isIconAnimated = false
                                ).show()
                                GlobalScope.launch {
                                    database.lsoUpdateDao().updateIsVerification(chiefNumber, true)
                                }
                                iv_profile_verify.setImageResource(R.drawable.img_verified)
                                txt_tap_to_verify.visibility = View.GONE
                                adapter!!.notifyDataSetChangedwithScanApprove()
                                val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                                if (areaCSV.isNotEmpty()) {
                                    val application: MyApp = context.application as MyApp
                                    if (application.getUpdateService() != null) {
                                        application.getUpdateService()!!
                                            .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber, areaCSV,true, object :
                                                UpdateService.OnUpdateCompleteListener() {
                                                override fun onUpdateComplete(status: Int) {
                                                    if (status == 1) {
                                                        Log.e(
                                                            "TAG",
                                                            "onUpdateComplete: status==> $status"
                                                        )
                                                    }
                                                }
                                            })
                                    }
                                }
                            } else {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                Toastic.toastic(
                                    context = context,
                                    message = context.getString(R.string.verification_donot_match),
                                    duration = Toastic.LENGTH_SHORT,
                                    type = Toastic.WARNING,
                                    isIconAnimated = false
                                ).show()

                            }
                        })
                    }, {
                        context.runOnUiThread {
                            Log.e("TAG", "Camera initialization error: ${it.message}")
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
                            Toastic.toastic(
                                context = context,
                                message = it.message!!,
                                duration = Toastic.LENGTH_SHORT,
                                type = Toastic.ERROR,
                                isIconAnimated = false
                            ).show()
                        }
                    }, object : Common_Fun.Companion.OnCloseBtnClickListener() {
                        override fun onUpdateComplete(status: Int) {
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
                        }
                    })
                }
            })

            val sortedLSOUpdateList =
                chiefWiseLSOUpdate[chiefList[position]]!!.sortedByDescending { it.LastUpdateDate }


            lso_sub_recyclerview!!.setHasFixedSize(true)
            lso_sub_recyclerview!!.layoutManager = LinearLayoutManager(context)
            adapter = InnerLiveStockHistoryAdapter(context,
                sortedLSOUpdateList,
                object : InnerLiveStockHistoryAdapter.LivestockOnClickListener {
                    override fun onClick(view: View?, lsoObject: LSOUpdate) {
                        GlobalScope.launch {
                            val selectedChief = database.chiefDao()
                                .getChiefByLrmisNumber(lsoObject.LRMISNumberofChief!!)
                            val lsoObj = database.lsoListDao()
                                .getLSOByChiefLRMISNumber(lsoObject.LRMISNumberofLOS!!)
                            val categoryModel = NameIdBindModel(id = lsoObj.categoryID!!, name = lsoObj.categoryName!!)
                            val intent = Intent(context, LiveStockUpdatePreviewActivity::class.java)
                            intent.putExtra(Constants.Main.PASS_LSO_UPDATE_LIST, lsoObject)
                            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, selectedChief)
                            intent.putExtra(
                                Constants.Main.PASS_CHIEF_LRMIS_NUMBER,
                                lsoObject.LRMISNumberofChief
                            )
                            intent.putExtra(
                                Constants.Main.PASS_OWNER_LRMIS_NUMBER,
                                lsoObject.LRMISNumberofLOS
                            )
                            intent.putExtra(
                                Constants.Main.PASS_SELECT_CATEGORY,
                                categoryModel
                            )
                            intent.putExtra(Constants.Main.PASS_VISIBILITY, Constants.Main.CLOSE)
                            context.startActivity(intent)
                        }
                    }
                })
            lso_sub_recyclerview!!.adapter = adapter

            itemView.setOnClickListener {
                livestockOnClickListener.onClick(itemView, position)
            }

        }
    }

    private fun getVerificationStatusFrom(lsoList: List<LSOUpdate>): Int {
        val unverifiedList: List<LSOUpdate> = lsoList.filter { it.isChiefVerified == false }
        if (!unverifiedList.isEmpty()) {
            return 1 // cross
        }
        val uploadedList: List<LSOUpdate> =
            lsoList.filter { it.uploadStatus == Constants.Main.UPLOADED }
        if (uploadedList.count() == lsoList.count()) {
            return 0 // gone
        }
        return 2 // green
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_outer_lso_update_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return chiefList.size
    }

    interface OuterLivestockOnClickListener {
        fun onClick(view: View?, position: Int)
    }

}
