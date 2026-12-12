package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemWishlistSearchResultSectionTitle10Binding
import com.marriott.mrt.v10.core.util.CollectionUtils
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSectionTileListItem.TileItemType
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListFilterGenericTileActions

data class WishListFilterSectionTileItem(
        val alwaysShownTileItems: List<WishListFilterCheckBoxTileItem> = emptyList(),
        private val expandableCollapseTileItems: List<WishListFilterCheckBoxTileItem>,
        private val actions: WishListFilterGenericTileActions,
        @StringRes val wishlistSelectionText: Int = R.string.WISHLIST_FILTER_SELECTION_NUMBER,
) : GenericItem(), WishListFilterGenericTileActions {

    private val _sectionTileItems = MutableLiveData<List<WishListFilterCheckBoxTileItem>>(emptyList())
    private val _selectedCount = MutableLiveData<String?>().apply { value = setSelectedFilterCount() }
    private val _isExpanded = MutableLiveData<Boolean>()
    private val _showHideAmenitiesLabelResId = MediatorLiveData<Int?>()

    val sectionTileItems: LiveData<List<WishListFilterCheckBoxTileItem>> = _sectionTileItems
    val selectedCount: LiveData<String?> = _selectedCount
    val isExpanded: LiveData<Boolean> = _isExpanded
    val showHideAmenitiesLabelResId: LiveData<Int?> = _showHideAmenitiesLabelResId
    val headerTitleText = R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE

    init {
        initializeSectionView()
    }

    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_search_result_section_title_10

    override fun getItemActionCallback() = actions

    /**
     * Initialize RecyclerView's LayoutManager based on [TileItemType].
     */
    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)

        (binding as? LoyaltyListItemWishlistSearchResultSectionTitle10Binding)?.let {
            binding.wishListItemFilterSectionTileRecyclerView.layoutManager =
                    LinearLayoutManager(binding.root.context)

            // add subheadings to collapsing amenities
            binding.wishListItemFilterSectionTileRecyclerView.addItemDecoration(
                    GenericSectionDecorator(false)
            )
        }
    }

    override fun onFilterChanged() {
        _selectedCount.value = getSelectedFiltersCount().toString()

        //Hide the (0) if no amenities are selected
        if (getSelectedFiltersCount() == 0) {
            _selectedCount.value = null
        }
        actions.onFilterChanged()
    }

    /**
     * Update selected count value
     */
    fun setSelectedCount(count: String?) {
        _selectedCount.value = count
    }

    /**
     * Toggles the visibility of the filter tile items, and changes icon / label
     * to expand and collapse appropriately.
     */
    fun toggleVisibility() {
        isExpanded.value?.let { _isExpanded.value = !it }
        updateSectionTileItems()
    }

    /**
     * Reset section to default values except the filters to retain
     */
    fun clearFilter(filtersToRetain: List<String>) {
        alwaysShownTileItems.forEach { it.clearFilter(filtersToRetain) }
        expandableCollapseTileItems.forEach { it.clearFilter(filtersToRetain) }
    }

    /**
     * Returns a list of all selected filters (enums) within the entire section.
     * List return types enums can be either
     *      [Amenity]
     */
    fun getSelectedFilters(): List<Any> {
        val list = alwaysShownTileItems + expandableCollapseTileItems
        return list.filterIsInstance<WishListFilterAmenityTileItem>()
                .filter { it.isChecked.value == true }.map { it.amenity }

    }

    /**
     *Hide the (0) if no amenities are selected
     */
    private fun setSelectedFilterCount(): String? {
        return if (getSelectedFiltersCount() > 0) {
            getSelectedFiltersCount().toString()
        } else {
            null
        }
    }

    /**
     * Returns the # of filters selected from this section.
     * If none are selected, returns null.
     */
    private fun getSelectedFiltersCount() = (alwaysShownTileItems + expandableCollapseTileItems)
            .count { it.isChecked.value == true }

    /**
     * Changes the items displayed in the section RV.
     */
    private fun updateSectionTileItems() {
        _sectionTileItems.value = if (isExpanded.value == true) {
            CollectionUtils.concatenate(alwaysShownTileItems, expandableCollapseTileItems)
        } else {
            alwaysShownTileItems
        }
    }

    private fun initializeSectionView() {
        alwaysShownTileItems.forEach { it.setActions(this@WishListFilterSectionTileItem) }
        expandableCollapseTileItems.forEach { it.setActions(this@WishListFilterSectionTileItem) }
        _showHideAmenitiesLabelResId.addSource(isExpanded) {
            if (it) {
                _showHideAmenitiesLabelResId.value = R.string.SEARCH_FILTER_HIDE_ALL_LABEL
            } else {
                _showHideAmenitiesLabelResId.value = R.string.WISHLIST_SEARCH_FILTER_SHOW_MORE_LABEL
            }

        }
        _isExpanded.value = false
        updateSectionTileItems()
    }

}
