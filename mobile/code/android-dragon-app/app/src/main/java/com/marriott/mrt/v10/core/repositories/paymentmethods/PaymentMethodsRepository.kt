package com.marriott.mrt.v10.core.repositories.paymentmethods

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.user.PaymentMethodDao
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for PaymentMethodsRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyNoCache
private val refreshLoyaltyPaymentMethodsPolicy = cachePolicyTwentyFourHours

/**
 * This observer should used when we need to fetch the information about the list of payment methods
 */
fun MRTModelState<PaymentMethodsModel>.observePaymentMethods(
        hasExpired: CachePolicy = expirePolicy,
        shouldRefresh: CachePolicy = refreshPolicy
): Flow<LoadingState<PaymentMethodsModel>> = observe(hasExpired, shouldRefresh)

/**
 * This observer should used when we need to fetch the information about the list of payment methods for Loyalty
 */
fun MRTModelState<PaymentMethodsModel>.observeLoyaltyPaymentMethods(
        hasExpired: CachePolicy = expirePolicy,
        shouldRefresh: CachePolicy = refreshLoyaltyPaymentMethodsPolicy
): Flow<LoadingState<PaymentMethodsModel>> = observe(hasExpired, shouldRefresh)

/**
 * Used to persist the temporary payment method in the DAO.
 */
const val TEMPORARY_PAYMENT_METHOD_ID = "TEMPORARY_PAYMENT_METHOD_ID"

/**
 * Used to persist the DTT temporary payment method in the DAO.
 */
const val DTT_TEMPORARY_PAYMENT_METHOD_ID = "DTT_TEMPORARY_PAYMENT_METHOD_ID"

@Singleton
class PaymentMethodsRepository @Inject constructor(
        private val paymentMethodDao: PaymentMethodDao,
        private val authManager: AuthManager,
        private val paymentMethodsBuilder: PaymentMethodsBuilder,
        private val dttBookingUtils: DTTBookingUtils,
        mrtModelStateManager: MRTModelStateManager
) {
    companion object {
        private val TAG by lazy { PaymentMethodsRepository::class.java.simpleName }
    }

    val customerPaymentMethods: MRTCustomerModelState<PaymentMethodsModel> =
            mrtModelStateManager.mrtCustomerModelState(
                    model = paymentMethodDao::paymentMethodsByIdFlow,
                    modelBuilder = { existingModel, customerId ->
                        paymentMethodsBuilder.build(
                                existingModel = existingModel,
                                customerId = customerId
                        )
                    },
                    persist = { persistPaymentMethods(it) },
                    cacheKey = "PaymentMethodsModel"
            )

    val temporaryPaymentMethod: Flow<PaymentMethodsModel?> =
            paymentMethodDao.paymentMethodsByIdFlow(TEMPORARY_PAYMENT_METHOD_ID)

    /**
     * Get Payment Method Id Associated with the Trip
     * If DTT One Time Payment `DTT_TEMPORARY_PAYMENT_METHOD_ID` is returned
     */
    suspend fun getPaymentMethodIdFromTrip(
            tripsPaymentMethod: TripsPaymentMethodModel,
            customerPaymentMethods: PaymentMethodsModel,
            propertyCode: String,
            uxlMigrationStatus: String?,
    ): String? {
        return if (
            dttBookingUtils.isDTTPaymentMethodsService(
                    propertyId = propertyCode,
                    uxlMigrationStatusHeader = uxlMigrationStatus
            )
        ) {
            /**
             * TODO: APP-31825 Error Handling on tripDetails having an empty list for paymentMethods
             * If DTT Payment Method Check to see if the CC is saved first if not create
             * temporary payment method
             */
            getDTTSavedCardPaymentMethodId(
                    customerPaymentMethods = customerPaymentMethods,
                    tripCreditCardNumber = tripsPaymentMethod.creditCards.firstOrNull()?.number
            ) ?: getDTTTemporaryPaymentMethodId(tripsPaymentMethod = tripsPaymentMethod)

        } else {
            /**
             * TODO: Remove when DTT Order migration is complete and eAPI is retired APP-41395
             * Grab the saved payment method from eAPI
             */
            getEAPIPaymentMethodId(
                    tripsPaymentMethod = tripsPaymentMethod,
                    customerPaymentMethods = customerPaymentMethods
            )
        }
    }

    /**
     * Removes Temp Payments for DTT and EAPI Payments
     */
    suspend fun clearTemporaryPaymentMethod() {
        paymentMethodDao.deletePaymentMethodsById(TEMPORARY_PAYMENT_METHOD_ID)
        paymentMethodDao.deletePaymentMethodsById(DTT_TEMPORARY_PAYMENT_METHOD_ID)
    }

    fun usePaymentMethod(
            paymentMethodModel: TemporaryPaymentMethod,
            propertyId: String,
            uxlMigrationStatusHeader: String?,
            accertifyId: String?,
            inAuthId: String?,
            productPaymentMethods: List<ProductPaymentMethods>?
    ) = updateRemote(
            updateRemote = {
                paymentMethodsBuilder.useNewCard(
                        paymentMethodModel,
                        propertyId,
                        uxlMigrationStatusHeader,
                        accertifyId,
                        inAuthId,
                        productPaymentMethods
                )
            },
            updateLocal = { persistPaymentMethods(it) }
    )

    fun addPaymentMethod(
            paymentMethodModel: UnsavedPaymentMethod,
            accertifyId: String?,
            inAuthId: String?,
            memberInfo: MemberInformation?
    ) = updateRemote(
            updateRemote = {
                paymentMethodsBuilder.add(
                        paymentMethodModel,
                        authManager.customerIdOrEmpty,
                        accertifyId,
                        inAuthId,
                        memberInfo
                )
            },
            updateLocal = { persistPaymentMethods(it) }
    )

    fun editPaymentMethod(
            paymentMethodModel: ModifiedPaymentMethod,
            accertifyId: String?,
            inAuthId: String?
    ) =
            updateRemote(
                    updateRemote = {
                        paymentMethodsBuilder.edit(
                                paymentMethodModel,
                                authManager.customerIdOrEmpty,
                                accertifyId,
                                inAuthId
                        )
                    },
                    updateLocal = { persistPaymentMethods(it) }
            )

    fun deletePaymentMethod(paymentMethodId: String, accertifyId: String?, inAuthId: String?) =
            updateRemote(
                    updateRemote = {
                        when (
                            val preferredResponse =
                                    setNextCardAsPreferred(paymentMethodId, accertifyId, inAuthId)
                        ) {
                            is Either.Success -> paymentMethodsBuilder.delete(
                                    paymentMethodId,
                                    authManager.customerIdOrEmpty
                            )

                            is Either.Failure -> preferredResponse
                        }
                    },
                    updateLocal = {
                        paymentMethodDao.paymentMethodsByIdFlow(authManager.customerIdOrEmpty)
                                .first()?.let { model ->
                                    model.paymentMethods =
                                            model.paymentMethods.filter { paymentMethodId != it.id }
                                    persistPaymentMethods(model)
                                }
                    }
            )

    /**
     * For ACRS hotels the `paymentId` cant be used to determine which card was used.
     * Check to see if the `freedomPayToken` matches the `tripCreditCard` received from trip details
     *
     * @param customerPaymentMethods payment method model to grab payment information from trips
     * @param tripCreditCardNumber string representation of the obfuscated credit card number
     *                             this is used to match to the `freedomPayToken`
     *
     * @return the savedPaymentMethod id if they match, if not, proceed as usual
     */
    private fun getDTTSavedCardPaymentMethodId(
            customerPaymentMethods: PaymentMethodsModel,
            tripCreditCardNumber: String?
    ): String? =
            customerPaymentMethods.paymentMethods.firstOrNull { it.freedomPayToken == tripCreditCardNumber }?.id

    /**
     * Get the DTT Temp Payment Method Id as there is no way to get payment ID for temp payments
     *
     * @param tripsPaymentMethod payment method to use to create user payment model
     * @return string value for temp DTT payment
     */
    private suspend fun getDTTTemporaryPaymentMethodId(
            tripsPaymentMethod: TripsPaymentMethodModel
    ): String {
        val creditCard = tripsPaymentMethod.creditCards.firstOrNull()
        //Id is set to `DTT_TEMPORARY_PAYMENT_METHOD_ID` because we dont get back a real value
        val tempPaymentMethod = UserPaymentMethodModel(
                id = DTT_TEMPORARY_PAYMENT_METHOD_ID,
                customerId = DTT_TEMPORARY_PAYMENT_METHOD_ID,
                issuerType = creditCard?.creditCardTypeCode,
                last4DigitCardNumber = creditCard?.lastFourDigits.orEmpty(),
                expMonth = creditCard?.expirationMonth.getOrDefault(),
                expYear = creditCard?.getConvertedExpirationYear().getOrDefault(),
                freedomPayToken = creditCard?.number
        )
        storeTemporaryPaymentLocally(tempPaymentMethod)
        return DTT_TEMPORARY_PAYMENT_METHOD_ID
    }

    @Deprecated("Remove when DTT Order migration is complete and eAPI is retired APP-41395")
    private suspend fun getEAPIPaymentMethodId(
            tripsPaymentMethod: TripsPaymentMethodModel,
            customerPaymentMethods: PaymentMethodsModel,
    ): String? {
        val paymentMethodsStatus = paymentMethodsBuilder.getPaymentMethodById(
                paymentId = tripsPaymentMethod.id
        ).mapToLoadingState()

        return paymentMethodsStatus.value()?.let { userPaymentMethod ->
            val customerPaymentMethod = customerPaymentMethods.paymentMethods.firstOrNull {
                it.freedomPayToken == userPaymentMethod.freedomPayToken
            }

            if (customerPaymentMethod != null) {
                customerPaymentMethod.id
            } else {
                // used a temporary payment method NOT associated to user's profile
                // so now we need to locally persist the temporary payment info to repo
                // so it can be displayed later in Booking flow
                storeTemporaryPaymentLocally(userPaymentMethod)
                TEMPORARY_PAYMENT_METHOD_ID
            }
        }
    }

    private suspend fun storeTemporaryPaymentLocally(
            paymentMethod: UserPaymentMethodModel
    ) {
        persistPaymentMethods(
                PaymentMethodsModel(
                        id = TEMPORARY_PAYMENT_METHOD_ID,
                        paymentMethods = listOf(paymentMethod)
                )
        )
    }

    /**
     * If the payment card is the preferred one, sets the next card as preferred before deleting.
     */
    private suspend fun setNextCardAsPreferred(
            paymentMethodIdToDelete: String,
            accertifyId: String?,
            inAuthId: String?
    ): Either<Unit, ApiError> {
        val paymentMethods = sortPaymentMethods(
                paymentMethodDao.paymentMethodsByIdFlow(authManager.customerIdOrEmpty)
                        .first()?.paymentMethods.orEmpty()
        )
        val cardToDelete = paymentMethods.firstOrNull { it.id == paymentMethodIdToDelete }
        if (cardToDelete?.isPreferred == true) {
            val newPreferredCard = paymentMethods.firstOrNull { !it.isPreferred && !it.isExpired() }
            newPreferredCard?.let {
                val updated = editPaymentMethod(
                        paymentMethodModel = ModifiedPaymentMethod(it, true),
                        accertifyId = accertifyId,
                        inAuthId = inAuthId
                ).filterTerminalValues().first()

                if (updated.isSuccess && updated.value() != null) {
                    TLogger.d(
                            TAG,
                            "setNextCardAsPreferred: finished setting ${it.id} as the new preferred card: ${updated.value()}"
                    )
                } else {
                    return Either.Failure(
                            ApiError("Failed to set ${it.id} as the new preferred card.")
                    )
                }
            }
        }
        // the card being deleted is NOT the preferred card
        // OR there were no other cards to set as preferred
        // -- so no changes needed here
        return Either.Success(Unit)
    }

    /**
     * Sorts the list of payment methods and updates the [PaymentMethodsModel] entity locally.
     */
    private suspend fun persistPaymentMethods(model: PaymentMethodsModel) {
        model.paymentMethods = sortPaymentMethods(model.paymentMethods)
        populateDefaultModelData(model)
        paymentMethodDao.insert(model)
    }

    /**
     * Sorts the payment methods with the preferred payment method first,
     * then in ascending order of expiry date (upcoming expirations next).
     */
    private fun sortPaymentMethods(list: List<UserPaymentMethodModel>) = list.sortedWith(
            compareByDescending<UserPaymentMethodModel> { it.isPreferred }
                    .thenBy { it.expYear }
                    .thenBy { it.expMonth }
    )

    suspend fun signOut() {
        paymentMethodDao.clearAll()
    }
}
