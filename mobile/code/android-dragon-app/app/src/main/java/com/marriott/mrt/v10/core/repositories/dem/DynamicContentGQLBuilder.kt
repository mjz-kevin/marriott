package com.marriott.mrt.v10.core.repositories.dem

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.AdobeError
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.edge.identity.Identity
import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDynamicMboxContentV2Query
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextChannelInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextStateEntriesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextStateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentContextXdmInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentMboxAttributesInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentMboxV2Input
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentParametersInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentV2Input
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmApplicationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmDeviceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmDeviceTypeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmEnvironmentInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmEnvironmentOperatingSystemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmIdentityAuthenticatedStateInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmIdentityInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmIdentityNamespaceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmImplementationDetailsEnvironmentTypeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmImplementationDetailsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmPlaceContextInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentXdmScreenOrientationInput
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getDeviceHeight
import com.marriott.mrt.core.extensions.getDeviceWidth
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.networking.dem.response.LineUpItems
import com.marriott.mrt.v10.core.networking.dem.response.SourceContent
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.networking.graphql_services.services.DCAGQLService
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.StringConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Builder that supports fetching DCAv2/UXL DEM content.
 */
@Singleton
class DynamicContentGQLBuilder @Inject constructor(
        private val dcaService: DCAGQLService,
        private val debugRepository: DebugRepository,
        private val authManager: AuthManager,
        @ApplicationContext private val context: Context
) {
    companion object {
        const val ALT_CUST_ID = "alt_cust_id"
        const val COOKIE_ID = "cookie_id"
        const val MCD = "mcd"
        const val MATH_TYPE_CURRENCY = "Currency"
        const val MATH_TYPE_POINTS = "Points"
        const val MATH_TYPE_NIGHTS = "Nights"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val PREQUAL_META_KEY_NAME = "prequal"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val LOYALTY_BAR_META_KEY_NAME = "loyaltyBar"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val COLOR_DEPTH = 32

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val IDENTITY_AUTH_NAMESPACE_CODE = "altcustid"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val IDENTITY_ECID_CODE = "ECID"

        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val STATE_ADOBE_CLUSTER_CODE_NAME = "cluster"
    }

    /**
     * Loads content from UXL/DCAv2. This is guaranteed to always return with a map of content. In
     * the case of an error from UXL, the map will be empty.
     */
    suspend fun loadContentFromUXLv2(
            demParameters: List<DEMParameter>
    ): Map<DEMParameter, TargetResponse> {
        // if no parameters, bail out early.
        if (demParameters.isEmpty()) {
            return emptyMap()
        }

        val response = dcaService.fetchDCAv2Content(
                DCADynamicContentV2Input(
                        localeOfContent = LocaleManager.INSTANCE.getApplicationLocale().toString(),
                        mboxes = getDCAv2InputMBoxes(demParameters),
                        parameters = getDCAv2InputParameters(demParameters),
                        context = getDCAv2InputContext(),
                )
        )

        val map = mutableMapOf<DEMParameter, TargetResponse>()

        if (response is Either.Success) {
            val uxlMBoxes = response.value.response?.dynamicContentByMboxes?.mboxes ?: emptyList()

            demParameters.forEach { demParameter ->
                uxlMBoxes.firstOrNull { it.mboxName == demParameter.targetName }
                        ?.mapToSourceContent()
                        ?.let { demSourceContent ->
                            val lineupItems = LineUpItems(
                                    source = listOf(
                                            DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE
                                    ),
                                    sourceIdentifier = null,
                                    sourceSubIdentifier = null,
                                    sourceParameters = null,
                                    sourceContent = listOf(demSourceContent),
                                    layoutHint = null,
                                    laneTitle = null
                            )
                            map[demParameter] = TargetResponse(lineUpItems = listOf(lineupItems))
                        }
            }
        }

        return map
    }

    /**
     * Generate the list of MBoxes being requested as a list of [DCADynamicContentMboxV2Input]
     * objects based on the list of [DEMParameter]'s provided. This will also add the attributes
     * "trackingContentPosition" based on the MBox/target name as well as the "trackingDisplayCode"
     * based on the "cell" value provided in the Adobe Target lineup response's Adobe Parameters
     * list.
     */
    private fun getDCAv2InputMBoxes(
            demParameters: List<DEMParameter>
    ): List<DCADynamicContentMboxV2Input> =
            demParameters.map { demParameter ->
                val attributes = mutableListOf(
                        DCADynamicContentMboxAttributesInput(
                                name = DEMParameter.Companion.Application.KEY_TRACKING_CONTENT_POSITION,
                                value = demParameter.targetName.mapTargetNameToTrackingPosition()
                        ),
                        DCADynamicContentMboxAttributesInput(
                                name = DEMParameter.Companion.Application.KEY_TRACKING_DISPLAY_CODE,
                                value = demParameter.adobeSourceParameters.getOrDefault(
                                        DEMParameter.Companion.SourceParameters.KEY_CELL,
                                        ""
                                ).toString()
                        )
                )

                DCADynamicContentMboxV2Input(
                        name = demParameter.targetName,
                        attributes = attributes.toOptional()
                )
            }

    /**
     * Generate the list of [DCADynamicContentParametersInput] objects from the AdobeParams inside
     * this [DEMParameter]. This will also use the [DebugRepository] to apply any Adobe Param
     * overrides if the debug menu is enabled any any overrides are set.
     */
    private fun getDCAv2InputParameters(
            demParameters: List<DEMParameter>
    ): List<DCADynamicContentParametersInput> =
            demParameters.flatMap { demParameter ->
                demParameter.getOverriddenAdobeParams(debugRepository).map { param ->
                    DCADynamicContentParametersInput(
                            name = param.key,
                            value = param.value
                    )
                }
            }

    /**
     * Get the [DCADynamicContentContextInput] required to call UXL/DCAv2 to get the MBox data.
     */
    private suspend fun getDCAv2InputContext(): DCADynamicContentContextInput =
            DCADynamicContentContextInput(
                    channel = DCADynamicContentContextChannelInput.MOBILE,
                    xdm = DCADynamicContentContextXdmInput(
                            application = getXdmApplication().toOptional(),
                            device = getXdmDevice().toOptional(),
                            environment = getXdmEnvironment().toOptional(),
                            implementationDetails = getXdmImplementationDetails().toOptional(),
                            placeContext = getXdmPlaceContext().toOptional(),
                            identities = listOfNotNull(
                                    getIdentityAuthState(),
                                    getIdentityAdobeECID()
                            ).toOptional(),
                    ).toOptional(),
                    state = DCADynamicContentContextStateInput(
                            entries = listOfNotNull(getAdobeLocationClusterCode()).toOptional()
                    ).toOptional()
            )

    /**
     * Get the [DCADynamicContentXdmApplicationInput] that is part of the
     * [DCADynamicContentContextXdmInput]. This provides the device's app ID, name, and app version.
     */
    private fun getXdmApplication(): DCADynamicContentXdmApplicationInput =
            DCADynamicContentXdmApplicationInput(
                    id = DeviceUtils.BonvoyBuildConfig.applicationId().toOptional(),
                    name = context.getString(R.string.app_name).toOptional(),
                    version = DeviceUtils.BonvoyBuildConfig.versionName().toOptional()
            )

    /**
     * Get the [DCADynamicContentXdmDeviceInput] that is part of the
     * [DCADynamicContentContextXdmInput]. This provide device info such as the manufacturer, model,
     * screen dimensions, orientation, etc.
     */
    private fun getXdmDevice(): DCADynamicContentXdmDeviceInput =
            DCADynamicContentXdmDeviceInput(
                    colorDepth = COLOR_DEPTH.toOptional(), //always 32, no reliable way to get this in Android otherwise.
                    screenOrientation = DCADynamicContentXdmScreenOrientationInput.PORTRAIT.toOptional(), //hardcoded since we don't allow rotation
                    screenHeight = context.getDeviceHeight().toOptional(),
                    screenWidth = context.getDeviceWidth().toOptional(),
                    manufacturer = DeviceUtils.BuildInfo.manufacturer()
                            .toOptional(),
                    model = "${DeviceUtils.BuildInfo.manufacturer()} ${DeviceUtils.BuildInfo.model()}".toOptional(),
                    type = DCADynamicContentXdmDeviceTypeInput.MOBILE.toOptional()
            )

    /**
     * Get the [DCADynamicContentXdmEnvironmentInput] that is part of the
     * [DCADynamicContentContextXdmInput]. This provides environment data such as the device's color
     * depth.
     */
    private fun getXdmEnvironment(): DCADynamicContentXdmEnvironmentInput =
            DCADynamicContentXdmEnvironmentInput(
                    operatingSystem = DCADynamicContentXdmEnvironmentOperatingSystemInput.ANDROID.toOptional(),
                    colorDepth = COLOR_DEPTH.toOptional(), //always 32, no reliable way to get this in Android otherwise.
            )

    /**
     * Get the [DCADynamicContentXdmImplementationDetailsInput] that is part of the
     * [DCADynamicContentContextXdmInput]. This provides details about the device such as the app
     * name and app version.
     */
    private fun getXdmImplementationDetails(): DCADynamicContentXdmImplementationDetailsInput =
            DCADynamicContentXdmImplementationDetailsInput(
                    environment = DCADynamicContentXdmImplementationDetailsEnvironmentTypeInput.APP.toOptional(),
                    name = context.getString(R.string.app_name).toOptional(),
                    version = DeviceUtils.BonvoyBuildConfig.versionName().toOptional()
            )

    /**
     * Get the [DCADynamicContentXdmPlaceContextInput] that is part of the
     * [DCADynamicContentContextXdmInput]. This provide the timezone offset of the device.
     */
    private fun getXdmPlaceContext(): DCADynamicContentXdmPlaceContextInput =
            DCADynamicContentXdmPlaceContextInput(
                    localTimezoneOffset = DateUtils.calculateTimeOffsetInMinutes().toOptional()
            )

    /**
     * Get the "altcustid" Identity value. The ID for this is just the alt cust ID from
     * [AuthManager] if the user is signed in, or an empty String if the user is signed out.
     */
    private fun getIdentityAuthState(): DCADynamicContentXdmIdentityInput =
            DCADynamicContentXdmIdentityInput(
                    authenticatedState = getAuthenticatedState(),
                    primary = true.toOptional(),
                    id = authManager.customerIdOrEmpty,
                    namespace = DCADynamicContentXdmIdentityNamespaceInput(
                            code = IDENTITY_AUTH_NAMESPACE_CODE
                    )
            )

    /**
     * Get the ECID value from the Adobe [Identity] SDK. This ID is used to identify the user in
     * Adobe.
     */
    private suspend fun getIdentityAdobeECID(): DCADynamicContentXdmIdentityInput? =
            suspendCoroutine { continuation ->
                Identity.getIdentities { identityMap ->
                    identityMap.getIdentityItemsForNamespace(IDENTITY_ECID_CODE).firstOrNull()
                            ?.let { identityItem ->
                                val identity = DCADynamicContentXdmIdentityInput(
                                        id = identityItem.id,
                                        primary = if (authManager.isUserSignedIn()) {
                                            // for a signed in user, the "altcustid" identity will be the primary
                                            false.toOptional()
                                        } else {
                                            true.toOptional()
                                        },
                                        authenticatedState = getAuthenticatedState(),
                                        namespace = DCADynamicContentXdmIdentityNamespaceInput(
                                                code = IDENTITY_ECID_CODE
                                        )
                                )
                                continuation.resume(identity)
                            } ?: continuation.resume(null)
                }
            }

    /**
     * Get the [DCADynamicContentXdmIdentityAuthenticatedStateInput] value based on the user's
     * signed in status. If they are signed in, this will return
     * [DCADynamicContentXdmIdentityAuthenticatedStateInput.AUTHENTICATED], otherwise this will
     * return [DCADynamicContentXdmIdentityAuthenticatedStateInput.LOGGED_OUT]
     */
    private fun getAuthenticatedState(): Optional<DCADynamicContentXdmIdentityAuthenticatedStateInput> =
            if (authManager.isUserSignedIn()) {
                DCADynamicContentXdmIdentityAuthenticatedStateInput.AUTHENTICATED
            } else {
                DCADynamicContentXdmIdentityAuthenticatedStateInput.LOGGED_OUT
            }.toOptional()

    /**
     * Get the Adobe cluster code from the Adobe [Edge] SDK. This is required for the UXL DCAv2
     * operation to correctly use the Adobe Edge SDK internally.
     */
    private suspend fun getAdobeLocationClusterCode(): DCADynamicContentContextStateEntriesInput? =
            suspendCoroutine { continuation ->
                Edge.getLocationHint(object : AdobeCallbackWithError<String> {
                    override fun call(hint: String) {
                        // Handle the hint here
                        continuation.resume(
                                DCADynamicContentContextStateEntriesInput(
                                        name = STATE_ADOBE_CLUSTER_CODE_NAME,
                                        value = hint
                                )
                        )
                    }

                    override fun fail(error: AdobeError?) {
                        TLogger.d("EdgeLocationHint", error.toString())
                        continuation.resume(null)
                    }
                })
            }

    /**
     * Generate the tracking position value from this targetName string. This is done by providing
     * the string between the first and last underscores. If only fewer than two underscores are
     * found in this targetName String, the targetName String will be provided as-is.
     * Example: "mbox_name_here" = "name"
     */
    private fun String.mapTargetNameToTrackingPosition(): String {
        val firstUnderIndex = this.indexOf(StringConstants.UNDERSCORE)
        val lastUnderIndex = this.lastIndexOf(StringConstants.UNDERSCORE)
        return if (firstUnderIndex < lastUnderIndex) {
            //means at least two found and not -1
            this.substring(firstUnderIndex + 1, lastUnderIndex)
        } else {
            this
        }
    }

    /**
     * Convert the UXL DCAv2 [AndroidDynamicMboxContentV2Query.Mbox] response to our existing
     * Adobe Target [SourceContent] model. This is done so that regardless of if Adobe Target/Edge
     * is used directly or we get the data from UXL/DCAv2, [DEMContentBuilder] can handle the
     * response in the same way by mapping the Target [SourceContent] model into our domain DEMModel.
     */
    private fun AndroidDynamicMboxContentV2Query.Mbox.mapToSourceContent(): SourceContent {
        //pull some content from meta data json map
        val metaDataMap = metadata as? Map<String, Any>

        return SourceContent(
                imageURL = logo?.dcaDacImage?.imageSrc?.orNull()
                        ?: logo?.dcaDacImage?.imageUrls?.classicHorizontal?.orNull(),
                imageAltTag = logo?.dcaDacImage?.alternateDescription?.orNull(),
                callToActionText = callToActionText1?.orNull()
                        ?: callToActionText2?.orNull(),
                destinationURL = destinationUrl1?.orNull()
                        ?: destinationUrl2?.orNull(),
                headlineText = headerLong?.orNull()
                        ?: headerMedium?.orNull()
                        ?: headerShort?.orNull(),
                bodyText = descriptionMedium?.orNull()
                        ?: descriptionLong?.orNull()
                        ?: descriptionShort?.orNull(),
                termsAndConditionsText = legalLong?.orNull()
                        ?: legalShort,
                mathDescriptionText = mathLabel2,
                mathTotalDescriptionText = mathLabel3,
                creditAmount = mathValue?.replace(Regex("\\D"), "")?.toIntOrNull(),
                mathType = mathType,
                balanceDescriptionText = mathLabel1,
                metaTags = metaTags,
                analyticsName = analyticsName,
                trackingContentPosition = attributes?.trackingContentPosition,
                isPrequalOffer = metaDataMap?.getOrDefault(
                        PREQUAL_META_KEY_NAME,
                        false
                ) as? Boolean,
                isLoyaltyOffer = metaDataMap?.getOrDefault(
                        LOYALTY_BAR_META_KEY_NAME,
                        false
                ) as? Boolean,
                uxlContent = this
        )
    }
}

/**
 * Extension function to quickly pull a string from the map and default to empty
 */
fun Map<String, Any?>?.getString(key: String): String {
    return (this?.getOrDefault(key, "") as? String).orEmpty()
}
