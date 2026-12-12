//
//  ForceUpdateView.swift
//  CommonUI
//
//  Created by mhou516 on 2026/2/2.
//


import SwiftUI

public struct ForceUpdateView: View {
    let title: String
    let message: String
    let buttonTitle: String
    let onUpdate: () -> Void

    public init(
        title: String,
        message: String,
        buttonTitle: String,
        onUpdate: @escaping () -> Void
    ) {
        self.title = title
        self.message = message
        self.buttonTitle = buttonTitle
        self.onUpdate = onUpdate
    }

    public var body: some View {
        VStack(spacing: 0) {
            titleSection
            messageSection
            updateButton
        }
        .padding(.horizontal, with: .demiXLarge)
        .padding(.vertical, with: .spaceXLarge)
        .background(Color(.systemBackground))
        .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusLarge.radius))
        .padding(.horizontal, 40)
    }
}

// MARK: - View Components

extension ForceUpdateView {

    @ViewBuilder
    private var titleSection: some View {
        if !title.isEmpty {
            Text(title)
                .textStyle(.subtitleLarge)
                .multilineTextAlignment(.center)
                .padding(.bottom, with: .spaceDemiLarge)
        }
    }

    private var messageSection: some View {
        Text(message)
            .textStyle(.bodySmall)
            .foregroundColor(.secondary)
            .multilineTextAlignment(.center)
    }

    private var updateButton: some View {
        Button(action: onUpdate) {
            Text(buttonTitle)
                .textStyle(.subtitleMedium)
                .foregroundColor(Color(.systemBackground))
                .padding(.horizontal, with: .spaceXLarge)
                .padding(.vertical, with: .spaceDemiLarge)
                .background(Color(.label))
                .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius))
        }
        .padding(.top, with: .demiXLarge)
    }
}
