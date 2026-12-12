//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import SwiftUI

public struct VariantQuickActionCardView: View {
    @Environment(\.colorTheme) var theme
    
    public var cardType: CardType
    public var icon: Icon?
    public var heading: String
    public var primaryButton: ButtonConfiguration?
    public var secondaryButton: ButtonConfiguration?
    public var hotelBrand: Color.HotelBrand?
    public var isHotelBranded: Bool = false
    public var isDividerVisible: Bool = false
    
    /// Width/height based on card type
    var cardSize: (width: CGFloat, height: CGFloat) {
        switch cardType {
        case .small:
            return (width: 93, height: 96)
        case .large:
            return (width: 147.5, height: 149)
        }
    }
    
    public var body: some View {
        ZStack(alignment: .center) {
            switch cardType {
            case .small:
                smallCardContent
            case .large:
                largeCardContent
            }
        }
        .frame(width: cardSize.width, height: cardSize.height)
        .background(theme.backgroundColor.cardBackground.colorValue)
        .border(color: theme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusLarge)
        .shadow(type: .shadow02)
    }
    
    var smallCardContent: some View {
        VStack {
            
        }
    }
    
    var largeCardContent: some View {
        VStack {
            
        }
    }
}

// MARK: - Configuration Types
public extension VariantQuickActionCardView {
    enum CardType: Equatable {
        case small
        case large
    }
    
    struct ButtonConfiguration {
        var title: String?
        var icon: Icon?
        var onTap: (() -> Void)?
    }
}

//#Preview {
//    VariantQuickActionCardView()
//}
