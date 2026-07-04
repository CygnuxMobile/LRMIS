package com.livestockregistration.lrmis.Common

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import com.livestockregistration.lrmis.databinding.CommonPoppupLayoutBinding

/**
 * Custom AlertDialog for displaying a common popup with accept and decline buttons.
 *
 * @property onAcceptClick Listener for the accept button click.
 * @property onDeclineClick Listener for the decline button click.
 */
class CommonPopup : AlertDialog {
    private lateinit var binding: CommonPoppupLayoutBinding
    lateinit var onAcceptClick: OnAcceptClick;
    lateinit var onDeclineClick: OnDeclineClick;
    /**
     * Constructor for creating an instance of CommonPopup.
     *
     * @param context The context in which the dialog should appear.
     */
    constructor(context: Context?) : super(context) {
        binding = CommonPoppupLayoutBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));
    }
    /**
     * Sets the text and click listener for the accept button.
     *
     * @param positiveText The text to be displayed on the accept button.
     * @param onAcceptClick Listener for the accept button click.
     */
    fun setonAcceptButton(positiveText: String, onAcceptClick: OnAcceptClick) {
        binding.buttonAccept.text = positiveText;
        binding.buttonAccept.setOnClickListener {
            onAcceptClick.onAccept()
        }
    }
    /**
     * Sets the text and click listener for the decline button.
     *
     * @param negativeText The text to be displayed on the decline button.
     * @param onDeclineClick Listener for the decline button click.
     */
    fun setonDeclineButton(negativeText: String, onDeclineClick: OnDeclineClick) {
        binding.buttonDecline.text = negativeText;
        binding.buttonDecline.setOnClickListener {
            onDeclineClick.onDecline()
        }
    }

    fun setonDiffOwnerButton(title: String, onDiffOwnerClick: OnDiffOwnerClick) {
        binding.btnAnotherOwner.text = title;
        binding.btnAnotherOwner.setOnClickListener {
            onDiffOwnerClick.onDiffOwner()
        }
    }

    fun setonSameOwnerButton(title: String, onSameOwnerClick: OnSameOwnerClick) {
        binding.btnSameOwner.text = title;
        binding.btnSameOwner.setOnClickListener {
            onSameOwnerClick.onSameOwner()
        }
    }

    /**
     * Sets the title of the popup.
     *
     * @param title The text to be set as the title.
     */
    fun setTitle(title: String) {
        binding.tvTitle.text = title;
    }
    /**
     * Sets the subtitle of the popup.
     *
     * @param subTitle The text to be set as the subtitle.
     */
    fun setSubTitle(subTitle: String) {
        binding.tvSubtitle.text = subTitle;
    }
    fun visibleGoneCancelButton() {
        binding.buttonDecline.visibility = View.GONE;
    }

    fun visibleSameChiefDiffOwnerButton() {
        binding.btnAnotherOwner.visibility = View.VISIBLE;
    }
    fun visibleSameChiefSameOwnerButton() {
        binding.btnSameOwner.visibility = View.VISIBLE;
    }

    /**
     * Interface for handling accept button click events.
     */
    interface OnAcceptClick {
        fun onAccept()
    }
    /**
     * Interface for handling decline button click events.
     */
    interface OnDeclineClick {
        fun onDecline()
    }

    interface OnDiffOwnerClick {
        fun onDiffOwner()
    }
    interface OnSameOwnerClick {
        fun onSameOwner()
    }
}