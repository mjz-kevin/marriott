package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyRestaurantsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.DailyOperationSchedule
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ScheduleHours
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.DayOfWeek

class GQLPropertyRestaurantsBuilderTest : MarriottBaseBuilderTest<GQLPropertyRestaurantsBuilder>() {
    private val propertyAPIService: PropertyGQLService = mockk()
    private val dateResolver: MRTDateResolver = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun builderProvider() = GQLPropertyRestaurantsBuilder(
            propertyAPIService = propertyAPIService,
            featureFlagRepository = featureFlagRepository
    )

    @Test
    fun `Successful load with no restaurants`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyRestaurants(propCode)
        } returns EitherUtils.buildGQLSuccessEither(defaultData())

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.diningList.size isEqualTo 0
            }
        }
    }

    @Test
    fun `Successful load with multiple restaurants`() {
        val propCode = "123"
        val defaultString = "default"

        DataDefaults.registerDefaultValue(defaultString)
        coEvery {
            dateResolver.getDateFormatter(
                R.string.TIME_HOURS_MINUTES_AND_TIME_MODE
            )
        } returns mockk(relaxed = true)
        val node = defaultData<AndroidPropertyRestaurantsQuery.Node>().run {
            copy(
                operationalDetails = operationalDetails?.copy(
                    schedule = operationalDetails?.schedule?.dailyOperationSchedule?.copy(
                        sunday = defaultData<DailyOperationSchedule.Sunday>().copy(
                            scheduleHours = mockScheduleHours()
                        ),
                        monday = defaultData<DailyOperationSchedule.Monday>().copy(
                            scheduleHours = mockScheduleHours()
                        )
                    )?.let {
                        operationalDetails?.schedule?.copy(
                            dailyOperationSchedule = it

                        )
                    }
                )
            )
        }
        val edge = AndroidPropertyRestaurantsQuery.Edge(node)
        val data = AndroidPropertyRestaurantsQuery.Data(
            AndroidPropertyRestaurantsQuery.Property(
                AndroidPropertyRestaurantsQuery.Restaurants(
                    edges = List(3) { edge },
                    total = 3
                )
            )
        )
        coEvery {
            propertyAPIService.fetchPropertyRestaurants(propCode)
        } returns EitherUtils.buildGQLSuccessEither(data)

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifySuccess {
                this.propertyCode isEqualTo propCode
                this.diningList.size isEqualTo 3
                this.diningList[0].run {
                    distance isEqualTo 0.0
                    this.operationSchedules.size isEqualTo 1
                    this.operationSchedules[0].operatingHours.size isEqualTo 7
                    this.operationSchedules[0].operatingHours.first().day isEqualTo DayOfWeek.MONDAY
                    this.operationSchedules[0].operatingHours.last().day isEqualTo DayOfWeek.SUNDAY
                }
            }
        }
    }

    @Test
    fun `Failure to load restaurants`() {
        val propCode = "123"

        coEvery {
            propertyAPIService.fetchPropertyRestaurants(propCode)
        } returns EitherUtils.buildGQLFailureError()

        setupBuilder()

        runTest {
            val result = builder.build(propCode)

            result.verifyError()
        }
    }

    private fun mockScheduleHours(): ScheduleHours {
        return ScheduleHours(
            hours = listOf(
                ScheduleHours.Hour(open = "08:00 AM", close = "10:00 AM"),
                ScheduleHours.Hour(open = "12:00 PM", close = "02:00 PM")
            )
        )
    }

}
