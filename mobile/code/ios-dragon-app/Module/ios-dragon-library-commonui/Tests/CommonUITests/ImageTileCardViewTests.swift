//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct ImageTileCardViewTests {

    @Test func imageHeightTest() async throws {
        let tallImageHeight = await ImageTileCardView(cardType: .tall, image: Image(icon: .hospitality(type: .accessibility)), heading: "").imageHeight
        #expect(tallImageHeight == 184)
        
        let squareImageHeight = await ImageTileCardView(cardType: .square, image: Image(icon: .hospitality(type: .accessibility)), heading: "").imageHeight
        #expect(squareImageHeight == 147)
    }

    @Test(.disabled("Unreliable bridging test"))
    func iconColorTest() async throws {
        let nonBrandIconColor = await ImageTileCardView(cardType: .square, image: Image(icon: .hospitality(type: .accessibility)), heading: "").iconColor
        #expect(nonBrandIconColor == DefaultTheme().iconColor.iconBasic.colorValue)
        
        let brandedIconColor = await ImageTileCardView(cardType: .square, image: Image(icon: .hospitality(type: .accessibility)), heading: "", hotelBrand: .acHotels).iconColor
        #expect(brandedIconColor == Color.HotelBrand.acHotels.category(.brandIcon))
    }
}
