//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 5/18/25.
//

import SwiftUI
import CommonUI

struct CurrencySelectionView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
//    @Environment(\.hotelBrand) private var brandColor
    @State private var expandedCurrencySelection: Bool = false
    @Binding var currencyOption: Stay.CurrencyInfo.Option?
    

//    enum CurrencyOption {
//        case local
//        case alternate
//    }

    var options: [Stay.CurrencyInfo.Option] {
        [.local, trip.stay.currency.alternate].compactMap { $0 }
    }
    
    var shortCurrencyOptionTitle: String {
        guard let currencyOption else { return "" }
        switch currencyOption.code {
        case Stay.CurrencyInfo.Option.local.code: return String(localized: CheckInScreen.Localizable.currencyLocalLabel)
        default: return "ALT"
        }
    }
    
    var hotelCurrency: String {
        return trip.property.currency ?? "USD"
    }
    
    init(currencyOption: Binding<Stay.CurrencyInfo.Option?>) {
        self._currencyOption = currencyOption
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            TripsListItem {
                Text(CheckInScreen.Localizable.currencySectionTitle)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
            } trailingContent: {
                HStack {
                    Text(shortCurrencyOptionTitle)
                        .textStyle(.subtitleSmall)
                    Image(icon: .system(type: expandedCurrencySelection ? .arrow_up : .arrow_down))
                }
//                .foregroundStyle(brandColor?.category(.brandTextLink) ?? theme.textColor.defaultText.colorValue)
                .foregroundStyle(.brand.textLink)
                .onTapGesture {
                    expandedCurrencySelection.toggle()
                }
            }
            
            Text(CheckInScreen.Localizable.currencySectionSubtitle)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .padding(.top, .space.medium)
            
            if expandedCurrencySelection {
                expandedCurrencySelectionView
            }
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .padding(.vertical, .space.demiXLarge)
        .frame(maxWidth: .infinity, alignment: .leading)
//        .background(theme.backgroundColor.contentBackground.colorValue)
        .background(.theme.background.content)
        .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
    }
    
    var expandedCurrencySelectionView: some View {
        VStack(space: .spaceLarge) {
            TripsListRadioButton(
                tag: Stay.CurrencyInfo.Option.local,
                selection: $currencyOption,
                title: String(localized: CheckInScreen.Localizable.currencyLocalLabel),
                body: String(localized: CheckInScreen.Localizable.currencyLocalBody(hotelCurrency))
            )
            
            if let alternateCurrency = trip.stay.currency.alternate {
                TripsListRadioButton(
                    tag: alternateCurrency,
                    selection: $currencyOption,
                    title: String(localized: CheckInScreen.Localizable.currencyAlternateLabel),
                    body: String(localized: CheckInScreen.Localizable.currencyAlternateBody)
                )
            }
        }
        .onAppear {
            print(currencyOption)
        }
//        .foregroundStyle(theme.textColor.defaultText.colorValue)
        .foregroundStyle(.theme.text.default)
        .padding(.top, .space.large)
    }
}

#Preview {
    CurrencySelectionView(currencyOption: .constant(nil))
        .previewFontLoading()
        .environment(DataStore.mockStore())
        .environment(TripBuilder.checkInEligible)
        .environment(\.hotelBrand, .cityExpress)
}
