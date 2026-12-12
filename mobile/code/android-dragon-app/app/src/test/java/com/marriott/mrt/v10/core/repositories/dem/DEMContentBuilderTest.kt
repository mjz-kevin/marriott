package com.marriott.mrt.v10.core.repositories.dem

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.networking.dem.DEMRequestHelper
import com.marriott.mrt.v10.core.networking.dem.response.LineUpItems
import com.marriott.mrt.v10.core.networking.dem.response.SourceContent
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Date
import java.util.Locale

class DEMContentBuilderTest : MarriottBaseBuilderTest<DEMContentBuilder>() {

    private val demRequestHelper: DEMRequestHelper = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val targetMbox = listOf(
            TargetMbox.Home.TARGET_KEY_HOME_HERO,
            TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD,
            TargetMbox.Home.TARGET_KEY_HOME_DESTINATION
    ).sortedBy {
        it.position
    }
    private val sourceName = DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE
    private val offerExpirationDate = Date()

    private val demParamList = fun() = targetMbox.map {
        DEMParameter.Builder().setMbox(it).build()
    }

    override fun builderProvider(): DEMContentBuilder = DEMContentBuilder(
            demRequestHelper = demRequestHelper,
            dateResolver = dateResolver
    )

    @Before
    fun setupTest() {
        mockkObject(LocaleManager)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US
        every {
            dateResolver.getDateFormatter(
                    R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP
            )
        } returns mockk(relaxed = true)
        every {
            dateResolver.getDateFormatter(R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP)
                    .parse(any<String>())
        } returns offerExpirationDate
    }

    @Test
    fun `Test build when Target call is success and lineupItems available`() {
        setupBuilder()
        val imageUrl = "https://cache.marriott.com"
        val destinationUrl = "https://www.marriott.com"
        val sourceContent = DataDefaults.defaultDataList<SourceContent>(3) { _, obj ->
            obj.copy(
                    metaTags = "",
                    offerTag = "",
                    offerExpirationDate = "2023-11-29T23:59:00-05:00",
                    imageURL = imageUrl,
                    destinationURL = destinationUrl
            )
        }
        val source = listOf(sourceName)
        val lineUpItems = DataDefaults.defaultDataList<LineUpItems>(1) { _, obj ->
            obj.copy(sourceContent = sourceContent, source = source)
        }
        val targetResponse = DataDefaults.defaultDataList<TargetResponse>(3) { _, obj ->
            obj.copy(lineUpItems = lineUpItems)
        }
        val demList = demParamList()
        val map = mapOf(
                demList[0] to targetResponse[0],
                demList[1] to targetResponse[1],
                demList[2] to targetResponse[2]
        )
        val expectedData = DataDefaults.defaultDataList<DEMModel>(3) { pos, model ->
            val targetKey = targetMbox[pos].mbox
            model.copy(
                    adobeTargetKey = targetKey,
                    sourceSystem = sourceName,
                    position = targetMbox[pos].position,
                    demContentList = DataDefaults.defaultDataList<DEMContent>(3) { _, obj ->
                        obj.copy(
                                adobeTargetKey = targetKey,
                                offerTag = "",
                                metaTag = "",
                                expirationDate = offerExpirationDate.time,
                                imageUrl = imageUrl,
                                destinationUrl = destinationUrl,
                                bullets = emptyList()
                        )
                    }.toMutableList()
            )

        }
        coEvery { demRequestHelper.callTarget(demList) } returns Either.Success(map)
        runTest {
            val result = builder.build(demList)
            result.verifySuccess {
                this isEqualTo expectedData
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `Test build when Target call is success and lineupItems not available`() {
        setupBuilder()
        val error = "Something went wrong"
        val targetResponse = DataDefaults.defaultDataList<TargetResponse>(3) { _, obj ->
            obj
        }
        val demList = demParamList()
        val map = mapOf(
                demList[0] to targetResponse[0],
                demList[1] to targetResponse[1],
                demList[2] to targetResponse[2]
        )
        coEvery { demRequestHelper.callTarget(demList) } returns Either.Success(map)
        runTest {
            val result = builder.build(demList)
            result.verifyError(message = error)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `Test build when Target Call is Failed`() {
        setupBuilder()
        val error = "Something went wrong"
        val demList = demParamList()
        coEvery { demRequestHelper.callTarget(demList) } returns Either.Failure(
                reason = Exception(error)
        )
        runTest {
            val result = builder.build(demList)
            result.verifyError(message = error)
        }
    }

    @After
    fun release() {
        unmockkObject(LocaleManager)
    }

}
