package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGiftCardTransactionHistoryQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtGiftCardInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidManageGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidMarkGiftCardsAsSeenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRemoveGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidReportLostGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewNewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardActionType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardAddCardInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardAddCardInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardCardInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardCertificateTransactionHistoryInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardCustomerInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardManageCardCardInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardManageCardInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardMarkCardsAsSeenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardRemoveCardInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardReportLostCardInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardViewGiftCardsFiltersInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardViewGiftCardsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtCommercePaymentGiftCardCustomerInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtCommercePaymentGiftCardInfoInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtCommercePaymentGiftCardInfoRequestInformationInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.graphql_services.addCiamMfaMaskingSourceHeaders
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * This contract provide methods to invoke GQL APIs (both GQL queries and mutations)
 * related to Wallet - GiftCards functionality.
 * @property marriottEndPoint, the GQL end point
 */
class GiftCardsGQLService @Inject constructor(
    @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
    private val featureFlagRepository: FeatureFlagRepository,
) {
    /**
     * Method fetches gift cards associated with current user's account.
     * @param customerId customer id
     * @param email customer's email (optional)
     * @return Either<GQLResponse<AndroidViewGiftCardsQuery.Data>, GQLError>
     */
    suspend fun viewGiftCards(
        customerId: String,
        email: String?
    ): Either<GQLResponse<AndroidViewGiftCardsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidViewGiftCardsQuery(
                CommercePaymentGiftCardViewGiftCardsInput(
                    customerId = customerId,
                    email = email.toOptional(),
                    filters = CommercePaymentGiftCardViewGiftCardsFiltersInput(
                        showNewCard = false.toOptional()
                    ).toOptional(),
                )
            )
        )

    /**
     * Method fetches gift cards associated with current user's account.
     * @param customerId customer id
     * @param email customer's email
     * @return Either<GQLResponse<AndroidViewGiftCardsQuery.Data>, GQLError>
     */
    suspend fun viewNewGiftCards(
        customerId: String,
        email: String?
    ): Either<GQLResponse<AndroidViewNewGiftCardsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidViewNewGiftCardsQuery(
                CommercePaymentGiftCardViewGiftCardsInput(
                    customerId = customerId,
                    email = email.toOptional(),
                    filters = CommercePaymentGiftCardViewGiftCardsFiltersInput(
                        showNewCard = true.toOptional()
                    ).toOptional(),
                )
            )
        )

    /**
     * remove gift card from card list.
     *
     * @param customerId the customer information
     * @param serialNumber the card serial number
     * @param cardISO the card ISO number
     * @return the remove gift card response if GQL succeeds, else returns failure
     */
    suspend fun removeGiftCard(
        customerId: String,
        serialNumber: String,
        cardISO: String
    ): Either<GQLResponse<AndroidRemoveGiftCardMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
            AndroidRemoveGiftCardMutation(
                input = CommercePaymentGiftCardRemoveCardInput(
                    cardInformation = CommercePaymentGiftCardCardInformationInput(
                        cardISO = cardISO,
                        serialNumber = serialNumber
                    ),
                    customerInformation = CommercePaymentGiftCardCustomerInformationInput(
                        customerId
                    )
                )
            )
        )
    }

    /**
     * Method to add a gift card to user's account.
     * @param customerId, customer id
     * @param cardDescription, optional description
     * @param cardNumber, card number
     * @param newSecurityCode, optional new security code if user wants
     * @param securityCode, current security code
     * @return Either<GQLResponse<AndroidAddGiftCardMutation.Data>, GQLError>
     */
    suspend fun addGiftCard(
        customerId: String,
        cardDescription: String? = null,
        cardNumber: String,
        newSecurityCode: String? = null,
        securityCode: String? = null
    ): Either<GQLResponse<AndroidAddGiftCardMutation.Data>, GQLError> {
        val cardInfo = CommercePaymentGiftCardAddCardInformationInput(
            cardDescription = Optional.presentIfNotNull(cardDescription),
            cardNumber = cardNumber,
            newSecurityCode = Optional.presentIfNotNull(newSecurityCode),
            securityCode = Optional.presentIfNotNull(securityCode)
        )
        val customerInfo = CommercePaymentGiftCardCustomerInformationInput(customerId = customerId)
        val input = CommercePaymentGiftCardAddCardInput(cardInformation = cardInfo, customerInformation = customerInfo)

        return marriottEndPoint.mutate(
            mutationToExecute = AndroidAddGiftCardMutation(input)
        )
    }

    /**
     * Method to report a lost gift card
     * @param customerId, customer id
     * @param cardISO, ISO number of the card
     * @param serialNumber, serial number of the card
     * @return Either<GQLResponse<AndroidReportLostGiftCardMutation.Data>, GQLError>.
     */
    suspend fun reportLostGiftCard(
        customerId: String,
        cardISO: String,
        serialNumber: String
    ): Either<GQLResponse<AndroidReportLostGiftCardMutation.Data>, GQLError> {
        val cardInfo = CommercePaymentGiftCardCardInformationInput(
            cardISO = cardISO,
            serialNumber = serialNumber
        )
        val customerInfo = CommercePaymentGiftCardCustomerInformationInput(customerId = customerId)
        val input = CommercePaymentGiftCardReportLostCardInput(
            cardInformation = cardInfo,
            customerInformation = customerInfo,
        )

        return marriottEndPoint.mutate(
            mutationToExecute = AndroidReportLostGiftCardMutation(input)
        )
    }

    /**
     * Method to get full gift card number.
     * @param customerId, customer id
     * @param cardISO, the card ISO number
     * @param securityCode, optional security code
     * @param serialNumber, card's serial number
     * @return Either<GQLResponse<AndroidHrtGiftCardInfoQuery.Data>, GQLError>
     */
    suspend fun hrtGiftCardInfo(
        customerId: String,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ): Either<GQLResponse<AndroidHrtGiftCardInfoQuery.Data>, GQLError> {
        val cardInformation = HrtCommercePaymentGiftCardInfoRequestInformationInput(
            cardISO = cardISO,
            securityCode = Optional.presentIfNotNull(securityCode),
            serialNumber = serialNumber
        )
        val customerInformation = HrtCommercePaymentGiftCardCustomerInput(
            customerId = customerId
        )
        return marriottEndPoint.query(
            queryToExecute = AndroidHrtGiftCardInfoQuery(
                input = HrtCommercePaymentGiftCardInfoInput(
                    cardInformation = cardInformation,
                    customerInformation = customerInformation
                )
            ),
            headers = addCiamMfaMaskingSourceHeaders(featureFlagRepository),
        )
    }

    /**
     * Method fetches gift cards Transaction History.
     * @param customerId customer id
     * @param cardISO, the card ISO number
     * @param endDate, the end date of the giftCard (format: yyyy-MM-dd), optional
     * @param offset, optional offset
     * @param serialNumber, the card serialNumber
     * @param showCurrency, optional showCurrency
     * @param startDate, the end start of the giftCard (format: yyyy-MM-dd), optional
     * @return Either<GQLResponse<AndroidGiftCardTransactionHistoryQuery.Data>, GQLError>
     */
    suspend fun viewGiftCardTransactionHistory(
        customerId: String,
        cardISO: String,
        endDate: String? = null,
        offset: Int? = null,
        serialNumber: String,
        showCurrency: Boolean? = null,
        startDate: String? = null
    ): Either<GQLResponse<AndroidGiftCardTransactionHistoryQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidGiftCardTransactionHistoryQuery(
                CommercePaymentGiftCardCertificateTransactionHistoryInput(
                    cardInformation = CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput(
                        cardISO = cardISO,
                        endDate = endDate.toOptional(),
                        offset = offset.toOptional(),
                        serialNumber = serialNumber,
                        showCurrency = showCurrency.toOptional(),
                        startDate = startDate.toOptional()
                    ),
                    customerInformation = CommercePaymentGiftCardCustomerInformationInput(
                        customerId = customerId
                    ).toOptional()
                )
            )
        )

    /**
     * Method to get full gift card number.
     * @param customerId, customer id
     * @param actionType CommercePaymentGiftCardActionType CANCEL/HOLD/REPORT/RESTORE
     * @param cardISO, the card ISO number
     * @param securityCode, optional security code
     * @param serialNumber, card's serial number
     * @return Either<GQLResponse<AndroidManageGiftCardMutation.Data>, GQLError>
     */
    suspend fun manageGiftCard(
        customerId: String,
        actionType: CommercePaymentGiftCardActionType,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ): Either<GQLResponse<AndroidManageGiftCardMutation.Data>, GQLError> {
        val cardInformation = CommercePaymentGiftCardManageCardCardInformationInput(
            actionType = actionType,
            cardISO = cardISO,
            securityCode = Optional.presentIfNotNull(securityCode),
            serialNumber = serialNumber
        )
        val customerInformation = CommercePaymentGiftCardCustomerInformationInput(
            customerId = customerId
        )

        return marriottEndPoint.mutate(
            mutationToExecute = AndroidManageGiftCardMutation(
                CommercePaymentGiftCardManageCardInput(
                    cardInformation = cardInformation,
                    customerInformation = customerInformation,
                )
            )
        )
    }

    /**
     * Reports given new cards as seen
     * @param newCards new cards
     * @param customerId customer id
     * @return Either<GQLResponse<AndroidMarkGiftCardsAsSeenMutation.Data>, GQLError>
     */
    suspend fun markGiftCardsAsSeen(
        newCards: List<GiftCardModelBasic>,
        customerId: String
    ): Either<GQLResponse<AndroidMarkGiftCardsAsSeenMutation.Data>, GQLError> {
        val newCardsInformation = newCards.map {
            CommercePaymentGiftCardMarkCardsAsSeenCardInformationInput(
                cardISO = it.cardISO.getOrDefault(),
                serialNumber = it.serialNumber.getOrDefault()
            )
        }
        val customerInformation = CommercePaymentGiftCardCustomerInformationInput(
            customerId = customerId
        )

        return marriottEndPoint.mutate(
            mutationToExecute = AndroidMarkGiftCardsAsSeenMutation(
                CommercePaymentGiftCardMarkCardsAsSeenInput(
                    cardInformation = newCardsInformation,
                    customerInformation = customerInformation,
                )
            )
        )
    }
}
