//
//  MockUXLService.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/24/25.
//


import Foundation
import SwiftUI
import Apollo
import UXL


public extension UXLMockRegistry {
    
    static var defaultMockables: [AnyMockHandler] {
        return [
            MockHandler<MockMemberProfile>(),
            MockHandler<MockGuestQRCode>(),
            MockHandler<MockAccountActivity>(),
            MockHandler<MockMutationGuestSecurityPrefs>(),
            MockHandler<MockWishlist>(),
            MockHandler<MockLookupsByTypes>(),
            MockHandler<MockGuestStayFeatures>(),
            MockHandler<MockLookupsByType>(),
            MockHandler<MockLookupCreditCardTypes>(),
            MockHandler<MockGuestRoomPreferences>()
        ]
    }
    
    @MainActor
    static var defaultMockRegistry: UXLMockRegistry {
        return UXLMockRegistry(mockables: UXLMockRegistry.defaultMockables)
    }
}

@MainActor
private struct UXLEnvironmentKey: @preconcurrency EnvironmentKey {
    static let defaultValue: any FetcherAsync = MockFetcher(mockRegistry: .defaultMockRegistry)
}

extension EnvironmentValues {
    var uxlClient: any FetcherAsync {
        get { self[UXLEnvironmentKey.self] }
        set { self[UXLEnvironmentKey.self] = newValue }
    }
}


//struct MockPaymentMethodServiceTrait: PreviewModifier {
//    func body(content: Content, context: Void) -> some View {
//        @Previewable @State var service: PaymentMethodService = 
//    }
//}



//struct MockDataTrait: PreviewModifier {
//func body (content: Content,
//context: Void) -> some
//View {
//@Previewable @State
//var manager = DataManager ()
//manager. setMock()
//return content
//• environment (manager)
//xtension PreviewTrait where T ==
//Preview.ViewTraits {
//static let mockData: Self
