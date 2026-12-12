package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view.adapter_items

import android.text.Editable
import android.text.TextWatcher
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformItemDbField10Binding

/**
 * Item for showing optional database fields used to filter records to be removed.
 */
data class DBFieldItem(
        val field: String
) : GenericItem() {
    var value: String? = null

    override fun getLayoutId(): Int = R.layout.platform_item_db_field_10

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)

        /**
         * Adding binding manually because of race condition on inflating view
         */
        (binding as? PlatformItemDbField10Binding)?.dbFieldValueTextInputText?.addTextChangedListener(
                object :
                    TextWatcher {
                    var old: String? = null

                    override fun afterTextChanged(s: Editable?) {
                        val new = s.toString()
                        if (old != new) {
                            value = new
                        }
                        old = null
                    }

                    override fun beforeTextChanged(
                            s: CharSequence?,
                            start: Int,
                            count: Int,
                            after: Int
                    ) {
                        old = s.toString()
                    }

                    override fun onTextChanged(
                            s: CharSequence?,
                            start: Int,
                            before: Int,
                            count: Int
                    ) {
                        //unused
                    }
                }
        )
    }
}
