package com.marriott.mrt.v10.core.repositories.dem

import android.content.Context
import com.adobe.marketing.mobile.target.TargetRequest
import com.google.gson.Gson
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.networking.dem.AdobeTargetEdgeBridge
import com.marriott.mrt.v10.core.networking.dem.DEMRequestHelper
import com.marriott.mrt.v10.core.networking.dem.response.LineUpItems
import com.marriott.mrt.v10.core.networking.dem.response.SourceContent
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.ResourceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DEMRequestHelperTest : MarriottBaseTest() {

    private val debugRepository: DebugRepository = mockk<DebugRepository>(relaxed = true)
    private val dynamicContentGQLBuilder: DynamicContentGQLBuilder = mockk(relaxed = true)
    private val edgeBridge: AdobeTargetEdgeBridge = mockk<AdobeTargetEdgeBridge>(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository =
            mockk<FeatureFlagRepository>(relaxed = true)
    private val context = mockk<Context>(relaxed = true)

    //Response data
    private val homeHeroTileResponseData = """{"lineupItems":[{"source":["InlineMarketingContent"],
        |"sourceContent":[{"analyticsName":"cuscoPeruDefaultHero0424","analyticsCategory":"booking",
        |"metaTags":"global","layoutHint":"hero_Image","imageURL":"marriott:///mobile/image/named/default_home_hero_10",
        |"imageFocalPointX":1928,"imageFocalPointY":1493,"imageWidth":4000,"imageHeight":2666,
        |"callToActionText2":"Cusco, Peru","callToActionImageName2":"Room Location",
        |"destinationURL2":"marriottcn://mobile?fid=SR&ct=Cusco&cn=Peru"}]}]}
""".trimMargin()
    private val homeFnbTileResponseData = """{"lineupItems":[{"source":["InlineMarketingContent"],
        |"sourceContent":[{"imageURL":"marriott:///mobile/image/named/default_home_booking_offers_10",
        |"headlineText":"Book Direct with Our Best Rate Guarantee",
        |"destinationURL":"marriottcn://mobile?fid=SR",
        |"analyticsName":"HomeBookingOffersDefault","metaTags":"NA"}]}]}
""".trimMargin()

    private val homeHeroTileSourceContentData = """ {"analyticsName":"cuscoPeruDefaultHero0424",
        |"analyticsCategory":"booking","metaTags":"global","layoutHint":"hero_Image",
        |"imageURL":"marriott:///mobile/image/named/default_home_hero_10","imageFocalPointX":1928,
        |"imageFocalPointY":1493,"imageWidth":4000,"imageHeight":2666,"callToActionText2":"Cusco, Peru",
        |"callToActionImageName2":"Room Location","destinationURL2":"marriott://mobile?fid=SR&ct=Cusco&cn=Peru"} 
""".trimMargin()

    private val homeFnbTileSourceContentData =
            """{"imageURL":"marriott:///mobile/image/named/default_home_booking_offers_10",
        |"headlineText":"Book Direct with Our Best Rate Guarantee","destinationURL":"marriott://mobile?fid=SR",
        |"analyticsName":"HomeBookingOffersDefault","metaTags":"NA"}
""".trimMargin()

    private val gson = Gson()

    //Response Objects
    private val localHomeHeroTileResponseObj =
            gson.fromJson(homeHeroTileResponseData, TargetResponse::class.java)
    private val localHomeFnbTileResponseObj =
            gson.fromJson(homeFnbTileResponseData, TargetResponse::class.java)
    private val localHomeHeroTileSourceContentObj =
            gson.fromJson(homeHeroTileSourceContentData, SourceContent::class.java)
    private val localHomeFnbTileSourceContentObj =
            gson.fromJson(homeFnbTileSourceContentData, SourceContent::class.java)

    //DEM Parameters
    private val demParameters by lazy {
        listOf(
                DEMParameter.Builder().setMbox(TargetMbox.Home.TARGET_KEY_HOME_HERO).build(),
                DEMParameter.Builder().setMbox(TargetMbox.Home.TARGET_KEY_HOME_FNB).build()
        )
    }

    //Expected Response
    private val expectedResponse by lazy {
        mapOf(
                demParameters[0] to localHomeHeroTileResponseObj,
                demParameters[1] to localHomeFnbTileResponseObj
        )
    }

    private val demRequestHelper = fun() = DEMRequestHelper(
            debugRepository = debugRepository,
            contentBuilder = dynamicContentGQLBuilder,
            context = context,
            adobeTargetEdgeBridge = edgeBridge,
            featureFlagRepository = featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkObject(ResourceUtils)
        mockkObject(LocaleManager.Companion)
        val localeManager = mockk<LocaleManager>(relaxed = true)
        every { LocaleManager.INSTANCE } returns localeManager
        every { localeManager.getApplicationLocale() } returns LocaleManager.US
        val demParameters = demParameters
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[0].defaultContentFileId, TargetResponse::class.java
            )
        } returns localHomeHeroTileResponseObj
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[1].defaultContentFileId, TargetResponse::class.java
            )
        } returns localHomeFnbTileResponseObj
    }

    @Test
    fun `test callTarget when Content is local`() {
        val demRequestHelper = demRequestHelper()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns true
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `test callTarget when Content is local and content is null`() {
        val demRequestHelper = demRequestHelper()
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[0].defaultContentFileId, TargetResponse::class.java
            )
        } returns null
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[1].defaultContentFileId, TargetResponse::class.java
            )
        } returns null
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns true
        val expectedResponse = mapOf(
                demParameters[0] to DataDefaults.defaultData<TargetResponse>(),
                demParameters[1] to DataDefaults.defaultData<TargetResponse>()
        )
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `test callTarget when Content is local and exception is thrown`() {
        val demRequestHelper = demRequestHelper()
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[0].defaultContentFileId, TargetResponse::class.java
            )
        } throws Exception()
        every {
            ResourceUtils.readJsonResourceFile(
                    any(), demParameters[1].defaultContentFileId, TargetResponse::class.java
            )
        } throws Exception()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns true
        val expectedResponse = mapOf(
                demParameters[0] to DataDefaults.defaultData<TargetResponse>(),
                demParameters[1] to DataDefaults.defaultData<TargetResponse>()
        )
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `Test callTarget when valid content from Target`() {
        val demRequestHelper = demRequestHelper()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TARGET_TO_EDGE
            )
        } returns false
        mockkObject(AdobeUtils)
        every { AdobeUtils.getTargetContent(any()) } answers {
            val list = firstArg() as List<TargetRequest>
            list.forEach {
                val data = if (it.mboxName == TargetMbox.Home.TARGET_KEY_HOME_HERO.mbox) {
                    homeHeroTileResponseData
                } else {
                    homeFnbTileResponseData
                }
                it.contentCallback?.call(data)

            }
        }
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `Test callTarget when valid content from Target through EdgeBridge`() {
        val demRequestHelper = demRequestHelper()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TARGET_TO_EDGE
            )
        } returns true
        coEvery {
            edgeBridge.getContentFromTarget(
                    demParameters = demParameters,
                    xdmData = any()
            )
        } returns mapOf(
                demParameters[0] to homeHeroTileResponseData,
                demParameters[1] to homeFnbTileResponseData
        )
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `Test callTarget when Content is empty from Target`() {
        val demRequestHelper = demRequestHelper()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        mockkObject(AdobeUtils)
        every { AdobeUtils.getTargetContent(any()) } answers {
            val list = firstArg() as List<TargetRequest>
            list.forEach {
                it.contentCallback?.call("")
            }
        }
        val expectedResponse = mapOf(
                demParameters[0] to localHomeHeroTileResponseObj,
                demParameters[1] to DataDefaults.defaultData<TargetResponse>()
        )
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `Test callTarget when Content is NULL from Target`() {
        val demRequestHelper = demRequestHelper()
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        mockkObject(AdobeUtils)
        every { AdobeUtils.getTargetContent(any()) } answers {
            val list = firstArg() as List<TargetRequest>
            list.forEach {
                it.contentCallback?.call(null)
            }
        }
        val expectedResponse = mapOf(
                demParameters[0] to localHomeHeroTileResponseObj,
                demParameters[1] to DataDefaults.defaultData<TargetResponse>()
        )
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `Test callTarget when SourceContent only is from Target`() {
        val demRequestHelper = demRequestHelper()
        val expectedResponse = mapOf(
                demParameters[0] to createTargetResponseFromSourceContent(
                        localHomeHeroTileSourceContentObj, "booking"
                ),
                demParameters[1] to createTargetResponseFromSourceContent(
                        localHomeFnbTileSourceContentObj, null
                )
        )
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        mockkObject(AdobeUtils)
        every { AdobeUtils.getTargetContent(any()) } answers
                {
                    val list = firstArg() as List<TargetRequest>
                    list.forEach {
                        val sourceContent = if (it.mboxName == demParameters[0].targetName) {
                            homeHeroTileSourceContentData
                        } else {
                            homeFnbTileSourceContentData
                        }
                        it.contentCallback?.call(sourceContent)
                    }
                }
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    @Test
    fun `verify content returns successfully when loading from uxl`() {
        val demRequestHelper = demRequestHelper()
        val demParameters = listOf(
                DEMParameter.Builder().setMbox(TargetMbox.Home.TARGET_KEY_HOME_HERO).loadFromUXL(true).build(),
        )
        val expectedResponse = mapOf(
                demParameters[0] to defaultData<TargetResponse>()
        )
        every { debugRepository.getLoadLocalTargetDefaultDataEnabled() } returns false
        every { debugRepository.isDebugMenuEnabled.value } returns false
        coEvery { dynamicContentGQLBuilder.loadContentFromUXLv2(demParameters) } returns expectedResponse
        runTest {
            val response = demRequestHelper.callTarget(demParameters)
            response.verifySuccess {
                this isEqualTo expectedResponse
            }
        }
    }

    private fun createTargetResponseFromSourceContent(
            sourceContent: SourceContent,
            analyticsCategory: String?
    ) =
            DataDefaults.defaultData<TargetResponse>().copy(
                    lineUpItems = DataDefaults.defaultDataList<LineUpItems>(1) { _, obj ->
                        obj.copy(
                                source = listOf(
                                        DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE
                                ),
                                sourceIdentifier = null,
                                sourceSubIdentifier = null,
                                layoutHint = null,
                                laneTitle = null,
                                sourceContent = listOf(sourceContent)
                        )
                    },
                    analyticsCategory = analyticsCategory,
            )

    override fun tearDown() {
        unmockkObject(ResourceUtils)
        unmockkObject(LocaleManager.Companion)
        super.tearDown()
    }

}
