//
//  TripDetailTests.swift
//  TripsHarnessAppUITests
//
//  Created by Ryan Tan on 3/27/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class TripDetailTests: TripsBaseTest {
    
    func testTripDetailPage() throws {
        
        try mockHelper.registerMock(data: MockDragonGuestInfoData.inStay(), for: "DragonGuestInfo", variables: [
            "confirmationNumber": "80131968",
            "useCommerce": true
        ])
        
        let tripDetail = tripsPage.selectCurrentTrips()
            .viewTripCard(for: inStayPropertyText)
            .viewDetails()
            .assertIsShowing()
            .verifyDetailText(for: .backButton, with: "Arrow Back")
            .verifyDetailText(for: .notificationButton, with: notificationsButton)
            .verifyDetailText(for: .propertyBrandName, with: inStayBrandLogoImage)
            .verifyDetailText(for: .alertButton, with: "Alert")
            .verifyDetailText(for: .phoneButton, with: "Phone")
            .verifyDetailText(for: .directionsButton, with: "Directions")
        
        let stayDetail = tripDetail.viewStaySection()
        stayDetail.verifyStayText(for: .stayMessage, with: "入住愉快！")
            .verifyStayText(for: .arrivalDay, with: TripTestDates.startDateFormat(.yesterday)("M月d日 E"))
            .verifyStayText(for: .arrivalTime, with: "15:00")
            .verifyStayText(for: .lengthOfStay, with: "5 晚")
            .verifyStayText(for: .departureDay, with: TripTestDates.yesterday.endDateFormat("M月d日 E", duration: 5 * 86400))
            .verifyStayText(for: .departureTime, with: "12:00")
            .verifyQuickActionOrder([
                .requestServicesActionButton,
                .addToWishlistActionButton,
                .shareButton,
                .addToCalendarButton
            ])
            .verifyStayText(for: .requestServicesActionTitle, with: "服务")
            .verifyStayText(for: .requestServicesActionIcon, with: "Service Request")
            .verifyStayText(for: .addToWishlistTitle, with: "添至收藏清单")
            .verifyStayText(for: .addToWishlistIcon, with: "Heart Outline")
            .verifyStayText(for: .shareIcon, with: shareButtonIcon)
            .verifyStayText(for: .shareTitle, with: shareButtonTitle)
            .verifyStayText(for: .addToCalendarIcon, with: "Add to Calendar")
            .verifyStayText(for: .addToCalendarTitle, with: "将预订添加至您的日历")
        
        tripDetail.verifyDetailText(for: .tierLevel, with: "尊贵钛金卡会员")
            .verifyDetailText(for: .privilegeDescription, with: "您可享受0项专项礼遇")
        
        let hotelDetail = tripDetail.viewHotelSection()
        hotelDetail.assertIsShowing()
            .verifyHotelText(for: .diningLabel, with: "餐饮")
            .verifyHotelText(for: .viewAllButton, with: "查看全部")
            .verifyHotelText(for: .whileYoureHereLabel, with: "在您入住期间")
            .verifyHotelText(for: .fitnessActivityButton, with: "健身")
            .verifyHotelText(for: .fitnessActivityImage, with: "Placeholder/fitness")
            .verifyHotelText(for: .hotelDetailsInfoButton, with: "酒店详细信息")
            .verifyHotelText(for: .hotelDetailsInfoIcon, with: "City")
            .verifyHotelText(for: .parkingAndTransitInfoButton, with: "停车与交通")
            .verifyHotelText(for: .parkingAndTransitInfoIcon, with: "Shuttle")
            .verifyHotelText(for: .planYourStayInfoButton, with: "提前计划您的住宿")
            .verifyHotelText(for: .planYourStayInfoIcon, with: "Information")
        
        let reservation = tripDetail.viewReservationSection()
        reservation.assertIsShowing()
            .verifyReservationText(for: .yourReservationTitle, with: "您的预订")
            .verifyReservationText(for: .guestInfo, with: "1 位宾客, 5 晚")
            .verifyReservationText(for: .reservationDetailsLabel, with: "预订详情")
            .verifyReservationText(for: .reservationDetailsChevron, with: "Arrow-Right")
            .verifyReservationText(for: .modifyOrCancelReservationButton, with: "修改预订")
            .verifyReservationText(for: .modifyOrCancelReservationIcon, with: "Edit")
            .verifyReservationText(for: .modifyOrCancelReservationChevron, with: "Arrow-Right")
            
        let offers = tripDetail.viewOfferSection()
        offers.assertIsShowing()
    }
}
