package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModelBasic
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.giftcards.observeNewGiftCards
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

data class NewGiftCardsPromptResult(
    val cardToShow: NewGiftCardModel,
    val cardsToMarkAsSeen: List<GiftCardModelBasic>,
    val emailAddress: String?
)

/**
 * Finds unseen new gift cards for the current user.
 * Does NOT mark cards as seen — caller must call [GetGiftCardsUseCase.markGiftCardsAsSeen]
 * after sending the navigation event.
 */
class CheckForNewGiftCardsUseCase @Inject constructor(
    private val giftCardsUseCase: GetGiftCardsUseCase,
    private val userInfoRepository: UserRepository,
    private val authManager: AuthManager,
) {

    @SuppressWarnings("ReturnCount")
    suspend operator fun invoke(): NewGiftCardsPromptResult? {
        val userInfoModel = userInfoRepository.userInfo
            .observeUser()
            .filterSignedIn(authManager)
            .filterSuccessfulValues()
            .firstOrNull()
            ?: return null

        val emailAddress = userInfoModel.emails.primaryOrFirst()?.emailAddress
        val loadingState = giftCardsUseCase.viewNewGiftCards(
            email = emailAddress.getOrDefault()
        ).observeNewGiftCards().filterTerminalValues().first()

        if (!loadingState.isSuccess) return null

        val unseenCards = loadingState.successValue()
            ?.newGiftCards
            ?.filter { !it.cardSeen }
            ?.takeIf { it.isNotEmpty() }
            ?: return null

        return NewGiftCardsPromptResult(
            cardToShow = unseenCards[unseenCards.size - 1],
            cardsToMarkAsSeen = unseenCards.map { card ->
                GiftCardModelBasic(
                    cardISO = card.cardISO,
                    serialNumber = card.serialNumber,
                )
            },
            emailAddress = emailAddress.getOrDefault()
        )
    }
}
