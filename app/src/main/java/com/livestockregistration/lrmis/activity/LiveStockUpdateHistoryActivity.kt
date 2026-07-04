package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.databinding.ActivityLiveStockUpdateHistoryBinding
import com.livestockregistration.lrmis.frgments.LivestockHistoryFragment
import com.livestockregistration.lrmis.frgments.MarkingHistoryFragment

class LiveStockUpdateHistoryActivity : MyBaseActivity() {
    private lateinit var binding: ActivityLiveStockUpdateHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiveStockUpdateHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        init()
    }

    fun init() {
        binding.toolbar.txtTitle.setText(R.string.update_history)
        binding.toolbar.imgBack.setOnClickListener(View.OnClickListener { onBackPressed() })
        val passHistory = intent.getIntExtra(Constants.Main.PASS_HISTORY, 0)

        val viewPager: ViewPager = findViewById(R.id.viewPager)
        val tabLayout: TabLayout = findViewById(R.id.tabLayout)

        val adapter = ViewPagerAdapter(supportFragmentManager)

        when (passHistory) {
            Constants.Main.IS_UPDATE -> {
                binding.toolbar.txtTitle.setText(R.string.update_history)
                adapter.addFragment(LivestockHistoryFragment(), "Livestock")
            }
            Constants.Main.IS_MARKING -> {
                binding.toolbar.txtTitle.setText(R.string.marking_history)
                adapter.addFragment(MarkingHistoryFragment(), "Marking")
            }
            Constants.Main.IS_BOTH -> {
                adapter.addFragment(LivestockHistoryFragment(), "Livestock")
                adapter.addFragment(MarkingHistoryFragment(), "Marking")
            }
            else -> {
                adapter.addFragment(LivestockHistoryFragment(), "Livestock")
                adapter.addFragment(MarkingHistoryFragment(), "Marking")
            }
        }



        viewPager.adapter = adapter
        tabLayout.setupWithViewPager(viewPager)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@LiveStockUpdateHistoryActivity, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}

class ViewPagerAdapter(manager: FragmentManager) : FragmentPagerAdapter(manager) {

    private val fragmentList = mutableListOf<Fragment>()
    private val titleList = mutableListOf<String>()

    fun addFragment(fragment: Fragment, title: String) {
        fragmentList.add(fragment)
        titleList.add(title)
    }

    override fun getItem(position: Int): Fragment {
        return fragmentList[position]
    }

    override fun getCount(): Int {
        return fragmentList.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return titleList[position]
    }
}