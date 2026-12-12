//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct CenteredCardViewTests {

    @Test func topPaddingTest() async throws {
        let standardTopPadding = await CenteredCardView(headerText: "").topPadding
        #expect(standardTopPadding == 24)
        
        let imageTopOffsetTopPadding = await CenteredCardView(cardType: .imageTopOffset(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").topPadding
        #expect(imageTopOffsetTopPadding == 16)
        
        let imageTopHeaderTopPadding = await CenteredCardView(cardType: .imageTopHeader(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").topPadding
        #expect(imageTopHeaderTopPadding == 16)
        
        let iconStandardTopPadding = await CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "").topPadding
        #expect(iconStandardTopPadding == 16)
        
        let iconSmallTopPadding = await CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "").topPadding
        #expect(iconSmallTopPadding == 12)
    }
    
    @Test func iconColorTest() async throws {
        let standardIconColor = await CenteredCardView(headerText: "").iconColor
        #expect(standardIconColor == Color.clear)
        
        let imageTopOffsetIconColor = await CenteredCardView(cardType: .imageTopOffset(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").iconColor
        #expect(imageTopOffsetIconColor == Color.clear)
        
        let imageTopHeaderIconColor = await CenteredCardView(cardType: .imageTopHeader(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").iconColor
        #expect(imageTopHeaderIconColor == Color.clear)
        
        let iconStandardIconColor = await CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "").iconColor
        #expect(iconStandardIconColor == Color.clear)
        
        let iconSmallIconColor = await CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "").iconColor
        #expect(iconSmallIconColor == Color.clear)
        
        // with hotel brand set
        let iconStandardHotelBrandIconColor = await CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "", hotelBrand: .acHotels).iconColor
        #expect(iconStandardHotelBrandIconColor == Color.HotelBrand.acHotels.category(.brandIcon))
        
        let iconSmallHotelBrandIconColor = await CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "", hotelBrand: .acHotels).iconColor
        #expect(iconSmallHotelBrandIconColor == Color.HotelBrand.acHotels.category(.brandIcon))
    }
    
    @Test func headerTextStyleTest() async throws {
        let standardHeaderText = await CenteredCardView(headerText: "").headerTextStyle
        #expect(standardHeaderText == TextStyleModifier.Style.subtitleMedium)
        
        let imageTopOffsetHeaderText = await CenteredCardView(cardType: .imageTopOffset(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").headerTextStyle
        #expect(imageTopOffsetHeaderText == TextStyleModifier.Style.subtitleMedium)
        
        let imageTopHeaderHeaderText = await CenteredCardView(cardType: .imageTopHeader(image: Image(icon: .hospitality(type: .accessibility))), headerText: "").headerTextStyle
        #expect(imageTopHeaderHeaderText == TextStyleModifier.Style.subtitleMedium)
        
        let iconStandardHeaderText = await CenteredCardView(cardType: .iconStandard(icon: .hospitality(type: .accessibility)), headerText: "").headerTextStyle
        #expect(iconStandardHeaderText == TextStyleModifier.Style.subtitleMedium)
        
        let iconSmallHeaderText = await CenteredCardView(cardType: .iconSmall(icon: .hospitality(type: .accessibility)), headerText: "").headerTextStyle
        #expect(iconSmallHeaderText == TextStyleModifier.Style.subtitleSmall)
    }

}
