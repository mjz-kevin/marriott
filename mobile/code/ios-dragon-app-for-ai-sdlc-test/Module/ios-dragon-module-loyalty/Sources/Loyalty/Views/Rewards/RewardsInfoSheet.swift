//
//  RewardsInfoSheet.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import CommonUI

struct RewardsInfoSheet: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    let info: RewardInfo
    let ctaAction: () -> Void
    
    public init(info: RewardInfo, action: @escaping () -> Void = {}) {
        self.info = info
        self.ctaAction = action
    }
    
    var body: some View {
        VStack(alignment: .center, space: .demiXLarge) {
            VStack(space: .spaceLarge) {
                dismissButton
                
                info.image
                    .frame(height: 100)
                    .accessibilityIdentifier("rewardsSheetImage")
                
                Text(info.title)
                    .lineLimit(1)
                    .textStyle(.titleSmall)
                    .accessibilityIdentifier("rewardsSheetTitle")
                
                if info == .marriottGiftCards {
                    Text(info.infoDescription)
                        .textStyle(.bodyMedium)
                        .multilineTextAlignment(.center)
                        .padding(.bottom, .space.xLarge)
                        .accessibilityIdentifier("rewardsSheetDescription")
                } else {
                    Text(info.infoDescription)
                        .textStyle(.bodyMedium)
                        .multilineTextAlignment(.center)
                        .accessibilityIdentifier("rewardsSheetDescription")
                }
            }
            
            if let instructions = info.instructionDescription {
                HorizontalDivider()
                    .padding(.top, .space.large)
                
                VStack(alignment: .leading, space: .spaceMedium) {
                    if let instructionHeader = info.instructionHeader {
                        Text(instructionHeader)
                            .textStyle(.subtitleSmall)
                            .accessibilityIdentifier("sheetInstructionHeader")
                    }
                    Text(instructions)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("sheetInstructions")
                }
                .padding(.bottom, with: .spaceXLarge)
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                Button {
                    self.ctaAction()
                    self.dismiss()
                } label: {
                    Text(info.ctaTitle)
                }
                .buttonStyle(.primaryButton)
                .appMargin()
                .accessibilityIdentifier("sheetCTA")
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)
    }
    
    var dismissButton: some View {
        HStack {
            Spacer()
            Button {
                dismiss()
            } label: {
//                Image(systemName: "xmark")
                Image(icon: .system(type: .clear))
            }.buttonStyle(.plain)
                .accessibilityIdentifier("dismissSheetButton")
        }
        
    }
}

#Preview(traits: .english) {
    NavigationStack {
        RewardsInfoSheet(info: .freeNightAwards)
    }
}
