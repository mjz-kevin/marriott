package com.marriott.mrt.v10.ui.common.views

import android.annotation.SuppressLint
import android.content.Context
import android.view.MenuInflater
import android.view.View
import androidx.annotation.MenuRes
import androidx.appcompat.view.menu.MenuBuilder
import androidx.appcompat.widget.PopupMenu

abstract class MPopupMenu constructor(context: Context, view: View) : PopupMenu(context, view) {
    init {
        setPopupMenu()
    }

    /**
     * Menu Resource ID for the menu this item will inflate.
     *
     * @return Menu Resource ID
     */
    @MenuRes
    abstract fun getResMenu(): Int

    /**
     * Setting the Popup menu by Inflating the Resource Menu Item
     */
    @SuppressLint("RestrictedApi")
    internal fun setPopupMenu() {
        val inflater: MenuInflater = menuInflater
        val menu = menu
        inflater.inflate(getResMenu(), menu)
        if (menu is MenuBuilder) {
            val menuBuilder: MenuBuilder = menu
            menuBuilder.setOptionalIconsVisible(true)
        }
    }
}
