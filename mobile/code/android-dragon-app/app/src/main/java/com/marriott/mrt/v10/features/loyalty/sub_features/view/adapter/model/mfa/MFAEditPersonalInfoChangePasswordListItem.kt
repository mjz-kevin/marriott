package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class MFAEditPersonalInfoChangePasswordListItem(
        val authenticationMethod: String,
        val emailAddressOrPhoneNumber: String?,
        val maskedEmailOrPhoneNumber: String,
        val isChecked: Boolean = false,
        val phoneNumberLastFourDigits: String,
        val actions: MFAEditPersonalInfoChangePasswordListItemActions,
        val index: Int = -1,
) : GenericItem() {

    private val _isSelected = MutableLiveData<Boolean>().apply { value = isChecked }
    val isSelected: LiveData<Boolean> = _isSelected

    fun setSelected(isSelected: Boolean) {
        _isSelected.value = isSelected
    }

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_mfa_edit_personal_info_change_password_10

    override fun getItemActionCallback() = actions
}

interface MFAEditPersonalInfoChangePasswordListItemActions : GenericItemActionCallback {
    fun onOTPRadioButtonClicked(otpItem: MFAEditPersonalInfoChangePasswordListItem)
}
