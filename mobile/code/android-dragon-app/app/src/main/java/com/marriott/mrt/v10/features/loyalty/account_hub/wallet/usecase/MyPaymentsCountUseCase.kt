package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.usecase

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyPaymentsCountUseCase @Inject constructor(
    private val authManager: AuthManager,
    private val paymentMethodsRepository: PaymentMethodsRepository,
) {
    private val paymentsFlow by lazy {
        @OptIn(ExperimentalCoroutinesApi::class)
        authManager.customerIdFlow
            .filter(String::isNotEmpty)
            .flatMapLatest {
                paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
            }
            .filterSuccessfulValues()
    }

    operator fun invoke() = paymentsFlow
}
