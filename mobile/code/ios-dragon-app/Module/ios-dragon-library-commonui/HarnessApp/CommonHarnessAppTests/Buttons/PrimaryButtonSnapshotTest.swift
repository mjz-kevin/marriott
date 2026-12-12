//
//  PrimaryButtonSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class PrimaryButtonSnapshotTest: XCTestCase {
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testPrimarySuggestion() throws {
        let vc: UIViewController = UIHostingController(
            rootView: PrimaryButton("Book for tonight?", type: .suggestion(edge: .bottom), action: {}))
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPrimaryRounded() throws {
        let roundedVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), action: {})
                PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), isBranded: true, action: {})
                    .environment(\.hotelBrand, .moxyHotels)
                PrimaryButton("Add", type: .round, icon: .system(type: .plus), isBranded: true, action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .marriottHotels))
        roundedVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: roundedVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: roundedVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPrimaryLargeDefault() throws {
        let largeDefaultVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Large", action: {})
                PrimaryButton("Primary Branded", isBranded: true, action: {})
                    .environment(\.hotelBrand, .moxyHotels)
                PrimaryButton("Primary Branded", isBranded: true, action: {})
            }.environment(\.hotelBrand, .marriottHotels))
        largeDefaultVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: largeDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: largeDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPrimaryLargePrice() throws {
        let largePriceVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Book Now", currency: .init(amount: 513.54, currencyCode: "USD"), action: {})
            }.environment(\.hotelBrand, .marriottHotels))
        largePriceVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: largePriceVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: largePriceVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPrimaryLoading() throws {
        let loadingVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Loading", isLoading: true, action: {})
                PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: {})
                    .environment(\.hotelBrand, .moxyHotels)
                PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: {})
            }.environment(\.hotelBrand, .marriottHotels))
        loadingVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: loadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: loadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPrimaryDisabled() throws {
        let disabledVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Disabled", action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .marriottHotels))
        disabledVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: disabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: disabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testMediumDefault() throws {
        let mediumDefaultVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Medium", type: .medium, action: {})
                PrimaryButton("Primary Medium", type: .medium, isBranded: true, action: {})
            }.environment(\.hotelBrand, .courtyard))
        mediumDefaultVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: mediumDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: mediumDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testMediumIcon() throws {
        let mediumIconVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: {})
                PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), isBranded: true, action: {})
                    .environment(\.hotelBrand, .moxyHotels)
                PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .courtyard))
        mediumIconVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: mediumIconVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: mediumIconVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testMediumLoading() throws {
        let mediumLoadingVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Loading", type: .medium, isLoading: true, action: {})
                PrimaryButton("Loading", type: .medium, isLoading: true, isBranded: true, action: {})
            }.environment(\.hotelBrand, .courtyard))
        mediumLoadingVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: mediumLoadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: mediumLoadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testMediumDisabled() throws {
        let mediumDisabledVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Medium Disabled", type: .medium, action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .courtyard))
        mediumDisabledVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: mediumDisabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: mediumDisabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSmallDefault() throws {
        let smallDefaultVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Small", type: .small, action: {})
            }.environment(\.hotelBrand, .sheraton))
        smallDefaultVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: smallDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: smallDefaultVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSmallIcon() throws {
        let smallIconVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("0", type: .small, icon: .system(type: .filter), action: {})
                PrimaryButton("0", type: .small, icon: .system(type: .filter), isBranded: true, action: {})
                    .environment(\.hotelBrand, .moxyHotels)
                PrimaryButton("0", type: .small, icon: .system(type: .filter), action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .sheraton))
        smallIconVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: smallIconVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: smallIconVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSmallLoading() throws {
        let smallLoadingVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Small", type: .small, isLoading: true, action: {})
            }.environment(\.hotelBrand, .sheraton))
        smallLoadingVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: smallLoadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: smallLoadingVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSmallDisabled() throws {
        let smallDisabledVc: UIViewController = UIHostingController(
            rootView: VStack {
                PrimaryButton("Primary Small", type: .small, action: {})
                    .disabled(true)
            }.environment(\.hotelBrand, .sheraton))
        smallDisabledVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: smallDisabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: smallDisabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
}
