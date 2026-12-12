package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistFilterRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListFilterAmenityTileItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListFilterSectionTileItem
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListMapViewPropertyTypeFilterTile
import com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter.WishListMapViewPropertyTypeFilterTileAction
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishListFiltersResultViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        private val wishlistRepository: WishlistRepository,
        private val wishlistFilterRepository: WishlistFilterRepository
) : MarriottBaseViewModel<
        WishListFilterResultState,
        WishListResultFilterEvent
        >(),
        WishListFilterGenericTileActions,
        WishListMapViewPropertyTypeFilterTileAction {

    private var wishlistId: String = ""
    private val selectedPropertyIdList = mutableSetOf<String>()
    private var propertyResults: List<PropertyInfoModel>? = null
    private var selectedAmenities: List<Amenity> = emptyList()

    override fun buildInitialState(): WishListFilterResultState = WishListFilterResultState()

    override fun onFilterChanged() {
        viewModelScope.launch {
            //Get the Selected Hotel Type list
            val selectedPropertyTypeAmenityList = currentState.propertyTypeList.filter {
                it.isSelected.value == true
            }.map {
                it.amenity
            }

            //Hide the (0) if no amenities are selected
            if (selectedPropertyTypeAmenityList.isEmpty()) {
                updateState { copy(selectedPropertyTypeCount = null) }
            }

            currentState.filterSections.forEach { item ->
                when (item) {
                    is WishListFilterSectionTileItem -> {
                        selectedAmenities = item.getSelectedFilters().filterIsInstance<Amenity>() + selectedPropertyTypeAmenityList
                    }
                }
            }
            buildSelectedPropertyIdsList()
            filterSearchResult()
        }
    }

    /**
     *
     * Click listener for Property/Hotel Type Chip
     */
    override fun onChipClicked() {
        updateState {
            copy(
                    selectedPropertyTypeCount = currentState.propertyTypeList
                            .count { it.isSelected.value == true }.toString()
            )
        }
        onFilterChanged()
    }

    /**
     * With reference to wishlistId getting all the properties list
     */
    fun getWishListPropertyById(wishListId: String) = viewModelScope.launch {
        wishlistId = wishListId
        //get wishList
        val loadingState = wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues().first()
        loadingState.value()?.wishlistList.let { allWishList ->
            //set the found wish list
            val selectedWishList = allWishList?.firstOrNull { it.wishlistId.equals(wishlistId, true) }
            selectedWishList?.let { nonNullWishList ->
                val idList = nonNullWishList.properties.orEmpty()
                // add logs to analyze APP-57873
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "getWishListPropertyById>idList",
                    idList
                )
                propertyResults =
                        propertyRepository.getPropertyInformation(idList)
                                .observeProperties(nonNullWishList.properties?.size ?: 0)
                                .filterTerminalValues().first().value()
                selectedAmenities = getSelectedAmenities(wishlistId)
                buildSelectedPropertyIdsList()
                filterSearchResult()
            }
        }

        //Build filter UI
        buildFilters(wishListId)
    }

    /**
     * clearing all selected Amenity
     */
    fun onClearAllClicked() {
        currentState.filterSections.forEach { items ->
            (items as WishListFilterSectionTileItem).clearFilter(getCategorySearchItemsToRetain())
        }
        currentState.propertyTypeList.forEach {
            it.clearSelection()
        }
    }

    /**
     * navigate when closed is clicked
     */
    fun onCloseClicked() = sendEvent(WishListResultFilterEvent.NavigateBack)

    /**
     *  navigate to WishlistDetailsMapViewFragment with selected filter count and properties
     *
     */
    fun onShowFilteredWishList() {
        viewModelScope.launch {
            wishlistFilterRepository.updateSavedFilters(
                    UserWishlistFiltersModel(
                            wishlistId,
                            selectedAmenities
                    )
            )
        }
        sendEvent(
                WishListResultFilterEvent.SaveFilter(
                        selectedPropertyIdList.toList(),
                        (selectedAmenities.size).toString()
                )
        )
    }

    private suspend fun getSelectedAmenities(wishlistId: String): List<Amenity> {
        val wishlistFilterFlows = wishlistFilterRepository.getUserFiltersFlow(wishlistId)
        return wishlistFilterFlows.first()?.amenities.orEmpty()
    }

    private fun buildSelectedPropertyIdsList() {
        selectedPropertyIdList.clear()
        //saving the properties that matches selected amenities
        if (selectedAmenities.isNotEmpty()) {
            propertyResults?.map { property ->
                if (property.amenitiesFlags.let { flag ->
                            selectedAmenities.all { it.isAmenitySupported(flag) }
                        }.getOrDefault()
                ) {
                    selectedPropertyIdList.add(property.propertyCode)
                }
            }
        } else {
            propertyResults?.forEach {
                selectedPropertyIdList.add(it.propertyCode)
            }
        }
    }

    private fun buildFilters(wishlistId: String) = viewModelScope.launch {
        selectedAmenities = getSelectedAmenities(wishlistId)
        buildFilterSection(selectedAmenities)
        buildPropertyType(selectedAmenities)
    }

    private fun getCategorySearchItemsToRetain(): List<String> =
            selectedAmenities.map {
                it.textResId.let { contentResolver.getString(it.getOrDefault()) }
            }

    private fun buildFilterSection(selectedAmenities: List<Amenity>) {
        val list = mutableListOf<GenericItem>().apply {
            add(buildAmenitySection(selectedAmenities))
        }
        updateState { copy(filterSections = list) }
    }

    /**
     * Method to build Property/Hotel[WishListMapViewPropertyTypeFilterTile] Type UI for amenity filters.
     */
    private fun buildPropertyType(selectedAmenities: List<Amenity>) {
        var selectedPropertyTypeCount = 0
        val propertyTypeList = Amenity.getPropertyTypeAmenities().map { amenity ->

            if (selectedAmenities.contains(amenity)) {
                selectedPropertyTypeCount++
            }

            WishListMapViewPropertyTypeFilterTile(
                    label = amenity.textResId,
                    amenity = amenity,
                    selected = selectedAmenities.contains(amenity),
                    action = this@WishListFiltersResultViewModel
            )
        }

        updateState {
            if (selectedPropertyTypeCount == 0) {
                copy(selectedPropertyTypeCount = null)
            } else {
                copy(selectedPropertyTypeCount = selectedPropertyTypeCount.toString())
            }
        }

        updateState {
            copy(propertyTypeList = propertyTypeList)
        }
    }

    /**
     * Builds the [WishListFilterSectionTileItem] UI for the Amenity filters.
     * The primary amenities are always displayed, with the secondary amenities displayed in
     * an expandable / collapsible section.
     */
    private fun buildAmenitySection(selectedAmenities: List<Amenity>): WishListFilterSectionTileItem {
        val wishListFilterSectionTileItem = WishListFilterSectionTileItem(
                alwaysShownTileItems = Amenity.getPrimaryAmenitiesWithPositionByFilterType().map {
                    it.getFilterAmenityTileItem(
                            isChecked = selectedAmenities.contains(it)
                    )
                },
                expandableCollapseTileItems = Amenity.getSecondaryAmenitiesWithPositionByFilterType().map {
                    it.getFilterAmenityTileItem(
                            isChecked = selectedAmenities.contains(it)
                    )
                },
                actions = this@WishListFiltersResultViewModel
        )
        //if selectedAmenities is 0 then hide (0) count
        if (selectedAmenities.isEmpty()) {
            wishListFilterSectionTileItem.setSelectedCount(null)
        }
        return wishListFilterSectionTileItem
    }

    /**
     * Extension function to map an [Amenity] to a [WishListFilterAmenityTileItem].
     * @param isChecked whether or not the amenity is checked
     */
    private fun Amenity.getFilterAmenityTileItem(
            isChecked: Boolean,
    ): WishListFilterAmenityTileItem {
        //Check this amenity available in property result
        val propertyHasAmenity = propertyResults?.firstOrNull {
            it.getAmenities().contains(this)
        } != null

        return WishListFilterAmenityTileItem(
                amenity = this,
                amenityLabel = this.textResId?.let { contentResolver.getString(this.textResId) },
                initialIsChecked = isChecked,
                initialIsEnabled = propertyHasAmenity

        )
    }

    private fun filterSearchResult() {
        updateState {
            copy(
                    showResultsButtonText = if (selectedPropertyIdList.isEmpty()) {
                        contentResolver.getString(R.string.SEARCH_RESULTS_NO_RESULTS)
                    } else {
                        contentResolver.getQuantityString(
                                R.plurals.SEARCH_FILTER_SHOW_XXX_RESULTS,
                                selectedPropertyIdList.size,
                                selectedPropertyIdList.size
                        )
                    }
            )
        }
    }

    private fun PropertyInfoModel.getAmenities(): List<Amenity> {
        val amenityList = Amenity.wishlistAmenityPriorityOrderList.filter { amenity ->
            amenity.isAmenitySupported(amenitiesFlags)
        }
        return amenityList
    }
}

interface WishListFilterGenericTileActions : GenericItemActionCallback {
    fun onFilterChanged()
}
