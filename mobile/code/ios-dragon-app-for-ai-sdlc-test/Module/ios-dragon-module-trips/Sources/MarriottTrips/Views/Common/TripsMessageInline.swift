//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/4/21.
//

import SwiftUI
import CommonUI

public struct TripsMessageInline: View {
    @Environment(\.colorTheme) var theme: Theme
    
    var headlineValue: String?
    var descriptionValue: String?
    var closeAction: (() -> Void)?
    
    /// Creates an inline message with both a headline and a description.
    ///
    /// - Parameters:
    ///   - headline: A string representing the headline of the message.
    ///   - description: A string representing the detailed description of the message.
    ///   - closeAction: An optional closure to be executed when the close button is tapped. Defaults to `nil`.
    public init(
        headline: String,
        description: String,
        closeAction: (() -> Void)? = nil
    ) {
        self.headlineValue = headline
        self.descriptionValue = description
        self.closeAction = closeAction
    }
    
    /// Creates an inline message with only a headline.
    ///
    /// - Parameters:
    ///   - headline: A string representing the headline of the message.
    ///   - closeAction: An optional closure to be executed when the close button is tapped. Defaults to `nil`.
    public init(
        headline: String,
        closeAction: (() -> Void)? = nil
    ) {
        self.headlineValue = headline
        self.descriptionValue = nil
        self.closeAction = closeAction
    }
    
    /// Creates an inline message with only a description.
    ///
    /// - Parameters:
    ///   - description: A string representing the detailed description of the message.
    ///   - closeAction: An optional closure to be executed when the close button is tapped. Defaults to `nil`.
    public init(
        description: String,
        closeAction: (() -> Void)? = nil
    ) {
        self.headlineValue = nil
        self.descriptionValue = description
        self.closeAction = closeAction
    }
    
    public var body: some View {
        HStack(alignment: .top, spacing: .space.demiLarge) {
            Image(icon: .system(type: .information))
                .constrain(width: 16, height: 16)
                .foregroundStyle(theme.textColor.errorText.colorValue)
            
            VStack(alignment: .leading, spacing: .space.medium) {
                if let headlineValue {
                    Text(headlineValue)
                        .textStyle(.subtitleSmall)
                }
                if let descriptionValue {
                    Text(descriptionValue)
                        .textStyle(.bodyExtraSmall)
                }
            }
            .foregroundStyle(theme.textColor.defaultText.colorValue)
            .multilineTextAlignment(.leading)
            .frame(maxWidth: .infinity, alignment: .leading)
            
            if let closeAction {
                Button(action: closeAction) {
                    Image(icon: .system(type: .clear))
                        .constrain(width: 16, height: 16)
                        .foregroundStyle(theme.iconColor.iconAction.colorValue)
                }
            }
        }
        .padding(.space.large)
        .background {
            RoundedRectangle(cornerRadius: .borderRadius.cardDefault, style: .continuous)
                .strokeBorder(theme.borderColor.messageBorderError.colorValue, lineWidth: 1)
        }
    }
}

#Preview(traits: .sizeThatFitsLayout) {
    VStack(spacing: 16) {
        TripsMessageInline(
            headline: "Headline",
            description: "This is a description"
        ) {
            print("Close button tapped")
        }
        TripsMessageInline(
            headline: "Headline",
            description: "This is a description"
        )
        TripsMessageInline(
            headline: "Headline"
        )
        TripsMessageInline(
            description: "This is a description"
        )
    }
    .padding(16)
}
