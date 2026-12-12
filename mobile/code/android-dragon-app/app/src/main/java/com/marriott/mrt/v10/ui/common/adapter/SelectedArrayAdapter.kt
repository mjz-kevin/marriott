package com.marriott.mrt.v10.ui.common.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.marriott.mrt.core.logging.TLogger

/**
 * Custom ArrayAdapter, which displays the selected element
 * resource: the layout which will be used for non-selected elements from the objects
 * selectedResource: the layout which will be used for the selected element
 * selectedIndex : the position of the selected element in the objects list. Default is -1 (no selection)
 *.textFieldResource (default 0 when the resource and selected resource are TextViews.
 * If the resource and selected resource wrap a textview, its id should be provided)
 */
class SelectedArrayAdapter(
        context: Context,
        var resource: Int,
        var selectedResource: Int,
        var selectedIndex: Int = -1,
        objects: List<CharSequence?>,
        var textFieldResource: Int = 0
) :
        ArrayAdapter<CharSequence?>(context, resource, objects) {

    private val layoutInflater = LayoutInflater.from(context)

    fun setSelection(position: Int) {
        selectedIndex = position
        notifyDataSetChanged()
    }

    override fun getView(
            position: Int,
            convertView: View?,
            parent: ViewGroup
    ): View {
        return if (position == selectedIndex) {
            createViewFromResource(layoutInflater, position, convertView, parent, selectedResource)
        } else {
            createViewFromResource(layoutInflater, position, convertView, parent, resource)
        }
    }

    private fun createViewFromResource(
            inflater: LayoutInflater,
            position: Int,
            convertView: View?,
            parent: ViewGroup,
            resource: Int
    ): View {
        val view: View = convertView ?: inflater.inflate(resource, parent, false)
        val textView: TextView?
        try {
            if (textFieldResource == 0) {
                //  If no custom field is assigned, assume the whole resource is a TextView
                textView = view as TextView
            } else {
                //  Otherwise, find the TextView field within the layout
                textView = view.findViewById(textFieldResource)
                if (textView == null) {
                    throw RuntimeException("Failed to find view with ID $textFieldResource")
                }
            }
        } catch (e: ClassCastException) {
            TLogger.e("SelectedArrayAdapter", "You must supply a resource ID for a TextView")
            throw IllegalStateException(
                    "SelectedArrayAdapter requires the resource ID to be a TextView",
                    e
            )
        }
        textView.text = getItem(position) ?: ""
        return view
    }
}
