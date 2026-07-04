package com.livestockregistration.lrmis.Common

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import com.livestockregistration.lrmis.databinding.LoadingPopupBinding
/**
 * Custom loading popup that extends [AlertDialog].
 *
 * This loading popup is designed to show a loading indicator.
 *
 * @property binding The binding used to inflate the layout for the loading popup.
 * @constructor Creates a [LoadingPopup].
 * @param context The context in which the loading popup will be shown.
 */
class LoadingPopup : AlertDialog {
    /** The binding used to inflate the layout for the loading popup. */
    private lateinit var binding: LoadingPopupBinding

    constructor(context: Context?) : super(context) {
        binding = LoadingPopupBinding.inflate(layoutInflater)
    }
    /**
     * Called when the loading popup is being created.
     *
     * @param savedInstanceState If the loading popup is being re-initialized after previously
     * being shut down, this Bundle contains the data it most recently supplied in
     * [onSaveInstanceState]. Otherwise, it is null.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        // Set background to transparent
        getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));

        // Ensure the loading popup is not canceled on touch outside
        setCanceledOnTouchOutside(false)
    }
    /**
     * Checks if the loading popup is currently showing.
     *
     * @return `true` if the loading popup is showing, `false` otherwise.
     */
    override fun isShowing(): Boolean {
        return super.isShowing()
    }
}