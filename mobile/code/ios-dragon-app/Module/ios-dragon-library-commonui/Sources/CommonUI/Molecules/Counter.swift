//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/14/25.
//

import SwiftUI

public enum CounterType {
    case pastPoints(label: String)
    case pastAwards(label: String, icon: Icon)
    case activePoints(points: Int)
    case activeAward(label: String, icon: Icon, count: Int)
    case noProgressPoints
    case noProgressAward(label: String, icon: Icon)
}

public struct Counter: View {
    var type: CounterType
    
    public init(type: CounterType) {
        self.type = type
    }
    
    public var body: some View {
        switch type {
        case .pastPoints(label: let label):
            SimpleRow(icon: .system(type: .success), label: label)
        case .pastAwards(label: let label, icon: let icon):
            SimpleRow(icon: icon, label: label)
        case .activePoints(points: let points):
            BackgroundRow(points: points, label: String(localized: LocalizedStringResource("points_earned", bundle: .atURL(Bundle.module.bundleURL))), badgeCount: nil)
        case .activeAward(label: let label, icon: let icon, count: let count):
            BackgroundRow(icon: icon, label: label, badgeCount: count)
        case .noProgressPoints:
            BackgroundRow(points: 0, label: String(localized: LocalizedStringResource("points_earned", bundle: .atURL(Bundle.module.bundleURL))), noProgress: true)
        case .noProgressAward(label: let label, icon: let icon):
            BackgroundRow(icon: icon, label: label, noProgress: true)
        }
    }
}

private struct SimpleRow: View {
    var icon: Icon
    var label: String
    
    var body: some View {
        HStack(space: .spaceMedium) {
            Image.icon(icon, size: .medium)
            Text(label)
                .textStyle(.bodySmall)
        }
        .foregroundStyle(.theme.text.default)
    }
}

private struct BackgroundRow: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    var points: Int? = nil
    var icon: Icon? = nil
    var label: String
    var badgeCount: Int? = nil // if nil, checkmark will be displayed
    var noProgress: Bool = false
    
    var body: some View {
        HStack(space: .spaceMedium) {
            if let points = points {
                Text("\(points)")
                    .textStyle(.subtitleExtraLarge)
                    .foregroundStyle(noProgress ? .theme.text.alternate : .theme.text.default)
                    .accessibilityIdentifier("pointsCounterLabel")
            }
            if let icon = icon {
                Image.icon(icon, size: .medium)
                    .foregroundStyle(noProgress ? .theme.text.alternate : .theme.text.default)
                    .accessibilityIdentifier("counterIcon")
            }
            Text(label)
                .textStyle(.bodySmall)
                .foregroundStyle(noProgress ? .theme.text.alternate : .theme.text.default)
                .accessibilityIdentifier("counterLabel")
            Spacer()
            if !noProgress {
                BadgeCounter(type: badgeCount == nil ? .image(.icon(.system(type: .check))) : .text(badgeCount!.description))
            }
        }
        .foregroundStyle(.theme.text.default)
        .padding(.horizontal, with: .spaceLarge)
        .frame(height: 56)
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
        .cornerRadius(.borderRadius.medium)
    }
}



#Preview {
    VStack(alignment: .leading) {
        Counter(type: .pastPoints(label: "3500 Points Earned"))
        Counter(type: .pastAwards(label: "Gold Elite Status Achieved", icon: .loyalty(type: .elite_status)))
        Counter(type: .activePoints(points: 3500))
        Counter(type: .activeAward(label: "Free Night Award", icon: .loyalty(type: .free_night_award), count: 1))
        Counter(type: .noProgressPoints)
        Counter(type: .noProgressAward(label: "Free Night Award", icon: .loyalty(type: .free_night_award)))
    }
    .backgroundStyle(.theme.background.content)
    .previewLocale()
}
