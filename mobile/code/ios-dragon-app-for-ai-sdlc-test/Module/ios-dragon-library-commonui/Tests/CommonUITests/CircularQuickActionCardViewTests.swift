//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct CircularQuickActionCardViewTests {

    @Test func iconColorTest() async throws {
        let unbrandedBackgroundIconColor = await CircularQuickActionCardView(icon: .hospitality(type: .accessibility), title: "", type: .hotelBranded(.acHotels)).iconColor
        #expect(unbrandedBackgroundIconColor == Color.HotelBrand.acHotels.category(.brandIcon))
        
        let brandedBackgroundIconColor = await CircularQuickActionCardView(icon: .hospitality(type: .accessibility), title: "", type: .hotelBranded(.acHotels), isBackgroundBranded: true).iconColor
        #expect(brandedBackgroundIconColor == Color.HotelBrand.acHotels.category(.brandActionReverse))
    }
    
    @Test func backgroundColorTest() async throws {
        let unbrandedBackgroundColor = await CircularQuickActionCardView(icon: .hospitality(type: .accessibility), title: "", type: .hotelBranded(.acHotels)).backgroundColor
        #expect(unbrandedBackgroundColor == nil)
        
        let brandedBackgroundColor = await CircularQuickActionCardView(icon: .hospitality(type: .accessibility), title: "", type: .hotelBranded(.acHotels), isBackgroundBranded: true).backgroundColor
        #expect(brandedBackgroundColor == Color.HotelBrand.acHotels.category(.brandActionBackground))
    }
}
