//
//  SwiftUIView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/1.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct RateListContent: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var bookingState
    @Environment(\.snackbar) var snackbar
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true
    
    @State var groupedRates: [Rate.RateType: [Rate]] = [:]
    @State private var showRoomDetail: Bool = false
    @State var isLoading: Bool = false
    
    let room: Room
    let searchCriteria: SearchCriteria
    
    private var orderedRateTypes: [Rate.RateType] {
        Rate.displayOrder(
            groupedRates: groupedRates,
            includeTaxAndFees: isIncludeTaxAndFees,
            searchingWithPoints: searchCriteria.isSearchingWithPoints,
            searchingWithSpecialRates: searchCriteria.hasSpecialRateFilter
        )
    }
    
    private var isLoggedIn: Bool {
        dataStore.guestCustomerId != nil
    }
    
    private var offerClusterCode: String {
        mbopInfoEnvironment.mbopInfo?.clusterCode ?? ""
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(spacing: .space.large) {
                Text(room.displayedDescription)
                    .textStyle(.subtitleMedium)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.theme.text.default)
                TertiaryButton(.roomDetails, type: .rightIcon(icon: .system(type: .arrow_right)), verticalPadding: 0) {
                    showRoomDetail = true
                }
                HorizontalDivider()
                Toggle(.includeTaxesFees, isOn: $isIncludeTaxAndFees)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .padding(.horizontal, .space.large)
                    .padding(.vertical, .space.medium)
                    .background {
                        RoundedRectangle(cornerRadius: .borderRadius.large)
                            .fill(.theme.background.actionTertiary)
                    }
                    .trackFirstInteractionAnalytics(for: .onTap, event: BookingAnalytics.RateList.includeTaxesAndFeesCTA)
            }
            .padding(.horizontal, .space.xLarge)
            .padding(.vertical, .space.demiXLarge)
            
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                ForEach(orderedRateTypes, id: \.self) { rateType in
                    if let rateSection = groupedRates[rateType] {
                        RateCardSectionView(
                            rateType: rateType,
                            rates: rateSection,
                            room: room,
                            isIncludeTaxAndFees: isIncludeTaxAndFees,
                            searchCriteria: searchCriteria
                        )
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .disableRedaction(!isLoading)
            .redacted(reason: .placeholder)
        }
        .sheet(isPresented: $showRoomDetail) {
            RoomDetailView(room: room)
        }
        .task(id: room.id) {
            groupedRates = scopedRates(from: room.filterAvailableRates(with: offerClusterCode, isLoggedIn: isLoggedIn))
        }
        .taskOnChange(of: dataStore.isLoggedIn, { oldValue, newValue in
            refresh()
        })
        .onPreferenceChange(QRVCorporateAuthPreference.self) { result in
            switch result {
            case .succeed:
                refresh()
                snackbar.show(
                    message: LocalizedStringResource.QRV.corporateAuthSucceedMessage.toString(),
                    style: .standard,
                    actions: [.dismiss]
                )
            case .error:
                snackbar.show(
                    message: LocalizedStringResource.QRV.corporateAuthFailedMessage.toString(),
                    style: .error,
                    actions: [.dismiss]
                )
            case .none:
                break
            }
        }
    }
    
    func refresh() {
        Task {
            isLoading = true
            try? await dataStore
                .fetchRooms(
                    searchProductOptions: searchCriteria.toSearchProductOptions(isLoggedIn: dataStore.isLoggedIn),
                    forceRefresh: true
                )
            let refreshedRoom = dataStore.rooms.first(where: { $0.type == room.type })
            bookingState.currentRoom = refreshedRoom
            groupedRates = scopedRates(from: (refreshedRoom ?? room).filterAvailableRates(with: offerClusterCode, isLoggedIn: isLoggedIn))
            isLoading = false
        }
    }

    private func scopedRates(from rates: [Rate.RateType: [Rate]]) -> [Rate.RateType: [Rate]] {
        let scoped: [Rate.RateType: [Rate]]
        if bookingState.currentRoomListOfferScope == .validOffers {
            scoped = rates.filter { $0.key == .offers }
        } else {
            scoped = rates
        }
        return scoped.mapValues { $0.sortedByComparableCashAmount(includeTaxAndFees: isIncludeTaxAndFees) }
    }
}

extension Rate {
    /// Mixed of Android `RateListViewModel.getCategoryName` and `RateListViewModel.mapCategoryName`
    func type(isGroupBooking: Bool, clusterCode: String) -> Rate.RateType {
        if isGroupBooking {
            return .group
        }

        if !clusterCode.isEmpty, let rateClusterCode = self.clusterCode, !rateClusterCode.isEmpty, rateClusterCode.lowercased() == clusterCode.lowercased() {
            return .offers
        }

        let categoryLowercased = category.lowercased()
        guard !categoryLowercased.isEmpty else {
            return .standard
        }
        
        return switch categoryLowercased {
        case Rate.CategoryCode.packages.rawValue.lowercased(),
            ClusterCode.mrm.rawValue.lowercased():
            /// List of Packages Rates (packages & MRM) used in RLM (v2/queries/products)
                .package
        case ClusterCode.points.rawValue.lowercased(),
            ClusterCode.pointsSavers.rawValue.lowercased(),
            ClusterCode.cashAndPoints.rawValue.lowercased(),
            ClusterCode.mrm.rawValue.lowercased(),
            Rate.CategoryCode.redemption.rawValue.lowercased():
            /// List of all points redemption links including standard (MW1 & MRW), cash and points (39E) and Points Savers (P17)
                .pointsAndMore
        case Rate.CategoryCode.standard.rawValue.lowercased(),
            Rate.CategoryCode.standardrates.rawValue.lowercased():
                .standard
        case Rate.CategoryCode.prepay.rawValue.lowercased():
                .prepaid
        case Rate.CategoryCode.special.rawValue.lowercased(),
            Rate.CategoryCode.exclusive.rawValue.lowercased(),
            Rate.CategoryCode.corp.rawValue.lowercased():
                .special
        default:
                .standard
        }
    }
}

extension [Rate] {
    func filtered() -> Self {
        self
    }
    
    func grouped() -> [String: Self] {
        let students = ["Kofi", "Abena", "Efua", "Kweku", "Akosua"]
        let studentsByLetter = Dictionary(grouping: students, by: { $0.first! })
        return [:]
    }
}
