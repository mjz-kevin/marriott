package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.daos.user.RedDotInfoInPrivacyCenterDao
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.user.RedDotInfoInPrivacyCenterModel
import com.marriott.mrt.v10.core.util.LocaleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RedDotInPrivacyCenterRepository @Inject constructor(
        private val redDotInfoInPrivacyCenterDao: RedDotInfoInPrivacyCenterDao
) {

    companion object {
        // the cache expiration time is 90 days for red dot
        private const val CACHE_EXP_TIME_FOR_RED_DOT = 90 * 24 * 60 * 60 * 1000L
    }

    /***
     * Return to whether is show red dot on cn privacy center of the current user.
     */
    suspend fun isShowRedDotInPrivacyCenter(
            customerId: String?,
            privacyUrlVersion: String?
    ): Boolean = withContext(Dispatchers.IO) {
        if (!LocaleUtils.isMainlandChinaLocale()) {
            false
        } else {
            customerId?.let { customerId ->
                val redDotInfoInPrivacyCenter = redDotInfoInPrivacyCenterDao.getRedDotInfoInPrivacyCenter(
                        customerId
                )
                redDotInfoInPrivacyCenter?.let {
                    val isExpire = (System.currentTimeMillis() - it.recordTime) > CACHE_EXP_TIME_FOR_RED_DOT
                    !isExpire && it.privacyCenterUrlVersion != privacyUrlVersion
                } ?: true
            } ?: false
        }
    }

    /***
     * Save the the red dot information when user click the red dot, and delete the expire data.
     * the information include the [customerId]+[version code of privacy center]+[click time].
     */
    suspend fun saveRedDotInfoInPrivacyCenter(
            customerId: String?,
            privacyUrlVersion: String?
    ) {
        try {
            customerId?.let { id ->
                val redDotInfo = RedDotInfoInPrivacyCenterModel(
                        customerId = id,
                        privacyCenterUrlVersion = privacyUrlVersion ?: "1.0"
                ).addDefaultModelData()
                redDotInfoInPrivacyCenterDao.insert(redDotInfo)
                // delete expired data
                redDotInfoInPrivacyCenterDao.getAll().collect { list ->
                    list.forEach {
                        val isExpire = (System.currentTimeMillis() - redDotInfo.recordTime) > CACHE_EXP_TIME_FOR_RED_DOT
                        if (isExpire) redDotInfoInPrivacyCenterDao.delete(it)
                    }
                }
            }
        } catch (e: Exception) {
            TLogger.e(this::class.java.simpleName, e.message)
        }
    }
}
