//
//  PreferencesScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/21/24.
//

import SwiftUI
import CommonUI

enum PreferencesScreenType: Hashable, CaseIterable {
    case interestsAndPassions
    case foodAndBeverage
    case roomAndStay
    case earningsAndRewards
    case communication
    case folioDelivery
    case ambassador
    
    var label: LocalizedStringResource {
        switch self {
        case .interestsAndPassions: return .Preferences.preferencesInterestsAndPassions
        case .foodAndBeverage: return .Preferences.preferencesFoodAndBeverage
        case .roomAndStay: return .Preferences.preferencesRoomAndStay
        case .earningsAndRewards: return .Preferences.preferencesEarningAndRewards
        case .communication: return .Preferences.preferencesCommunication
        case .folioDelivery: return .Preferences.preferencesFolioDelivery
        case .ambassador: return .Preferences.preferencesAmbassador
        @unknown default: return LocalizedStringResource("Unimplemented", bundle: .atURL(Bundle.module.bundleURL))
        }
    }
    
    var icon: Icon {
        switch self {
        case .interestsAndPassions: return .system(type: .heart_outline)
        case .foodAndBeverage: return .hospitality(type: .dining)
        case .roomAndStay: return .hospitality(type: .room_ready)
        case .earningsAndRewards: return .loyalty(type: .buy_points)
        case .communication: return .hospitality(type: .chat)
        case .folioDelivery: return .hospitality(type: .overview)
        case .ambassador: return .loyalty(type: .ambassador)
        }
    }
    
    var noDivider: Bool {
        if self == .folioDelivery {
            return true
        } else {
            return false
        }
    }
}

extension PreferencesScreenType: CommonUI.NavigationDestination {
    
    var view: some View {
        switch self {
        case .interestsAndPassions:
            InterestsAndPassionsScreen()
        case .foodAndBeverage:
            FoodAndBeverageScreen()
        case .earningsAndRewards:
            EarningsAndRewardsScreen()
        case .folioDelivery:
            FolioDeliveryPreferenceScreen()
        case .roomAndStay:
            RoomPreferencesScreen()
        case .communication:
            CommunicationPreferencesScreen()
        case .ambassador:
            AmbassadorPreferencesScreen()
        @unknown default:
            TrackableScrollView(title: "Unimplemented") {
                Text("Unimplemented")
            }
        }
        
    }
}


extension Image {
    static func systemIcon(type: Icon.System) -> Image {
        return Image(icon: .system(type: type))
    }
}

struct PreferencesScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.colorTheme) var colorTheme
    
    var body: some View {
        TrackableScrollView(title: LocalizedStringResource("Preferences", bundle: .atURL(Bundle.module.bundleURL))) {
            VStack(space: .spaceLarge) {
                ForEach(PreferencesScreenType.allCases, id: \.self) { type in
                    if type != .ambassador || loyaltyEnvironment.currentTier == .ambassador {
                        NavigationLink(value: type) {
                            HStack {
                                Image.icon(type.icon)
                                    .accessibilityIdentifier("\(type)Image")
                                Text(type.label)
                                    .accessibilityIdentifier("\(type)Label")
                                Spacer()
                                Image.systemIcon(type: .arrow_right)
                                    .accessibilityIdentifier("\(type)Chevron")
                            }
                        }
                        .accessibilityIdentifier("\(type)Button")
                        
                        if (loyaltyEnvironment.currentTier != .ambassador && type != .folioDelivery) || type != .ambassador {
                            HorizontalDivider()
                        }
                    }
                }
            }
            .textStyle(.subtitleLarge)
            .padding(.top, with: .spaceLarge)
            .appMargin()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .navigationDestination(for: PreferencesScreenType.self) { $0.view }
        .navigationDestination(for: PrefSelectionGroup.self) { $0.view }
        .buttonStyle(.plain)
        .trackViewAnalytics(for: .onAppear, {
            LoyaltyAnalytics.AccountProfile.preferenceScreenViewed
        })
        .hideBonvoyTabBar()
        .accessibilityIdentifier("preferencesTitle")
    }
}


#Preview("PreferencesScreen", traits: .loyalty, .english) {
    NavigationStack {
        PreferencesScreen()
    }
    .tint(.primary)
}
#Preview("PreferencesScreen - 中文", traits: .loyalty, .chinese) {
    NavigationStack {
        PreferencesScreen()
    }
    .tint(.primary)
}
