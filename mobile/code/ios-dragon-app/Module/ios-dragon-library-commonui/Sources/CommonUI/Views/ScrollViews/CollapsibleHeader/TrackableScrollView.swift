//
//  TrackableScrollView.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/26/25.
//

import SwiftUI
import Common

public enum TextLineLimit {
    case limit(Int)
    case noLimit
    
    var limitLine: Int? {
        switch self {
        case .limit(let lines):
            return lines
        case .noLimit:
            return nil
        }
    }
}
public struct TrackableScrollView<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) private var dismiss
    var title: LocalizedStringResource
    var titleLimit: TextLineLimit
    var overline: LocalizedStringResource? = nil
    var backgroundTier: LoyaltyTier? = nil
    var onDismiss: (() -> Bool)? = nil
    var content: () -> Content
    var coordinateSpace: String = "scroll"
    /**
    - onDismiss: if set and returns false, dismiss() will not be triggered when user clicks on the back navigation button
     */
    public init(title: LocalizedStringResource,
                titleLimit: TextLineLimit = .limit(2),
                overline: LocalizedStringResource? = nil,
                backgroundTier: LoyaltyTier? = nil,
                onDismiss: (() -> Bool)? = nil,
                content: @escaping () -> Content
    ) {
        self.title = title
        self.titleLimit = titleLimit
        self.overline = overline
        self.backgroundTier = backgroundTier
        self.onDismiss = onDismiss
        self.content = content
    }

    @ViewBuilder
    var backgroundColor: some View {
        ZStack {
            if let backgroundTier {
                backgroundTier.backgroundGraident()
            } else {
                colorTheme.backgroundColor.contentBackground.colorValue
            }
        }
    }

    @State private var scrollPosition: CGFloat = 0.0
    @State private var headerHeight: CGFloat = 60.0

    private var showNavTitle: Bool {
        scrollPosition >= -(headerHeight / 2)
    }

    private var foregroundStyle: Color {
        backgroundTier != nil ? Color.white : colorTheme.textColor.defaultText.colorValue
    }

    @ViewBuilder
    private var titleView: some View {
        if let limitLine = titleLimit.limitLine {
            Text(title)
                .lineLimit(limitLine)
        } else {
            Text(title)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    public var body: some View {
        ScrollView(.vertical) {
            content()
                .fixedSize(horizontal: false, vertical: true)
                .background {
                    GeometryReader {
                        Color.clear.preference(key: ViewOffsetKey.self,
                                               value: -$0.frame(in: .named(coordinateSpace)).origin.y)
                    }
                }
                .frame(maxWidth: .infinity)
                .onPreferenceChange(ViewOffsetKey.self) { offset in
                    self.scrollPosition = offset
                }
        }
        .coordinateSpace(name: coordinateSpace)
        .overlay(alignment: .topLeading) {
            VStack(alignment: .leading, space: .spaceMedium) {
                if let overline {
                    Text(overline)
                        .lineLimit(1)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("activityDetailDate")
                }
                titleView
                    .allowsTightening(true)
                    .textStyle(.titleSmall)
                    .foregroundStyle(foregroundStyle)
                    .accessibilityIdentifier("navigationHeaderTitle")
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
            .safeAreaPadding(.vertical, SpaceToken.spaceLarge.size)
            .calculateHeight($headerHeight)
            .offset(y: min(-(scrollPosition + headerHeight), 0))
        }
        .scrollIndicators(.never)
        .contentMargins(.top, headerHeight)
        .toolbar {
            if showNavTitle {
                ToolbarItem(placement: .principal) {
                    Text(title)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(foregroundStyle)
                        .accessibilityIdentifier("toolbarTitle")
                }
            }

            ToolbarItem(placement: .topBarLeading) {
                Button {
                    if onDismiss == nil || onDismiss!() {
                        dismiss()
                    }
                } label: {
                    Image(icon: .system(type: .arrow_back))
                }
                .foregroundStyle(foregroundStyle)
                .buttonStyle(.plain)
                .padding(.leading, 10)
                .accessibilityIdentifier("backButton")
            }
        }
        .navigationBarBackButtonHidden()
        .background {
            backgroundColor
                .ignoresSafeArea(edges: .top)
        }
    }
}


struct CalculateViewHeight: ViewModifier {
    @Binding var height: CGFloat

    func body(content: Content) -> some View {
        content
            .onGeometryChange(for: CGFloat.self) {
                $0.size.height
            } action: {
                self.height = $0
            }
    }
}

public extension View {
    func calculateHeight(_ bindingHeight: Binding<CGFloat>) -> some View  {
        modifier(CalculateViewHeight(height: bindingHeight))
    }
}


struct TestNavigationTitle: View {
    @Environment(\.dismiss) var dismiss

    var tier: LoyaltyTier? = nil

    @State var headerHeight: CGFloat = 60.0

    var body: some View {
        TrackableScrollView(title: "Navigation Title", overline: "Overline", backgroundTier: tier) {
            VStack {
                ForEach(0..<250, id: \.self) { item in
                    Text("Item: \(item)")
                        .padding(10)
                        .frame(maxWidth: .infinity)
                        .background(item.isEven ? Color.gray : Color.black.opacity(0.2))
                }
            }
            .frame(maxWidth: .infinity)

        }
        .frame(maxWidth: .infinity)
    }
}

extension Int {
    var isEven: Bool { self % 2 == 0 }
}


#Preview(traits: .chinese) {
    NavigationStack {
        TestNavigationTitle()
    }
}

#Preview(traits: .english) {
    NavigationStack {
        TestNavigationTitle(tier: .platinum)
    }
}

