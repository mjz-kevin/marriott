package com.marriott.mrt.v10.core.repositories.giftcards

import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardAemFaqsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardTransactionsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.GiftCardsDao
import com.marriott.mrt.v10.core.persistence.daos.gift_cards.NewGiftCardsDao
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqItemModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardsModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NOW
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_THIRTY_MINUTES
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWELVE_HOURS
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.dynamicCachePolicy
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.GIFT_CARD_LIST_EXPIRE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.GIFT_CARD_LIST_REFRESH
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.GIFT_CARD_TNX_REFRESH
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.GIFT_CARD_TXN_EXPIRE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.LOYALTY_AEM_CONTENT_EXPIRE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.LOYALTY_AEM_CONTENT_REFRESH
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.NEW_GIFT_CARD_NOTIFICATION_EXPIRE
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository.Companion.NEW_GIFT_CARD_NOTIFICATION_REFRESH
import com.marriott.mrt.v10.core.repositories.observeList
import com.marriott.mrt.v10.core.repositories.updateRemote
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.ManageGiftCardActionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Observer for fetching Gift cards associated with the customer (GiftCardsModel)
 */
fun MRTModelState<GiftCardsModel>.observeGiftCards(): Flow<LoadingState<GiftCardsModel>> = observe(
    dynamicCachePolicy(GIFT_CARD_LIST_EXPIRE),
    dynamicCachePolicy(GIFT_CARD_LIST_REFRESH)
)

/**
 * Observer for fetching New Gift cards associated with the customer (NewGiftCardModel)
 */
fun MRTModelState<NewGiftCardsModel>.observeNewGiftCards(): Flow<LoadingState<NewGiftCardsModel>> = observe(
    dynamicCachePolicy(NEW_GIFT_CARD_NOTIFICATION_EXPIRE),
    dynamicCachePolicy(NEW_GIFT_CARD_NOTIFICATION_REFRESH)
)

/**
 * Observer for fetching transactions of a specific gift card
 */
fun MRTModelState<List<GiftCardTransactionModel>>.observeGiftCardTransactions(): Flow<LoadingState<List<GiftCardTransactionModel>>> =
    observeList(
        dynamicCachePolicy(GIFT_CARD_TXN_EXPIRE),
        dynamicCachePolicy(GIFT_CARD_TNX_REFRESH),
        null
    )

/**
 * Observer for fetching gift card AEM Faqs
 */
fun MRTModelState<List<GiftCardAemFaqItemModel>>.observeGiftCardAemFaqs(): Flow<LoadingState<List<GiftCardAemFaqItemModel>>> =
    observeList(
        dynamicCachePolicy(LOYALTY_AEM_CONTENT_EXPIRE),
        dynamicCachePolicy(LOYALTY_AEM_CONTENT_REFRESH),
        null
    )

/**
 * GiftCardsRepository
 * @property authManager the AuthManager instance to provide customerId
 * @property builder the GQLGiftCardsBuilder instance
 * @property giftCardsDao GiftCardsDao
 * @property mrtModelStateManager MRTModelStateManager
 */
@Singleton
class GiftCardsRepository @Inject constructor(
    private val authManager: AuthManager,
    private val builder: GQLGiftCardsBuilder,
    private val giftCardsDao: GiftCardsDao,
    private val giftCardTransactionsDao: GiftCardTransactionsDao,
    private val giftCardAemFaqsDao: GiftCardAemFaqsDao,
    private val newGiftCardsDao: NewGiftCardsDao,
    private val mrtModelStateManager: MRTModelStateManager
) {
    companion object {
        const val MAX_TRANSACTIONS_PER_BATCH = 10
        const val TRANSACTION_HISTORY_START_INDEX = 1

        var GIFT_CARD_LIST_EXPIRE: Long = CACHE_EXP_THIRTY_MINUTES
        var GIFT_CARD_LIST_REFRESH: Long = CACHE_EXP_ONE_WEEK
        var GIFT_CARD_TXN_EXPIRE: Long = CACHE_EXP_NOW
        var GIFT_CARD_TNX_REFRESH: Long = CACHE_EXP_NOW
        var NEW_GIFT_CARD_NOTIFICATION_EXPIRE: Long = CACHE_EXP_NOW
        var NEW_GIFT_CARD_NOTIFICATION_REFRESH: Long = CACHE_EXP_NOW
        var LOYALTY_AEM_CONTENT_EXPIRE: Long = CACHE_EXP_TWELVE_HOURS
        var LOYALTY_AEM_CONTENT_REFRESH: Long = CACHE_EXP_TWELVE_HOURS

        const val EMPTY_TRANSACTION_HISTORY_ERROR_MESSAGE = "Received empty transaction history"
    }

    /**
     * view gift cards
     * @param emailAddress
     * @return MRTCustomerModelState which if successful contains the list of
     * GiftCardsModel, otherwise Error.
     */
    fun viewGiftCards(
        emailAddress: String?
    ) = mrtModelStateManager.mrtCustomerModelState(
        model = giftCardsDao::giftCardsFlow,
        modelBuilder = { existingModel, customerId ->
            builder.buildViewGiftCards(existingModel, customerId, emailAddress)
        },
        persist = giftCardsDao::insert,
        cacheKey = "GiftCardsModel"
    )

    /**
     * view gift cards
     * @param emailAddress
     * @return MRTCustomerModelState which if successful contains the list of
     * NewGiftCardsModel, otherwise Error.
     */
    fun viewNewGiftCards(
        emailAddress: String?
    ) = mrtModelStateManager.mrtCustomerModelState(
        model = newGiftCardsDao::newGiftCardsFlow,
        modelBuilder = { _, customerId ->
            builder.buildViewNewGiftCards(customerId, emailAddress)
        },
        persist = newGiftCardsDao::insert,
        cacheKey = "NewGiftCardsModel"
    )

    /**
     * Removes gift card
     * @param serialNumber card serial number
     * @param cardISO current ISO number
     * @return a flow of LoadingState, which if successful contains the list of
     * updated gift cards associated with current user account, otherwise failure..
     */
    fun removeGiftCard(
        serialNumber: String,
        cardISO: String,
    ) = updateRemote(
        updateRemote = {
            builder.buildRemoveGiftCard(
                authManager.customerIdOrEmpty,
                serialNumber,
                cardISO
            ).mapSuccess { it }
        },
        updateLocal = {
            giftCardsDao.updateGiftCardsModel(it.customerId, it.giftCards)
            Either.Success(it).mapSuccess {}
        }
    )

    /**
     * Adds Gift Card
     * @param cardDescription optional description
     * @param cardNumber card number
     * @param newSecurityCode optional new security code if user wants
     * @param securityCode current security code
     * @return a flow of LoadingState, which if successful contains the list of
     * gift cards associated with current user account along with newly added card, otherwise failure..
     */
    fun addGiftCard(
        cardDescription: String? = null,
        cardNumber: String,
        newSecurityCode: String? = null,
        securityCode: String
    ) = updateRemote(
        updateRemote = {
            builder.buildAddGiftCard(
                authManager.customerIdOrEmpty,
                cardDescription,
                cardNumber,
                newSecurityCode,
                securityCode
            ).mapSuccess { it }
        },
        updateLocal = {
            giftCardsDao.updateGiftCardsModel(it.customerId, it.giftCards)
            Either.Success(it).mapSuccess {}
        }
    )

    /**
     * Reports a card as lost
     * @param cardISO ISO number of the card
     * @param serialNumber serial number of the card
     * @return LoadingState, which if successful contains LostGiftCardModel,
     * otherwise failure..
     */
    suspend fun reportLostGiftCard(
        cardISO: String,
        serialNumber: String
    ) = builder.buildReportLostGiftCard(
        customerId = authManager.customerIdOrEmpty,
        cardISO = cardISO,
        serialNumber = serialNumber
    ).mapToLoadingState()

    /**
     * Retrieves Hrt Gift Card Info
     * @param cardISO ISO number of the card
     * @param securityCode optional security code
     * @param serialNumber serial number of the card
     * @return LoadingState, which if successful contains full card number and pin,
     * otherwise error.
     */
    suspend fun hrtGiftCardInfo(
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ) = builder.buildHrtGiftCardInfo(
        authManager.customerIdOrEmpty,
        cardISO,
        securityCode,
        serialNumber
    ).mapToLoadingState()

    /**
     * Retrieves Gift Card Transaction History
     * @param cardISO the card ISO number
     * @param endDate the end date of the giftCard (format: yyyy-MM-dd example: 2023-01-01), optional
     * @param offset transactions starting from
     * @param serialNumber the card serialNumber
     * @param showCurrency optional showCurrency
     * @param startDate the start date of the giftCard (format: yyyy-MM-dd example: 2023-01-01), optional
     * @return MRTModelState, which if successful contains the list of Gift Card TransactionHistory
     * associated with current user account, otherwise failure..*/
    fun giftCardTransactionHistory(
        cardISO: String,
        endDate: String? = null,
        offset: Int = 0,
        serialNumber: String,
        showCurrency: Boolean? = null,
        startDate: String? = null
    ): MRTModelState<List<GiftCardTransactionModel>> = mrtModelStateManager.mrtModelStateList(
        sort = { it },
        model = {
            giftCardTransactionsDao.giftCardTransactionsFlow(
                cardKey = cardISO + serialNumber,
                offset = offset
            )
        },
        modelBuilder = { existingModel ->
            builder.buildGiftCardTransactionHistory(
                customerId = authManager.customerIdOrEmpty,
                existingModel = existingModel,
                cardISO = cardISO,
                endDate = endDate,
                offset = offset,
                serialNumber = serialNumber,
                showCurrency = showCurrency,
                startDate = startDate
            )
        },
        persist = giftCardTransactionsDao::insert,
        cacheKey = "GiftCardTransactionModel${cardISO + serialNumber + offset}"
    )

    /**
     * Manage gift card's state Lock/Cancel/Restore
     * @param actionType ManageGiftCardActionType
     * @param cardISO ISO number of the card
     * @param securityCode card's security code
     * @param serialNumber serial number of the card
     * @return LoadingState which if successful contains GiftCardModelBasic,
     * otherwise failure..
     */
    suspend fun manageGiftCard(
        actionType: ManageGiftCardActionType,
        cardISO: String,
        securityCode: String? = null,
        serialNumber: String
    ) = builder.buildManageGiftCard(
        customerId = authManager.customerIdOrEmpty,
        actionType = actionType,
        cardISO = cardISO,
        securityCode = securityCode,
        serialNumber = serialNumber
    ).mapToLoadingState()

    /**
     * Report given new cards as seen
     * @param newCards list of new cards
     * @return LoadingState which if successful contains true,
     * otherwise failure.
     */
    suspend fun markGiftCardsAsSeen(
        newCards: List<GiftCardModelBasic>
    ): LoadingState<Boolean> {
        val newGiftCardsSeen = newGiftCardsDao.newGiftCardsFlow(authManager.customerIdOrEmpty)
            .firstOrNull()
            ?.newGiftCards
            ?.map { it.copy(cardSeen = true) }
            ?: return LoadingState.Error()

        // mark new cards as seen in local cache
        // do not show bottom sheet again within cache expiry time
        newGiftCardsDao.updateGiftCardsAsSeen(authManager.customerIdOrEmpty, newGiftCardsSeen)
        return builder.buildMarkGiftCardsAsSeen(
            newCards = newCards,
            customerId = authManager.customerIdOrEmpty
        ).mapToLoadingState()
    }

    /**
     * Retrieves Gift Card FAQs from AEM
     * @return MRTModelState, which if successful contains the list of Gift Card FAQs,
     * otherwise failure..*/
    fun giftCardAemFaqs(): MRTModelState<List<GiftCardAemFaqItemModel>> = mrtModelStateManager.mrtModelStateList(
        sort = { it },
        model = {
            giftCardAemFaqsDao.giftCardAemFaqsFlow()
        },
        modelBuilder = { existingModel ->
            builder.buildGiftCardAemFaqs(existingModel)
        },
        persist = giftCardAemFaqsDao::insert,
        cacheKey = "GiftCardAemFaqs"
    )

    /**
     * Deletes gift card  related data upon user sign-out.
     */
    suspend fun signOut() {
        giftCardsDao.clearAll()
        newGiftCardsDao.clearAll()
        giftCardTransactionsDao.clearAll()
        giftCardAemFaqsDao.clearAll()
    }
}
