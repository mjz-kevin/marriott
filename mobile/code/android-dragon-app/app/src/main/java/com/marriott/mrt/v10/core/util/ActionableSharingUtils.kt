package com.marriott.mrt.v10.core.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.branch.BranchDeepLinkData
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value.BYPASS_INTERRUPT_YES
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val CLIPBOARD_LABEL = "text"
private const val LINK_PROPERTIES_FEATURE_SHARING = "sharing"
private const val BRANCH_IO_KEY_ANDROID_DEEP_VIEW = "android_deepview"
private const val BRANCH_IO_VALUE_ANDROID_DEEP_VIEW = "branch_default"
private const val NEW_LINE_SINGLE = "\n"
private const val NEW_LINE_DOUBLE = "\n\n"
private const val BRANCH_DEEP_LINK_TIMEOUT_MS = 3_000L

/**
 * Utility class for Actionable sharing.
 */
object ActionableSharingUtils {

    private val TAG = ActionableSharingUtils::class.java.simpleName
    private val sharingScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)


    /**
     *  Copies to selected text to
     */
    fun copyToClipboard(activity: FragmentActivity?, destinationUrl: String?) {
        destinationUrl ?: return
        activity?.let {
            val clipboardManager =
                    it.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipData = ClipData.newPlainText(CLIPBOARD_LABEL, "$destinationUrl")
            clipboardManager.setPrimaryClip(clipData)
        }
    }

    /**
     * This method should be called when sharing Property Details
     * @param propertyCode - Property Code of the Property
     * @param propertyInfoModel - property details info
     * @param contentResolver - Content resolver to fetch strings
     * @param onSharingCallback - Callback after Actionable Sharing Process
     * @param analyticsPageName - Analytics Page Name. Default value is ""
     */
    fun sharePropertyDetails(
            propertyCode: String,
            propertyInfoModel: PropertyInfoModel?,
            contentResolver: MRTContentResolver,
            isBypassInterruptEnabled: Boolean = false,
            onSharingCallback: (String, String, String, String) -> Unit,
            analyticsPageName: String = ""
    ) {
        val propertyName = propertyInfoModel?.propertyName.orEmpty()
        val propertyImageUrl = propertyInfoModel?.getPrimaryImage()?.imageUrl.orEmpty()
        val propertyDetails =
                "${propertyInfoModel?.addressCity}, ${propertyInfoModel?.addressCountryDescription}${NEW_LINE_DOUBLE}$propertyName${NEW_LINE_SINGLE}"
        val message = contentResolver.getString(
                R.string.RECENTLY_VIEWED_PROPERTY_SHARE_HEADER_TEXT,
                propertyDetails
        )

        appendBranchIOUrlAndShareMessage(
                title = propertyName,
                contentDescription = message,
                contentImageUrl = propertyImageUrl,
                propertyCode = propertyCode,
                isBypassInterruptEnabled = isBypassInterruptEnabled,
                onSharingCallback = onSharingCallback,
                emailSubject = propertyName,
                analyticsPageName = analyticsPageName
        )
    }

    /**
     * This method should be called when sharing Property Details from Trips
     * @param propertyInfoModel - property details info
     * @param startDate - Start date of the Trip
     * @param endDate - End date of the Trip
     * @param onSharingCallback - Callback after Actionable Sharing Process
     * @param contentResolver - Content resolver to fetch strings
     * @param dateResolver - date Resolver to fetch date formats
     */
    fun sharePropertyDetailsWithTripInfo(
            propertyInfoModel: PropertyInfoModel?,
            startDate: String,
            endDate: String,
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver,
            isBypassInterruptEnabled: Boolean,
            onSharingCallback: (String, String, String, String) -> Unit
    ) {
        val propertyName = propertyInfoModel?.propertyName.orEmpty()
        val propertyAddress = propertyInfoModel?.fullAddress()
        val propertyImageUrl = propertyInfoModel?.getPrimaryImage()?.imageUrl.orEmpty()
        val formattedDate =
                NEW_LINE_SINGLE.plus(dateResolver.periodOfStayFormatter(startDate, endDate))
        val message = listOf(
                contentResolver.getString(
                        R.string.SHARE_HEADER_DETAILS_TRIPS
                ),
                NEW_LINE_DOUBLE,
                propertyName,
                NEW_LINE_SINGLE,
                propertyAddress,
                NEW_LINE_DOUBLE,
                formattedDate,
                NEW_LINE_DOUBLE,
        ).joinToString("")
        appendBranchIOUrlAndShareMessage(
                title = contentResolver.getString(
                        R.string.SHARE_HEADER_DETAILS_TRIPS
                ),
                contentDescription = message,
                contentImageUrl = propertyImageUrl,
                propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                isBypassInterruptEnabled = isBypassInterruptEnabled,
                onSharingCallback = onSharingCallback,
                emailSubject = propertyName
        )
    }

    /**
     * This method appends Branch IO Url to the sharable message and calls the callback
     * to pass the complete information back to fragment in case of Share Context menu or viewModel
     * in case of a Share Button Click
     *
     * @param title - Title of the Shared Message
     * @param contentDescription - Content Description of Message
     * @param contentImageUrl - URL of the content Image
     * @param propertyCode - Property Code
     * @param onSharingCallback - - Callback after Actionable Sharing Process
     * @param emailSubject - Subject text to be displayed in Email
     * @param analyticsPageName - Page name used in Analytics
     */
    fun appendBranchIOUrlAndShareMessage(
            title: String,
            contentDescription: String,
            contentImageUrl: String,
            propertyCode: String,
            isBypassInterruptEnabled: Boolean,
            onSharingCallback: (String, String, String, String) -> Unit,
            emailSubject: String = "",
            analyticsPageName: String = ""
    ) {
        val data = BranchDeepLinkData(
                title = title,
                contentDescription = emailSubject,
                contentImageUrl = contentImageUrl,
                linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                linkPropertyParams = buildMap {
                    put(DeepLinkConstants.Param.FUNCTION_ID, DeepLinkConstants.Screen.HOTEL_INFO)
                    put(DeepLinkConstants.Param.MARSHA_CODE, propertyCode)
                    put(BRANCH_IO_KEY_ANDROID_DEEP_VIEW, BRANCH_IO_VALUE_ANDROID_DEEP_VIEW)
                    if (isBypassInterruptEnabled) {
                        put(DeepLinkConstants.Param.BYPASS_INTERRUPTS, BYPASS_INTERRUPT_YES)
                    }
                }
        )
        sharingScope.launch {
            val url = runCatching {
                withTimeoutOrNull(BRANCH_DEEP_LINK_TIMEOUT_MS) {
                    suspendCancellableCoroutine { continuation ->
                        BranchSDKManager.generateBranchDeepLink(data) { generatedUrl, error ->
                            continuation.resumeSafe(
                                    generatedUrl.takeIf { error == null && !it.isNullOrEmpty() }
                            )
                        }
                    }
                }
            }.onFailure { throwable ->
                TLogger.e(TAG, "Branch deep link failed, sharing without URL: ${throwable.message}")
            }.getOrNull()

            val shareMessage = if (!url.isNullOrEmpty()) {
                "$contentDescription$NEW_LINE_SINGLE$url"
            } else {
                TLogger.e(TAG, "Branch deep link unavailable, sharing without URL")
                contentDescription
            }
            onSharingCallback(
                    shareMessage,
                    analyticsPageName,
                    propertyCode,
                    emailSubject
            )
        }
    }

    /**
     * Generate Branch IO URL for Dining Details
     *
     * @param propertyCode - property code of the hotel where the dining option is located
     * @param diningId - the dining id of the restaurant
     * @param title - the title
     * @param contentDescription - the content description
     * @param contentImageUrl - the content image url
     *
     * @return - returns the branch.io link to the given dining id, null if error
     */
    suspend fun diningDetailsDeeplink(
            propertyCode: String,
            diningId: String,
            title: String,
            contentDescription: String,
            contentImageUrl: String,
            isBypassInterruptEnabled: Boolean
    ): String? = withContext(Dispatchers.IO) {
        return@withContext suspendCancellableCoroutine { continuation ->
            val data = BranchDeepLinkData(
                    title = title,
                    contentDescription = contentDescription,
                    contentImageUrl = contentImageUrl,
                    linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                    linkPropertyParams = buildMap {
                        put(
                                DeepLinkConstants.Param.FUNCTION_ID,
                                DeepLinkConstants.Screen.DINING_DETAILS
                        )
                        put(DeepLinkConstants.Param.MARSHA_CODE, propertyCode)
                        put(DeepLinkConstants.Param.DINING_ID, diningId)
                        if (isBypassInterruptEnabled) {
                            put(DeepLinkConstants.Param.BYPASS_INTERRUPTS, BYPASS_INTERRUPT_YES)
                        }
                    }
            )
            BranchSDKManager.generateBranchDeepLink(data) { url, _ ->
                continuation.resumeSafe(url)
            }
        }
    }

    /**
     * Share the promotion to the social media or others sharing platform
     * @param context
     * @param promotionTitle
     * @param promotionId
     * @param promotionImageUrl
     * @param analyticsPageName
     * @param analyticsLocation
     */
    fun onSharePromotions(
            context: Context,
            promotionTitle: String,
            promotionId: String,
            promotionImageUrl: String?,
            isBypassInterruptEnabled: Boolean,
            analyticsPageName: String,
            analyticsLocation: String = LONG_PRESS_MENU
    ) {
        val emailSubject = context.getString(R.string.PROMOTIONS_SHARING_SUBJECT)
        val data = promotionImageUrl?.let {
            BranchDeepLinkData(
                    title = emailSubject,
                    contentDescription = promotionTitle,
                    contentImageUrl = promotionImageUrl
            )
        } ?: BranchDeepLinkData()
        val newData = data.copy(
                linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                linkPropertyParams = buildMap {
                    put(DeepLinkConstants.Param.FUNCTION_ID, DeepLinkConstants.Screen.PROMOTIONS)
                    put(DeepLinkConstants.Param.PROMOTION_ID, promotionId)
                    if (isBypassInterruptEnabled) {
                        put(DeepLinkConstants.Param.BYPASS_INTERRUPTS, BYPASS_INTERRUPT_YES)
                    }
                }
        )
        BranchSDKManager.generateBranchDeepLink(newData) { url, error ->
            var sharePromotionContent: String? = null
            if (error == null) {
                TLogger.d(TAG, "PromotionsSharingURL: $url")
                sharePromotionContent = "$emailSubject:\n\n$promotionTitle\n\n$url"
            }
            if (sharePromotionContent.isNullOrEmpty()) {
                sharePromotionContent = promotionTitle
            }
            context.startShareIntent(
                    text = sharePromotionContent,
                    subject = emailSubject,
                    pageName = analyticsPageName,
                    location = analyticsLocation,
                    broadcastReceiver = ActionableShareReceiver()
            )
        }
    }

    interface ActionableSharingUtilsActionsForPast {
        fun onShareClickedPast(propertyCode: String, startDate: String, endDate: String)
        fun navigateToHotelDetails(propertyCode: String)
        fun onSaveToWishlistClicked(propertyCode: String)
    }

    interface ActionableSharingUtilsActionsForCurrent {
        fun onShareClickedCurrent(confirmationNumber: String, propertyCode: String)
        fun navigateToHotelDetails(propertyCode: String)
        fun onSaveToWishlistClicked(propertyCode: String)
    }

    enum class PromotionType {
        NEW_PROMOTION,
        OTHER_PROMOTION
    }

    enum class PopupMenuAnalyticsLinkDescription(val value: String) {
        BOOK("Book"),
        VIEW_DETAILS("View Details"),
        REGISTER("Register"),
        FAVORITE("Favorite"),
        SHARE("Share"),
        COPY_LINK("Copy Link")
    }

}
