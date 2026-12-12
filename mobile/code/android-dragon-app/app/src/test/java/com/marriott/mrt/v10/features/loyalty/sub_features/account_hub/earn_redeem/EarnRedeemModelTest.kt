package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_redeem

import org.junit.Ignore

@Ignore("Ignored for now due to refactoring of entire feature, will be addressed through APP-46467")
class EarnRedeemModelTest {
//    @Test
//    fun `Given EarnRedeemModel EARN object When getTravelMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnPointsModel
//        val travelMboxAndPosition = model.getTravelMboxDataPositionPair()
//
//        travelMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        travelMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_TRAVEL_LANE_TITLE
//        travelMboxAndPosition.first.subtitle isEqualTo R.string.EARN_TRAVEL_LANE_SUBTITLE
//        travelMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_TRAVEL.mbox
//        travelMboxAndPosition.second isEqualTo EARN_TRAVEL_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel REDEEM object When getTravelMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val travelMboxAndPosition = model.getTravelMboxDataPositionPair()
//
//        travelMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        travelMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_TRAVEL_LANE_TITLE
//        travelMboxAndPosition.first.subtitle isEqualTo R.string.REDEEM_TRAVEL_LANE_SUBTITLE
//        travelMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_TRAVEL.mbox
//        travelMboxAndPosition.second isEqualTo REDEEM_TRAVEL_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel REDEEM object When getFeaturedHeroMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val travelMboxAndPosition = model.getFeaturedHeroMboxDataPositionPair()
//
//        travelMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        travelMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_FEATURED_LANE_TITLE
//        travelMboxAndPosition.first.subtitle isEqualTo R.string.EARN_REDEEM_FEATURE_LANE_SUBTITLE
//        travelMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_FEATURED.mbox
//        travelMboxAndPosition.second isEqualTo FEATURED_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getFeaturedHeroMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val travelMboxAndPosition = model.getFeaturedHeroMboxDataPositionPair()
//
//        travelMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        travelMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_FEATURED_LANE_TITLE
//        travelMboxAndPosition.first.subtitle isEqualTo R.string.EARN_REDEEM_FEATURE_LANE_SUBTITLE
//        travelMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox
//        travelMboxAndPosition.second isEqualTo FEATURED_POSITION
//    }
//
//    @Test
//    fun `given EarnRedeemModel EARN object when getMoreSectionDataPositionPair called then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val moreSectionDataAndPosition = model.getMoreSectionDataPositionPair()
//
//        moreSectionDataAndPosition.first[0] isInstanceOf EarnRedeemBasicTileItemData::class.java
//        moreSectionDataAndPosition.first[0].title isEqualTo R.string.MENU_OPTION_MORE
//        moreSectionDataAndPosition.first[0].subtitle isEqualTo R.string.EARN_REDEEM_SHARE_POINTS_TITLE
//        moreSectionDataAndPosition.first[0].iconResId isEqualTo R.drawable.ic_earn_redeem_share_points_10
//        moreSectionDataAndPosition.first[0].isDividerVisible isEqualTo true
//        moreSectionDataAndPosition.second isEqualTo MORE_SECTION_POSITION
//    }
//
//    @Test
//    fun `given EarnRedeemModel REDEEM object when getMoreSectionDataPositionPair called then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val moreSectionDataAndPosition = model.getMoreSectionDataPositionPair()
//
//        moreSectionDataAndPosition.first[0] isInstanceOf EarnRedeemBasicTileItemData::class.java
//        moreSectionDataAndPosition.first[0].title isEqualTo R.string.MENU_OPTION_MORE
//        moreSectionDataAndPosition.first[0].subtitle isEqualTo R.string.EARN_REDEEM_SHARE_POINTS_TITLE
//        moreSectionDataAndPosition.first[0].iconResId isEqualTo R.drawable.ic_earn_redeem_share_points_10
//        moreSectionDataAndPosition.first[0].isDividerVisible isEqualTo true
//        moreSectionDataAndPosition.second isEqualTo REDEEM_MORE_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getCreditCardsMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        // given
//        val model = EarnRedeemPointsModel.EarnPoints
//
//        // when
//        val pair = model.getCreditCardsMboxDataPositionPair()
//
//        // then
//        pair.isNotNull()
//        pair.run {
//            first isInstanceOf EarnRedeemMboxSectionData::class.java
//            first.title isEqualTo R.string.PROFILE_HEADER_CREDIT_CARDS
//            first.subtitle isEqualTo R.string.EARN_REDEEM_CREDIT_CARD_LANE_SUBTITLE
//            first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_CREDIT_CARD.mbox
//            second isEqualTo CREDIT_CARD_POSITION
//        }
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getDiningMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val diningMboxAndPosition = model.getDiningMboxDataPositionPair()
//
//        diningMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        diningMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_DINING_LANE_TITLE
//        diningMboxAndPosition.first.subtitle isEqualTo R.string.EARN_REDEEM_DINING_LANE_SUBTITLE
//        diningMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_DINING.mbox
//        diningMboxAndPosition.second isEqualTo EARN_DINING_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel REDEEM object When getExperienceMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val experiencesMboxAndPosition = model.getExperienceMboxDataPositionPair()
//
//        experiencesMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        experiencesMboxAndPosition.first.title isEqualTo R.string.EARN_EXPERIENCES_LANE_TITLE
//        experiencesMboxAndPosition.first.subtitle isEqualTo R.string.REDEEM_EXPERIENCES_LANE_SUBTITLE
//        experiencesMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_EXPERIENCES.mbox
//        experiencesMboxAndPosition.second isEqualTo REDEEM_EXPERIENCES_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getExperienceMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val experiencesMboxAndPosition = model.getExperienceMboxDataPositionPair()
//
//        experiencesMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        experiencesMboxAndPosition.first.title isEqualTo R.string.EARN_EXPERIENCES_LANE_TITLE
//        experiencesMboxAndPosition.first.subtitle isEqualTo R.string.EARN_EXPERIENCES_LANE_SUBTITLE
//        experiencesMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_EXPERIENCES.mbox
//        experiencesMboxAndPosition.second isEqualTo EARN_EXPERIENCES_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getMoreTravelCarouselData called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val moreTravelItems = model.getMoreTravelCarouselDataPositionPair().first
//
//        moreTravelItems.size isEqualTo 3
//        moreTravelItems[0].title isEqualTo R.string.EARN_MILES_TO_POINTS_TITLE
//        moreTravelItems[0].subtitle isEqualTo R.string.EARN_MILES_TO_POINTS_SUBTITLE
//        moreTravelItems[1].title isEqualTo R.string.EARN_CRUISE_WITH_POINTS_TITLE
//        moreTravelItems[1].subtitle isEqualTo R.string.EARN_CRUISE_WITH_POINTS_SUBTITLE
//        moreTravelItems[2].title isEqualTo R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE
//        moreTravelItems[2].subtitle isEqualTo R.string.EARN_VACATIONS_BY_MARRIOTT_SUBTITLE
//    }
//
//    @Test
//    fun `Given EarnRedeemModel EARN object When getShoppingMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.EarnPoints
//        val experiencesMboxAndPosition = model.getShoppingMboxDataPositionPair()
//
//        experiencesMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        experiencesMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_SHOPPING_LANE_TITLE
//        experiencesMboxAndPosition.first.subtitle isEqualTo R.string.EARN_SHOPPING_LANE_SUBTITLE
//        experiencesMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_SHOPPING.mbox
//        experiencesMboxAndPosition.second isEqualTo EARN_SHOPPING_POSITION
//    }
//
//    @Test
//    fun `Given EarnRedeemModel REDEEM object When getMoreTravelCarouselData called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val moreTravelItems = model.getMoreTravelCarouselDataPositionPair().first
//
//        moreTravelItems.size isEqualTo 2
//        moreTravelItems[0].title isEqualTo R.string.EARN_CRUISE_WITH_POINTS_TITLE
//        moreTravelItems[0].subtitle isEqualTo R.string.REDEEM_TRAVEL_MORE_CRUISE_SUBTITLE
//        moreTravelItems[1].title isEqualTo R.string.REDEEM_TRAVEL_MORE_TSA_TITLE
//        moreTravelItems[1].subtitle isEqualTo R.string.REDEEM_TRAVEL_MORE_TSA_SUBTITLE
//    }
//
//    @Test
//    fun `Given EarnRedeemModel REDEEM object When getShoppingMboxDataPositionPair called Then verify all data returned matching correctly`() {
//        val model = EarnRedeemPointsModel.RedeemPoints
//        val experiencesMboxAndPosition = model.getShoppingMboxDataPositionPair()
//
//        experiencesMboxAndPosition.first isInstanceOf EarnRedeemMboxSectionData::class.java
//        experiencesMboxAndPosition.first.title isEqualTo R.string.EARN_REDEEM_SHOPPING_LANE_TITLE
//        experiencesMboxAndPosition.first.subtitle isEqualTo R.string.REDEEM_SHOPPING_LANE_SUBTITLE
//        experiencesMboxAndPosition.first.mboxKey isEqualTo TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_SHOPPING.mbox
//        experiencesMboxAndPosition.second isEqualTo REDEEM_SHOPPING_POSITION
//    }
}
