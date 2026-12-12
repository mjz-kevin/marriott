//
//  RoomListOfferScopePickerView.swift
//  MarriottBooking
//
//  Created by jjin477 on 2026/5/20.
//

import SwiftUI
import CommonUI

struct RoomListOfferScopePickerView: View {
    @Bindable var filterModel: RoomListFilterModel
    let offerClusterCode: String

    var body: some View {
        HStack(spacing: 0) {
            scopeButton(.allRooms)
            scopeButton(.validOffers)
        }
        .padding(4)
        .background(.theme.background.actionTertiary)
        .clipShape(Capsule())
    }

    private func scopeButton(_ scope: RoomListOfferScope) -> some View {
        let isSelected = filterModel.offerScope == scope
        return Button {
            withAnimation(.easeInOut(duration: 0.2)) {
                filterModel.setOfferScope(scope, offerClusterCode: offerClusterCode)
            }
        } label: {
            HStack(spacing: .space.small) {
                if scope == .validOffers {
                    Icon.hospitality(type: .tag).image
                        .resizable()
                        .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                }
                Text(scope.localizedTitle)
                    .lineLimit(1)
            }
            .textStyle(.buttonSmall)
            .foregroundStyle(isSelected ? .theme.text.defaultReverse : .theme.text.default)
            .frame(maxWidth: .infinity, minHeight: 40)
            .background(isSelected ? .theme.background.action : .theme.background.clear)
            .clipShape(Capsule())
        }
        .buttonStyle(.plain)
    }
}

extension RoomListOfferScope {
    var localizedTitle: LocalizedStringResource {
        switch self {
        case .allRooms:
            .allRooms
        case .validOffers:
            .validOffers
        }
    }
}

#Preview {
    @Previewable @State var filterModel = RoomListFilterModel()
    RoomListOfferScopePickerView(filterModel: filterModel, offerClusterCode: "MBOP")
        .padding()
        .previewLocale()
        .previewFontLoading()
}
