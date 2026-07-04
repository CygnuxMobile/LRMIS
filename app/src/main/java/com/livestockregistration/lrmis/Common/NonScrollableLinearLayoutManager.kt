package com.livestockregistration.lrmis.Common

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
/**
 * Custom LinearLayoutManager that allows enabling or disabling vertical scrolling.
 *
 * This class extends LinearLayoutManager and provides a way to control whether
 * the RecyclerView associated with it can scroll vertically or not.
 *
 * @param context The context to be used.
 */
class NonScrollableLinearLayoutManager(context: Context) : LinearLayoutManager(context) {
    // Flag to determine if vertical scrolling is enabled or not
    private var isScrollEnabled = true
    /**
     * Set whether vertical scrolling is enabled or not.
     *
     * @param enabled True if vertical scrolling should be enabled, false otherwise.
     */
    fun setScrollEnabled(enabled: Boolean) {
        isScrollEnabled = enabled
    }
    /**
     * Override the default behavior to check if vertical scrolling is allowed.
     *
     * @return True if vertical scrolling is allowed, false otherwise.
     */
    override fun canScrollVertically(): Boolean {
        return isScrollEnabled && super.canScrollVertically()
    }
}
