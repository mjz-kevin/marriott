package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.toPUWYLOModel
import com.marriott.mrt.v10.core.util.DateUtils.getTodayCalendar
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.util.Calendar

class PickUpWhereYouLeftOffRepositoryTest : MarriottBaseTest() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository = mockk()
    val customerId = "12345"
    private val currentDate = getTodayCalendar().timeInMillis

    @Test
    fun `given puwylo record is stored when puwylo record is retrieved then the repository returns the puwylo model`() {
        runBlocking {
            val bookingModel = DataDefaults.defaultData<BookingModel>()
            val puwyloModel = bookingModel.toPUWYLOModel(currentDate, customerId)

            every { authManager.customerIdFlow } returns flowOf(customerId)

            coEvery {
                pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                        bookingModel
                )
            } returns puwyloModel

            puwyloModel?.let { pickUpWhereYouLeftOffModel ->
                coEvery {
                    pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                            bookingModel
                    )
                } returns pickUpWhereYouLeftOffModel

                coEvery {
                    pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow()
                } returns flowOf(pickUpWhereYouLeftOffModel)

                val result = mutableListOf<PickUpWhereYouLeftOffModel?>()

                pickUpWhereYouLeftOffRepository.storePUWYLORecord(bookingModel)
                pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow().collect {
                    result.add(it)
                }

                coVerify {
                    pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                            bookingModel
                    )
                    pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow()
                }

                assertEquals(listOf(puwyloModel), result)
            }
        }
    }

    @Test
    fun `given puwylo record is stored when puwylo record search date has past then the repository does not return invalid model`() {
        val searchDates = getPastStartEndDateInMillis()
        runBlocking {
            val searchModel = DataDefaults.defaultData<SearchModel>().copy(
                startDate = searchDates.first,
                endDate = searchDates.second
            )
            val bookingModel = DataDefaults.defaultData<BookingModel>().copy(
                search = searchModel,
                staging = searchModel
            )
            val puwyloModel = bookingModel.toPUWYLOModel(currentDate, customerId)

            every { authManager.customerIdFlow } returns flowOf(customerId)
            coEvery {
                pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                        bookingModel
                )
            } returns puwyloModel

            puwyloModel?.let { pickUpWhereYouLeftOffModel ->
                coEvery {
                    pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                            bookingModel
                    )
                } returns pickUpWhereYouLeftOffModel

                coEvery {
                    pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow()
                } returns flowOf(pickUpWhereYouLeftOffModel)

                val result = mutableListOf<PickUpWhereYouLeftOffModel?>()

                pickUpWhereYouLeftOffRepository.storePUWYLORecord(bookingModel)
                pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow().collect {
                    result.add(it)
                }

                coVerify {
                    pickUpWhereYouLeftOffRepository.storePUWYLORecord(
                            bookingModel
                    )
                    pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow()
                }

                result.isEmpty() isEqualTo true
            }
        }
    }

    private fun getPastStartEndDateInMillis(): Pair<Long, Long> {
        val startDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            add(Calendar.DAY_OF_YEAR, -20)
        }
        val endDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            add(Calendar.DAY_OF_YEAR, -19)
        }
        return Pair(startDate.timeInMillis, endDate.timeInMillis)
    }

}
