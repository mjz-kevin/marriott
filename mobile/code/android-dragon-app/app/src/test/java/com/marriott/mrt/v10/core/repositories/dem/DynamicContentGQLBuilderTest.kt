package com.marriott.mrt.v10.core.repositories.dem

import android.content.Context
import com.adobe.marketing.mobile.AdobeCallback
import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.edge.identity.Identity
import com.adobe.marketing.mobile.edge.identity.IdentityItem
import com.adobe.marketing.mobile.edge.identity.IdentityMap
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDynamicMboxContentV2Query
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.DcaDacImage
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextChannelInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentParametersInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentV2Input
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmDeviceTypeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmEnvironmentOperatingSystemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmIdentityAuthenticatedStateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmImplementationDetailsEnvironmentTypeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmScreenOrientationInput
import com.marriott.mrt.core.extensions.getDeviceHeight
import com.marriott.mrt.core.extensions.getDeviceWidth
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.networking.graphql_services.services.DCAGQLService
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.COLOR_DEPTH
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.IDENTITY_AUTH_NAMESPACE_CODE
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.IDENTITY_ECID_CODE
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.LOYALTY_BAR_META_KEY_NAME
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.PREQUAL_META_KEY_NAME
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder.Companion.STATE_ADOBE_CLUSTER_CODE_NAME
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Locale

class DynamicContentGQLBuilderTest : MarriottBaseBuilderTest<DynamicContentGQLBuilder>() {
    private val dcaService: DCAGQLService = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)

    private val responseMbox = defaultData<AndroidDynamicMboxContentV2Query.Mbox>().copy(
            mboxName = TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD.mbox,
            logo = defaultData<AndroidDynamicMboxContentV2Query.Logo>().copy(
                    dcaDacImage = defaultData<DcaDacImage>().copy(
                            imageSrc = MBOX_LOGO_DAC_IMAGE_SRC
                    )
            ),
            callToActionText1 = MBOX_CALL_TO_ACTION_TEXT,
            destinationUrl1 = MBOX_DESTINATION_URL,
            headerShort = MBOX_HEADER_SHORT,
            descriptionShort = MBOX_DESCRIPTION_SHORT,
            legalShort = MBOX_LEGAL_SHORT,
            mathLabel1 = MBOX_MATH_LABEL_1,
            mathLabel2 = MBOX_MATH_LABEL_2,
            mathLabel3 = MBOX_MATH_LABEL_3,
            mathValue = MBOX_MATH_VALUE,
            mathType = MBOX_MATH_TYPE,
            metaTags = MBOX_META_TAGS,
            analyticsName = MBOX_ANALYTICS_NAME,
            attributes = AndroidDynamicMboxContentV2Query.Attributes(
                    trackingContentPosition = MBOX_TRACKING_CONTENT_POSITION
            ),
            metadata = MBOX_META_DATA
    )

    private val mboxResponse =
            AndroidDynamicMboxContentV2Query.DynamicContentByMboxes(listOf(responseMbox))

    private val demParamBuilder = DEMParameter.Builder().apply {
        setMbox(TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD)
        addTargetProperty(DEMParameter.Companion.Cobrand.KEY_RPC_CODE, "rpcCode")
        addTargetProperty(DEMParameter.Companion.Cobrand.KEY_OFFER_CODE, "offerCode")
        adobeSourceParameters(mapOf(DEMParameter.Companion.SourceParameters.KEY_CELL to CELL_CODE))
    }

    companion object {
        // mock Mbox response data
        private const val MBOX_LOGO_DAC_IMAGE_SRC = "SomeImageSrc"
        private const val MBOX_CALL_TO_ACTION_TEXT = "SomeCallToActionText"
        private const val MBOX_DESTINATION_URL = "SomeDestinationUrl"
        private const val MBOX_HEADER_SHORT = "SomeHeaderShort"
        private const val MBOX_DESCRIPTION_SHORT = "SomeDescriptionShort"
        private const val MBOX_LEGAL_SHORT = "SomeLegalShort"
        private const val MBOX_MATH_LABEL_1 = "SomeMathLabel1"
        private const val MBOX_MATH_LABEL_2 = "SomeMathLabel2"
        private const val MBOX_MATH_LABEL_3 = "SomeMathLabel3"
        private const val MBOX_MATH_VALUE = "1,000"
        private const val MBOX_MATH_VALUE_INT = 1000
        private const val MBOX_MATH_TYPE = "SomeMathType"
        private const val MBOX_META_TAGS = "SomeMetaTag"
        private const val MBOX_ANALYTICS_NAME = "SomeAnalyticsName"
        private const val MBOX_TRACKING_CONTENT_POSITION = "SomeTrackingContentPosition"
        private const val MBOX_IS_PREQUAL_OFFER = true
        private const val MBOX_IS_LOYALTY_OFFER = true
        private val MBOX_META_DATA = mapOf(
                PREQUAL_META_KEY_NAME to MBOX_IS_PREQUAL_OFFER,
                LOYALTY_BAR_META_KEY_NAME to MBOX_IS_LOYALTY_OFFER
        )

        // mock system/sdk data
        private const val DEVICE_HEIGHT = 2400
        private const val DEVICE_WIDTH = 1080
        private const val APP_NAME = "Marriott"
        private const val MANUFACTURER = "Google"
        private const val MODEL = "Pixel 8"
        private const val APPLICATION_ID = "ApplicationId"
        private const val VERSION_NAME = "10.50.0"
        private const val TIME_OFFSET_IN_MINS = 60
        private const val CUSTOMER_ID = "SomeCustomerId"
        private const val CUSTOMER_ID_SIGNED_OUT = ""
        private const val IDENTITY_ITEM_ID = "SomeIdentityItemId"
        private const val EDGE_LOCATION_HINT = "SomeEdgeLocationHint"
        private const val CELL_CODE = "SomeCellCode"
    }

    override fun builderProvider() = DynamicContentGQLBuilder(
            dcaService = dcaService,
            debugRepository = debugRepository,
            authManager = authManager,
            context = context
    )

    override fun setup() {
        super.setup()
        // LocaleManager
        mockkObject(LocaleManager)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US

        // DebugRepository
        every { debugRepository.isDebugMenuEnabled } returns MutableStateFlow(false)

        // Context
        every { context.getDeviceHeight() } returns DEVICE_HEIGHT
        every { context.getDeviceWidth() } returns DEVICE_WIDTH
        every { context.getString(R.string.app_name) } returns APP_NAME

        // DeviceUtils
        mockkObject(DeviceUtils.BuildInfo)
        every { DeviceUtils.BuildInfo.manufacturer() } returns MANUFACTURER
        every { DeviceUtils.BuildInfo.model() } returns MODEL
        mockkObject(DeviceUtils.BonvoyBuildConfig)
        every { DeviceUtils.BonvoyBuildConfig.applicationId() } returns APPLICATION_ID
        every { DeviceUtils.BonvoyBuildConfig.versionName() } returns VERSION_NAME

        // DateUtils
        mockkObject(DateUtils)
        every { DateUtils.calculateTimeOffsetInMinutes() } returns TIME_OFFSET_IN_MINS

        // AuthManager
        every { authManager.isUserSignedIn() } returns true
        every { authManager.customerIdOrEmpty } returns CUSTOMER_ID

        // Adobe Identity
        val identityMap: IdentityMap = IdentityMap().apply {
            addItem(IdentityItem(IDENTITY_ITEM_ID), IDENTITY_ECID_CODE)
        }
        mockkStatic(Identity::class)
        every { Identity.getIdentities(any()) } answers {
            (firstArg() as AdobeCallback<IdentityMap>).call(identityMap)
        }

        // Adobe Edge
        mockkStatic(Edge::class)
        every { Edge.getLocationHint(any()) } answers {
            (firstArg() as AdobeCallbackWithError<String>).call(EDGE_LOCATION_HINT)
        }
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given an attempt to load DCA content when there are no DEM parameters then an empty map response is received`() {
        runTest {
            setupBuilder()
            val result = builder.loadContentFromUXLv2(emptyList())
            result.size isEqualTo 0
        }
    }

    @Test
    fun `given an attempt to load DCA content when the DCA call fails then an empty map response is received`() {
        coEvery { dcaService.fetchDCAv2Content(any()) } returns EitherUtils.buildGQLFailureError()

        runTest {
            setupBuilder()
            val result = builder.loadContentFromUXLv2(listOf(demParamBuilder.build()))
            result.size isEqualTo 0
        }
    }

    @Test
    fun `given an attempt to load DCA content when the user is signed in then a successful response is received`() {
        val demParam = demParamBuilder.build()
        coEvery { dcaService.fetchDCAv2Content(any()) } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )

        runTest {
            setupBuilder()
            val results = builder.loadContentFromUXLv2(listOf(demParamBuilder.build()))
            results.size isEqualTo 1
            results[demParam].let { result ->
                val lineupItem = result?.lineUpItems?.firstOrNull()
                lineupItem?.source?.firstOrNull() isEqualTo DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE
                lineupItem?.sourceContent?.firstOrNull().let { sourceContent ->
                    sourceContent?.imageURL isEqualTo MBOX_LOGO_DAC_IMAGE_SRC
                    sourceContent?.callToActionText isEqualTo MBOX_CALL_TO_ACTION_TEXT
                    sourceContent?.destinationURL isEqualTo MBOX_DESTINATION_URL
                    sourceContent?.headlineText isEqualTo MBOX_HEADER_SHORT
                    sourceContent?.bodyText isEqualTo MBOX_DESCRIPTION_SHORT
                    sourceContent?.termsAndConditionsText isEqualTo MBOX_LEGAL_SHORT
                    sourceContent?.mathDescriptionText isEqualTo MBOX_MATH_LABEL_2
                    sourceContent?.mathTotalDescriptionText isEqualTo MBOX_MATH_LABEL_3
                    sourceContent?.creditAmount isEqualTo MBOX_MATH_VALUE_INT
                    sourceContent?.mathType isEqualTo MBOX_MATH_TYPE
                    sourceContent?.balanceDescriptionText isEqualTo MBOX_MATH_LABEL_1
                    sourceContent?.metaTags isEqualTo MBOX_META_TAGS
                    sourceContent?.analyticsName isEqualTo MBOX_ANALYTICS_NAME
                    sourceContent?.trackingContentPosition isEqualTo MBOX_TRACKING_CONTENT_POSITION
                    sourceContent?.isPrequalOffer isEqualTo MBOX_IS_PREQUAL_OFFER
                    sourceContent?.isLoyaltyOffer isEqualTo MBOX_IS_LOYALTY_OFFER
                    sourceContent?.uxlContent isEqualTo responseMbox
                }
            }
        }
    }

    @Suppress("LongMethod")
    @Test
    fun `given an attempt to load DCA content when the user is signed in then a correct request is made`() {
        val demParam = demParamBuilder.build()
        val contentInput = slot<DCADynamicContentV2Input>()
        coEvery {
            dcaService.fetchDCAv2Content(capture(contentInput))
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )

        runTest {
            setupBuilder()
            builder.loadContentFromUXLv2(listOf(demParam))

            // test all request data
            val requestData: DCADynamicContentV2Input = contentInput.captured
            requestData.localeOfContent isEqualTo Locale.US.toString()

            // mbox data
            requestData.mboxes.firstOrNull().let { mbox ->
                mbox?.name isEqualTo demParam.targetName
                mbox?.attributes?.getOrNull()?.find {
                    it.name == DEMParameter.Companion.Application.KEY_TRACKING_CONTENT_POSITION
                }?.value isEqualTo "HomeSmallCard"
                mbox?.attributes?.getOrNull()?.find {
                    it.name == DEMParameter.Companion.Application.KEY_TRACKING_DISPLAY_CODE
                }?.value isEqualTo CELL_CODE
            }

            // parameter data
            demParam.adobeParams.forEach { adobeParam ->
                val requestAdobeParam: DCADynamicContentParametersInput? =
                        requestData.parameters.firstOrNull { it.name == adobeParam.key }
                requestAdobeParam?.value isEqualTo adobeParam.value
            }

            // context data
            requestData.context.channel isEqualTo DCADynamicContentContextChannelInput.MOBILE
            requestData.context.xdm.getOrNull()?.application?.getOrNull().let { application ->
                application?.id?.getOrNull() isEqualTo APPLICATION_ID
                application?.name?.getOrNull() isEqualTo APP_NAME
                application?.version?.getOrNull() isEqualTo VERSION_NAME
            }
            requestData.context.xdm.getOrNull()?.device?.getOrNull().let { device ->
                device?.colorDepth?.getOrNull() isEqualTo COLOR_DEPTH
                device?.screenOrientation?.getOrNull() isEqualTo DCADynamicContentXdmScreenOrientationInput.PORTRAIT
                device?.screenHeight?.getOrNull() isEqualTo DEVICE_HEIGHT
                device?.screenWidth?.getOrNull() isEqualTo DEVICE_WIDTH
                device?.manufacturer?.getOrNull() isEqualTo MANUFACTURER
                device?.model?.getOrNull() isEqualTo "$MANUFACTURER $MODEL"
                device?.type?.getOrNull() isEqualTo DCADynamicContentXdmDeviceTypeInput.MOBILE
            }
            requestData.context.xdm.getOrNull()?.environment?.getOrNull().let { environment ->
                environment?.operatingSystem?.getOrNull() isEqualTo DCADynamicContentXdmEnvironmentOperatingSystemInput.ANDROID
                environment?.colorDepth?.getOrNull() isEqualTo COLOR_DEPTH
            }
            requestData.context.xdm.getOrNull()?.implementationDetails?.getOrNull()
                    .let { implementationDetails ->
                        implementationDetails?.environment?.getOrNull() isEqualTo DCADynamicContentXdmImplementationDetailsEnvironmentTypeInput.APP
                        implementationDetails?.name?.getOrNull() isEqualTo APP_NAME
                        implementationDetails?.version?.getOrNull() isEqualTo VERSION_NAME
                    }
            requestData.context.xdm.getOrNull()?.placeContext?.getOrNull().let { placeContext ->
                placeContext?.localTimezoneOffset?.getOrNull() isEqualTo TIME_OFFSET_IN_MINS
            }
            requestData.context.xdm.getOrNull()?.identities?.getOrNull().let { identities ->
                identities?.firstOrNull { it?.namespace?.code == IDENTITY_AUTH_NAMESPACE_CODE }
                        .let { authStateIdentity ->
                            authStateIdentity?.authenticatedState?.getOrNull() isEqualTo DCADynamicContentXdmIdentityAuthenticatedStateInput.AUTHENTICATED
                            authStateIdentity?.primary?.getOrNull() isEqualTo true
                            authStateIdentity?.id isEqualTo CUSTOMER_ID
                        }
            }
            requestData.context.xdm.getOrNull()?.identities?.getOrNull().let { identities ->
                identities?.firstOrNull { it?.namespace?.code == IDENTITY_ECID_CODE }
                        .let { authStateIdentity ->
                            authStateIdentity?.authenticatedState?.getOrNull() isEqualTo DCADynamicContentXdmIdentityAuthenticatedStateInput.AUTHENTICATED
                            authStateIdentity?.primary?.getOrNull() isEqualTo false
                            authStateIdentity?.id isEqualTo IDENTITY_ITEM_ID
                        }
            }
            requestData.context.state.getOrNull()?.entries?.getOrNull()?.firstOrNull()
                    .let { state ->
                        state?.name isEqualTo STATE_ADOBE_CLUSTER_CODE_NAME
                        state?.value isEqualTo EDGE_LOCATION_HINT
                    }
        }
    }

    @Test
    fun `given an attempt to load DCA content when the user is signed out then a correct request is made`() {
        val demParam = demParamBuilder.build()
        val contentInput = slot<DCADynamicContentV2Input>()
        coEvery {
            dcaService.fetchDCAv2Content(capture(contentInput))
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )
        every { authManager.isUserSignedIn() } returns false
        every { authManager.customerIdOrEmpty } returns CUSTOMER_ID_SIGNED_OUT

        runTest {
            setupBuilder()
            builder.loadContentFromUXLv2(listOf(demParam))

            // test request data that changes based on authentication state
            val requestData: DCADynamicContentV2Input = contentInput.captured
            requestData.context.xdm.getOrNull()?.identities?.getOrNull().let { identities ->
                identities?.firstOrNull { it?.namespace?.code == IDENTITY_AUTH_NAMESPACE_CODE }
                        .let { authStateIdentity ->
                            authStateIdentity?.authenticatedState?.getOrNull() isEqualTo DCADynamicContentXdmIdentityAuthenticatedStateInput.LOGGED_OUT
                            authStateIdentity?.primary?.getOrNull() isEqualTo true
                            authStateIdentity?.id isEqualTo CUSTOMER_ID_SIGNED_OUT
                        }
            }
            requestData.context.xdm.getOrNull()?.identities?.getOrNull().let { identities ->
                identities?.firstOrNull { it?.namespace?.code == IDENTITY_ECID_CODE }
                        .let { authStateIdentity ->
                            authStateIdentity?.authenticatedState?.getOrNull() isEqualTo DCADynamicContentXdmIdentityAuthenticatedStateInput.LOGGED_OUT
                            authStateIdentity?.primary?.getOrNull() isEqualTo true
                            authStateIdentity?.id isEqualTo IDENTITY_ITEM_ID
                        }
            }
        }
    }

    @Test
    fun `given an attempt to load DCA content when the adobe ecid is not found then a correct request is made`() {
        val demParam = demParamBuilder.build()
        val contentInput = slot<DCADynamicContentV2Input>()
        coEvery {
            dcaService.fetchDCAv2Content(capture(contentInput))
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )
        every { Identity.getIdentities(any()) } answers {
            (firstArg() as AdobeCallback<IdentityMap>).call(IdentityMap())
        }

        runTest {
            setupBuilder()
            builder.loadContentFromUXLv2(listOf(demParam))

            // test request data that changes base on missing ECID Identity.getIdentities SDK call
            val requestData: DCADynamicContentV2Input = contentInput.captured
            requestData.context.xdm.getOrNull()?.identities?.getOrNull().let { identities ->
                identities?.firstOrNull { it?.namespace?.code == IDENTITY_ECID_CODE } isEqualTo null
            }
        }
    }

    @Test
    fun `given an attempt to load DCA content when the adobe location hint is not found then a correct request is made`() {
        val demParam = demParamBuilder.build()
        val contentInput = slot<DCADynamicContentV2Input>()
        coEvery {
            dcaService.fetchDCAv2Content(capture(contentInput))
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )
        every { Edge.getLocationHint(any()) } answers {
            (firstArg() as AdobeCallbackWithError<String>).fail(null)
        }

        runTest {
            setupBuilder()
            builder.loadContentFromUXLv2(listOf(demParam))

            // test request data that changes based on failed Edge.getLocationHint SDK call
            val requestData: DCADynamicContentV2Input = contentInput.captured
            requestData.context.state.getOrNull()?.entries?.getOrNull()?.size isEqualTo 0
        }
    }

    @Test
    fun `given an attempt to load DCA content when the debug repository has adobe parameter overrides then a correct request is made`() {
        val overrideValue = "OverrideValue"
        val demParam = demParamBuilder.build()
        val contentInput = slot<DCADynamicContentV2Input>()
        coEvery {
            dcaService.fetchDCAv2Content(capture(contentInput))
        } returns EitherUtils.buildGQLSuccessEither(
                AndroidDynamicMboxContentV2Query.Data(mboxResponse)
        )
        every { debugRepository.isDebugMenuEnabled } returns MutableStateFlow(true)
        every { debugRepository.getDEMParameterPreference(any()) } returns overrideValue

        runTest {
            setupBuilder()
            builder.loadContentFromUXLv2(listOf(demParam))

            // test request data that changes based on debug adobe parameter overrides
            val requestData: DCADynamicContentV2Input = contentInput.captured
            demParam.adobeParams.forEach { adobeParam ->
                val requestAdobeParam: DCADynamicContentParametersInput? =
                        requestData.parameters.firstOrNull { it.name == adobeParam.key }
                requestAdobeParam?.value isEqualTo overrideValue
            }
        }
    }
}
