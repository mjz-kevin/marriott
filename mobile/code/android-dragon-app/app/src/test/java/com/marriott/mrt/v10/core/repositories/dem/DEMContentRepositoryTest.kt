package com.marriott.mrt.v10.core.repositories.dem

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.daos.dem.DEMContentDao
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandBuilder
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Date
import java.util.Locale

class DEMContentRepositoryTest : MarriottBaseTest() {

    private val demContentDao: DEMContentDao = mockk(relaxed = true)
    private val builder: DEMContentBuilder = mockk(relaxed = true)
    private val coBrandBuilder: CoBrandBuilder = mockk(relaxed = true)
    private val modelStateManager: MRTModelStateManager = mockk(relaxed = true)

    private val targetMbox = listOf(
            TargetMbox.Home.TARGET_KEY_HOME_HERO,
            TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD,
            TargetMbox.Home.TARGET_KEY_HOME_DESTINATION
    ).sortedBy {
        it.position
    }
    private val offerExpirationDate = Date()
    private val demParamList = fun() = targetMbox.map {
        DEMParameter.Builder().setMbox(it).build()
    }

    private fun setupRepository() = DEMContentRepository(
            demContentDao = demContentDao,
            builder = builder,
            coBrandBuilder = coBrandBuilder,
            modelStateManager = modelStateManager
    )

    @Before
    fun setupContext() {
        mockkObject(LocaleManager)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US
    }

    @Test
    fun `Test fetchDynamicContent with one param from target`() {
        val demParamList = demParamList()
        val sourceName = DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE
        val targetData = createMockDataForTargetSource(demParamList, sourceName)
        val expectedData = createExpectedDataWhenSourceIsTarget(demParamList, sourceName)
        val mrtModelState: MRTModelState<List<DEMModel>> = mockk(relaxed = true)
        every { mrtModelState.observe(any(), any()) } returns flowOf(LoadingState.Success(targetData))
        every {
            modelStateManager.mrtModelStateList(
                    sort = any<(List<DEMModel>) -> List<DEMModel>>(),
                    model = any<() -> Flow<List<DEMModel>>>(),
                    modelBuilder = any(),
                    persist = any(),
                    cacheKey = any<String>()
            )
        } returns mrtModelState
        val repository = setupRepository()
        runTest {
            val result = repository.fetchDynamicContent(targetKey = demParamList[0]).first()
            result.verifySuccess {
                it isEqualTo expectedData
            }
        }
    }

    @Test
    fun `Test fetchDynamicContent from Cobrand`() {
        val demParamList = demParamList()
        val sourceName = DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_COBRAND
        val targetData = createTargetDataForExternalPartners(demParamList, sourceName)
        val cobrandData = createCobrandData(demParamList, sourceName)
        val expectedData = createExpectedDataForCobrand(demParamList, sourceName)
        val mrtModelState: MRTModelState<List<DEMModel>> = mockk(relaxed = true)
        every { mrtModelState.observe(any(), any()) } returns flowOf(LoadingState.Success(targetData))
        coEvery {
            coBrandBuilder.buildCoBrandDEM(
                    target = any<TargetMbox.Cobrand>(),
                    sourceTarget = any<String>(),
                    sourceIdentifier = any<String>(),
                    sourceParameters = any<Map<String?, Any?>>(),
                    loadFromUXL = false,
                    memberCountry = any<String>()
            )
        } returns Either.Success(cobrandData)
        every {
            modelStateManager.mrtModelStateList(
                    sort = any<(List<DEMModel>) -> List<DEMModel>>(),
                    model = any<() -> Flow<List<DEMModel>>>(),
                    modelBuilder = any(),
                    persist = any(),
                    cacheKey = any<String>()
            )
        } returns mrtModelState
        val repository = setupRepository()
        runTest {
            val result = repository.fetchDynamicContent(targetKey = demParamList[0]).first()
            result.verifySuccess {
                it isEqualTo expectedData
            }
        }
    }

    @Test
    fun `Test DEMModel Sorting`() {
        val demList = listOf(
                DataDefaults.defaultData<DEMModel>().copy(
                        position = 4,
                        demContentList = DataDefaults.defaultDataList<DEMContent>(3) { pos, model ->
                            model.copy(expirationDate = offerExpirationDate.time - pos)
                        }.toMutableList()
                ),
                DataDefaults.defaultData<DEMModel>().copy(position = 2),
                DataDefaults.defaultData<DEMModel>().copy(position = 6),
                DataDefaults.defaultData<DEMModel>().copy(position = 1),
                DataDefaults.defaultData<DEMModel>().copy(position = 3),
        )

        val expectedData = listOf(
                DataDefaults.defaultData<DEMModel>().copy(position = 4),
                DataDefaults.defaultData<DEMModel>().copy(position = 2),
                DataDefaults.defaultData<DEMModel>().copy(position = 6),
                DataDefaults.defaultData<DEMModel>().copy(position = 1),
                DataDefaults.defaultData<DEMModel>().copy(position = 3)
        ).sortedBy { it.position }

        val repository = setupRepository()
        val result = repository.demSort(demList)
        result isEqualTo expectedData
    }

    @Test
    fun `Test sign out`() {
        val repository = setupRepository()
        coEvery { demContentDao.clear() } returns Unit
        runTest {
            repository.clearData()
            coVerify(atLeast = 1) {
                demContentDao.clear()
            }
        }

    }

    @After
    fun clearContext() {
        unmockkObject(LocaleManager)
    }

    private fun createExpectedDataWhenSourceIsTarget(demParamList: List<DEMParameter>, sourceName: String) =
            DataDefaults.defaultDataList<DEMModel>(1) { pos, model ->
                val targetKey = demParamList[pos].targetName
                model.copy(
                        adobeTargetKey = targetKey,
                        sourceSystem = sourceName,
                        position = demParamList[pos].position,
                        demContentList = DataDefaults.defaultDataList<DEMContent>(4) { _, obj ->
                            obj.copy(
                                    adobeTargetKey = targetKey,
                                    offerTag = "",
                                    metaTag = "",
                                    expirationDate = offerExpirationDate.time
                            )
                        }.toMutableList()
                )
            }

    private fun createMockDataForTargetSource(demParamList: List<DEMParameter>, sourceName: String) =
            DataDefaults.defaultDataList<DEMModel>(2) { index, model ->
                val targetKey = demParamList[0].targetName
                model.copy(
                        adobeTargetKey = targetKey,
                        sourceSystem = sourceName,
                        position = demParamList[0].position,
                        demContentList = DataDefaults.defaultDataList<DEMContent>(2) { _, obj ->
                            obj.copy(
                                    adobeTargetKey = targetKey,
                                    offerTag = "",
                                    metaTag = "",
                                    expirationDate = offerExpirationDate.time
                            )
                        }.toMutableList()
                )
            }

    private fun createExpectedDataForCobrand(demParamList: List<DEMParameter>, sourceName: String) =
            DataDefaults.defaultDataList<DEMModel>(1) { pos, model ->
                val targetKey = demParamList[pos].targetName
                model.copy(
                        adobeTargetKey = targetKey,
                        sourceSystem = sourceName,
                        position = demParamList[pos].position,
                        isCobrandModel = true,
                        demContentList = DataDefaults.defaultDataList<DEMContent>(3) { _, obj ->
                            obj.copy(
                                    adobeTargetKey = targetKey,
                                    offerTag = "",
                                    metaTag = "",
                                    expirationDate = offerExpirationDate.time,
                                    isPrequalOffer = true
                            )
                        }.toMutableList()
                )

            }

    private fun createCobrandData(demParamList: List<DEMParameter>, sourceName: String) =
            DataDefaults.defaultData<DEMModel>().copy(
                    adobeTargetKey = demParamList[0].targetName,
                    sourceSystem = sourceName,
                    position = demParamList[0].position,
                    isCobrandModel = true,
                    demContentList = DataDefaults.defaultDataList<DEMContent>(3) { _, obj ->
                        obj.copy(
                                adobeTargetKey = demParamList[0].targetName,
                                offerTag = "",
                                metaTag = "",
                                expirationDate = offerExpirationDate.time,
                                isPrequalOffer = true
                        )
                    }.toMutableList()
            )

    private fun createTargetDataForExternalPartners(demParamList: List<DEMParameter>, sourceName: String) =
            DataDefaults.defaultDataList<DEMModel>(1) { index, model ->
                val targetKey = demParamList[index].targetName
                model.copy(
                        adobeTargetKey = targetKey,
                        sourceSystem = sourceName,
                        position = demParamList[index].position,
                        demContentList = mutableListOf()
                )
            }

}
