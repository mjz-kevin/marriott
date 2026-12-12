//
//  CardsSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class CardsSnapshotTest: XCTestCase {
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testAttachableCard() throws {
        let attachableVc: UIViewController = UIHostingController(
            rootView: VStack {
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay"), action: {})
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night"), action: {})
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night", label: "Taxes & Fees Included"), action: {})
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", label: "Taxes & Fees Included"), action: {})
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay", price2Heading: "$500", price2Body: "USD / Night", label: "Taxes & Fees Included"), action: {})
                AttachableCardView(type: .icon(icon: Icon.hospitality(type: .checkin), heading: "Check in", iconColor: Color.HotelBrand.marriottHotels), action: {})
            })
        
        attachableVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: attachableVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: attachableVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testCenteredCard() throws { // TODO: Logo is cutoff
        let centeredVc: UIViewController = UIHostingController(
            rootView: VStack {
                CenteredCardView(headerText: "Subtitle", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
                CenteredCardView(cardType: .imageTopOffset(image: Image("MGMIcon", bundle: .module)), headerText: "Subtitle Medium", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
                CenteredCardView(cardType: .imageTopHeader(image: Image("LogoHeader", bundle: .module)), headerText: "Subtitle Medium", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
                CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "Subtitle Medium", hotelBrand: .acHotels)
                CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "Subtitle Medium", hotelBrand: .acHotels)
            })
        centeredVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: centeredVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: centeredVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testQuickActionCard() throws {
        let quickVc: UIViewController = UIHostingController(
            rootView: VStack {
                CircularQuickActionCardView(icon: .hospitality(type: .activity), title: "Action", type: .hotelBranded(.cityExpress))
                CircularQuickActionCardView(icon: .hospitality(type: .activity), title: "Quick Action Text", type: .hotelBranded(.cityExpress))
                CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Action", type: .hotelBranded(.cityExpress), isBackgroundBranded: true)
                HStack {
                    CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Just Red")
                        .tint(.red)
                    CircularQuickActionCardView(icon: .hospitality(type: .alarm), title: "Silver Middle")
                }
            })
        quickVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: quickVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: quickVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testEmptyStateCard() throws {
        let emptyVc: UIViewController = UIHostingController(
            rootView: VStack {
                EmptyStateCardView(bodyText: "alskdjglkasjdg alskdj laskdjf lkwef wefwe f asdflk jasdlkfj asldkjf", icon: .hospitality(type: .accessibility), buttonTitle: "Button")
                EmptyStateCardView(cardType: .noButton, bodyText: "alskdjglkasjdg asdf sdf sdfwe weg lskdj laskdjf lk asdflk jasdlkfj asldkjf", icon: .hospitality(type: .accessibility))
                EmptyStateCardView(cardType: .noIcon, bodyText: "alskdjglkasjdg alskdj laskdjf lk a asdf asdf sdfwrf wergasdflk jasdlkfj asldkjf", buttonTitle: "Button")
            })
        emptyVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: emptyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: emptyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testHorizontalQuickActionCard() throws {
        let horizontalQuickVc: UIViewController = UIHostingController(
            rootView: HorizontalQuickActionCard(title: "You’re Earning 25% Bonus Points as a Silver Elite Member"))
        horizontalQuickVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: horizontalQuickVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: horizontalQuickVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testImageTileCard() throws {
        let imageTileVc: UIViewController = UIHostingController(
            rootView: VStack {
                ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading")
                ImageTileCardView(cardType: .tall, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading")
                ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), heading: "Heading", isImageBackgroundBlurred: true)
                ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage", bundle: .module), icon: Icon.hospitality(type: .airport),heading: "Heading")
            })
        imageTileVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: imageTileVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: imageTileVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testLoyaltyCard() throws {
        let loyaltyVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                LoyaltyCardView(
                    name: "Brittany",
                    memberRewardsNumber: "1526374859",
                    tier: "Member",
                    backgroundGradientColors: (
                        Color.loyaltyGradient.memberLight,
                        Color.loyaltyGradient.memberMiddle,
                        Color.loyaltyGradient.memberDark)
                )
                .frame(width: 311, height: 216)
                
                LoyaltyCardView(
                    name: "Brittany",
                    memberRewardsNumber: "1526374859",
                    tier: "Member",
                    backgroundGradientColors: (
                        Color.loyaltyGradient.memberLight,
                        Color.loyaltyGradient.memberMiddle,
                        Color.loyaltyGradient.memberDark),
                    ownerDesignation: OwnerDesignation(isHotelOwner: true, isResidenceOwner: true, isResidenceClubMember: true),
                    action: {}
                )
                .frame(width: 311, height: 216)
            })
        loyaltyVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: loyaltyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: loyaltyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testMobileKeyCard() throws {
        let mobileVc: UIViewController = UIHostingController(
            rootView: VStack {
                MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .notDownloaded)
                    .frame(width: 233, height: 147)
                MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .downloading)
                    .frame(width: 233, height: 147)
                MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .downloaded)
                    .frame(width: 233, height: 147)
            })
        
        mobileVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: mobileVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: mobileVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPastPromoCard() throws {
        let pastVc: UIViewController = UIHostingController(
            rootView: HStack {
                PastPromoCardView(
                    heading: "Unlock More: Get 2,000 bonus points, then get even more.",
                    bodyLabel: "Completed 12/31/19",
                    pointsLabel: "3500 Points Earned",
                    awardsLabel: "Gold Elite Status Achieved"
                )
            })
        pastVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: pastVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: pastVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
}
