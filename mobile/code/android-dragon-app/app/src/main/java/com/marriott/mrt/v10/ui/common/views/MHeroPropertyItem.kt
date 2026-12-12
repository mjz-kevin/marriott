package com.marriott.mrt.v10.ui.common.views

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.model.property.PropertyInfoModel

/**
 * M Hero Property Item displays an image of the property along with its brand logo, property name,
 * and an optional CTA button
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/clkcxk2eu3njx01ah4937d3ea/play
 *
 * @param propertyInfoModel - property info used to populate the hero
 * @param buttonRes - res id for the hero CTA if needed
 * @param logoMarginTop - adjust the top margin (px) for the brand logo
 * @param actionCallback - callback for the CTA if needed
 */
data class MHeroPropertyItem(
        val propertyInfoModel: PropertyInfoModel? = null,
        val buttonRes: Int? = null,
        val logoMarginTop: Int = DEFAULT_TOP_LOGO_MARGIN.px(),
        val actionCallback: GenericItemActionCallback? = null
) : GenericItem() {

    companion object {
        private const val DEFAULT_TOP_LOGO_MARGIN = 64
    }

    private val _buttonText = MutableLiveData<Int?>(buttonRes)
    private val _brandCode = MutableLiveData<String?>(propertyInfoModel?.brandCode)
    private val _propertyCode = MutableLiveData<String?>(propertyInfoModel?.propertyCode)
    private val _hasUniqueLogo = MutableLiveData<Boolean?>(propertyInfoModel?.hasUniqueLogo)
    private val _propertyName = MutableLiveData<String?>(propertyInfoModel?.propertyName)
    private val _imageUrl = MutableLiveData<String?>(propertyInfoModel?.getInStayPrimaryImage()?.imageUrl)

    val buttonText: LiveData<Int?> = _buttonText
    val brandCode: LiveData<String?> = _brandCode
    val propertyCode: LiveData<String?> = _propertyCode
    val hasUniqueLogo: LiveData<Boolean?> = _hasUniqueLogo
    val propertyName: LiveData<String?> = _propertyName
    val imageUrl: LiveData<String?> = _imageUrl

    override fun getLayoutId(): Int = R.layout.hero_property_view_layout_10

    override fun getItemActionCallback() = actionCallback

    fun setPropertyInfo(propertyInfoModel: PropertyInfoModel) {
        _brandCode.value = propertyInfoModel.brandCode
        _propertyCode.value = propertyInfoModel.propertyCode
        _hasUniqueLogo.value = propertyInfoModel.hasUniqueLogo
        _propertyName.value = propertyInfoModel.propertyName
        _imageUrl.value = propertyInfoModel.getInStayPrimaryImage()?.imageUrl
    }

    fun setButtonRes(buttonRes: Int?) {
        _buttonText.value = buttonRes
    }
}

interface MHeroPropertyActions : GenericItemActionCallback {
    fun onHeroPropertyButtonClicked()
    fun onHeroViewClicked()
}
