//
//  FreeNightAwardsView.swift
//  MarriottShop
//
//  Created by iwang632 on 2025/11/26.
//

import CommonUI
import Common
import SwiftUI

struct FreeNightAwardsView<Award: GuestAwardProtocol>: View {
    @Environment(\.dismiss) var dismiss
    private let awardItems: [Award]

    init(awardItems: [Award]) {
        self.awardItems = awardItems
    }

    func formattedDate(for item: any GuestAwardProtocol) -> String {
        DateFormatter.localizedString(from: item.expires, dateStyle: .long, timeStyle: .none)
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .zero) {
            SheetHeaderView(showDragIndicator: true, rightItem: {
                Button {
                    dismiss()
                } label: {
                    Image.icon(.system(type: .clear))
                }
                .foregroundStyle(.theme.icon.default)
            }, titleItem: {
                Text(LocalizedStringResource.Rewards.searchResultFreeNightAwardsTitle)
            })
            VStack {
                ForEach(awardItems) { item in
                    VStack(alignment: .leading, spacing: .zero) {
                        HStack(alignment: .top) {
                            Image.icon(.loyalty(type: .free_night_certificates))
                                .resizable()
                                .frame(width: .spaceRole.iconLarge, height: .spaceRole.iconLarge)
                                .foregroundStyle(.theme.icon.default)
                                .padding(.trailing, .space.large)
                            VStack(alignment: .leading, spacing: .space.medium) {
                                Text(item.name)
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(.theme.text.default)
                                Text(LocalizedStringResource.Rewards.searchResultExpireDate(formattedDate(for: item)))
                                    .textStyle(.bodySmall)
                                    .foregroundStyle(.theme.text.alternate)
                            }
                        }
                        .padding(.vertical, .space.demiLarge)
                        HorizontalDivider()
                    }
                }
                Text(LocalizedStringResource.Rewards.freeNightAwardsTopOffInfoNote)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.vertical, .space.large)
            }
            .appMargin()
        }
        .background(.theme.background.content)
    }
}
