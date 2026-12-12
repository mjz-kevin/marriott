package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.ComposableContent
import com.marriott.mrt.R

/**
 * An empty item for spacing
 */
abstract class BaseComposeItem(
        val content: ComposableContent,
) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_item_compose_10
}

