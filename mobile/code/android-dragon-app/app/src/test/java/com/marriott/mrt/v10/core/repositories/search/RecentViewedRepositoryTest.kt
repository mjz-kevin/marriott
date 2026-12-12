package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.daos.group_reservations.RecentlyViewedGroupEventsDao
import com.marriott.mrt.v10.core.persistence.daos.search.RecentViewedDao
import com.marriott.mrt.v10.core.persistence.models.group_reservations.RecentlyViewedGroupEventModel
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileItem
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileItemActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RecentViewedRepositoryTest : MarriottBaseTest() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val recentViewedDao: RecentViewedDao = mockk(relaxed = true)
    private val recentlyViewedGroupEventsDao: RecentlyViewedGroupEventsDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)

    private val recentlyViewedItemActions: RecentlyViewedTileItemActions = mockk(relaxed = true)
    private val locationInputRecentlyViewedItemActions: LocationInputRecentlyViewedTileItemActions = mockk(
        relaxed = true
    )

    private fun setupRepository() = RecentViewedRepository(
            authManager = authManager,
            propertyRepository = propertyRepository,
            featureFlagRepository = featureFlagRepository,
            userRepository = userRepository,
            brandInfo = brandInfo,
            contentResolver = contentResolver,
            dateResolver = dateResolver,
            recentViewedDao = recentViewedDao,
            recentlyViewedGroupEventsDao = recentlyViewedGroupEventsDao
    )

    @Test
    fun `given user requests recently viewed tile items, when the carousel is built, then it will contain one tile item for each recently viewed property and event`() {
        val recentViewedRepository = setupRepository()

        setupRecentlyViewedMocks(
                eventIds = listOf("1", "2"),
                propertyCodes = listOf("AAAAA", "BBBBB")
        )

        runTest {
            recentViewedRepository.buildRecentlyViewedCarousel(actions = recentlyViewedItemActions).collectLatest {
                assertEquals(it.carouselTileList?.size, 4)
            }
            recentViewedRepository.buildLocationInputRecentlyViewedCarousel(
                actions = locationInputRecentlyViewedItemActions
            ).collectLatest {
                assertEquals(it.recentlyViewedList.size, 4)
            }
        }
    }

    @Test
    fun `given user requests recent stay tile items, when the carousel is built, then it will contain one tile item for each recent stay property`() {
        val recentViewedRepository = setupRepository()

        setupRecentStayMocks()

        runTest {
            recentViewedRepository.buildRecentStayCarousel(
                    actions = recentlyViewedItemActions
            ).collectLatest {
                assertEquals(it.carouselTileList?.size, 2)
            }
        }
    }

    @Test
    fun `given user requests recently viewed tile items, when the carousel is built, then events will appear before properties`() {
        val recentViewedRepository = setupRepository()

        setupRecentlyViewedMocks(
                eventIds = listOf("1", "2"),
                propertyCodes = listOf("AAAAA", "BBBBB")
        )

        runTest {
            recentViewedRepository.buildRecentlyViewedCarousel(actions = recentlyViewedItemActions).collectLatest {
                (it.carouselTileList?.get(0) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.carouselTileList?.get(1) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.carouselTileList?.get(2) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
                (it.carouselTileList?.get(3) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
            }
            recentViewedRepository.buildLocationInputRecentlyViewedCarousel(
                actions = locationInputRecentlyViewedItemActions
            ).collectLatest {
                (it.recentlyViewedList[0] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.recentlyViewedList[1] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.recentlyViewedList[2] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
                (it.recentlyViewedList[3] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
            }
        }
    }

    @Test
    fun `given user requests recently viewed tile items, when the carousel is built and there are 5 recently viewed events AND properties, then a max of 3 events will show and a total of 5 items will show`() {
        val recentViewedRepository = setupRepository()

        setupRecentlyViewedMocks(
                eventIds = listOf("1", "2", "3", "4", "5"),
                propertyCodes = listOf("AAAAA", "BBBBB", "CCCCC", "DDDDD", "EEEEE")
        )

        runTest {
            recentViewedRepository.buildRecentlyViewedCarousel(actions = recentlyViewedItemActions).collectLatest {
                assertEquals(it.carouselTileList?.size, 5)
                (it.carouselTileList?.get(0) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.carouselTileList?.get(1) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.carouselTileList?.get(2) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.carouselTileList?.get(3) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
                (it.carouselTileList?.get(4) as RecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
            }
            recentViewedRepository.buildLocationInputRecentlyViewedCarousel(
                actions = locationInputRecentlyViewedItemActions
            ).collectLatest {
                (it.recentlyViewedList[0] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.recentlyViewedList[1] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.recentlyViewedList[2] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.EVENT
                (it.recentlyViewedList[3] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
                (it.recentlyViewedList[4] as LocationInputRecentlyViewedTileItem).type isEqualTo RecentViewedRepository.RecentlyViewedType.PROPERTY
            }
        }
    }

    @Test
    fun `given user requests recently viewed tile items, when the carousel is built and the groups FF is FALSE, then it will contain one tile item for each recently viewed property only`() {
        val recentViewedRepository = setupRepository()

        setupRecentlyViewedMocks(
                eventIds = listOf("1", "2"),
                propertyCodes = listOf("AAAAA", "BBBBB")
        )

        runTest {
            recentViewedRepository.buildRecentlyViewedCarousel(actions = recentlyViewedItemActions).collectLatest {
                assertEquals(it.carouselTileList?.size, 4)
            }
            recentViewedRepository.buildLocationInputRecentlyViewedCarousel(
                actions = locationInputRecentlyViewedItemActions
            ).collectLatest {
                assertEquals(it.recentlyViewedList.size, 4)
            }
        }
    }

    private fun setupRecentlyViewedMocks(eventIds: List<String>, propertyCodes: List<String>) {
        val customerId = "12345"
        val groupEventModels: List<RecentlyViewedGroupEventModel> = eventIds.map {
            defaultData<RecentlyViewedGroupEventModel>().copy(
                    eventId = it
            )
        }
        val recentViewedPropertyModels = propertyCodes.map {
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = it
            )
        }

        every { authManager.customerIdFlow } returns flowOf(
                customerId
        )

        every { recentlyViewedGroupEventsDao.recentlyViewedGroupEventFlow(customerId) } returns flowOf(
                groupEventModels
        )

        every { recentViewedDao.recentViewedFlow(customerId) } returns flowOf(
                propertyCodes
        )

        every {
            propertyRepository.getPropertyInformation(propertyCodes, any(), any())
        } returns mockModelStateSuccess(
                recentViewedPropertyModels
        )
    }

    private fun setupRecentStayMocks() {
        val customerId = "12345"
        val propertyCodes = listOf("AANFP", "ABERR")
        val recentStayPropertyModels = listOf(
                FakeModels.propertyInfoModel("AANFP"),
                FakeModels.propertyInfoModel("ABERR")
        )
        val userAccountActivityModel = UserAccountActivityModel(
                customerId = customerId,
                details = listOf(
                        AccountActivityDetails(
                                _startDate = 0L,
                                _endDate = 0L,
                                _postDate = 0L,
                                propertyId = "AANFP",
                                type = AccountActivityDetails.Type().copy(
                                        AccountActivityDetails.ACTIVITY_TYPE_STAY
                                )
                        ),
                        AccountActivityDetails(
                                _startDate = 0L,
                                _endDate = 0L,
                                _postDate = 0L,
                                propertyId = "ABERR",
                                type = AccountActivityDetails.Type().copy(
                                        AccountActivityDetails.ACTIVITY_TYPE_STAY
                                )
                        )
                )
        )

        every { authManager.customerIdFlow } returns flowOf(
                customerId
        )

        every {
            userRepository.accountActivity
        } returns mockCustomerModelStateSuccess(
                userAccountActivityModel
        )

        every {
            propertyRepository.getPropertyInformation(propertyCodes, any(), any())
        } returns mockModelStateSuccess(
                recentStayPropertyModels
        )

        every { recentViewedDao.recentViewedFlow(customerId) } returns flowOf(
                propertyCodes
        )
    }
}
