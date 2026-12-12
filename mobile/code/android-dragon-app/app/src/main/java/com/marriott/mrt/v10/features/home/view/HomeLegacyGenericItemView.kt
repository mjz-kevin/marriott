package com.marriott.mrt.v10.features.home.view

import android.view.LayoutInflater
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemViewHolder

@Composable
fun HomeLegacyGenericItemView(item: GenericItem) {
    var viewHolder: GenericItemViewHolder? by remember { mutableStateOf(null) }

    AndroidView(
            modifier = Modifier
                    .fillMaxWidth(),
            factory = { context ->
                val binding = DataBindingUtil.inflate<ViewDataBinding>(
                        LayoutInflater.from(context),
                        item.getLayoutId(), null, false
                )
                val holder = GenericItemViewHolder(binding.root)
                viewHolder = holder
                item.bindVariables(binding, holder)
                item.onItemCreated()
                binding.root
            },
            onRelease = {
                item.onItemDestroyed()
                viewHolder = null
            }
    )
}