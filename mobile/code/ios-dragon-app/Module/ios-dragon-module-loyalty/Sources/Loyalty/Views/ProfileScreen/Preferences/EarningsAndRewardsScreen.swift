//
//  EarningsAndRewardsScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/20/25.
//

import SwiftUI
import CommonUI
import UXL

enum RewardsCurrencyCode: String {
    case Points = "HP"
    case Miles = "MI"
}

struct EarningsAndRewardsScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(\.dismiss) var dismiss
    
    @State var selectionCode: RewardsCurrencyCode? = .Points
    @State var selectedAirline: String = ""
    @State var selectedAirlineErrorMessage: String? = nil
    @State var frequentFlyerNumber: String = ""
    @State var frequentFlyerNumberError: String? = nil
    @State var ctaLoading: Bool = false
    
    
    var body: some View {
        TrackableScrollView(title: .Preferences.preferencesEarningAndRewards) {
            VStack {
                VStack(space: .spaceLarge) {
                    HStack {
                        RadioButton(tag: RewardsCurrencyCode.Points,
                                    selection: $selectionCode,
                                    label: String(localized: Localizable.pointsLabel))
                            .textStyle(.subtitleLarge)
                            .accessibilityIdentifier("pointsRadioButton")
                        Spacer()
                    }
                    
                
                    HorizontalDivider()
                    
                    HStack {
                        RadioButton(tag: RewardsCurrencyCode.Miles,
                                    selection: $selectionCode,
                                    label: String(localized: Localizable.milesLabel))
                            .textStyle(.subtitleLarge)
                            .accessibilityIdentifier("milesRadioButton")
                        Spacer()
                    }
                    
                    // always rendered so it can start loading values
                    LookupPickerInput(Localizable.airlineLabel, type: .partners, selectedValue: $selectedAirline, pickerType: .table, errorMessage: selectedAirlineErrorMessage, hide: selectionCode == .Points)
                    if selectionCode == .Miles {
                        TextInput(Localizable.frequenFlyerNumberLabel, text: $frequentFlyerNumber, errorMessage: frequentFlyerNumberError)
                    }
                }
                .buttonStyle(.plain)
                .padding(.vertical, with: .spaceLarge)
                
                Spacer()
            }
            .appMargin()
        }
        .accessibilityIdentifier("earningAndRewardsTitle")
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, isLoading: ctaLoading) {
           savePreferences()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .hideBonvoyTabBar()
        .task {
            if let rewards = loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards {
                selectionCode = RewardsCurrencyCode.init(rawValue: rewards.currencyCode)
                
                selectedAirline = rewards.partners.first?.partnerCode ?? ""
                frequentFlyerNumber = rewards.partners.first?.account ?? ""
            }
        }
    }
    
    func savePreferences() {
        var errorFound = false
        if selectionCode == .Miles {
            if selectedAirline.isEmpty {
                selectedAirlineErrorMessage = String(localized: Localizable.selectedAirlineError)
                errorFound = true
            }
            if frequentFlyerNumber.isEmpty || !frequentFlyerNumber.allSatisfy({ $0.isLetter || $0.isNumber }) {
                frequentFlyerNumberError = String(localized: Localizable.frequenFlyerNumberError)
                errorFound = true
            }
        }
        
        if errorFound {
            return
        }
        
        ctaLoading = true
        Task {
            defer { ctaLoading = false }
            do {
                let isMilesSelected = selectionCode == .Miles
                try await loyaltyEnvironment.updateLoyaltyRewards(
                    currency: (selectionCode ?? .Points).rawValue,
                    airlineCode: isMilesSelected ? selectedAirline : nil,
                    frequentFlyerNumber: isMilesSelected ? frequentFlyerNumber : nil
                )
                snackbar.show(message: LocalizedStringResource.Preferences.preferencesUpdateSuccessMessage.toString(),
                              duration: .interactive,
                              actions: [.dismiss])
                dismiss()
            } catch let error as UXLError {
                if case .httpError(_, let errorMessage) = error, let errorMessage = errorMessage {
                    snackbar.show(message: errorMessage, icon: Icon.system(type: .alert), style: .error, duration: .interactive, actions: [.dismiss])
                } else {
                    snackbar.show(message: LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                                  icon: Icon.system(type: .alert),
                                  style: .error,
                                  duration: .interactive,
                                  actions: [.dismiss])
                }
            } catch {
                snackbar.show(message: LocalizedStringResource.Preferences.earningsAndRewardsFdefaultErrorMessage.toString(),
                              icon: Icon.system(type: .alert),
                              style: .error,
                              duration: .interactive,
                              actions: [.dismiss])
            }
        }
    }
    
    struct Localizable {
        static var title: LocalizedStringResource {
            .init(
                "earnings_and_rewards_title",
                defaultValue: "Earning and Rewards",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Title"
            )
        }
        
        static var pointsLabel: LocalizedStringResource {
            .init(
                "earnings_and_rewards_points_label",
                defaultValue: "Points",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Points"
            )
        }
        
        static var milesLabel: LocalizedStringResource {
            .init(
                "earnings_and_rewards_miles_label",
                defaultValue: "Miles",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Miles"
            )
        }
        
        static var airlineLabel: LocalizedStringResource {
            .init(
                "earnings_and_rewards_airline_label",
                defaultValue: "Airline/Partner Program",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Airline"
            )
        }
        
        static var frequenFlyerNumberLabel: LocalizedStringResource {
            .init(
                "earnings_and_rewards_frequent_flyer_number_label",
                defaultValue: "Frequent Flyer/Program Number",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Frequent Flyer Number"
            )
        }
        
        static var selectedAirlineError: LocalizedStringResource {
            .init(
                "earnings_and_rewards_selected_airline_error",
                defaultValue: "Invalid airline/partner program",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Selected Airline Number"
            )
        }
        
        static var frequenFlyerNumberError: LocalizedStringResource {
            .init(
                "earnings_and_rewards_frequent_flyer_error",
                defaultValue: "Invalid frequent flyer/program number",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences - Earnings and Rewards - Frequent Flyer Number Error"
            )
        }
    }
}

#Preview("Earning & Rewards", traits: .english, .loyalty) {
    NavigationStack {
        EarningsAndRewardsScreen()
    }
}

#Preview("Earnings & Rewards - Chinese", traits: .chinese, .loyalty) {
    NavigationStack {
        EarningsAndRewardsScreen()
    }
}
