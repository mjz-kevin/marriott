package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository
import com.marriott.mrt.v10.core.repositories.giftcards.observeGiftCards
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.ManageGiftCardActionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Use case to fetch gift cards associated with the current user
 * This use case return a Flow emitting LoadingState with gift card models
 * @property giftCardsRepository, the repository that can provide available gift cards
 */
@Singleton
class GetGiftCardsUseCase @Inject constructor(
    private val giftCardsRepository: GiftCardsRepository,
    private val userRepository: UserRepository,
) {
    /**
     * Invokes the use case to fetch gift cards associated with the current user
     */
    operator fun invoke() =
        userRepository
            .userEmailAddress()
            .map(giftCardsRepository::viewGiftCards)

    fun viewGiftCards(email: String?): Flow<LoadingState<GiftCardsModel>> =
        giftCardsRepository
            .viewGiftCards(email)
            .observeGiftCards()

    /**
     * Force a fresh reload of gift cards data.
     */
    fun forceUpdateGiftCards(email: String?) {
        giftCardsRepository.viewGiftCards(email).forceUpdate()
    }

    /**
     * Fetch new cards added to customer account
     */
    fun viewNewGiftCards() =
        @OptIn(ExperimentalCoroutinesApi::class)
        userRepository
            .userEmailAddress()
            .mapLatest(giftCardsRepository::viewNewGiftCards)

    /**
     * Fetch new cards added to customer account
     */
    fun viewNewGiftCards(email: String?) = giftCardsRepository.viewNewGiftCards(email)

    /**
     * Fetches the details of a gift card matching the given serial number, filters for
     * successful responses, and returns the first gift card whose serial number matches
     * the provided [serialNo].
     *
     * @param serialNo The serial number of the gift card to fetch.
     * @return The matching [GiftCardModel] if found, or `null` if no gift card with the given
     * serial number exists.
     */
    fun fetchGiftCardDetails(serialNo: String): Flow<GiftCardModel?> {
        @OptIn(ExperimentalCoroutinesApi::class)
        return invoke()
            .flatMapLatest(MRTCustomerModelState<GiftCardsModel>::observeGiftCards)
            .filterSuccessfulValues() // only success values flow through
            .mapLatest {
                it.giftCards.firstOrNull { giftCard ->
                    giftCard.serialNumber == serialNo
                }
            }
    }

    /**
     * Report a gift card as lost or stolen.
     *
     * @param cardIso The ISO code of the gift card to report.
     * @param serialNo The serial number of the gift card to report.
     * @return a LoadingState indicating the success or failure of the report operation.
     */
    suspend fun reportLostOrStolenGiftCard(
        cardIso: String,
        serialNo: String
    ) = giftCardsRepository.reportLostGiftCard(cardIso, serialNo)

    /**
     * This function removes card from the list ,by passing the
     * gift card's ISO code and serial number.
     *
     * @param cardIso The ISO code of the gift card to remove.
     * @param serialNo The serial number of the gift card to remove.
     * @return a LoadingState indicating the success or failure of the remove operation.
     */
    fun removeGiftCard(
        cardIso: String,
        serialNo: String
    ) = giftCardsRepository.removeGiftCard(serialNo, cardIso)

    /**
     * Manage gift card i.e. lock/restore/cancel/report fraud
     *
     * @param actionType ManageGiftCardActionType
     * @param cardISO The ISO code of the gift card to report.
     * @param securityCode optional security code
     * @param serialNumber The serial number of the gift card to report.
     * @return a LoadingState indicating the success or failure of the report operation.
     */
    suspend fun manageGiftCard(
        actionType: ManageGiftCardActionType,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ) = giftCardsRepository.manageGiftCard(
        actionType,
        cardISO,
        securityCode,
        serialNumber
    )

    /**
     * Mark new gift cards as seen
     *
     * @param newCards list of new gift cards
     * @return a LoadingState indicating the success or failure of the report operation.
     */
    suspend fun markGiftCardsAsSeen(
        newCards: List<GiftCardModelBasic>,
    ) = giftCardsRepository.markGiftCardsAsSeen(newCards)

    /**
     * This function adds a gift card by passing the
     * gift card's number and security code.
     *
     * @param cardNumber The number of the gift card.
     * @param securityCode The PIN of the gift card.
     * @return a loadingState indicating the success or failure of the add gift card.
     */
    fun addGiftCard(cardNumber: String, securityCode: String) =
        giftCardsRepository.addGiftCard(cardNumber = cardNumber, securityCode = securityCode)

    suspend fun hrtGiftCardInfo(
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ) = giftCardsRepository.hrtGiftCardInfo(
        cardISO = cardISO,
        securityCode = securityCode,
        serialNumber = serialNumber
    )

    /**
     * Retrieves gift card transactions
     *
     * @param cardISO ISO of the gift card.
     * @param serialNumber serial number of the gift card.
     * @param offset offset to from which next batch of transactions to be fetched.
     * @return a flow of loadingState indicating the success or failure of the giftCardTransactionHistory API.
     */
    fun giftCardTransactionHistory(cardISO: String, serialNumber: String, offset: Int) =
        giftCardsRepository.giftCardTransactionHistory(
            cardISO = cardISO,
            serialNumber = serialNumber,
            offset = offset
        )

    /**
     * Retrieves gift card FAQs
     *
     * @return a flow of loadingState indicating the success or failure
     */
    fun getGiftCardFaqs() = giftCardsRepository.giftCardAemFaqs()
}
