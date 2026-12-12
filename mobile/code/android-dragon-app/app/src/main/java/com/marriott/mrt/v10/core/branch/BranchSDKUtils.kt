package com.marriott.mrt.v10.core.branch

import android.app.Activity
import android.net.Uri
import androidx.core.net.toUri
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.LaunchScreen
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.BranchIO
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value
import com.marriott.mrt.v10.features.common.splash_screen.SplashScreenFragment.Companion.TAG
import io.branch.referral.Defines
import org.json.JSONObject

object BranchSDKUtils {

    fun getBranchParamsJson(
        activity: Activity?,
        uri: Uri?,
        branchSDKManager: BranchSDKManager,
        hasBranchDeepLink: Boolean,
        callback: (referringParams: JSONObject?) -> Unit
    ) {
        activity?.run {
            // give Adobe CloudId to Branch.io, check for Branch.io deep link, and handle deep links
            CrashReporter.startTransactionTimerProperty(
                LaunchScreen.TRANSACTION,
                LaunchScreen.PROPERTY_TIMER_BRANCH_IO_INIT,
                trackWithTrace = true
            )

            if (hasBranchDeepLink) {
                // handling a Branch deep link - re-initialize if branch has already been initialized
                // during this app sessions so the link can be consumed from Branch
                intent?.putExtra(BranchIO.KEY_FORCE_NEW_SESSION, true)
            }

            AdobeUtils.getAdobeExperienceCloudId { ecid ->
                branchSDKManager.setRequestMetaData(BranchIO.KEY_MARKETING_CLOUD_ID, ecid)
                // when first launch after app killed, branch api request 2 times and the callback is not the
                // success response, add this code to let response right. Check below link to get more detail:
                // https://marriottcloud.atlassian.net/browse/CNAPP-1389?focusedCommentId=3939076
                intent.putExtra(Defines.IntentKeys.BranchLinkUsed.key, false)
                branchSDKManager.onDeepLinkCall(
                    data = uri,
                    activity = this
                ) { referringParams, error ->
                    if (error != null) {
                        TLogger.w(TAG, "Branch.io Error: $error")
                        CrashReporter.endTransactionTimerProperty(
                            LaunchScreen.TRANSACTION,
                            LaunchScreen.PROPERTY_TIMER_BRANCH_IO_INIT,
                            "End ${LaunchScreen.PROPERTY_TIMER_BRANCH_IO_INIT} with error: $error"
                        )
                    } else {
                        CrashReporter.endTransactionTimerProperty(
                            LaunchScreen.TRANSACTION,
                            LaunchScreen.PROPERTY_TIMER_BRANCH_IO_INIT
                        )
                    }

                    callback(referringParams)
                }
            }
        }
    }

    /**
     * Check for a Branch.io deep link using the params JSON returned by the Branch.io SDK. When
     * a Branch.io deep link is found, build the marriott:// scheme deep link Uri from the params in
     * the Branch.io JSON. This doesn't use the "marriottDeepLink" value from the Branch.io JSON
     * because we may need other params provided in the Branch.io JSON that aren't included with
     * that value (IATA, analytics, etc.).
     */
    fun getBranchIODeepLink(branchParamsJson: JSONObject?): Uri? =
        if (branchParamsJson != null &&
            !branchParamsJson.has(BranchIO.JSON_NAME_NON_BRANCH_LINK) &&
            branchParamsJson.has(BranchIO.JSON_NAME_CLICKED_BRANCH_LINK) &&
            branchParamsJson.getString(BranchIO.JSON_NAME_CLICKED_BRANCH_LINK).toBoolean()
        ) {
            getDeepLinkFromBranchPayload(branchParamsJson)
        } else {
            null
        }

    private fun getDeepLinkFromBranchPayload(branchParamsJson: JSONObject): Uri? =
        // Check if we have deeplink_path in the payload
        if (branchParamsJson.has(BranchIO.KEY_DEEPLINK_PATH) &&
            branchParamsJson.getString(BranchIO.KEY_DEEPLINK_PATH).isNotEmpty()
        ) {
            val deeplink = branchParamsJson.getString(BranchIO.KEY_DEEPLINK_PATH)
            deeplink.toUri()
        } else {
            /// deeplink_path is not set, then create the branch deeplink
            // also do not add branch params into new deeplink
            val marriottDeepLinkUriBuilder = Value.SCHEME_MARRIOTT_CN_FULL.toUri().buildUpon()
            branchParamsJson.keys().filterOutBranchKeys().forEach { key ->
                (branchParamsJson[key] as? String)?.let { value ->
                    marriottDeepLinkUriBuilder.appendQueryParameter(
                        key.lowercase(),
                        value.lowercase()
                    )
                }
            }
            marriottDeepLinkUriBuilder.build()
        }

    /**
     * Method filters out the keys that are Branch specific in the payload.
     *
     * Branch payload has multiple parameters starting with a special character - [+,~,$]. These parameters
     * are specific to Branch SDK, we do not use in our app. therefore, we are removing
     * these while we construct a new deep link from branch payload.
     *
     * For more information about these params please visit :
     * [ https://help.branch.io/using-branch/docs/creating-a-deep-link#section-configure-deep-links]
     *
     */
    private fun Iterator<String>.filterOutBranchKeys() = buildList {
        val pattern = Regex("^[+~\$].*")
        while (hasNext()) {
            val key = next()
            if (pattern.containsMatchIn(key).not()) {
                add(key)
            }
        }
    }
}
