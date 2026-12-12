package com.marriott.mrt.v10.core.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.DimenBucket
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.launch_ads.LaunchAdsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * This SharedPreference is used to Check the Launch ads exist or not because Check the DB will
 * spend more time.
 * Only for China user
 */
@Singleton
class AdsPageUtils @Inject constructor(
        @ApplicationContext val applicationContext: Context,
        private val launchAdsRepository: LaunchAdsRepository,
        @Named(SharedPreferenceConstants.LaunchAdsPrefs.NAME) private val launchAdsPrefs: SharedPreferences,
        private val featureFlagRepository: FeatureFlagRepository,
        private val authManager: AuthManager
) {

    /**
     * Return true if the cache of launch ads exist, else return false
     */
    suspend fun isCachedAdsExist(): Boolean {
        return getLaunchAdsUrl()?.let { imageUrl ->
            getCachedImagePath(imageUrl)?.let { cachedImagePath ->
                File(cachedImagePath)
            }
        }?.exists() == true
    }

    suspend fun preloadImage(imageUrl: String): String? {
        val displaySize = DeviceUtils.getRealDisplaySizeInPixel()
        val dimenBucket = DimenBucket(
                width = displaySize.width,
                height = displaySize.height,
                thumbnailBucket = null
        )
        return suspendCancellableCoroutine { continuation ->
            Glide.with(applicationContext).asFile().load(dimenBucket.toAkamaiUrl(imageUrl))
                    .addListener(object : RequestListener<File> {
                        override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<File>,
                                isFirstResource: Boolean
                        ): Boolean {
                            continuation.resume(null)
                            return false
                        }

                        override fun onResourceReady(
                                resource: File,
                                model: Any,
                                target: Target<File>?,
                                dataSource: DataSource,
                                isFirstResource: Boolean
                        ): Boolean {
                            continuation.resume(resource.path)
                            return true
                        }
                    })
                    .submit()
        }
    }

    fun preloadLogo(logoUrl: String) {
        Glide.with(applicationContext).asFile().load(logoUrl).submit()
    }

    fun updateCachedAdsResource(imageUrl: String, cachedImagePath: String) {
        if (imageUrl.isEmpty() || cachedImagePath.isEmpty()) {
            launchAdsPrefs.edit { clear() }
            return
        }

        launchAdsPrefs.edit {
            putString(SharedPreferenceConstants.LaunchAdsPrefs.Keys.IMAGE_URL, imageUrl)
            putString(SharedPreferenceConstants.LaunchAdsPrefs.Keys.CACHED_IMAGE_PATH, cachedImagePath)
        }
    }

    fun getCachedImagePath(imageUrl: String): String? {
        val cachedImageUrl = launchAdsPrefs.getString(SharedPreferenceConstants.LaunchAdsPrefs.Keys.IMAGE_URL, null)
        return if (imageUrl == cachedImageUrl)
            launchAdsPrefs.getString(SharedPreferenceConstants.LaunchAdsPrefs.Keys.CACHED_IMAGE_PATH, null)
        else
            null
    }

    /**
     * To get the local cache url of launch ads
     */
    private suspend fun getLaunchAdsUrl(): String? {
        val demParameter = DEMParameter.Builder()
                .setMbox(TargetMbox.LaunchAds.TARGET_KEY_LAUNCH_ADS)
                .build()
        return launchAdsRepository.getValidLaunchAdsResponse(demParameter)
                ?.adsContent?.image
    }

    suspend fun shouldShowAdsScreen(dataString: String): Boolean =
            LocaleUtils.isChineseLocale() &&
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE) &&
                    dataString.isEmpty() &&
                    authManager.isUserSignedIn()
}
