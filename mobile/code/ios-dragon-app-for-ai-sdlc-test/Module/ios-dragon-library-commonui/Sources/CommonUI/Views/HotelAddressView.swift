//
//  HotelAddressView.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/2.
//

import SwiftUI

/// A view that displays address in both local language and user's current language.
/// This is used to show hotel addresses in their native language for easier navigation.
///
/// This view is designed to be reusable across different
/// modules (Shop, Booking, Trips, etc.) by using closures
/// instead of module-specific environment dependencies.
public struct HotelAddressView: View {
    /// The address in user's current language
    let currentLanguageAddress: String?
    /// A closure that fetches the address in the local language asynchronously
    let fetchLocalLanguageAddress: () async throws -> String?
    
    @State private var localLanguageAddress: String?
    
    public init(
        currentLanguageAddress: String?,
        fetchLocalLanguageAddress: @escaping () async throws -> String?
    ) {
        self.currentLanguageAddress = currentLanguageAddress
        self.fetchLocalLanguageAddress = fetchLocalLanguageAddress
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: .space.xLarge) {
            VStack(alignment: .leading, spacing: .space.demiLarge) {
                Text(Localizable.address)
                    .textStyle(.overline)
                    .textCase(.uppercase)
                    .foregroundStyle(.theme.text.alternate)
                
                if let localAddress = localLanguageAddress {
                    Text(localAddress)
                        .textStyle(.subtitleExtraLarge)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            
            if let currentAddress = currentLanguageAddress {
                Text(currentAddress)
                    .textStyle(.bodyMedium)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .foregroundStyle(.theme.text.default)
        .appMargin()
        .scaffold(largeTitle: String(localized: Localizable.localLanguage))
        .task {
            do {
                localLanguageAddress = try await fetchLocalLanguageAddress()
            } catch {
                print(error)
            }
        }
    }
}

extension HotelAddressView {
    private struct Localizable {
        static var localLanguage: LocalizedStringResource {
            .init(
                "local_language",
                defaultValue: "Local Language",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for Local Language sheet"
            )
        }
        
        static var address: LocalizedStringResource {
            .init(
                "Address",
                defaultValue: "Address",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Section title for address"
            )
        }
    }
}
