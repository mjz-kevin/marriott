//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/15/25.
//

import SwiftUI

public struct Rating: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.hotelBrand) var hotelBrand
    
    var rating: Double
    var ratingCount: Int
    var isBranded: Bool
    var action: (() -> Void)? = nil
    
    public init(rating: Double, ratingCount: Int, isBranded: Bool = true, action: (() -> Void)? = nil) {
        self.rating = rating
        self.ratingCount = ratingCount
        self.isBranded = isBranded
        self.action = action
    }
    
    public var body: some View {
        if let action = action {
            Button {
                action()
            } label: {
                content()
            }
        } else {
            content()
        }
    }
    @ViewBuilder
    private func content() -> some View {
        HStack(space: .spaceSmall) {
            Image.icon(.system(type: .star_filled), size: .extraSmall)
            
            Text("\(rating.formatted(.number.precision((.fractionLength(1))))) (\(ratingCount.description))")
        }
        .foregroundStyle(resolvedHotelBrand?.category(.brandTextLink) ?? colorTheme.iconColor.iconAlt.colorValue)
    }
    
    private var resolvedHotelBrand: Color.HotelBrand? {
        if (!isBranded) {
            return nil
        } else {
            return hotelBrand
        }
    }
}

#Preview {
    VStack {
        Rating(rating: 4.5, ratingCount: 1234)
        Rating(rating: 4.5, ratingCount: 234)
        Rating(rating: 4.5, ratingCount: 234, isBranded: false)
        
        Text("Clickable:")
        Rating(rating: 4.5, ratingCount: 1234) {}
        Rating(rating: 4.5, ratingCount: 234) {}
        Rating(rating: 4.5, ratingCount: 234, isBranded: false) {}
    }
    .environment(\.hotelBrand, .moxyHotels)
}
