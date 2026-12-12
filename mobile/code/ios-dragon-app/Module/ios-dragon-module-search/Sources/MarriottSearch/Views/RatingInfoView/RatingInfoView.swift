//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/16.
//  

import SwiftUI
import CommonUI
import TipKit

private struct RatingTip: Tip {
    let id: String
    let title: Text = Text(.ratingInfoTitle)
    var message: Text? {
        Text(messageContent)
    }
    let messageContent: LocalizedStringResource
    
    init(id: String = UUID().uuidString, messageContent: LocalizedStringResource) {
        self.id = id
        self.messageContent = messageContent
    }
}

struct RatingInfoView: View {
    let rating: Double
    let tooltipMessage: LocalizedStringResource

    @State private var isTooltipPresented: Bool = false
    @State private var autoDismissTask: Task<Void, Never>? = nil
    @State private var lastDismissToken: Int = 0

    @State private var tip: RatingTip?
    
    var body: some View {
        Button {
            presentTooltip()
        } label: {
            HStack(spacing: 2) {
                Image.icon(.system(type: .star_filled), size: .extraSmall)
                Text(String(format: "%.1f", rating))
                Image.icon(.system(type: .information), size: .extraSmall)
                    .popoverTip(tip, arrowEdge: .top)
            }
            // Increase tap target without changing visuals.
            .padding(.vertical, 6)
            .padding(.horizontal, 4)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text("\(String(format: "%.1f", rating))"))
        .onDisappear {
            tip = nil
        }
    }

    private func presentTooltip() {
        let newTip = RatingTip(messageContent: tooltipMessage)
        tip = newTip
        
        let id = newTip.id
        Task {
            try? await Task.sleep(for: .seconds(3))
            guard tip?.id == id else { return }
            tip = nil
        }
    }
}
