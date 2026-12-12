package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.telephony.PhoneNumberUtils
import android.view.View
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withStarted
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.ADAUtils.buildSectionContentDescription
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Date

/**
 * Past Trip item that lazily loads content in.
 */
data class LazyPastTripItem(
        private val startDate: Date,
        private val endDate: Date?,
        private val pointsEarned: Int,
        private val propertyCode: String,
        private val dependencies: TripDependencyProvider,
        private val actions: PastTripItemActionCallBack,
        private val isWishListFFEnabled: Boolean,
        private val wishlistInfoActions: WishListInfoActions
) : MarriottStateGenericItem<PastTripState>(), TripDependencyProvider by dependencies {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.decimal_format_for_big_numbers))
    }
    private val startDateYear: Int = startDate.toCalendar().getYear()
    private val startDateString: String = dateResolver.dateToString(startDate).orEmpty()
    private val endDateString: String = endDate?.let { dateResolver.dateToString(it) }.orEmpty()
    private val header: String? = if (DateUtils.isCurrentYear(startDate)) null else "$startDateYear"
    private var propertyInfoModel: PropertyInfoModel? = null
    private val _wishlistPropertyLiveData: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>().apply {
            value = WISHLIST_INITIAL_STATE
        }
    }
    val wishlistPropertyLiveData: LiveData<Int> = _wishlistPropertyLiveData
    private val _wishlistContentDescriptionResID: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>().apply {
            value = WISHLIST_INITIAL_STATE
        }
    }
    val wishlistContentDescriptionResID: LiveData<Int> = _wishlistContentDescriptionResID

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            withStarted {
                launch {
                    loadPropertyInfo()
                }
                if (isWishListFFEnabled) {
                    launch {
                        wishlistInfoActions.collectWishListStatus(this, propertyCode) { isAdded ->
                            _wishlistPropertyLiveData.postValue(
                                    WishListUtils.getWishlistPropertyHeartRes(isAdded)
                            )
                            _wishlistContentDescriptionResID.postValue(
                                    WishListUtils.getWishlistAdaRes(isAdded)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun getLayoutId(): Int = R.layout.trips_item_lazy_past_trip_10
    override fun sectionMatcher() = header?.hashCode() ?: super.sectionMatcher()
    override fun getHeaderLayoutId() = header?.let {
        R.layout.list_item_past_trips_header_10
    }

    override fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        header?.let {
            view.findViewById<TextView>(R.id.header_text_view)?.text = header
            return view.buildSectionContentDescription(header, sectionCount)
        }

        return super.bindHeaderLayout(view, sectionCount)
    }

    override fun getItemActionCallback(): GenericItemActionCallback = actions

    override fun buildInitialState() = PastTripState(
            header = header,
            tripDate = dateResolver.stayDateFormatter(startDateString, endDateString),
            pointsText = contentResolver.getString(
                    R.string.FORMATTED_POINTS_EARNED,
                    decimalFormatter.format(pointsEarned)
            ),
            propertyCode = propertyCode
    )

    fun onClickHotelBill() = propertyInfoModel?.let { propertyInfo ->
        actions.onHotelBillClicked(
                propertyName = propertyInfo.propertyName,
                brandCode = propertyInfo.brandCode.orEmpty(),
                startDate = startDateString,
                endDate = endDateString,
                propertyCode = propertyCode,
                phoneNumber = PhoneNumberUtils.formatNumber(
                        propertyInfo.phones.firstOrNull().orEmpty(),
                        propertyInfo.countryCode
                ).orEmpty()
        )
    }

    private suspend fun loadPropertyInfo() =
            propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty().filterTerminalValues().first().value(
                            false
                    )?.let { propertyInfo ->
                        propertyInfoModel = propertyInfo
                        updateState {
                            copy(
                                    propertyImageURL = propertyInfo.getPrimaryImage()?.imageUrl,
                                    brandCode = propertyInfo.brandCode.orEmpty(),
                                    propertyName = propertyInfo.propertyName,
                                    propertyCode = propertyInfo.propertyCode,
                                    propertyHasUniqueLogo = propertyInfo.hasUniqueLogo.getOrFalse(),
                                    showHotelBill = propertyInfo.phones.isNotEmpty(),
                            )
                        }
                    }
}

interface PastTripItemActionCallBack : GenericItemActionCallback {
    fun onHotelBillClicked(
            propertyName: String,
            brandCode: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            phoneNumber: String
    )

    fun onPastTripImageClicked(propertyCode: String)

    fun onHeartIconClicked(propertyCode: String)
}

data class PastTripState(
        val header: String? = null,
        val tripDate: String,
        val pointsText: String,
        val propertyCode: String,
        val propertyName: String? = null,
        val propertyImageURL: String? = null,
        val brandCode: String? = null,
        val propertyHasUniqueLogo: Boolean? = null,
        val showHotelBill: Boolean? = null,
        val isWishlistProperty: Boolean = false
)

private const val WISHLIST_INITIAL_STATE = 0
