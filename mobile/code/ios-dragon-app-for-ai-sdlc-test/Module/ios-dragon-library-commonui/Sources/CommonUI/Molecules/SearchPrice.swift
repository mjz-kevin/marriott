//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/15/25.
//

import SwiftUI

public enum SearchPriceType {
    case `default`(price: Decimal)
    case promo(price: Decimal, promoName: String)
    case pointsCash(price: Decimal, points: Int)
    case unavailable(message: String)
    case informationIcon(price: Decimal, action: () -> Void)
}

public struct SearchPrice: View {
    var priceType: SearchPriceType
    var description: String? = nil
    var buttonLabel: LocalizedStringResource? = nil
    var buttonAction: (() -> Void)? = nil
    
    public init(priceType: SearchPriceType, description: String? = nil, buttonLabel: LocalizedStringResource? = nil, buttonAction: (() -> Void)? = nil) {
        self.priceType = priceType
        self.description = description
        self.buttonLabel = buttonLabel
        self.buttonAction = buttonAction
    }
    
    public var body: some View {
        HStack(alignment: verticalAlignment, space: .spaceMedium) {
            if case .unavailable(let message) = priceType {
                Text(message)
                    .textStyle(.labelSmall)
                    .foregroundStyle(.theme.text.alternate)
            } else {
                VStack(alignment: .leading, spacing: 0) {
                    if let costText = costText {
                        HStack(alignment: .firstTextBaseline, space: .spaceSmall) {
                            Text(costText)
                                .textStyle(.priceActive)
                            Text(currencyLabel)
                                .textStyle(.labelExtraSmall)
                        }
                        .offset(y: -3)
                        .foregroundStyle(.theme.text.default)
                        .padding(.top, pricePadding)
                    }
                    if case .pointsCash(let price, _) = priceType {
                        HStack(alignment: .bottom, space: .spaceSmall) {
                            Text(formatPrice(price))
                                .textStyle(.priceCurrencyActive)
                            Text(currencyLabel)
                                .textStyle(.labelExtraSmall)
                        }
                        .foregroundStyle(.theme.text.default)
                    }
                    if let description = description {
                        if case .informationIcon(_, action: let action) = priceType {
                            Button {
                                action()
                            } label: {
                                Text(description + " ⓘ")
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(.theme.text.alternate)
                            }
                        } else {
                            Text(description)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                    if case .promo(_, let promoName) = priceType {
                        HStack(space: .spaceSmall) {
                            Image.icon(.hospitality(type: .tag), size: .small)
                            Text(promoName)
                                .textStyle(.labelExtraSmall)
                        }
                        .padding(.top, with: .spaceLarge)
                        .foregroundStyle(.theme.text.attention)
                    }
                }
            }
            
            Spacer()
            if let buttonLabel = buttonLabel, let buttonAction = buttonAction {
                PrimaryButton(buttonLabel, type: .small) {
                    buttonAction()
                }
                .padding(.vertical, buttonPadding)
            }
        }
    }
    
    var verticalAlignment: VerticalAlignment {
        if case .unavailable(_) = priceType {
            return .center
        } else {
            return .top
        }
    }
    
    var buttonPadding: CGFloat {
        switch priceType {
        case .pointsCash:
            return 0
        default:
            return SpaceToken.spaceSmall.size
        }
    }
    
    var pricePadding: CGFloat {
        switch priceType {
        case .pointsCash:
            return SpaceToken.spaceMedium.size
        default:
            return 0
        }
    }
    
    var currencyLabel: String {
        if case .pointsCash(_, _) = priceType {
            return String(localized: LocalizedStringResource("points_per_stay", bundle: .atURL(Bundle.module.bundleURL)))
        } else {
            let currency = Locale.current.currency?.identifier ?? "CNY"
            let nightLabel = String(localized: LocalizedStringResource("night", bundle: .atURL(Bundle.module.bundleURL)))
            return "\(currency) / \(nightLabel)"
        }
    }
    
    var currencyText: String? {
        switch priceType {
        case .`default`(price: let price):
            return formatPrice(price)
        case .promo(price: let price, _):
            return formatPrice(price)
        case .pointsCash(_, let points):
            return points.formatted(.number.decimalSeparator(strategy: .always))
        case .unavailable(message: _):
            return nil
        case .informationIcon(price: let price, _):
            return formatPrice(price)
        }
    }
    
    func formatPrice(_ price: Decimal) -> String {
        return price.formatted(.currency(code: Locale.current.currency?.identifier ?? "CNY"))
    }
    
    var costText: String? {
        switch priceType {
        case .`default`(price: let price):
            return price.toCurrency()
        case .promo(price: let price, _):
            return price.toCurrency()
        case .pointsCash(price: _, points: let points):
            return points.formatted(.number.precision(.fractionLength(0)))
        case .unavailable(message: _):
            return nil
        case .informationIcon(price: let price, _):
            return price.toCurrency()
        }
    }
}

private extension Decimal {
    func toCurrency() -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .currency
        formatter.maximumFractionDigits = 0
        formatter.currencyCode = Locale.current.currency?.identifier ?? "CNY"
        return formatter.string(for: self) ?? ""
    }
}

#Preview {
    VStack {
        SearchPrice(priceType: .default(price: 500), description: "Taxes & Fees Included", buttonLabel: "Select Room", buttonAction: {})
        SearchPrice(priceType: .promo(price: 500, promoName: "Promo Name"), description: "Taxes & Fees Included", buttonLabel: "Select Room", buttonAction: {})
        SearchPrice(priceType: .pointsCash(price: 500, points: 4000), description: "Includes 50 USD Resort Fee", buttonLabel: "Select Room", buttonAction: {})
        SearchPrice(priceType: .unavailable(message: "Unavailable Copy"), buttonLabel: "Select Room", buttonAction: {})
        SearchPrice(priceType: .informationIcon(price: 500, action: {}), description: "Includes 33 USD fee", buttonLabel: "Select Room", buttonAction: {})
    }
    .previewLocale()
}
