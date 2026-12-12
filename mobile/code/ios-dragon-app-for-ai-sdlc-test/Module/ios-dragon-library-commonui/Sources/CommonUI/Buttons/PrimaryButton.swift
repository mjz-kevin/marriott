//
//  PrimaryButton.swift
//  CommonUI
//
//  Created by Bain Kennedy on 10/28/24.
//

import SwiftUI
import Common

public enum PrimaryButtonType {
    case large
    case largeWrapContent
    case medium
    case mediumFlex
    case small
    case smallFill
    case round
    case suggestion(edge: Edge)
//    case split // Not Implemented
}


/// Primary Button
/// Definition: Primary buttons indicate the primary action or task for the user. The color fill provides a stronger visual weight for the user. There should only be one primary button per page or card (not including modals).
/// Behavior: On tap, buttons initiate actions that include the following:
/// •     Open a new screen / page
/// •     Open a modal
/// •     Open a dropdown
public struct PrimaryButton: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    var type: PrimaryButtonType = .large
    
    var icon: Icon?
    var currency: Price?
    
    var inverse: Bool = false
    var isLoading: Bool = false
    var isBranded: Bool
    var isTier: Bool
    // add this property to limit the button display lines
    var lineLimit: Int = 1
    var action: () -> Void
    
    
    /// - Parameter label: String to display, localized
    /// - Parameter currency: [Optional] Currency object
    /// - Parameter type: PrimaryButtonType - Default .large
    /// - Parameter icon: [Optional] Icon to display (required for round type)
    /// - Parameter inverse: Used to inverse colors
    /// - Parameter isLoading: Used to show loading indicator - button deactivated
    /// - Parameter isBranded: Show current themed values from environment
    /// - Parameter action: Closure for code to run on button press.
    public init(_ label: LocalizedStringResource,
         currency: Price? = nil,
         type: PrimaryButtonType = .large,
         icon: Icon? = nil,
         inverse: Bool = false,
         isLoading: Bool = false,
         isBranded: Bool = false,
         isTier: Bool = false,
         lineLimit: Int = 1,
         action: @escaping () -> Void
    ) {
        self.label = label
        self.currency = currency
        self.icon = icon
        self.inverse = inverse
        self.type = type
        self.isLoading = isLoading
        self.isBranded = isBranded
        self.isTier = isTier
        self.lineLimit = lineLimit
        self.action = action
    }

    var loadingScaleSize: CGFloat {
        switch type {
        case .small, .smallFill, .medium:
            return 0.6
        default:
            return 0.75
        }
    }
    
    // a text view that will display for the button
    @ViewBuilder
    var textView: some View {
        if let currency {
            // currency view will show the price based on the locale and currency code
            HStack {
                Text(label)
                    .fixedSize(horizontal: true, vertical: false)
                CurrencyText(currency: currency)
                    .fixedSize(horizontal: true, vertical: false)
                if let currencyCode = currency.currencyCode {
                    Text(currencyCode)
                }
            }
        } else {
            Text(label)
        }
    }
    
    public var body: some View {
        ZStack {
                Button(action: {
                    if !isLoading {
                        action()
                    }
                }, label: {
                    HStack(spacing: SpaceToken.spaceMedium.size) {
                        if case .round = type, let icon {
                            icon.image
                        } else {
                            if isLoading {
                                ProgressView()
                                    .progressViewStyle(.circular)
//                                    .scaleEffect(loadingScaleSize)
                            } else if let icon {
                                icon.image
                                    .resizable()
                                    .frame(width: 16, height: 16)
                                    .accessibilityIdentifier("buttonIcon")
                            }
                            textView
                                .lineLimit(lineLimit)
                                .accessibilityIdentifier("buttonLabel")
                        }
                    }
                })
                .primaryButtonStyle(type: type, inverse: inverse, branded: isBranded, loyaltyTier: isTier)
                .allowsHitTesting(!isLoading)
                .accessibilityIdentifier("primaryButton")
                
            // This is used to block tapping while loading if the button is not disabled.
//                if isLoading {
//                    GeometryReader { reader in
//                        Color.clear
//                            .contentShape(Rectangle())
//                            .frame(width: reader.size.width, height: reader.size.height)
//                            .onTapGesture {
//                                print("Tap Blocked")
//                            }
//                    }
//                }
        }
        .primaryButtonSize(for: type)
    }
}

extension View {
    
    @ViewBuilder
    func primaryButtonSize(for type: PrimaryButtonType) -> some View {
        switch type {
        case .small, .medium:
            self.fixedSize()
        default:
            self
        }
    }
}


public enum PrimaryButtonStyleType {
    case regular(inverse: Bool)
    case branded(inverse: Bool)
    case loyaltyTier
}


@MainActor public struct PrimaryButtonStyleImpl: ButtonStyle, @preconcurrency PrimaryButtonStyle {
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.isEnabled) var isEnabled
    @Environment(\.hotelBrand) var hotelBrand
    @Environment(\.loyaltyTier) var loyaltyTier
    
    
    
    var type: PrimaryButtonType = .large
    var styleType: PrimaryButtonStyleType = .regular(inverse: false)
    
    var inverse: Bool {
        switch styleType {
        case .regular(let inverse):
            return inverse
        case .branded(inverse: let inverse):
            return inverse
        case .loyaltyTier:
            return loyaltyTier == .ambassador || loyaltyTier == .titanium ? true : false
        }
    }
    
    var branded: Bool {
        switch styleType {
        case .branded: return true
        default: return false
        }
    }
    var forTier: Bool {
        switch styleType {
        case .loyaltyTier: return true
        default: return false
        }
    }
    

    public init(type: PrimaryButtonType = .large, inverse: Bool = false, branded: Bool = false, loyaltyTier: Bool = false) {
        self.type = type
        
        if branded {
            self.styleType = .branded(inverse: inverse)
        } else if loyaltyTier {
            // Ignore inverse value // Only show on titanium or ambassador
            // calculated when style is ready
            self.styleType = .loyaltyTier
        } else {
            self.styleType = .regular(inverse: inverse)
        }
        
    }
    
    public var backgroundColor: Color {
        if isEnabled {
            if inverse {
                colorTheme.backgroundColor.actionBackgroundInverse.colorValue
            } else if let hotelBrand, branded {
                hotelBrand.category(.brandActionBackground)
            } else if let loyaltyTier, forTier {
                loyaltyTier.actionBackgroundColor()
            } else {
                colorTheme.backgroundColor.actionBackground.colorValue
            }
        } else {
            colorTheme.backgroundColor.actionDisabled.colorValue
        }
    }
    public var foregroundColor: Color {
        if isEnabled {
            if inverse {
                Color.black
            } else if hotelBrand != nil, branded {
                colorTheme.textColor.defaultTextInverse.colorValue
            } else if loyaltyTier != nil, forTier {
                Color.white
            } else {
                colorTheme.textColor.defaultTextReverse.colorValue
            }
        } else {
            colorTheme.textColor.defaultTextReverse.colorValue
        }
    }
    
    
    public var pressedColor: Color {
        colorScheme == .dark ?
            .standard.base20.opacity(0.2) :
            .white.opacity(0.20)
    }
    
    public var frameWidth: CGFloat? {
        switch type {
        case .smallFill, .large, .mediumFlex:
            return .infinity
        default:
            return nil
        }
    }
    
    public var horizontalPadding: SpaceToken {
        switch type {
        case .mediumFlex: return .spaceXXLarge
        // adjust large horizontal padding to a small space to load more characters in the view
        case .large, .largeWrapContent, .medium: return .spaceXLarge
        case .round, .suggestion: return .demiXLarge
        case .small, .smallFill: return .spaceLarge
        }
    }
    
    public var verticalPadding: SpaceToken {
        switch type {
        case .round: return .demiXLarge
        case .suggestion: return .spaceLarge
        case .large, .largeWrapContent: return .spaceLarge
        case .medium, .mediumFlex: return .spaceDemiLarge
        case .small, .smallFill: return .spaceMedium
        }
    }
    
    

    public var textStyle: TextStyleModifier.Style {
        switch type {
        case .large, .largeWrapContent:
            return .buttonLarge
        case .medium, .mediumFlex, .small, .smallFill, .suggestion:
            return .buttonSmall
        default:
            return .buttonLarge
        }
    }
    
    @ViewBuilder
    func pointer(configuration: Configuration) -> some View {
        if case .suggestion = type {
            Triangle()
                .fill(backgroundColor)
                .fill(configuration.isPressed ? pressedColor : Color.clear)
                .frame(width: 20, height: 11)
                .rotationEffect(.degrees(180))
                .offset(y: 8)
                
        }
    }
    
    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .textStyle(textStyle)
            .padding(.vertical, verticalPadding.size)
            .padding(.horizontal, horizontalPadding.size)
            .frame(maxWidth: frameWidth)
            .background(backgroundColor)
            .foregroundColor(foregroundColor)
            .accentColor(foregroundColor)
            .tint(foregroundColor)
            .overlay {
                if configuration.isPressed {
                    pressedColor
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000).radius))
            .tint(foregroundColor)
            .clipShape(RoundedRectangle.withCircle)
            .overlay(pointer(configuration: configuration), alignment: .bottom)
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .animation(.easeInOut(duration: 0.1).delay(0.10), value: configuration.isPressed)
    }
}

public extension ButtonStyle where Self == PrimaryButtonStyleImpl {
    static var primaryButton: Self { Self.init()}
}

struct Triangle: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.midX, y: rect.minY)) // Top center of triangle
        path.addLine(to: CGPoint(x: rect.minX, y: rect.maxY)) // Bottom left corner
        path.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY)) // Bottom right corner
        path.closeSubpath() // Connect back to top center
        return path
    }
}

public extension View {
    @ViewBuilder
    func primaryButtonStyle(type: PrimaryButtonType = .large, inverse: Bool = false, branded: Bool = false, loyaltyTier: Bool = false) -> some View {
        buttonStyle(PrimaryButtonStyleImpl(type: type, inverse: inverse, branded: branded, loyaltyTier: loyaltyTier))
    }
}

#Preview {
    @Previewable @State var fontsLoaded: Bool = false
    
    let action: () -> Void = {
        print("Action Pressed")
    }
    
    VStack {
        if fontsLoaded {
            List {
                Group {
                    Section("Loyalty Tier") {
                        ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                            PrimaryButton("\(tier.name)", type: .large, isTier: true, action: action)
                                .environment(\.loyaltyTier, tier)
                        }
                    }
                    Section("Primary Suggestion") {
                        PrimaryButton("Book for tonight?", type: .suggestion(edge: .bottom), action: action)
                    }
                }
                Group {
                    Section("Primary Rounded") {
                        PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), action: action)
                        PrimaryButton("Add", type: .round, icon: .system(type: .arrow_right), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("Add", type: .round, icon: .system(type: .plus), isBranded: true, action: action)
                            .disabled(true)
                    }
                }
                .environment(\.hotelBrand, .marriottHotels)
                
                Section("Primary Large Default ") {
                    PrimaryButton("Primary Large", action: action)
                    PrimaryButton("Primary Branded", isBranded: true, action: action)
                        .environment(\.hotelBrand, .moxyHotels)
                    PrimaryButton("Primary Branded", isBranded: true, action: action)
                }
                .environment(\.hotelBrand, .residenceInn)
                
                Section("Primary Wrap Content Large") {
                    PrimaryButton("Primary Wrap Content Large", type: .largeWrapContent, action: {})
                }
                .environment(\.hotelBrand, .residenceInn)
                
                Section("Primary Large Price") {
                    PrimaryButton("Book Now", currency: .init(amount: 513.54, currencyCode: "CNY"), action: action)
                }
                Section("Primary Loading") {
                    PrimaryButton("Primary Loading", isLoading: true, action: action)
                    PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: action)
                        .environment(\.hotelBrand, .moxyHotels)
                    PrimaryButton("Primary Loading", isLoading: true, isBranded: true, action: action)
                    
                }
                .environment(\.hotelBrand, .renaissanceHotels)
                
                Section("Primary Disabled") {
                    PrimaryButton("Primary Disabled", action: action)
                        .disabled(true)
                }
                
                Group {
                    Section("Primary Medium Default") {
                        PrimaryButton("Primary Medium", type: .medium, action: action)
                        PrimaryButton("Primary Medium", type: .medium, isBranded: true, action: action)
                    }
                    
                    // TODO needs Icon
                    Section("Primary Medium Icon") {
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: action)
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("Primary Medium", type: .medium, icon: .system(type: .add), action: action)
                            .disabled(true)

                    }
                    
                    Section("Primary Medium Loading") {
                        PrimaryButton("Loading", type: .medium, isLoading: true, action: action)
                        PrimaryButton("Loading", type: .medium, isLoading: true, isBranded: true, action: action)
                    }
                    
                    Section("Primary Medium Disabled") {
                        PrimaryButton("Primary Loading", type: .medium, action: action)
                            .disabled(true)
                    }
                }
                .environment(\.hotelBrand, .moxyHotels)
                
                Group {
                    Section("Primary Small Default") {
                        PrimaryButton("Primary Small", type: .small, action: action)
                    }
                    
                    // TODO needs Icon
                    Section("Primary Small Icon") {
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), action: action)
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), isBranded: true, action: action)
                            .environment(\.hotelBrand, .moxyHotels)
                        PrimaryButton("0", type: .small, icon: .system(type: .filter), action: action)
                            .disabled(true)
                    }
                    
                    Section("Primary Small Loading") {
                        PrimaryButton("Primary Small", type: .small, isLoading: true, action: action)
                    }
                    
                    Section("Primary Small Disabled") {
                        PrimaryButton("Primary Small", type: .small, action: action)
                            .disabled(true)
                    }
                }
                
                
            }
        } else {
            ProgressSpinner()
        }
    }
    .onAppear {
        Font.registerMarriottFonts()
        fontsLoaded = true
    }
}

