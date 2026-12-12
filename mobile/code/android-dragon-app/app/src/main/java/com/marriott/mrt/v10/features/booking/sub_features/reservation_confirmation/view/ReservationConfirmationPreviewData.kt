package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view.RoomUpgradeSectionPreviewData
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAStatusItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem

internal object ReservationConfirmationPreviewData {

    private const val HOTEL_IMAGE =
        "https://cache.marriott.com/content/dam/marriott-renditions/SHATJ/shatj-exterior-0024-hor-clsc.jpg"

    private const val COBRAND_TERMS_AND_CONDITIONS =
        "*住宿总费用与账单可扣减消费额可能分别计入不同账单周期。优惠受发卡银行条款与细则约束，审批结果以发卡银行审核为准。" +
            "新卡会员须满足最低消费要求后方可获赠消费额，具体金额与入账时间以发卡银行说明为准。" +
            "万豪旅享家积分将按发卡银行积分入账规则发放。详情请参阅发卡银行官方网站上的适用条款与细则。"

    val headerState = ReservationConfirmationState(
        brandCode = "RZ",
        confirmationText = "确认邮件将发送至 member@marriott.com",
    )

    val hotelInfoState = ReservationConfirmationState(
        hotelName = "上海明天广场 JW 万豪酒店",
        hotelImageUrl = HOTEL_IMAGE,
        bookingDate = "1月23日 – 1月26日",
        roomDetails = "2间客房，每间3位客人",
        roomType = "行政套房，1张特大床，城市景观",
    )

    val confirmationNumberState = ReservationConfirmationState(
        confirmationNumber = "83290145",
    )

    val customBrandState = ReservationConfirmationState(
        customBrand = true,
        confirmationNumber = "83290145",
    )

    val rateSplitTileItem = SummaryOfChargesUiItem.RateSplit(
        label = "6月23日 – 6月24日",
        rate = "2,888.00 CNY",
    )

    val rateSplitDiscountTileItem = SummaryOfChargesUiItem.RateSplitDiscount(
        date = "6月25日 – 6月26日",
        discountReason = R.string.SUMMARY_CHARGES_DISCOUNT_AWARD_USED,
        originalRate = "35,000点积分",
        originalRateContentDescription = "35000点积分",
        discountAmount = "25,000点积分",
        discountAmountContentDescription = "25000点积分优惠",
        actualAmountLabel = "升级费用",
        actualAmount = "10,000点积分",
        actualAmountContentDescription = "10000点积分",
        isDividerVisible = true,
    )

    val rateSplitInfoTileItem = SummaryOfChargesUiItem.RateSplitInfo(
        label = "首选货币",
        rate = "1,362.45 USD",
    )

    val bookingTotalPriceTileItem = SummaryOfChargesUiItem.TotalPrice(
        description = "住宿总数",
        amount = "9,819.20 CNY",
        isDividerVisible = true,
    )

    val bookingTotalPriceWithPointsTileItem = SummaryOfChargesUiItem.TotalPrice(
        description = "住宿总数",
        pointsBeforeDiscount = "80,000点积分",
        pointsBeforeDiscountContentDescription = "80000点积分",
        amount = "10,000点积分",
        isDividerVisible = true,
    )

    val roomPreferenceTileItem = RoomPreferenceUiItem.Preference(
        text = "高楼层",
        subheading = "保证：",
    )

    val roomPreferenceSubHeaderTileItem = RoomPreferenceUiItem.SubHeader(text = "客房 1")

    /** Summary list used by full-screen [MrtScrollablePreview] states. */
    val fullContentSummaryOfChargeListItems = listOf(
        rateSplitTileItem,
        SummaryOfChargesUiItem.RateSplit(
            label = "6月24日 – 6月25日",
            rate = "2,888.00 CNY",
        ),
        rateSplitDiscountTileItem,
        SummaryOfChargesUiItem.RateSplit(
            label = "税费和费用",
            rate = "1,155.20 CNY",
            isDividerVisible = true,
        ),
        bookingTotalPriceTileItem,
        rateSplitInfoTileItem,
    )

    /** Summary list with cash grand total for section-level previews. */
    val summaryOfChargesPreviewListItems = fullContentSummaryOfChargeListItems

    val fullContentPreferenceListItems: List<RoomPreferenceUiItem> = listOf(
        roomPreferenceSubHeaderTileItem,
        roomPreferenceTileItem,
        RoomPreferenceUiItem.Preference(
            text = "特大床",
            subheading = "保证：",
        ),
        RoomPreferenceUiItem.Preference(
            text = "无羽绒客房",
            subheading = "不保证：",
        ),
        RoomPreferenceUiItem.SubHeader(text = "客房 2"),
        RoomPreferenceUiItem.Preference(
            text = "靠近电梯",
            subheading = "不保证：",
        ),
        RoomPreferenceUiItem.Preference(
            text = "听力无障碍",
            subheading = "不保证：",
        ),
    )

    val roomUpgradeState = RoomUpgradeSectionPreviewData.createMultiCardState()

    val coBrandMarketingTileItem = CoBrandMarketingTileItem(
        adobeTargetKey = "reservation-confirmation-preview",
        analyticsName = "reservation-confirmation-preview",
        category = "cobrand",
        metaTags = "reservation-confirmation",
        headlineText = "使用万豪旅享家信用卡，赚取更多积分",
        bodyText = "立即申请，尽享未来住宿专属礼遇。",
        imageUrl = HOTEL_IMAGE,
        callToActionText = "了解详情",
        destinationUrl = "https://www.marriott.com/credit-cards.mi",
        imageAltTag = "万豪旅享家信用卡",
        grandTotalLabel = "住宿总数",
        grandTotalString = "9,819.20 CNY",
        statementCreditLabel = "账单可扣减消费额",
        statementCreditString = "-300.00 CNY",
        totalAfterStatementCreditLabel = "总金额（已扣除赠送的消费额）",
        totalAfterStatementCreditString = "9,519.20 CNY",
        termsAndConditions = COBRAND_TERMS_AND_CONDITIONS,
        event = {},
        isTopDividerVisible = true,
        analytics = null,
    )

    val summaryOfChargesState = ReservationConfirmationState(
        summaryOfChargeListItems = summaryOfChargesPreviewListItems,
    )

    val preferencesState = ReservationConfirmationState(
        preferenceHeading = R.string.EDIT_ROOM_PREFERENCES_TITLE,
        preferenceListItems = fullContentPreferenceListItems,
    )

    val singleRoomPreferencesState = ReservationConfirmationState(
        preferenceHeading = preferencesState.preferenceHeading,
        preferenceListItems = listOf(
            RoomPreferenceUiItem.Preference(
                text = "高楼层",
                subheading = "保证：",
            ),
            RoomPreferenceUiItem.Preference(
                text = "特大床",
                subheading = "保证：",
            ),
            RoomPreferenceUiItem.Preference(
                text = "提前登记入住",
                subheading = "不保证：",
            ),
        ),
    )

    val balancePointsLoadingState = ReservationConfirmationState(
        balancePointsLoadingState = true,
    )

    val balancePointsMessageState = ReservationConfirmationState(
        balancePointsMessage = "您拥有128,450点积分。",
    )

    val billingInfoState = ReservationConfirmationState(
        cardNumber = "•••• 2234",
        cardType = "Visa",
        cardLabel = "个人信用卡别称",
        cardTypeIconResId = R.drawable.ic_card_art_visa_10,
    )

    val navigationLinksState = ReservationConfirmationState(
        displayModifyBooking = true,
        isGroupBooking = false,
    )

    val navigationLinksGroupState = ReservationConfirmationState(
        displayModifyBooking = false,
        isGroupBooking = true,
    )

    val eligibleNuaItem = NUAStatusItem(
        headerText = R.string.SNA_STATUS_HEADER_ELIGIBLE,
        bodyText = R.string.NUA_STATUS_BODY_ELIGIBLE,
        buttonText = R.string.SNA_STATUS_BUTTON_ELIGIBLE,
        nuaTripStatus = NUATripStatus.ELIGIBLE,
        nuaAction = object : NUAStatusItem.NUAStatusAction {
            override fun nuaButtonSelected(status: NUATripStatus) = Unit
        },
    )

    /**
     * Full-screen preview state covering every [reservationConfirmationContentItems] section:
     * header, hotel info, confirmation #, custom brand, room upgrade, NUA, action row,
     * summary of charges, preferences, balance points, co-brand, billing, nav links, footer.
     */
    val fullContentState = ReservationConfirmationState(
        brandCode = "RZ",
        customBrand = true,
        confirmationNumber = "583920471",
        confirmationText = "确认邮件将发送至 member@marriott.com",
        hotelImageUrl = HOTEL_IMAGE,
        hotelName = "北京丽思卡尔顿酒店",
        propertyAddress = "北京市朝阳区建国路83号",
        propertyPhoneNo = "+86 10 8571 8888",
        cardNumber = "•••• 1234",
        cardType = "Visa",
        cardLabel = "个人信用卡",
        cardTypeIconResId = R.drawable.ic_card_art_visa_10,
        bookingDate = "2026年6月23日 – 6月26日 (3晚)",
        roomDetails = "2间客房，每间3位客人",
        roomType = "行政套房，1张特大床，城市景观",
        favoriteIconStatus = true,
        favoriteButtonAda = "收藏 北京丽思卡尔顿酒店",
        displayModifyBooking = true,
        nuaStatusItem = eligibleNuaItem,
        isDoneButtonLoading = false,
        balancePointsLoadingState = false,
        balancePointsMessage = "您拥有128,450点积分。",
        summaryOfChargeListItems = fullContentSummaryOfChargeListItems,
        preferenceListItems = fullContentPreferenceListItems,
        preferenceHeading = preferencesState.preferenceHeading,
        isGroupBooking = false,
        isLoading = false,
        coBrandMarketingTileItem = coBrandMarketingTileItem,
        roomUpgradeState = roomUpgradeState,
    )
}
