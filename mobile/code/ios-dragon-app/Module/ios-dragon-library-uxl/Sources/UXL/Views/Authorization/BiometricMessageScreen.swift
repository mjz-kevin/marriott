//
//  BiometricMessageScreen.swift
//  UXL
//
//  Created by iwang632 on 2026/4/15.
//

import CommonUI
import Common
import SwiftUI

public struct BiometricMessageScreen: View {
    @Environment(\.dismiss) var dismiss
    
    var nudgeMessages: (title: LocalizedStringResource, body: LocalizedStringResource)?
    let allowAction: () -> Void
    
    public init(allowAction: @escaping () -> Void) {
        self.nudgeMessages = BiometricStateManager.sharedStateMgr.biometricNudgeMessages()
        self.allowAction = allowAction
    }
    
    public var body: some View {
        VStack(alignment: .leading) {
            SheetHeaderView(showDragIndicator: true, rightItem: {
                Button {
                    dismiss()
                } label: {
                    Image.icon(.system(type: .clear))
                }
                .foregroundStyle(.theme.icon.default)
            }, titleItem: {
                Text(nudgeMessages?.title ?? LocalizedStringResource(stringLiteral: ""))
            })
            
            Text(nudgeMessages?.body ?? LocalizedStringResource(stringLiteral: ""))
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.leading)
                .padding(.horizontal, with: .appMargin)
                .padding(.vertical, .space.large)
            
            HorizontalDivider()
            
            PrimaryButton(LocalizedStringResource.Enrollment.enrollmentAllowText) {
                allowAction()
                dismiss()
            }
            .padding(.horizontal, with: .appMargin)
            .padding(.top, .space.large)
        }
        .padding(.top, .space.large)
        .background(.theme.background.content)
    }
}
