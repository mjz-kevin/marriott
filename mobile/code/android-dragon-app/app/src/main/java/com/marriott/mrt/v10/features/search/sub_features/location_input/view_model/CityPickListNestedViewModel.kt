package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.util.CityUtils
import com.marriott.mrt.v10.core.util.CityUtils.Companion.transformChinaCityProperty
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CityPickListNestedViewModel(
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val dateResolver: MRTDateResolver,
        private val bookingRepository: BookingRepository,
        private val cityPickListAnalytics: CityPickListAnalytics,
        private val locationInputAnalytics: LocationInputAnalytics,
        private val actions: NestedVMProvider<LocationInputEvents>
) : MarriottNestedViewModel<CityPickListState>(actions) {

    val cityPickListViewStateFlow = viewState.asFlow().distinctUntilChanged()

    init {
        fetchTopCities()
        getChinaCityList()
    }

    private fun fetchTopCities() = scope.launch {
        runCatching {
            bookingRepository.fetchTopCities()
        }.onSuccess {
            updateState {
                copy(topCities = it)
            }
        }
    }

    override fun buildInitialState(): CityPickListState = CityPickListState()

    /**
     * fetch the cities from the preload database and convert them to the city list and letter list
     */
    private fun getChinaCityList() = scope.launch {
        val countryCodes = listOf(
                CityUtils.CHINA_COUNTRY_CODE,
                CityUtils.HONG_KONG_COUNTRY_CODE,
                CityUtils.MACAO_COUNTRY_CODE,
                CityUtils.TAIWAN_COUNTRY_CODE
        )

        preLoadPropertyRepository.getCityListByCountryCodes(countryCodes)
                .mapNotNull { filterCityData(it) }
                .distinctBy { it.chinaCityName }
                .sortedBy { it.city }
                .let { transformDataForView(it) }
    }

    fun onCityClick(cityItem: CityItem) {
        locationInputAnalytics.trackSearchFilters("CityListClick", "City Search")
        onItemClick(cityItem)
    }

    fun onItemClick(cityItem: CityItem) {
        scope.launch {
            val location = LocationModel(
                    locationPrimaryKey = CityUtils.getChinaDestinationPrimaryKey(
                            cityItem.localName
                    ),
                    locationName = cityItem.localName,
                    latitude = cityItem.latitude,
                    longitude = cityItem.longitude,
                    isCityPickList = true,
            )

            bookingRepository.updateArea(shouldSave = false, shouldClearRecentSearchId = true) { copy(location = location) }
            cityPickListAnalytics.trackSelectCityAction(bookingRepository.booking().first())
            actions.sendEvent(LocationInputEvents.NavigateBack)
        }
    }

    /**
     * Transform the PreLoadPropertyModel to city list and letter list.
     */
    private fun transformDataForView(cities: List<PreLoadPropertyModel>) {
        val letterItems = ArrayList<String>()
        val cityItems = ArrayList<CityItem>()
        val sectionMap = mutableMapOf<String, Int>().apply {
            cities.groupBy {
                if (it.getLatLon() == null) null else it.city?.take(1)
            }.filter { it.key != null }.forEach {
                this[it.key!!] = it.value.size
            }
        }
        cities.forEachIndexed { index, model ->
            model.city?.orNull()?.let { cityName ->
                // ensure lat/lon is valid format otherwise don't add to the list
                model.getLatLon()?.let {
                    val firstLetter = cityName.take(1)
                    val localName = model.chinaCityName
                    // save this new letter for the view
                    val itemDescription = if (!letterItems.contains(firstLetter)) {
                        letterItems.add(firstLetter)
                        val sectionSize = sectionMap[firstLetter]!!
                        buildSectionContentDescription(firstLetter, sectionSize, localName)
                    } else {
                        localName
                    }
                    // transform to list of cities for view
                    cityItems.add(
                            CityItem(
                                    letter = firstLetter,
                                    localName = localName,
                                    itemContentDescription = itemDescription,
                                    latitude = it.first,
                                    longitude = it.second,
                                    onItemClick = { cityItem -> onCityClick(cityItem) }
                            )
                    )
                }
            }
        }

        updateState {
            copy(
                    lettersList = letterItems.toList(),
                    citiesListItems = cityItems
            )
        }
        cityPickListAnalytics.trackEligibleCustomersState()
    }

    /**
     * Build a Section CD based on the provided label and section size.
     *
     * @param label - String for the label of the section
     * @param sectionSize - size of the section. If not greater than 0 it is not used.
     * @param suffix - additional information
     */
    private fun buildSectionContentDescription(
            label: String, sectionSize: Int, suffix: String
    ): String {
        val resources = MainApplication.instance
        val cdString = mutableListOf(label, resources.getString(R.string.HEADER_ROLE_ADA))
        if (sectionSize > 0) {
            cdString.add(resources.getString(R.string.ITEMS_ADA, sectionSize))
        }
        if (suffix.isNotEmpty()) {
            cdString.add(suffix)
        }
        return cdString.joinToString()
    }

    /**
     * return null If the China city name is empty, open date is empty or the hotel is
     * opened in the future
     */
    private fun filterCityData(propertyModel: PreLoadPropertyModel) =
            if (propertyModel.chinaCityName.isNotEmpty() &&
                propertyModel.openDate?.isNotEmpty() == true &&
                dateResolver.genericDateParse(propertyModel.openDate)?.isInFuture() == false
            ) {
                propertyModel.transformChinaCityProperty()
            } else {
                null
            }

    fun onCityItemClick(topCity: UiTopCityItem) {
        currentState.citiesListItems.find {
            it.localName == topCity.cityName
        }?.let {
            onItemClick(it)
        }
    }
}
