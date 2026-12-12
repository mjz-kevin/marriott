package com.marriott.mrt.v10.core.push_notification.push_handling.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull

/**
 * This [CoroutineWorker] is used by the LocaleChangedReceiver to update the user's Adobe
 * registration after the device's locale is changed. This is needed so that future push
 * notifications will be sent in the correct language.
 */
@HiltWorker
class PushNotificationLocaleChangedWorker @AssistedInject constructor(
        @Assisted val context: Context,
        @Assisted val params: WorkerParameters,
        val pushNotificationRepository: PushNotificationRepository,
        val userRepository: UserRepository,
        val authManager: AuthManager
) : CoroutineWorker(context, params) {

    /**
     * If a user is signed in and the push service is enabled, update the Adobe registration for
     * the user.
     *
     * @return a Success result is the registration was successful
     */
    override suspend fun doWork(): Result {
        if (authManager.customerIdOrEmpty.isNotEmpty() &&
                pushNotificationRepository.isServiceEnabled()
        ) {
            userRepository.userInfo.observeUser().filterTerminalValues().firstOrNull()?.value()
                    ?.let { userInfoModel ->
                        val isRegistered = pushNotificationRepository.registerToAdobeCampaign(
                                customerId = authManager.customerIdOrEmpty,
                                isMarketingOptIn = userInfoModel.isSubscribedForOffer,
                                isStayPushOptIn = userInfoModel.isNotificationSubscribed
                        )
                        if (isRegistered) {
                            return Result.success()
                        }
                    }
        }
        return Result.failure()
    }
}
