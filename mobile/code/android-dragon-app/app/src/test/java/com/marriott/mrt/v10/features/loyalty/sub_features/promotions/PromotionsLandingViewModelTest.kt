package com.marriott.mrt.v10.features.loyalty.sub_features.promotions

import android.content.Context
import android.content.SharedPreferences
import android.view.View
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PastPromotionItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PromotionLandingCategoryHeaderItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsLandingAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsLandingViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model.PromotionsState
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale
import javax.inject.Named

class PromotionsLandingViewModelTest :
    MarriottBaseViewModelTest<PromotionsState, PromotionEvents, PromotionsLandingViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: PromotionsLandingAnalytics = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val demRepository: DEMContentRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val recentlyViewedTileItemActions: RecentlyViewedTileItemActions = mockk()
    private val mbopUtils: MbopUtils = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val view = View(context)

    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)
    override fun viewModelProvider() = PromotionsLandingViewModel(
            userRepository, wishlistRepository, dateResolver, mrtContentResolver, analytics,
            actionableShareAnalytics, featureFlagRepository, demRepository, propertyRepository,
            recentViewedRepository, mbopUtils, authManager, sharedPrefs
    )

    override fun setup() {
        super.setup()
        mockkObject(RewardLevelTypes)
        mockkObject(LevelType)
        mockkObject(PromotionUtils)
        mockkObject(LocaleManager)
        mockkObject(ActionableSharingUtils)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US
        every { authManager.customerIdOrEmpty } returns "customerId"
        setupFeatureFlagsMock()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then expect initial state default value`() {
        //given
        setupViewModel()

        //when
        val promotionState = viewModel.buildInitialState()

        //then
        promotionState.promotionList.isEmpty().isTrue()
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when New Promotions & Registered Promotions are empty then expect Past Promotions along with other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        setupUserDataMock(promotions = listOf(buildPastPromotionModel()))
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //Trending Offers
        val trendingOffer = promotionList[0] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[1] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).itemCode isEqualTo "nycmq"
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Wishlist Offers
        val wishlistOffer = promotionList[2] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).propertyCode isEqualTo "nycmq"
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Past Promotion
        val pastPromotionHeader = promotionList[3] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[4] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when New Promotions are available & Registered Promotion is empty then expect New Promotions along with Past Promotions & other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        setupUserDataMock(
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //New Promotions
        val newPromotion = promotionList[0] as CarouselBaseTileListItem
        newPromotion.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS
        newPromotion.carouselTileList?.isNotEmpty() isEqualTo true
        (newPromotion.carouselTileList?.get(0) as PromotionTileItem).promotionId isEqualTo "1"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).imageUrl isEqualTo "https://www.image_url.com"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).body isEqualTo "shortDescription"

        //Trending Offers
        val trendingOffer = promotionList[1] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[2] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).itemCode isEqualTo "nycmq"
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Wishlist Offers
        val wishlistOffer = promotionList[3] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).propertyCode isEqualTo "nycmq"
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Past Promotion
        val pastPromotionHeader = promotionList[4] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[5] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when Registered Promotions are available & New Promotion is empty then expect Registered Promotions along with Past Promotions & other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                promotions = listOf(
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()

        //Current Promotions
        val currentPromotionHeader = promotionList[0] as PromotionLandingCategoryHeaderItem
        currentPromotionHeader.promotionCategoryHeader isEqualTo "Current Promotions"
        val registeredPromotionInProgress = promotionList[1] as RegisteredPromotionInProgressItem
        val registeredPromotionNotInProgress =
                promotionList[2] as RegisteredPromotionNotInProgressItem
        registeredPromotionInProgress.promotionId isEqualTo "2"
        registeredPromotionInProgress.promotionImageUrl isEqualTo "https://www.image_url.com"
        registeredPromotionInProgress.promotionBody isEqualTo "description"
        registeredPromotionInProgress.promotionNoOfStay isEqualTo "20 of 10 Stays"
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_member_level_10
        registeredPromotionNotInProgress.promotionId isEqualTo "3"
        registeredPromotionNotInProgress.promotionImageUrl isEqualTo "https://www.image_url.com"

        //Trending Offers
        val trendingOffer = promotionList[3] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[4] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).itemCode isEqualTo "nycmq"
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Wishlist Offers
        val wishlistOffer = promotionList[5] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).propertyCode isEqualTo "nycmq"
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Past Promotion
        val pastPromotionHeader = promotionList[6] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[7] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when all the promotions are available then expect All Promotions along with other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //New Promotions
        val newPromotion = promotionList[0] as CarouselBaseTileListItem
        newPromotion.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS
        newPromotion.carouselTileList?.isNotEmpty() isEqualTo true
        (newPromotion.carouselTileList?.get(0) as PromotionTileItem).promotionId isEqualTo "1"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).imageUrl isEqualTo "https://www.image_url.com"

        //Current Promotions
        val currentPromotionHeader = promotionList[1] as PromotionLandingCategoryHeaderItem
        currentPromotionHeader.promotionCategoryHeader isEqualTo "Current Promotions"
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        val registeredPromotionNotInProgress =
                promotionList[3] as RegisteredPromotionNotInProgressItem
        registeredPromotionInProgress.promotionId isEqualTo "2"
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_member_level_10
        registeredPromotionNotInProgress.promotionId isEqualTo "3"
        registeredPromotionNotInProgress.promotionImageUrl isEqualTo "https://www.image_url.com"

        //Trending Offers
        val trendingOffer = promotionList[4] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[5] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).itemCode isEqualTo "nycmq"
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Wishlist Offers
        val wishlistOffer = promotionList[6] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).propertyCode isEqualTo "nycmq"
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Past Promotion
        val pastPromotionHeader = promotionList[7] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[8] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when all the promotions are available & HURDLE_CODE = {nights} then expect All Promotions along with other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.PROMOTIONS_NIGHTS_MAXIMUM, any<Short>()
            )
        } returns "20 NIGHTS MAXIMUM"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "nights"
                    )
            )
        } returns true
        setupUserDataMock(
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel("nights"),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //New Promotions
        val newPromotion = promotionList[0] as CarouselBaseTileListItem
        newPromotion.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS
        newPromotion.carouselTileList?.isNotEmpty() isEqualTo true
        (newPromotion.carouselTileList?.get(0) as PromotionTileItem).promotionId isEqualTo "1"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).imageUrl isEqualTo "https://www.image_url.com"

        //Current Promotions
        val currentPromotionHeader = promotionList[1] as PromotionLandingCategoryHeaderItem
        currentPromotionHeader.promotionCategoryHeader isEqualTo "Current Promotions"
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        val registeredPromotionNotInProgress =
                promotionList[3] as RegisteredPromotionNotInProgressItem
        registeredPromotionInProgress.promotionId isEqualTo "2"
        registeredPromotionInProgress.promotionNoOfStay isEqualTo "20 NIGHTS MAXIMUM"
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_member_level_10
        registeredPromotionNotInProgress.promotionId isEqualTo "3"

        //Trending Offers
        val trendingOffer = promotionList[4] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[5] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).itemCode isEqualTo "nycmq"
        (
                recentlyViewedOffer.carouselTileList?.get(
                        0
                ) as RecentlyViewedTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Wishlist Offers
        val wishlistOffer = promotionList[6] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).propertyCode isEqualTo "nycmq"
        (
                wishlistOffer.carouselTileList?.get(
                        0
                ) as WishlistPropertyTileItem
                ).title isEqualTo "New York Marriott Marquis"

        //Past Promotion
        val pastPromotionHeader = promotionList[7] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[8] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when all the promotions are available & Recent properties more than 7 then expect All Promotions along with other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock(
                isMoreThanSevenProperties = true,
                propertyList = listOf(
                        "nycmq",
                        "MCOWC",
                        "LASCO",
                        "nycmr",
                        "MCOWD",
                        "LASCP",
                        "nycms",
                        "MCOWE"
                )
        )

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //New Promotions
        val newPromotion = promotionList[0] as CarouselBaseTileListItem
        newPromotion.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS
        newPromotion.carouselTileList?.isNotEmpty() isEqualTo true
        (newPromotion.carouselTileList?.get(0) as PromotionTileItem).promotionId isEqualTo "1"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).imageUrl isEqualTo "https://www.image_url.com"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).body isEqualTo "shortDescription"

        //Current Promotions
        val currentPromotionHeader = promotionList[1] as PromotionLandingCategoryHeaderItem
        currentPromotionHeader.promotionCategoryHeader isEqualTo "Current Promotions"
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        val registeredPromotionNotInProgress =
                promotionList[3] as RegisteredPromotionNotInProgressItem
        registeredPromotionInProgress.promotionId isEqualTo "2"
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_member_level_10
        registeredPromotionNotInProgress.promotionId isEqualTo "3"
        registeredPromotionNotInProgress.promotionImageUrl isEqualTo "https://www.image_url.com"

        //Trending Offers
        val trendingOffer = promotionList[4] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[5] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Wishlist Offers
        val wishlistOffer = promotionList[6] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Past Promotion
        val pastPromotionHeader = promotionList[7] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[8] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Suppress("LongMethod")
    @Test
    fun `given viewmodel is initialized when all the promotions are available & Wishlist properties more than 7 then expect All Promotions along with other offers has to be shown`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock(
                isMoreThanSevenProperties = true,
                propertyList = listOf(
                        "nycmq",
                        "MCOWC",
                        "LASCO",
                        "nycmr",
                        "MCOWD",
                        "LASCP",
                        "nycms",
                        "MCOWE"
                )
        )

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        //New Promotions
        val newPromotion = promotionList[0] as CarouselBaseTileListItem
        newPromotion.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS
        newPromotion.carouselTileList?.isNotEmpty() isEqualTo true
        (newPromotion.carouselTileList?.get(0) as PromotionTileItem).promotionId isEqualTo "1"
        (
                newPromotion.carouselTileList?.get(
                        0
                ) as PromotionTileItem
                ).imageUrl isEqualTo "https://www.image_url.com"

        //Current Promotions
        val currentPromotionHeader = promotionList[1] as PromotionLandingCategoryHeaderItem
        currentPromotionHeader.promotionCategoryHeader isEqualTo "Current Promotions"
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        val registeredPromotionNotInProgress =
                promotionList[3] as RegisteredPromotionNotInProgressItem
        registeredPromotionInProgress.promotionId isEqualTo "2"
        registeredPromotionInProgress.promotionNoOfStay isEqualTo "20 of 10 Stays"
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_member_level_10
        registeredPromotionNotInProgress.promotionId isEqualTo "3"
        registeredPromotionNotInProgress.promotionImageUrl isEqualTo "https://www.image_url.com"

        //Trending Offers
        val trendingOffer = promotionList[4] as CarouselBaseTileListItem
        trendingOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS
        trendingOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Recently Viewed Offers
        val recentlyViewedOffer = promotionList[5] as CarouselBaseTileListItem
        recentlyViewedOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU
        recentlyViewedOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Wishlist Offers
        val wishlistOffer = promotionList[6] as CarouselBaseTileListItem
        wishlistOffer.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS
        wishlistOffer.carouselTileList?.isNotEmpty() isEqualTo true

        //Past Promotion
        val pastPromotionHeader = promotionList[7] as PromotionLandingCategoryHeaderItem
        pastPromotionHeader.promotionCategoryHeader isEqualTo "Past Promotions"
        val pastPromotion = promotionList[8] as PastPromotionItem
        pastPromotion.promotionId isEqualTo "4"
        pastPromotion.promotionImageUrl isEqualTo "https://www.image_url.com"
    }

    @Test
    fun `given viewmodel is initialized when user currentLevelType = {SILVER_LIFETIME_MEMBER}  then expect Registered promotion progressDrawable`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                currentLevelType = LevelType.SILVER_LIFETIME_MEMBER,
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_life_time_status_silver_elite_10
    }

    @Test
    fun `given viewmodel is initialized when user currentLevelType = {GOLD_LIFETIME_MEMBER}  then expect Registered promotion progressDrawable`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                currentLevelType = LevelType.GOLD_LIFETIME_MEMBER,
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_life_time_status_gold_elite_10
    }

    @Test
    fun `given viewmodel is initialized when user currentLevelType = {PLATINUM_LIFETIME_MEMBER}  then expect Registered promotion progressDrawable`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                currentLevelType = LevelType.PLATINUM_LIFETIME_MEMBER,
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_life_time_status_platinum_elite_10
    }

    @Test
    fun `given viewmodel is initialized when user currentLevelType = {TITANIUM_LIFETIME_ELITE_MEMBER}  then expect Registered promotion progressDrawable`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                currentLevelType = LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10
    }

    @Test
    fun `given viewmodel is initialized when user currentLevelType = {AMBASSADOR_ACHIEVER_MEMBER}  then expect Registered promotion progressDrawable`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.REG_PROMOTIONS_TITLE
            )
        } returns "Current Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.OLD_PROMOTIONS_TITLE
            )
        } returns "Past Promotions"
        every {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupUserDataMock(
                currentLevelType = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                promotions = listOf(
                        buildNewPromotionModel(),
                        buildRegisteredPromotionInProgressModel(),
                        buildRegisteredPromotionNotInProgressModel(),
                        buildPastPromotionModel()
                )
        )
        setupPromotionOffersMock()

        //when
        setupViewModel()

        //then
        val promotionList = currentState.promotionList
        promotionList.isNotEmpty().isTrue()
        val registeredPromotionInProgress = promotionList[2] as RegisteredPromotionInProgressItem
        registeredPromotionInProgress.progressDrawable isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10
    }

    @Test
    fun `given viewmodel is initialized when clicked on New Promotion details button then expect event trigger for navigation to New Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onNewPromotionDetailsButtonClicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToNewPromotion("PromotionId"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on register promotion button then expect event trigger for navigation to Registered Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onRegisterButtonClicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToRegisteredPromotion("PromotionId", true))
    }

    @Test
    fun `given viewmodel is initialized when clicked on New Promotion tile item then expect event trigger for navigation to New Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onPromotionClicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToNewPromotion("PromotionId"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Past Promotion tile item then expect event trigger for navigation to Past Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onPastPromotionClicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToPastPromotion("PromotionId"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Registered Promotion details button then expect event trigger for navigation to Registered Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onRegisteredPromotionButtonDetailCLicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToRegisteredPromotion("PromotionId", false))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Book stay button then expect event trigger for navigation to Book A Stay screen`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns true
        setupViewModel()

        //when
        viewModel.onBookStayClicked()

        //then
        verifyEvent(PromotionEvents.NavigateToBookAStay(true))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Registered Not In-Progress Promotion details button then expect event trigger for navigation to Registered Not In-Progress Promotion details screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onPromotionNotInProgressButtonDetailCLicked("PromotionId")

        //then
        verifyEvent(PromotionEvents.NavigateToRegisteredNotInProgressPromotion("PromotionId"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Recent Property tile item then expect event trigger for navigation to hotel details screen`() {
        //given
        setupViewModel()
        justRun { analytics.mbopRecentlyViewedActionEvent() }

        //when
        viewModel.onRecentlyViewedItemClicked(RecentViewedRepository.RecentlyViewedType.PROPERTY, "propertyCode", null)

        //then
        verify { analytics.mbopRecentlyViewedActionEvent() }
        verifyEvent(PromotionEvents.NavigateToHotelDetails("propertyCode"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on Wishlist Property tile item then expect event trigger for navigation to hotel details screen`() {
        //given
        setupViewModel()
        justRun { analytics.mbopWishlistActionEvent() }

        //when
        viewModel.onWishlistPropertyClicked("propertyCode")

        //then
        verify { analytics.mbopWishlistActionEvent() }
        verifyEvent(PromotionEvents.NavigateToHotelDetails("propertyCode"))
    }

    @Test
    fun `given viewmodel is initialized when clicked on back button then expect back navigation event`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(PromotionEvents.OnBackClicked)
    }

    @Test
    fun `given viewmodel is initialized when clicked on popup menu item then expect to track the analytics`() {
        //given
        every {
            analytics.pageName()
        } returns "pageName"
        setupViewModel()
        justRun {
            actionableShareAnalytics.trackActionPopupMenu(
                    "pageName",
                    linkDescription = "linkDescription"
            )
        }

        //when
        viewModel.onPopupMenuItemClickAnalytics("linkDescription")

        //then
        verify {
            actionableShareAnalytics.trackActionPopupMenu(
                    "pageName",
                    linkDescription = "linkDescription"
            )
        }
    }

    @Test
    fun `given viewmodel is initialized when promotionType = {new_promotion} and clicked on deeplink then expect New Promotion Details Screen navigation event`() {
        //given
        mockPromotionsFlow(listOf(buildNewPromotionModel()))
        setupViewModel()

        //when
        viewModel.deeplinkPromotionDetailsRedirection("1", true)

        //then
        verifyEvent(PromotionEvents.NavigateToNewPromotion("1", true))
    }

    @Test
    fun `given viewmodel is initialized when promotionType = {registered_promotion} and clicked on deeplink then expect Registered Promotion Details Screen navigation event`() {
        //given
        mockPromotionsFlow(listOf(buildRegisteredPromotionInProgressModel()))
        setupViewModel()

        //when
        viewModel.deeplinkPromotionDetailsRedirection("2", false)

        //then
        verifyEvent(PromotionEvents.NavigateToRegisteredPromotion("2", false))
    }

    @Test
    fun `given viewmodel is initialized when promotionType = {registered_promotion_not_in_progress} and clicked on deeplink then expect Registered Not In-Progress Promotion Details Screen navigation event`() {
        //given
        mockPromotionsFlow(listOf(buildRegisteredPromotionNotInProgressModel()))
        setupViewModel()

        //when
        viewModel.deeplinkPromotionDetailsRedirection("3", false)

        //then
        verifyEvent(PromotionEvents.NavigateToRegisteredNotInProgressPromotion("3"))
    }

    @Test
    fun `given viewmodel is initialized when promotionType = {past_promotion} and clicked on deeplink then expect Past Promotion Details Screen navigation event`() {
        //given
        mockPromotionsFlow(listOf(buildPastPromotionModel()))
        setupViewModel()

        //when
        viewModel.deeplinkPromotionDetailsRedirection("4", false)

        //then
        verifyEvent(PromotionEvents.NavigateToPastPromotion("4"))
    }

    @Test
    fun `given viewmodel is initialized when promotions are empty and clicked on deeplink then expect Promotion not available event`() {
        //given
        mockPromotionsFlow(listOf(buildPastPromotionModel()))
        setupViewModel()

        //when
        viewModel.deeplinkPromotionDetailsRedirection("5", false)

        //then
        verifyEvent(PromotionEvents.PromotionNotAvailableError)
    }

    @Test
    fun `given viewmodel is initialized when clicked on share button then expect share promotion event`() {
        //given
        every {
            analytics.pageName()
        } returns "pageName"
        setupViewModel()

        //when
        viewModel.shareCard("headlineText", "destinationUrl")

        //then
        verifyEvent(
                PromotionEvents.NavigateToShare(
                        "headlineText\ndestinationUrl",
                        analyticsPageName = "pageName"
                )
        )
    }

    private fun setupFeatureFlagsMock() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CONTEXT_MENU_GLOBAL
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI
            )
        } returns false
    }

    private fun setupUserDataMock(
            currentLevelType: String = LevelType.BASIC_MRD_MEMBER,
            promotions: List<PromotionsModel> = emptyList()
    ) {
        every { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                defaultData<UserInfoModel>().copy(
                        addresses = defaultDataList<UserAddressModel>(1) { _, obj ->
                            obj.copy(
                                    city = "NewYork",
                                    countryCode = "US",
                                    country = "USA"
                            )
                        }
                )
        )
        every { userRepository.rewards } returns mockCustomerModelStateSuccess(
                defaultData<UserRewardsModel>().copy(
                        currentLevelType = currentLevelType
                )
        )
        mockPromotionsFlow(promotions)
    }

    private fun mockPromotionsFlow(promotions: List<PromotionsModel>) {
        val userPromotionsModel = defaultData<UserPromotionsModel>().copy(
                promotions = promotions
        )
        every { userRepository.promotions } returns mockCustomerModelStateSuccess(userPromotionsModel)
        every { userRepository.getPromotionFlow() } returns flowOf(LoadingState.Success(userPromotionsModel))
    }

    private fun setupPromotionOffersMock(
            isMoreThanSevenProperties: Boolean = false,
            propertyList: List<String> = listOf("nycmq", "MCOWC", "LASCO")
    ) {
        every { sharedPrefs.getString(any(), any()) } returns "promotionId"
        every {
            demRepository.getDynamicContent(emptyList()).observe(any(), any())
        } returns flowOf(LoadingState.Success(buildDemModelList()))
        coEvery {
            demRepository.fetchDynamicContent(
                    demList = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any()
            )
        } returns flowOf(LoadingState.Success(ArrayList(buildDemModelList())))
        every { recentViewedRepository.getRecentViewedPropertyIdsFlow() } returns flowOf(
                propertyList
        )
        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                defaultData<UserWishlistModel>().copy(
                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
                            obj.copy(
                                    wishlistId = "wishlistId",
                                    properties = propertyList
                            )
                        }
                )
        )
        every {
            propertyRepository.getPropertyInformation(
                    propertyList, any(), any()
            )
        } returns mockModelStateSuccess(
                buildPropertyList(isMoreThanSevenProperties)
        )

        coEvery {
            recentViewedRepository.buildRecentlyViewedCarousel(
                    any(), any(), any(), any(), any(), any()
            )
        } returns flowOf(
            CarouselBaseTileListItem(
                    tileItemType = CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU,
                    carouselTileList = buildRecentlyViewedTileItems(),
                    contentResolver = mrtContentResolver
            )
        )
    }

    private fun buildNewPromotionModel() = defaultData<PromotionsModel>().copy(
            promotionId = "1",
            titleText = "New Promotion",
            shortDescription = "shortDescription",
            imageUrl = "https://www.image_url.com",
            imageAlternateText = "imageAlternateText",
            promotionType = "new_promotion"
    )

    private fun buildRegisteredPromotionInProgressModel(hurdleCode: String = "others") =
            defaultData<PromotionsModel>().copy(
                    promotionId = "2",
                    titleText = "Registered Promotion InProgress",
                    shortDescription = "shortDescription",
                    description = "description",
                    endDate = "30/01/2025",
                    hurdleAchieved = 10,
                    maxHurdle = 20,
                    pointsEarned = 1000,
                    imageUrl = "https://www.image_url.com",
                    imageAlternateText = "imageAlternateText",
                    promotionType = "registered_promotion",
                    hurdleCode = hurdleCode
            )

    private fun buildRegisteredPromotionNotInProgressModel() = defaultData<PromotionsModel>().copy(
            promotionId = "3",
            titleText = "Registered Promotion Not InProgress",
            shortDescription = "shortDescription",
            description = "description",
            endDate = "30/01/2025",
            hurdleAchieved = 10,
            maxHurdle = 20,
            pointsEarned = 1000,
            imageUrl = "https://www.image_url.com",
            imageAlternateText = "imageAlternateText",
            promotionType = "registered_promotion_not_in_Progress"
    )

    private fun buildPastPromotionModel() = defaultData<PromotionsModel>().copy(
            promotionId = "4",
            titleText = "Past Promotion",
            shortDescription = "shortDescription",
            imageUrl = "https://www.image_url.com",
            imageAlternateText = "imageAlternateText",
            promotionType = "past_promotion"
    )

    private fun buildDemModelList() = defaultDataList<DEMModel>(1) { _, obj ->
        obj.copy(
                position = 1,
                adobeTargetKey = "key",
                demContentList = mutableListOf(
                        defaultData<DEMContent>().copy(
                                destinationUrl = "destinationUrl",
                                headLineText = "headLineText",
                                imageUrl = "imageUrl"
                        )
                )
        )
    }

    private fun buildPropertyList(isMoreThanSevenProperties: Boolean) =
            if (isMoreThanSevenProperties) {
                buildMoreThanSevenProperties()
            } else {
                listOf(
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "nycmq",
                                localizedPropertyName = "",
                                propertyName = "New York Marriott Marquis",
                                primaryImageModel = buildImageUrl("nycmq")
                        ),
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "MCOWC",
                                localizedPropertyName = "",
                                propertyName = "Orlando World Center Marriott",
                                primaryImageModel = buildImageUrl("MCOWC")
                        ),
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = "LASCO",
                                localizedPropertyName = "",
                                propertyName = "The Cosmopolitan of Las Vegas",
                                primaryImageModel = buildImageUrl("LASCO")
                        )
                )
            }

    private fun buildMoreThanSevenProperties() = listOf(
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "nycmq",
                    localizedPropertyName = "",
                    propertyName = "New York Marriott Marquis",
                    primaryImageModel = buildImageUrl("nycmq")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "MCOWC",
                    localizedPropertyName = "",
                    propertyName = "Orlando World Center Marriott",
                    primaryImageModel = buildImageUrl("MCOWC")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "LASCO",
                    localizedPropertyName = "",
                    propertyName = "The Cosmopolitan of Las Vegas",
                    primaryImageModel = buildImageUrl("LASCO")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "nycmr",
                    localizedPropertyName = "",
                    propertyName = "New York Marriott Marquis",
                    primaryImageModel = buildImageUrl("nycmq")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "MCOWD",
                    localizedPropertyName = "",
                    propertyName = "Orlando World Center Marriott",
                    primaryImageModel = buildImageUrl("MCOWC")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "LASCP",
                    localizedPropertyName = "",
                    propertyName = "The Cosmopolitan of Las Vegas",
                    primaryImageModel = buildImageUrl("LASCO")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "nycms",
                    localizedPropertyName = "",
                    propertyName = "New York Marriott Marquis",
                    primaryImageModel = buildImageUrl("nycmq")
            ),
            defaultData<PropertyInfoModel>().copy(
                    propertyCode = "MCOWE",
                    localizedPropertyName = "",
                    propertyName = "Orlando World Center Marriott",
                    primaryImageModel = buildImageUrl("MCOWC")
            )
    )

    private fun buildImageUrl(propertyCode: String) =
                    defaultData<ImageModel>().copy(
                            imageUrl = "https://image_url_1&$propertyCode.com"
                    )

    private fun buildRecentlyViewedTileItems() = listOf(
            RecentlyViewedTileItem(
                    type = RecentViewedRepository.RecentlyViewedType.PROPERTY,
                    title = "New York Marriott Marquis",
                    itemIndex = 0,
                    totalCards = 3,
                    tileDescription = null,
                    imageUrl = null,
                    itemCode = "nycmq",
                    offerCount = 3,
                    actions = recentlyViewedTileItemActions
            ),
            RecentlyViewedTileItem(
                    type = RecentViewedRepository.RecentlyViewedType.PROPERTY,
                    title = "Orlando World Center Marriott",
                    itemIndex = 1,
                    totalCards = 3,
                    tileDescription = null,
                    imageUrl = null,
                    itemCode = "MCOWC",
                    offerCount = 3,
                    actions = recentlyViewedTileItemActions
            ),
            RecentlyViewedTileItem(
                    type = RecentViewedRepository.RecentlyViewedType.PROPERTY,
                    title = "The Cosmopolitan of Las Vegas",
                    itemIndex = 0,
                    totalCards = 3,
                    tileDescription = null,
                    imageUrl = null,
                    itemCode = "LASCO",
                    offerCount = 3,
                    actions = recentlyViewedTileItemActions
            )
    )
}
