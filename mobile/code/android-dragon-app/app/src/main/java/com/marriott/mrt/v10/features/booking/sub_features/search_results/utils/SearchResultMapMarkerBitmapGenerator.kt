package com.marriott.mrt.v10.features.booking.sub_features.search_results.utils

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.marriott.mrt.R
import com.marriott.mrt.v10.ui.common.map_view.BadgeType
import com.marriott.mrt.v10.ui.common.map_view.MapMarker
import com.marriott.mrt.v10.ui.common.map_view.MapMarkerBitmapGenerator
import com.marriott.mrt.v10.ui.common.map_view.MapPinType

class SearchResultMapMarkerBitmapGenerator : MapMarkerBitmapGenerator {

    override fun generate(context: Context, markerItem: MapMarker, zoom: Float): Bitmap {
        // get layout
        val mapPinType =
                if (markerItem.mapPinType == MapPinType.UNDEFINED) getMapPinType(zoom) else markerItem.mapPinType
        val layoutResId = markerItem.getLayoutResId(mapPinType)

        // set value
        val view = LayoutInflater.from(context).inflate(layoutResId, null)
        initMapPinValue(context, view as ViewGroup, markerItem)

        return OffScreenViewRenderUtil.generateBitmap(view)
    }

    private fun initMapPinValue(context: Context, view: ViewGroup, markerItem: MapMarker) {
        val tvText: TextView? = view.findViewById(R.id.tv_marker_text)
        tvText?.text = markerItem.contentDescription

        val badgeLayout: View? = if (markerItem.isSelected) {
            view.findViewById(R.id.badge_layout)
        } else {
            view.findViewById(R.id.image_badge)
        }
        badgeLayout?.visibility = if (markerItem.badgeType == BadgeType.NONE) View.GONE else View.VISIBLE
        val badgePlaceHolder: View? = view.findViewById(R.id.placeholder_badge)
        badgePlaceHolder?.visibility = if (markerItem.badgeType == BadgeType.NONE) View.GONE else View.VISIBLE

        val imageBadge: ImageView? = view.findViewById(R.id.image_badge)
        when (markerItem.badgeType) {
            BadgeType.NEW_OPENING -> {
                imageBadge?.setImageResource(R.drawable.ic_new)
                imageBadge?.imageTintList = ColorStateList(
                        arrayOf(intArrayOf()),
                        intArrayOf(ContextCompat.getColor(context, R.color.icon_action_success_inverse))
                )
                val tvBadge: TextView? = view.findViewById(R.id.tv_badge)
                tvBadge?.setText(R.string.SEARCH_RESULTS_MAP_PIN_BADGE_NEW_OPEN)
                tvBadge?.setTextColor(ContextCompat.getColor(context, R.color.icon_action_success_inverse))
            }

            BadgeType.ADDED_TO_WISHLIST -> {
                imageBadge?.setImageResource(R.drawable.ic_heart_filled_10)
                imageBadge?.imageTintList = ColorStateList(
                        arrayOf(intArrayOf()),
                        intArrayOf(ContextCompat.getColor(context, R.color.icon_decorative))
                )
                val tvBadge: TextView? = view.findViewById(R.id.tv_badge)
                tvBadge?.setText(R.string.SEARCH_RESULTS_MAP_PIN_BADGE_ADDED_TO_WISHLIST)
                tvBadge?.setTextColor(ContextCompat.getColor(context, R.color.icon_decorative))
            }

            else -> Unit
        }

        val bg = when {
            markerItem.isSelected -> R.drawable.bg_map_pin_viewing
            markerItem.isSeen -> R.drawable.bg_map_pin_seen
            else -> R.drawable.bg_map_pin_unseen
        }

        val bgView = if (markerItem.isUnavailable && !markerItem.isSelected) view else view.getChildAt(0)
        bgView.setBackgroundResource(bg)

        val imageLogo: ImageView? = view.findViewById(R.id.image_logo)
        if (markerItem.logoResId != -1) {
            imageLogo?.setImageResource(markerItem.logoResId)
        }
    }
}
