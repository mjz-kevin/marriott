//
//  CountriesPickerInput.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import SwiftUI
import CommonUI

struct CountriesPickerInput: View {
    
    let countries = CountryLookupData.countries().map { PickerData(key: $0.code, label: $0.label) }
    
    @Binding var countryCode: String
    
    var body: some View {
        PickerInput("Countries", value: $countryCode, options: countries)
    }
}


#Preview("Countries", traits: .english) {
    @Previewable @State var countryCode: String = LoyaltyUXLConstants.chineseCountryCode
    @Previewable @State var phoneNumber: PhoneNumberInputValue = .init()
    
    NavigationStack {
        VStack(space: .spaceMedium) {
            CountriesPickerInput(countryCode: $countryCode)
            PhoneNumberInput(input: $phoneNumber)
        }
        .appMargin()
    }
}

struct PhoneNumberInputValue {
    var countryCode: String = ""
    var number: String = ""
}


struct PhoneNumberInput: View {
    let phoneCountryCodes = CountryLookupData.phoneCountries().map { PickerData(key: $0.code, label: $0.label) }
    
    @Binding var input: PhoneNumberInputValue
    
    var body: some View {
        HStack(space: .spaceMedium) {
            PickerInput("", value: $input.countryCode, options: phoneCountryCodes)
                .frame(width: 70)
                .padding(.top, 4)
            TextInput("", text: $input.number)
        }
    }
}

public struct PreviewInput: View {
    @State var countryCode: String = LoyaltyUXLConstants.chineseCountryCode
    @State var phoneNumber: PhoneNumberInputValue = .init()
    
    public init() { }
    
    public var body: some View {
        VStack(space: .spaceMedium) {
            CountriesPickerInput(countryCode: $countryCode)
            PhoneNumberInput(input: $phoneNumber)
        }
        .appMargin()
    }
}
