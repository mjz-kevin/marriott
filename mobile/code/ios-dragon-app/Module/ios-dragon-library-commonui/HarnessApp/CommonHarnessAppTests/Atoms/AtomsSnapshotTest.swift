//
//  AtomsSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

@MainActor
class AtomsSnapshotTest: XCTestCase {
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testBadgeCounter() throws {
        let badgeCounterVc: UIViewController = UIHostingController(
            rootView: VStack {
                BadgeCounter(type: .image(Image(icon: .system(type: .check))))
                BadgeCounter(type: .text("1"))
                BadgeCounter(type: .text("99"))
                BadgeCounter(type: .text("100"))
                BadgeCounter(type: .image(Image(systemName: "asterisk")))
            })
        badgeCounterVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: badgeCounterVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: badgeCounterVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testCarouselDots() throws {
        let dotsVc: UIViewController = UIHostingController(
            rootView: VStack {
                CarouselDotsIndicator(count: 5, selection: 2)
            }.background(Color.black))
        dotsVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: dotsVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: dotsVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testCarouselView() throws {
        let carouselVc: UIViewController = UIHostingController(
            rootView: VStack {
                let imageNames = ["Preview/Cruise", "Preview/Family", "Preview/Golf"]
                CarouselView(imageNames) { imageName in
                    Image(imageName, bundle: .module)
                        .overlay {
                            GeometryReader { geometry in
                                VStack(spacing: 0) {
                                    Spacer()
                                    ThemeStyle.gradientOverlay.default
                                        .frame(height: geometry.size.height * 0.6)
                                }
                            }
                        }.background(.red)
                }.aspectRatio(.imageAspectRatio.sixteenNine, contentMode: .fit)})
        carouselVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: carouselVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: carouselVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testHorizontalDivider() throws {
        let dividerVc: UIViewController = UIHostingController(rootView: HorizontalDivider())
        dividerVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: dividerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: dividerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testHSeparator() throws {
        let separatorVc: UIViewController = UIHostingController(rootView: HSeparator(color: .platinumSolid))
        separatorVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: separatorVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: separatorVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testVSeparator() throws {
        let vSeparatorVc: UIViewController = UIHostingController(rootView: VSeparator(color: .platinumSolid))
        vSeparatorVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vSeparatorVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: vSeparatorVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testImageView() throws {
        let imageVc: UIViewController = UIHostingController(
            rootView: VStack {
                Image.icon(.socialMedia(type: .pinterest), size: .extraLarge, color: .gold)
                    .border(.gray)
                Image.logo(.acHotels, layout: .threeTwo, position: .bottomLeft, color: .colored)
                    .border(.gray)
                Image.logo(.acHotels, layout: .fourTwo, position: .centerLeft, renderingMode: .template)
                    .foregroundStyle(.theme.icon.gold)
                    .border(.gray)
                Image("Preview/Family", bundle: .module)
                    .layout(.sixteenNine)
                    .border(.gray)
                Image("Preview/Golf", bundle: .module)
                    .layout(.sixteenNine)
            }
            .frame(width: 200)
            .border(.gray))
        imageVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: imageVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: imageVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testLoyaltyBadge() throws {
        let loyaltyVc: UIViewController = UIHostingController(
            rootView: VStack {
                HStack {
                    LoyaltyBadge(status: .member)
                    LoyaltyBadge(status: .silver)
                    LoyaltyBadge(status: .gold)
                    LoyaltyBadge(status: .platinum)
                    LoyaltyBadge(status: .titanium)
                    LoyaltyBadge(status: .ambassador)
                }
                HStack {
                    LoyaltyBadge(status: .member, size: .large)
                    LoyaltyBadge(status: .silver, size: .large)
                    LoyaltyBadge(status: .gold, size: .large)
                    LoyaltyBadge(status: .platinum, size: .large)
                    LoyaltyBadge(status: .titanium, size: .large)
                    LoyaltyBadge(status: .ambassador, size: .large)
                }
            })
        loyaltyVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: loyaltyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: loyaltyVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPartnerLogo() throws {
        let partnerVc: UIViewController = UIHostingController(
            rootView: VStack {
                PartnerLogo(size: .large, isWhiteRingVisible: true, image: Image("MGMIcon", bundle: .module))
                PartnerLogo(size: .large, isWhiteRingVisible: false, image: Image("MGMIcon", bundle: .module))
                PartnerLogo(size: .small, isWhiteRingVisible: true, image: Image("MGMIcon", bundle: .module))
                PartnerLogo(size: .small, isWhiteRingVisible: false, image: Image("MGMIcon", bundle: .module))
            })
        partnerVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: partnerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: partnerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPinUnavailable() throws {
        let pinVc: UIViewController = UIHostingController(rootView: PinUnavailable())
        pinVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: pinVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: pinVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
}
