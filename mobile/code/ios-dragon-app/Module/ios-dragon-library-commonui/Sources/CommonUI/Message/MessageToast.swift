//
//  MessageToast.swift
//  CommonUI
//
//  Created by Bain Kennedy on 2/10/25.
//

import SwiftUI

public struct MessageToast: View {
    @Environment(\.colorTheme) var colorTheme
    
    var message: String
    var actionText: LocalizedStringResource
    var action: (() -> Void)?
    
    public init(message: String, actionText: LocalizedStringResource? = nil, action: (() -> Void)? = nil) {
        self.message = message
        self.actionText = actionText ?? .messageToastCtaDismiss
        self.action = action
    }
    
    public var body: some View {
        
        HStack(spacing: 16) {
            Image(icon: .system(type: .information))
                .resizable()
                .frame(width: 16, height: 16)
            Text(message)
            Spacer()
            Button {
                withAnimation {
                    action?()
                }
            } label: {
                Text(actionText)
                    .fontWeight(.medium)
            }
        }
        .textStyle(.bodySmall)
        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        .padding(16)
        .frame(maxWidth: .infinity)
        .background(colorTheme.backgroundColor.messageBackgroundError.colorValue)
        .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
        .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
        .transition(.opacity)
        .padding(.horizontal, 20)
    }
    
}


#Preview {
    @Previewable @State var errorMessage: String? = nil
    
    VStack {
        Button {
            withAnimation {
                errorMessage = "The mobile phone number you submitted is already in use by another account"
            }
        } label: {
            Text("Toggle Error")
        }
        
        Spacer()
    }
    .safeAreaPadding()
    .showToast($errorMessage)
    .previewLocale()
}

struct ToastViewModifier: ViewModifier {
    @Binding var message: String?
    
    public func body(content: Content) -> some View {
        ZStack(alignment: .bottom) {
            content
            
            if let message {
                MessageToast(message: message) {
                    self.message = nil
                }
                .padding(.bottom)
            }
        }
    }
}

public extension View {
    func showToast(_ message: Binding<String?>) -> some View {
        self.modifier(ToastViewModifier(message: message))
    }
}
