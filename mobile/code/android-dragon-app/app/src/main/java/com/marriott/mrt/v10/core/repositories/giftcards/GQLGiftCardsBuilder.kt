package com.marriott.mrt.v10.core.repositories.giftcards

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAemContentQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGiftCardTransactionHistoryQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtGiftCardInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidManageGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRemoveGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidReportLostGiftCardMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidViewNewGiftCardsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AemContentByQueryNameFilterExpressionInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AemContentByQueryNameFilterExpressionOperator
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AemContentByQueryNameFilterInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AemContentByQueryNameInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardActionType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommercePaymentGiftCardStatus
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.v10.core.networking.graphql_services.services.AemGQLService
import com.marriott.mrt.v10.core.networking.graphql_services.services.GiftCardsGQLService
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqItemModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqResponseModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardStatus
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.HrtGiftCardInfoModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.LostGiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardsModel
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.EMPTY_TRANSACTION_HISTORY_ERROR_MESSAGE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.MAX_TRANSACTIONS_PER_BATCH
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.TRANSACTION_HISTORY_START_INDEX
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.ManageGiftCardActionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder class responsible for providing methods that unify executing GQL calls through
 * GiftCardsGQLService and especially processing and simplifying responses with appropriate mapping to
 * respective model classes.
 * @property giftCardsService the GiftCardsGQLService
 * @property aemService the AemGQLService
 */
class GQLGiftCardsBuilder @Inject constructor(
    private val giftCardsService: GiftCardsGQLService,
    private val aemService: AemGQLService
) {
    companion object {
        const val GIFT_CARD_AEM_FAQS_QUERY_NAME = "faq"
        const val GIFT_CARD_AEM_FAQS_CATEGORIES_FILTER_NAME = "categories"
        const val GIFT_CARD_AEM_FAQS_FILTER_EXPRESSION = "faq:gift-card"
    }

    /**
     * Retrieves gift cards associated with current user's account.
     * @param customerId customer id
     * @param email customer's email
     * @return Either<GiftCardsModel, ApiError> if successful returns list of
     * available gift cards mapped to GiftCardModel.
     * If failed, returns ApiError mapped from GQL error.
     * Edge case: Its possible gift cards list could be empty though the result is successful.
     * Need to account for this in the feature.
     */
    suspend fun buildViewGiftCards(
        existingModel: GiftCardsModel?,
        customerId: String,
        email: String?
    ): Either<GiftCardsModel, ApiError> = withContext(Dispatchers.IO) {
        when (val data = giftCardsService.viewGiftCards(customerId, email)) {
            is Either.Success -> {
                Either.Success(
                    mapViewGiftCardsResponseToGiftCardsModel(customerId, data.value.response, existingModel)
                )
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Retrieves new gift cards associated with current user's account.
     * @param customerId the user's customer ID
     * @param email user's email address
     * @return Either<List<GiftCardModel>, ApiError> if successful returns list of
     * available new gift cards mapped to GiftCardModel.
     * If failed, returns ApiError mapped from GQL error.
     */
    suspend fun buildViewNewGiftCards(
        customerId: String,
        email: String?
    ): Either<NewGiftCardsModel, ApiError> = withContext(Dispatchers.IO) {
        when (val data = giftCardsService.viewNewGiftCards(customerId, email)) {
            is Either.Success -> {
                Either.Success(
                    mapViewNewGiftCardsResponseToNewGiftCardsModel(customerId, data.value.response)
                )
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Adds gift card to user's account.
     * @param customerId customer id
     * @param cardDescription optional description
     * @param cardNumber card number
     * @param newSecurityCode optional new security code if user wants
     * @param securityCode current security code
     * @return Either<GiftCardsModel, ApiError> if successful returns list of
     * available gift cards mapped to GiftCardModel.
     * If failed, which maps GQL error to ApiError.
     * Edge case: Its possible gift cards list could be empty though addGiftCard call is successful.
     * If response is successful but gift cards lists is empty or null, app returns ApiError
     */
    suspend fun buildAddGiftCard(
        customerId: String,
        cardDescription: String? = null,
        cardNumber: String,
        newSecurityCode: String? = null,
        securityCode: String
    ): Either<GiftCardsModel, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.addGiftCard(
                customerId,
                cardDescription,
                cardNumber,
                newSecurityCode,
                securityCode
            )
        ) {
            is Either.Success -> {
                val giftCardsModel = mapAddGiftCardResponseToGiftCardModel(customerId, data.value.response)
                if (giftCardsModel.giftCards.isEmpty().not()) {
                    Either.Success(giftCardsModel)
                } else {
                    Either.Failure(
                        ApiError(
                            data.value.response?.commerce?.payment?.giftcard
                                ?.addCard?.onResponseError?.errors?.firstOrNull()?.message
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Removes a gift card from user's account.
     * @param customerId customer id
     * @param serialNumber card serial number
     * @param cardISO card ISO
     * @return Either<GiftCardsModel, ApiError> if successful returns list of
     * available gift cards mapped to GiftCardModel.
     * If failed, which maps GQL error to ApiError.
     */
    suspend fun buildRemoveGiftCard(
        customerId: String,
        serialNumber: String,
        cardISO: String
    ): Either<GiftCardsModel, ApiError> = withContext(Dispatchers.IO) {
        when (val data = giftCardsService.removeGiftCard(customerId, serialNumber, cardISO)) {
            is Either.Success -> {
                val giftCardsModel = mapRemoveGiftCardResponseToGiftCardModel(
                    customerId = customerId,
                    response = data.value.response
                )
                if (giftCardsModel.giftCards.isEmpty().not()) {
                    Either.Success(giftCardsModel)
                } else {
                    Either.Failure(
                        ApiError(
                            data.value.response?.commerce?.payment?.giftcard
                                ?.removeCard?.onResponseError?.errors?.firstOrNull()?.message
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Reports a gift card as lost
     * @param customerId customer id
     * @param cardISO ISO number of the card
     * @param serialNumber serial number of the card
     * @return Either<LostGiftCardModel?, ApiError> if successful returns
     * LostGiftCardModel.
     * If failed, returns ApiError (which is mapped from GQL error).
     */
    suspend fun buildReportLostGiftCard(
        customerId: String,
        cardISO: String,
        serialNumber: String
    ): Either<LostGiftCardModel?, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.reportLostGiftCard(
                customerId,
                cardISO,
                serialNumber
            )
        ) {
            is Either.Success -> {
                val mappedResponse =
                    mapReportLostGiftCardResponseToLostGiftCardModel(data.value.response)
                if (mappedResponse != null) {
                    Either.Success(mappedResponse)
                } else {
                    Either.Failure(
                        ApiError(
                            data.value.response?.commerce?.payment?.giftcard
                                ?.reportLostCard?.onResponseError?.errors?.firstOrNull()?.message
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Retrieves full gift card number and pin
     * @param customerId customer id
     * @param cardISO ISO number of the card
     * @param securityCode security code of the card
     * @param serialNumber serial number of the card
     * @return Either<HrtGiftCardInfoModel?, ApiError> if successful returns
     * HrtGiftCardInfoModel.
     * If failed, returns ApiError (which is mapped from GQL error).
     */
    suspend fun buildHrtGiftCardInfo(
        customerId: String,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ): Either<HrtGiftCardInfoModel?, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.hrtGiftCardInfo(
                customerId = customerId,
                cardISO = cardISO,
                securityCode = securityCode,
                serialNumber = serialNumber
            )
        ) {
            is Either.Success -> {
                Either.Success(
                    mapHrtGiftCardInfoResponseToHrtGiftCardInfoModel(data.value.response)
                )
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Manages a gift card state Lock/Cancel/Restore
     * @param customerId customer id
     * @param actionType ManageGiftCardActionType
     * @param cardISO ISO number of the card
     * @param securityCode card's security code
     * @param serialNumber serial number of the card
     * @return Either<GiftCardModelBasic?, ApiError> if successful returns
     * LostGiftCardModel.
     * If failed, returns ApiError (which is mapped from GQL error).
     */
    suspend fun buildManageGiftCard(
        customerId: String,
        actionType: ManageGiftCardActionType,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ): Either<GiftCardModelBasic, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.manageGiftCard(
                customerId,
                mapManageGiftCardActionTypeToCommercePaymentGiftCardActionType(actionType),
                cardISO,
                securityCode,
                serialNumber
            )
        ) {
            is Either.Success -> {
                val mappedResponse = mapManageGiftCardResponseToGiftCardModelBasic(data.value.response)
                if (mappedResponse != null) {
                    Either.Success(mappedResponse)
                } else {
                    Either.Failure(
                        ApiError(
                            data.value.response?.commerce?.payment?.giftcard
                                ?.manageCard?.onResponseError?.errors?.firstOrNull()?.message
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Report given new cards as seen
     * @param newCards list of new cards
     * @param customerId customer id
     * @return Either<Boolean, ApiError> if successful returns
     * LostGiftCardModel.
     * If failed, returns ApiError (which is mapped from GQL error).
     */
    suspend fun buildMarkGiftCardsAsSeen(
        newCards: List<GiftCardModelBasic>,
        customerId: String
    ): Either<Boolean, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.markGiftCardsAsSeen(
                newCards,
                customerId
            )
        ) {
            is Either.Success -> {
                val response =
                    data.value.response?.commerce?.payment?.giftcard?.markCardsAsSeen?.onCommercePaymentGiftCardMarkCardsAsSeenSuccess?.success
                if (response != null) {
                    Either.Success(response)
                } else {
                    Either.Failure(
                        ApiError(
                            data.value.response?.commerce?.payment?.giftcard
                                ?.markCardsAsSeen?.onResponseError?.errors?.firstOrNull()?.message
                        )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Retrieves gift card Transaction History.
     * @param customerId customer id
     * @param existingModel existing transactions model
     * @param cardISO the card ISO number
     * @param endDate optional endDate
     * @param offset optional offset
     * @param serialNumber the card serialNumber
     * @param showCurrency optional showCurrency
     * @param startDate optional startDate
     * @return Either<List<GiftCardTransactionModel>, ApiError>
     */
    suspend fun buildGiftCardTransactionHistory(
        customerId: String,
        existingModel: List<GiftCardTransactionModel>?,
        cardISO: String,
        endDate: String? = null,
        offset: Int = 0,
        serialNumber: String,
        showCurrency: Boolean? = null,
        startDate: String? = null
    ): Either<List<GiftCardTransactionModel>, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = giftCardsService.viewGiftCardTransactionHistory(
                customerId = customerId,
                cardISO = cardISO,
                endDate = endDate,
                offset = offset + TRANSACTION_HISTORY_START_INDEX,
                serialNumber = serialNumber,
                showCurrency = showCurrency,
                startDate = startDate
            )
        ) {
            is Either.Success -> {
                val transactions = mapGiftCardTransactionHistoryToGiftCardTransactionsModel(
                    existingModel = existingModel,
                    cardISO = cardISO,
                    serialNumber = serialNumber,
                    offset = offset,
                    response = data.value.response
                )
                if (transactions.isEmpty().not()) {
                    Either.Success(value = transactions)
                } else {
                    Either.Failure(ApiError(message = EMPTY_TRANSACTION_HISTORY_ERROR_MESSAGE))
                }
            }

            is Either.Failure -> Either.Failure(data.reason.toApiError())
        }
    }

    /**
     * Retrieves gift card FAQs.
     * @return Either<List<GiftCardAemFaqItemModel>, ApiError>
     */
    suspend fun buildGiftCardAemFaqs(
        existingModel: List<GiftCardAemFaqItemModel>?
    ): Either<List<GiftCardAemFaqItemModel>, ApiError> =
        withContext(Dispatchers.IO) {
            when (
                val data = aemService.getAemContentByInput(getAemContentInput())
            ) {
                is Either.Success -> {
                    val mappedFaqs = mapGiftCardAemFaqResponseToGiftCardAemFaqItemModel(
                        existingModel,
                        data.value.response
                    )
                    if (mappedFaqs.isNotEmpty()) {
                        Either.Success(
                            value = mappedFaqs
                        )
                    } else {
                        Either.Failure(ApiError(message = "Received empty FAQs list"))
                    }
                }

                is Either.Failure -> Either.Failure(data.reason.toApiError())
            }
        }

    private fun getAemContentInput(): AemContentByQueryNameInput {
        val aemContentByQueryNameFilterExpressionInput = AemContentByQueryNameFilterExpressionInput(
            operator = AemContentByQueryNameFilterExpressionOperator.CONTAINS.toOptional(),
            value = GIFT_CARD_AEM_FAQS_FILTER_EXPRESSION
        )

        val aemContentByQueryNameFilterInput = AemContentByQueryNameFilterInput(
            expressions = listOf(aemContentByQueryNameFilterExpressionInput),
            name = GIFT_CARD_AEM_FAQS_CATEGORIES_FILTER_NAME
        )
        return AemContentByQueryNameInput(
            filters = listOf(aemContentByQueryNameFilterInput).toOptional(),
            queryName = GIFT_CARD_AEM_FAQS_QUERY_NAME
        )
    }

    private fun mapViewGiftCardsResponseToGiftCardsModel(
        customerId: String,
        response: AndroidViewGiftCardsQuery.Data?,
        existingModel: GiftCardsModel?
    ): GiftCardsModel {
        val giftCards = mapViewGiftCardsResponseToGiftCardModel(response)
        return GiftCardsModel(
            customerId = customerId,
            giftCards = giftCards ?: (existingModel?.giftCards ?: emptyList())
        )
    }

    private fun mapViewGiftCardsResponseToGiftCardModel(
        response: AndroidViewGiftCardsQuery.Data?,
    ): List<GiftCardModel>? =
        response?.commerce?.payment?.giftcard
            ?.viewGiftCards?.onCommercePaymentGiftCardViewGiftCardsSuccess?.cards?.edges?.map { edge ->
                edge.node.let {
                    GiftCardModel(
                        cardCurrency = it.cardCurrency,
                        cardCurrencyCode = it.cardCurrencyCode,
                        cardISO = it.cardISO,
                        cardStatus = getMappedGiftCardStatus(it.cardStatus),
                        certificateBalance = it.certificateBalance,
                        certificateExpirationDate = it.certificateExpirationDate?.toString(),
                        hasHoldNotLost = it.hasHoldNotLost,
                        isStoredValue = it.isStoredValue,
                        serialNumber = it.serialNumber
                    )
                }
            }

    private fun mapViewNewGiftCardsResponseToNewGiftCardsModel(
        customerId: String,
        response: AndroidViewNewGiftCardsQuery.Data?
    ): NewGiftCardsModel {
        val newGiftCards = mapViewNewGiftCardsResponseToNewGiftCardModel(response)
        return NewGiftCardsModel(
            customerId = customerId,
            newGiftCards = newGiftCards ?: emptyList()
        )
    }

    private fun mapViewNewGiftCardsResponseToNewGiftCardModel(
        response: AndroidViewNewGiftCardsQuery.Data?,
    ): List<NewGiftCardModel>? =
        response?.commerce?.payment?.giftcard
            ?.viewGiftCards?.onCommercePaymentGiftCardViewGiftCardsSuccess?.cards?.edges?.map { edge ->
                edge.node.let {
                    NewGiftCardModel(
                        cardCurrency = it.cardCurrency,
                        cardCurrencyCode = it.cardCurrencyCode,
                        cardISO = it.cardISO,
                        certificateBalance = it.certificateBalance,
                        certificateExpirationDate = it.certificateExpirationDate?.toString(),
                        message = it.entryGreetingMessage?.body.getOrDefault(),
                        senderName = it.senderName.getOrDefault(),
                        serialNumber = it.serialNumber,
                        cardSeen = false
                    )
                }
            }

    private fun mapAddGiftCardResponseToGiftCardModel(
        customerId: String,
        response: AndroidAddGiftCardMutation.Data?,
    ): GiftCardsModel {
        val giftCards =
            response?.commerce?.payment?.giftcard
                ?.addCard?.onCommercePaymentGiftCardAddCardSuccess?.cards?.edges?.map { edge ->
                    edge.node.let {
                        GiftCardModel(
                            cardCurrency = it.cardCurrency,
                            cardCurrencyCode = it.cardCurrencyCode,
                            cardISO = it.cardISO,
                            cardStatus = getMappedGiftCardStatus(it.cardStatus),
                            certificateBalance = it.certificateBalance,
                            certificateExpirationDate = it.certificateExpirationDate?.toString(),
                            hasHoldNotLost = it.hasHoldNotLost,
                            isStoredValue = it.isStoredValue,
                            serialNumber = it.serialNumber
                        )
                    }
                }
        return GiftCardsModel(customerId = customerId, giftCards = giftCards ?: emptyList())
    }

    private fun mapReportLostGiftCardResponseToLostGiftCardModel(
        response: AndroidReportLostGiftCardMutation.Data?
    ) = response?.commerce?.payment?.giftcard
        ?.reportLostCard?.onCommercePaymentGiftCardReportLostCardResponseSuccess?.let {
            LostGiftCardModel(
                cardISO = it.cardISO,
                serialNumber = it.serialNumber,
            )
        }

    private fun mapRemoveGiftCardResponseToGiftCardModel(
        customerId: String,
        response: AndroidRemoveGiftCardMutation.Data?
    ): GiftCardsModel {
        val giftCards = response?.commerce?.payment?.giftcard
            ?.removeCard?.onCommercePaymentGiftCardRemoveCardSuccess?.cards?.edges?.map { edge ->
                edge.node.let {
                    GiftCardModel(
                        cardCurrency = it.cardCurrency,
                        cardCurrencyCode = it.cardCurrencyCode,
                        cardISO = it.cardISO,
                        cardStatus = getMappedGiftCardStatus(it.cardStatus),
                        certificateBalance = it.certificateBalance,
                        certificateExpirationDate = it.certificateExpirationDate?.toString(),
                        hasHoldNotLost = it.hasHoldNotLost,
                        isStoredValue = it.isStoredValue,
                        serialNumber = it.serialNumber,
                    )
                }
            }
        return GiftCardsModel(customerId = customerId, giftCards = giftCards ?: emptyList())
    }

    private fun mapHrtGiftCardInfoResponseToHrtGiftCardInfoModel(
        response: AndroidHrtGiftCardInfoQuery.Data?
    ) = response?.commerce?.payment?.giftcard
        ?.hrtGiftCardInfo?.onHrtCommercePaymentGiftCardInfoSuccess?.let {
            HrtGiftCardInfoModel(
                cardNumber = it.cardNumber,
                securityCode = it.securityCode
            )
        }

    private fun mapManageGiftCardResponseToGiftCardModelBasic(
        response: AndroidManageGiftCardMutation.Data?
    ) = response?.commerce?.payment?.giftcard
        ?.manageCard?.onCommercePaymentGiftCardManageCardResponseSuccess?.let {
            GiftCardModelBasic(
                cardISO = it.cardISO,
                certificateBalance = it.certificateBalance,
                serialNumber = it.serialNumber
            )
        }

    private fun mapManageGiftCardActionTypeToCommercePaymentGiftCardActionType(action: ManageGiftCardActionType) =
        when (action) {
            ManageGiftCardActionType.CANCEL -> CommercePaymentGiftCardActionType.CANCEL
            ManageGiftCardActionType.HOLD -> CommercePaymentGiftCardActionType.HOLD
            ManageGiftCardActionType.REPORT -> CommercePaymentGiftCardActionType.REPORT
            ManageGiftCardActionType.RESTORE -> CommercePaymentGiftCardActionType.RESTORE
        }

    private fun getMappedGiftCardStatus(status: CommercePaymentGiftCardStatus?) =
        status?.let {
            when (it.rawValue) {
                CommercePaymentGiftCardStatus.ACTIVE.toString() -> GiftCardStatus.ACTIVE
                CommercePaymentGiftCardStatus.CANCELED.toString() -> GiftCardStatus.CANCELED
                CommercePaymentGiftCardStatus.CANCELLED_FOR_REMITTANCE.toString() ->
                    GiftCardStatus.CANCELLED_FOR_REMITTANCE

                CommercePaymentGiftCardStatus.DEAD.toString() -> GiftCardStatus.DEAD
                CommercePaymentGiftCardStatus.EXPIRED.toString() -> GiftCardStatus.EXPIRED
                CommercePaymentGiftCardStatus.FRAUD.toString() -> GiftCardStatus.FRAUD
                CommercePaymentGiftCardStatus.INACTIVE.toString() -> GiftCardStatus.INACTIVE
                CommercePaymentGiftCardStatus.ON_HOLD.toString() -> GiftCardStatus.ON_HOLD
                CommercePaymentGiftCardStatus.REISSUED.toString() -> GiftCardStatus.REISSUED
                else -> GiftCardStatus.UNKNOWN
            }
        } ?: GiftCardStatus.UNKNOWN

    private fun mapGiftCardTransactionHistoryToGiftCardTransactionsModel(
        existingModel: List<GiftCardTransactionModel>?,
        cardISO: String,
        serialNumber: String,
        offset: Int,
        response: AndroidGiftCardTransactionHistoryQuery.Data?
    ): List<GiftCardTransactionModel> {
        val cardKey = cardISO + serialNumber
        val transactionModels = buildList {
            response?.commerce
                ?.payment
                ?.giftcard
                ?.certificateTransactionHistory
                ?.onCommercePaymentGiftCardCertificateTransactionHistorySuccess
                ?.transactionHistory?.edges?.forEachIndexed { index, edge ->
                    add(
                        with(edge.node) {
                            val position = if (offset < MAX_TRANSACTIONS_PER_BATCH) index else offset + index
                            val model = existingModel?.find {
                                it.cardKey == cardKey && it.position == position
                            }
                            GiftCardTransactionModel(
                                cardKey = cardKey,
                                position = position,
                                amount = amount.getOrDefault(model?.amount),
                                storeName = storeName.getOrDefault(model?.storeName),
                                transactionLocalDate = transactionLocalDate.toString().getOrDefault(
                                    model?.transactionLocalDate
                                ),
                                transactionLocalTime = transactionLocalTime.toString().getOrDefault(
                                    model?.transactionLocalTime
                                )
                            )
                        }
                    )
                }
        }
        return transactionModels
    }

    private fun mapGiftCardAemFaqResponseToGiftCardAemFaqItemModel(
        existingModel: List<GiftCardAemFaqItemModel>?,
        response: AndroidAemContentQuery.Data?
    ): List<GiftCardAemFaqItemModel> {
        val contentText = response?.content?.aemContentByQueryName?.onAemContentByQueryNameResponseSuccess?.content
        val faqs = GsonObject.fromJson(
            GsonObject.convertObjectToJson(contentText),
            GiftCardAemFaqResponseModel::class.java
        )
        val faqItemModels = faqs?.faqsResponse?.faqItems?.map {
            GiftCardAemFaqItemModel(
                question = it.question,
                answer = it.answer.plainText,
                order = it.order
            )
        }?.sortedBy { it.order }
        return faqItemModels ?: (existingModel?.sortedBy { it.order } ?: emptyList())
    }
}
