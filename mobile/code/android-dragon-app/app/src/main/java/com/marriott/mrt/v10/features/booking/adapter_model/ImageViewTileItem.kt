package com.marriott.mrt.v10.features.booking.adapter_model

import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformListItemImageView10Binding

/**
 * A tile with an imageview
 */
data class ImageViewTileItem(
        val imageURL: String?,
        @DrawableRes val imageRes: Int? = null,
        val contentDescription: String? = null,
        val action: ImageViewTileActions? = null,
        val importantForAccessibility: Boolean = true
) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_list_item_image_view_10
    override fun getItemActionCallback(): GenericItemActionCallback? = action

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        if (action != null) {
            //Only show tap animation if the action has been set.
            (binding as PlatformListItemImageView10Binding).let { bind ->
                val outValue = TypedValue()
                bind.itemImageView.context.theme.resolveAttribute(
                        android.R.attr.selectableItemBackground,
                        outValue,
                        true
                )
                bind.itemImageView.foreground = AppCompatResources.getDrawable(binding.itemImageView.context, outValue.resourceId)
            }
        }
    }
}

interface ImageViewTileActions : GenericItemActionCallback {
    fun onImageViewTileClicked()
}
