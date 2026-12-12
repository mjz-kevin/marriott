package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsHeader
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsInfoSection
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsState

// Nav args (shared_booking_10.xml): tripId → Trips vs Booking;
// isTerms → title; isRateListScreen → bottom CTA (Booking only).

// Trips — ReservationDetailsFragment; TripDetails terms, no price/CTA.
internal fun tripRateDetailsDataState() = RateDetailsState(
    title = R.string.RATE_TYPE,
    header = RateDetailsHeader(
        hotelName = "北京金融街威斯汀大酒店",
        rateName = "万豪旅享家会员房价",
        rateDescription = "需全额预付。不可退款，不可变更。",
    ),
    infoSections = tripProductTermsInfoSections(),
    isBookingCTAVisible = false,
    isLoading = false,
)

// Booking — RateList / RoomRateList; getProductTerms + buildRateCTA, CTA visible.
internal fun bookingRateListDataState() = RateDetailsState(
    title = R.string.RATE_TYPE,
    header = RateDetailsHeader(
        hotelName = "上海虹桥万豪酒店",
        rateName = "标准房价",
        rateDescription = "免费取消，入住前 24 小时可修改",
    ),
    infoSections = bookingProductTermsInfoSections(),
    date = "8 月 15-18 日 (3 晚)",
    primaryRate = "1,680",
    primaryRateLabel = "人民币/晚",
    secondaryRate = "1,950",
    secondaryRateLabel = "人民币/晚",
    feeDescription = "不含税费和服务费",
    isBookingCTAVisible = true,
    isLoading = false,
    rateSectionAda = "房价选择区域",
)

// Booking — RateList, single price line (no secondary rate); fee goneMarginBottom case.
internal fun bookingRateListNoSecondaryDataState() = RateDetailsState(
    title = R.string.RATE_TYPE,
    header = RateDetailsHeader(
        hotelName = "上海虹桥万豪酒店",
        rateName = "标准房价",
        rateDescription = "免费取消，入住前 24 小时可修改",
    ),
    infoSections = bookingProductTermsInfoSections(),
    date = "8 月 15-18 日 (3 晚)",
    primaryRate = "1,680",
    primaryRateLabel = "人民币/晚",
    feeDescription = "不含税费和服务费",
    isBookingCTAVisible = true,
    isLoading = false,
    rateSectionAda = "房价选择区域",
)

// Booking — ReviewReservation terms link (isTerms=true), no CTA.
internal fun bookingTermsOnlyDataState() = RateDetailsState(
    title = R.string.TERMS_AND_CONDITIONS_TITLE,
    header = RateDetailsHeader(
        hotelName = "上海虹桥万豪酒店",
        rateName = "标准房价",
        rateDescription = "免费取消，入住前 24 小时可修改",
    ),
    infoSections = bookingProductTermsInfoSections(),
    isBookingCTAVisible = false,
    isLoading = false,
)

// Booking — Confirmation / Review rate link; read-only, no CTA.
internal fun bookingRateDetailsReadOnlyDataState() = RateDetailsState(
    title = R.string.RATE_TYPE,
    header = RateDetailsHeader(
        hotelName = "上海虹桥万豪酒店",
        rateName = "标准房价",
        rateDescription = "免费取消，入住前 24 小时可修改",
    ),
    infoSections = bookingProductTermsInfoSections(),
    isBookingCTAVisible = false,
    isLoading = false,
)

// buildRateDetailsInfoSections() sample (Trip / Booking API share the same shape).
internal fun tripProductTermsInfoSections() = listOf(
    RateDetailsInfoSection(
        title = "其他房价信息",
        description = "提前预付价不可退款，不可修改。预订成功后将立即从您的信用卡扣款。",
    ),
    RateDetailsInfoSection(
        title = "当您登记入住时",
        description = "请准备好适用于该房价的有效身份证明（如会员卡、企业或政府证明卡，或者您的年龄证明）。",
    ),
    RateDetailsInfoSection(
        title = "修改您的预订",
        description = "如变更预订住宿日期或住宿时长，将可能导致房价发生变化。",
    ),
    RateDetailsInfoSection(
        title = "取消政策",
        description = "此房价不可取消也不可退款。如果您需要取消或修改预订，您将无法获得退款，且信用卡将被收取全额住宿费用。",
    ),
)

internal fun bookingProductTermsInfoSections() = listOf(
    RateDetailsInfoSection(
        title = "其他房价信息",
        description = "标准房价提供灵活的取消政策。",
    ),
    RateDetailsInfoSection(
        title = "修改您的预订",
        description = "如变更预订住宿日期或住宿时长，将可能导致房价发生变化。",
    ),
    RateDetailsInfoSection(
        title = "取消政策",
        description = "免费取消：您可以在入住日期前 1 天的当地时间晚上 11:59 之前免费取消或修改您的预订。",
    ),
)
