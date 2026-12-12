package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.utils.FakeModels
import org.junit.Test

class MbopOfferNavigationResolverTest {

    @Test
    fun `resolve returns RoomList when dates are valid for offer`() {
        val search = SearchModel(
            area = AreaModel(
                offer = FakeModels.offerModel(
                    stayEndDate = 0,
                    stayStartDate = 100,
                    minimumStay = 0
                ),
                property = FakeModels.selectedPropertyModel(),
            ),
            startDate = 25,
            endDate = 50
        )

        MbopOfferNavigationResolver.resolve(search) isEqualTo MbopOfferNavigationResolver.Destination.RoomList
    }

    @Test
    fun `resolve returns OfferCalendar with nudge when dates are invalid for offer`() {
        val search = SearchModel(
            area = AreaModel(
                offer = FakeModels.offerModel(
                    stayEndDate = 100,
                    stayStartDate = 200,
                    minimumStay = 7
                ),
                property = FakeModels.selectedPropertyModel(),
            ),
            startDate = 25,
            endDate = 50
        )

        MbopOfferNavigationResolver.resolve(search) isEqualTo
            MbopOfferNavigationResolver.Destination.OfferCalendar(showOfferNudge = true)
    }

    @Test
    fun `resolve returns FlexCalendar when flexible date is enabled`() {
        val search = SearchModel(
            area = AreaModel(
                offer = FakeModels.offerModel(),
                property = FakeModels.selectedPropertyModel(),
            ),
            flexibleDate = true,
            startDate = 25,
            endDate = 50
        )

        MbopOfferNavigationResolver.resolve(search) isEqualTo MbopOfferNavigationResolver.Destination.FlexCalendar
    }

    @Test
    fun `resolve returns OfferDetails when no location or property is selected`() {
        val search = SearchModel(
            area = AreaModel(
                offer = FakeModels.offerModel(),
                property = null,
                location = null
            ),
            startDate = 25,
            endDate = 50
        )

        MbopOfferNavigationResolver.resolve(search) isEqualTo MbopOfferNavigationResolver.Destination.OfferDetails
    }

    @Test
    fun `resolve returns OfferCalendar with nudge for MBOP anywhere search`() {
        val search = SearchModel(
            area = AreaModel(
                offer = FakeModels.offerModel(),
                isAnywhereSearchFlow = true,
                property = FakeModels.selectedPropertyModel(),
            ),
            startDate = 25,
            endDate = 50
        )

        MbopOfferNavigationResolver.resolve(search) isEqualTo
            MbopOfferNavigationResolver.Destination.OfferCalendar(showOfferNudge = true)
    }
}
