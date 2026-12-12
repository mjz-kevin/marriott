//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/14/25.
//

import SwiftUI
import Common

public struct MemberWelcome: View {
    @Environment(\.colorTheme) var colorTheme
    
    var status: LoyaltyTier
    var label1: String
    var label2: String
    var action: (() -> Void)? = nil
    
    public init(status: LoyaltyTier, label1: String, label2: String, action: (() -> Void)? = nil) {
        self.status = status
        self.label1 = label1
        self.label2 = label2
        self.action = action
    }
    
    public var body: some View {
        Button {
            action?()
        } label: {
            GeometryReader { geometry in
                HStack(spacing: 0) {
                    Text(label1)
                        .lineLimit(2)
                        .textStyle(.labelExtraSmall)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: geometry.size.width * 0.41, alignment: .leading)
                    Spacer()
                    HStack(space: .spaceMedium) {
                        Text(label2)
                            .lineLimit(2)
                            .textStyle(.labelExtraSmall)
                            .multilineTextAlignment(.trailing)
                        Image.icon(.system(type: .arrow_right))
                    }
                    .frame(maxWidth: geometry.size.width * 0.56, alignment: .trailing)
                }
                .foregroundStyle(.theme.text.defaultInverse)
                .padding(.horizontal, with: .spaceXLarge)
                .frame(height: 48)
                .background(
                    LinearGradient(
                        stops: gradientColorStops,
                        startPoint: UnitPoint(x: 0, y: 1),
                        endPoint: UnitPoint(x: 1, y: 0.144)
                    )
                )
            }
        }
    }
    
    private var gradientColorStops: [Gradient.Stop] {
        switch status {
            
        case .member:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberMiddle.colorValue, location: 0.811)
                ]
        case .silver:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverMiddle.colorValue, location: 0.811)
                ]
        case .gold:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldMiddle.colorValue, location: 0.811)
            ]
        case .platinum:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumMiddle.colorValue, location: 0.811)
            ]
        case .titanium:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumMiddle.colorValue, location: 0.811)
            ]
        case .ambassador:
            return [
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorDark.colorValue, location: 0.189),
                Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorMiddle.colorValue, location: 0.811)
            ]
        }
    }
}

#Preview {
    VStack {
        MemberWelcome(status: .member, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        MemberWelcome(status: .silver, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        MemberWelcome(status: .gold, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        MemberWelcome(status: .platinum, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        MemberWelcome(status: .titanium, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        MemberWelcome(status: .ambassador, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
        
        MemberWelcome(status: .member, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
        MemberWelcome(status: .silver, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
        MemberWelcome(status: .gold, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
        MemberWelcome(status: .platinum, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
        MemberWelcome(status: .titanium, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
        MemberWelcome(status: .ambassador, label1: "Hello, Longernameexample", label2: "365 Nights • 1,000,000,000 Pts")
    }
    .previewLocale()
}
