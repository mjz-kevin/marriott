//
//  HotelAddressView.swift
//  MarriottShop
//
//  Created by Nobel on 2025/9/2.
//

import SwiftUI
import CommonData

extension SearchHotelDetail {
    
}

//struct HotelAddressView: View {
//    var body: some View {
//        VStack(alignment: .leading, spacing: .space.xLarge) {
//            VStack(alignment: .leading, spacing: .space.demiLarge) {
//                Text(Localizable.address)
//                    .textStyle(.overline)
//                    .textCase(.uppercase)
//                    .foregroundStyle(.theme.text.alternate)
//                
//                if let fullAddress = originalProperty?.fullAddress {
//                    Text(fullAddress)
//                        .textStyle(.subtitleExtraLarge)
//                }
//            }
//            .frame(maxWidth: .infinity, alignment: .leading)
//            
//            if let fullAddress = property.fullAddress {
//                Text(fullAddress)
//                    .textStyle(.bodyMedium)
//                    .frame(maxWidth: .infinity, alignment: .leading)
//            }
//        }
//        .foregroundStyle(.theme.text.default)
//        .appMargin()
//        .scaffold(largeTitle: String(localized: Localizable.localLanguage))
//        .task {
//            do {
//                if let countryCode = property.contact?.countryCode {
//                    try await TaskLocal.$requestLocale.withValue(Locale(identifier: countryCode)) {
//                        originalProperty = try await environment.propertyStore.property(for: property.id, cachePolicy: .networkOnly, writeResultsToCache: false)
//                    }
//                }
//            } catch {
//                print(error)
//            }
//        }
//    }
//}
//
//extension HotelAddressView {
//    private struct Localizable {
//        static var localLanguage: LocalizedStringResource {
//            .init(
//                "local_language",
//                defaultValue: "Local Language",
//                table: "HotelDetails",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Title for Local Language sheet"
//            )
//        }
//        
//        static var address: LocalizedStringResource {
//            .init(
//                "address",
//                defaultValue: "Address",
//                table: "HotelDetails",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Section title for address"
//            )
//        }
//    }
//}
//
//#Preview {
//    HotelAddressView(property: MockProperty.jwMarriottShanghai)
//}
