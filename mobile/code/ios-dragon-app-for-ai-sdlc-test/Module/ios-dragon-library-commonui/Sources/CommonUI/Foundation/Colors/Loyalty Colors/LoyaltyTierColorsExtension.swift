
import Common
import SwiftUI

public extension LoyaltyTier {
    func tintColor() -> Color {
        switch self {
        case .member: .loyaltySolid.memberSolid
        case .silver: .loyaltySolid.memberSilver
        case .gold: .loyaltySolid.goldSolid
        case .platinum: .loyaltySolid.platinumSolid
        case .titanium: .loyaltySolid.titaniumSolid
        case .ambassador: .loyaltySolid.ambassadorSolid
        }
    }

    func actionBackgroundColor() -> Color {
        switch self {
        case .member: .loyaltyActionBackground.member
        case .silver: .loyaltyActionBackground.silver
        case .gold: .loyaltyActionBackground.gold
        case .platinum: .loyaltyActionBackground.platinum
        case .titanium: .loyaltyActionBackground.titanium
        case .ambassador: .loyaltyActionBackground.ambassador
        }
    }
    
    func highlightColor() -> Color {
        switch self {
        case .member: .loyaltyHighlight.memberHighlight
        case .silver: .loyaltyHighlight.silverHighlight
        case .gold: .loyaltyHighlight.goldHighlight
        case .platinum: .loyaltyHighlight.platinumHighlight
        case .titanium: .loyaltyHighlight.titaniumHighlight
        case .ambassador: .loyaltyHighlight.ambassadorHighlight
        }
    }
    
    func newYearMoonTintColor(in theme: any Theme) -> Color {
        switch self {
        case .member: .standard.accent10
        case .silver: theme.iconColor.iconSilver.colorValue
        case .gold: theme.iconColor.iconGold.colorValue
        case .platinum: theme.iconColor.iconPlatinum.colorValue
        case .titanium: theme.iconColor.iconTitanium.colorValue
        case .ambassador: theme.iconColor.iconAmbassador.colorValue
        }
    }

    func iconColor(in theme: any Theme) -> Color {
        switch self {
        case .member: theme.iconColor.iconBasic.colorValue
        case .silver: theme.iconColor.iconSilver.colorValue
        case .gold: theme.iconColor.iconGold.colorValue
        case .platinum: theme.iconColor.iconPlatinum.colorValue
        case .titanium: theme.iconColor.iconTitanium.colorValue
        case .ambassador: theme.iconColor.iconAmbassador.colorValue
        }
    }
    
    @ViewBuilder
    func bannerGradient() -> LinearGradient {
        let (color1, color2, color3) = bannerGradientColor
        
        LinearGradient(
            stops: [
                Gradient.Stop(color: color1, location: 0.00),
                Gradient.Stop(color: color2, location: 0.52),
                Gradient.Stop(color: color3, location: 1.00),
            ],
            startPoint: UnitPoint(x: 0.06, y: 0.91),
            endPoint: UnitPoint(x: 0.94, y: 0.08)
        )
        
    }
    
    @ViewBuilder
    func bannerGradientView() -> some View {
        ZStack {
            bannerGradient()
        }
        .ignoresSafeArea()
        .scaledToFill()
    }

    /// Tier-colored loyalty gradient header sized to design ratio, with top bleed for overscroll bounce.
    ///
    /// Uses fixed tier palette colors in both light and dark mode (not theme-adaptive).
    @ViewBuilder
    func loyaltyGradientHeaderView(
        ratio: LoyaltyGradientRatio = .oneToOne,
        animationEnabled: Bool = true
    ) -> some View {
        GeometryReader { geometry in
            let width = geometry.size.width
            let bleed = LoyaltyGradientConstants.overscrollBleed
            let visibleHeight = ratio.height(forWidth: width)

            LoyaltyGradientView(
                tier: self,
                ratio: ratio,
                animationEnabled: animationEnabled,
                contentInsetTop: bleed
            )
            .frame(width: width, height: visibleHeight + bleed)
            .offset(y: -bleed)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
        }
        .frame(maxWidth: .infinity)
        .ignoresSafeArea(edges: .top)
    }
    
    var bannerGradientColor: (Color, Color, Color) {
        switch self {
        case .silver: return (
            .loyaltyGradient.silverDark,
            .loyaltyGradient.silverMiddle,
            .loyaltyGradient.silverLight
        )
        case .gold: return (
            .loyaltyGradient.goldDark,
            .loyaltyGradient.goldMiddle,
            .loyaltyGradient.goldLight
        )
        case .platinum: return (
            .loyaltyGradient.platinumDark,
            .loyaltyGradient.platinumMiddle,
            .loyaltyGradient.platinumLight
        )
        case .titanium: return (
            .loyaltyGradient.titaniumDark,
            .loyaltyGradient.titaniumMiddle,
            .loyaltyGradient.titaniumLight
        )
        case .ambassador: return (
            .loyaltyGradient.ambassadorDark,
            .loyaltyGradient.ambassadorMiddle,
            .loyaltyGradient.ambassadorLight
        )
        default: return (
            .loyaltyGradient.memberDark,
            .loyaltyGradient.memberMiddle,
            .loyaltyGradient.memberLight
        )
            
        }
    }
    
    func backgroundGraident() -> LinearGradient {
        switch self {
        case .member:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.75, green: 0.34, blue: 0.13), location: 0.00),
                    Gradient.Stop(color: Color(red: 1, green: 0.59, blue: 0.37), location: 1.00)
                ],
                startPoint: UnitPoint(x: 0.53, y: 0),
                endPoint: UnitPoint(x: 0.35, y: 1.2)
            )
        case .silver:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.34, green: 0.36, blue: 0.43), location: 0.00),
                    Gradient.Stop(color: Color(red: 0.44, green: 0.46, blue: 0.55), location: 0.52),
                    Gradient.Stop(color: Color(red: 0.6, green: 0.64, blue: 0.81), location: 1.00),
                ],
                startPoint: UnitPoint(x: 0.97, y: 0.05),
                endPoint: UnitPoint(x: 0, y: 0.93)
                )
        case .gold:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.44, green: 0.28, blue: 0.09), location: 0.00),
                    Gradient.Stop(color: Color(red: 0.53, green: 0.4, blue: 0.24), location: 0.52),
                    Gradient.Stop(color: Color(red: 0.87, green: 0.71, blue: 0.49), location: 1.00),

                ],
                startPoint: UnitPoint(x: 1, y: 0.14),
                endPoint: UnitPoint(x: 0, y: 1.13)

            )
        case .platinum:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.26, green: 0.27, blue: 0.29), location: 0.00),
                    Gradient.Stop(color: Color(red: 0.38, green: 0.38, blue: 0.4), location: 0.52),
                    Gradient.Stop(color: Color(red: 0.66, green: 0.65, blue: 0.65), location: 1.00),
                ],
                startPoint: UnitPoint(x: 1.04, y: -0.03),
                endPoint: UnitPoint(x: 0, y: 0.94)
            )
        case .titanium:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.16, green: 0.08, blue: 0.11), location: 0.00),
                    Gradient.Stop(color: Color(red: 0.26, green: 0.12, blue: 0.18), location: 0.52),
                    Gradient.Stop(color: Color(red: 0.39, green: 0.32, blue: 0.33), location: 1.00),
                ],
                startPoint: UnitPoint(x: 1.03, y: -0.02),
                endPoint: UnitPoint(x: 0, y: 0.91)
            )
        case .ambassador:
            return LinearGradient(
                stops: [
                    Gradient.Stop(color: Color(red: 0.12, green: 0.11, blue: 0.13), location: 0.00),
                    Gradient.Stop(color: Color(red: 0.24, green: 0.23, blue: 0.25), location: 0.52),
                    Gradient.Stop(color: Color(red: 0.49, green: 0.49, blue: 0.51), location: 1.00),
                ],
                startPoint: UnitPoint(x: 0.98, y: 0),
                endPoint: UnitPoint(x: -0.06, y: 0.97)
            )
        }
        
    }
}
