//
//  MessageSnackbar.swift
//  CommonUI
//
//  Created by Nobel on 2025/5/22.
//

import SwiftUI
import Observation
import Combine

public struct MessageSnackbar: View {
    @Environment(\.snackbar) var snackbar
    
    public enum Style {
        case standard
        case error
    }
    
    public enum Layout {
        case standard
        case promotion

        var actionsSpacing: CGFloat {
            switch self {
            case .standard:
                .space.demiLarge
            case .promotion:
                .space.large
            }
        }
        
        var horizontalPadding: CGFloat {
            switch self {
            case .standard:
                .space.demiLarge
            case .promotion:
                .space.large
            }
        }
        
        var shadowRadius: CGFloat {
            switch self {
            case .standard:
                10
            case .promotion:
                20
            }
        }
    }
    
    public enum Action: Identifiable {
        public var id: String {
            switch self {
            case .dismiss:
                "dismiss"
            case .button:
                UUID().uuidString
            }
        }
        
        case dismiss
        case button(title: String? = nil, icon: Icon? = nil, style: ThemeStyle? = nil, action: () -> Void = {})
    }
    
    public enum Duration: String, Identifiable {
        public var id: String {
            rawValue
        }
        
        case automatic
        case interactive
    }
    
    public struct Item: Identifiable {
        public let id: UUID
        
        public let message: String
        public let icon: Icon?
        public let style: Style
        public let duration: Duration
        public let actions: [Action]
        public let layout: Layout
        
        public init(
            message: String,
            icon: Icon? = .system(type: .information),
            style: Style = .standard,
            duration: Duration = .automatic,
            actions: [Action] = [],
            layout: Layout = .standard
        ) {
            self.id = UUID()
            self.message = message
            self.icon = icon
            self.style = style
            self.duration = duration
            self.actions = actions
            self.layout = layout
        }
    }
    
    let item: Item
    
    public init(item: Item) {
        self.item = item
    }
    
    public var body: some View {
        let stackLayout = item.actions.count > 1 ?
        AnyLayout(VStackLayout(alignment: .trailing, spacing: .space.large)) :
        AnyLayout(HStackLayout(alignment: .center, spacing: .space.large))
        
        stackLayout {
            HStack(alignment: .top, spacing: .space.demiLarge) {
                if let itemIcon = item.icon {
                    Image(icon: itemIcon)
                        .resizable()
                        .frame(width: 24, height: 24)
                        .accessibilityIdentifier("snackbarIcon")
                }
                headline
            }
            .foregroundStyle(contentStyle)
            actions
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("snackBar")
        .padding(.space.large)
        .background(backgroundStyle)
        .cornerRadius(.borderRadius.medium)
        .shadow(color: .black.opacity(0.07), radius: item.layout.shadowRadius, x: 0, y: 4)
        .padding(.horizontal, item.layout.horizontalPadding)
        .transition(
            .asymmetric(
                insertion: .move(edge: .bottom),
                removal: .opacity
            )
        )
        .task {
            if item.duration == .automatic {
                do {
                    try await Task.sleep(nanoseconds: 5_000_000_000)
                    dismiss()
                } catch {
                    // Do nothing
                }
            }
        }
    }
    
    @ViewBuilder
    var headline: some View {
        let text = Text(item.message)
            .accessibilityIdentifier("snackbarMessage")
        Group {
            switch item.style {
            case .standard:
                text.textStyle(.bodySmall)
            case .error:
                text.textStyle(.subtitleSmall)
            }
        }
        .frame(maxWidth: .infinity, minHeight: 24, alignment: .leading)
    }
    
    @ViewBuilder
    var actions: some View {
        if !item.actions.isEmpty {
            HStack(alignment: .top, spacing: item.layout.actionsSpacing) {
                ForEach(Array(item.actions.enumerated()), id: \.offset) { _, action in
                    switch action {
                    case .dismiss:
                        dismissButton.foregroundStyle(buttonStyle)
                    case let .button(title, icon, style, action):
                        Button {
                            dismiss()
                            action()
                        } label: {
                            Group {
                                if let icon {
                                    Image(icon: icon)
                                        .resizable()
                                        .frame(width: 24, height: 24)
                                } else if let title {
                                    actionLabel(title)
                                }
                            }
                            .frame(minHeight: 24)
                        }
                        .foregroundStyle(style ?? buttonStyle)
                    }
                }
            }
        }
    }
    
    var dismissButton: some View {
        Button {
            dismiss()
        } label: {
            actionLabel(Localizable.dismiss.toString())
                .frame(minHeight: 24)
        }
        .accessibilityIdentifier("snackbarDismissButton")
    }
    
    @ViewBuilder
    func actionLabel(_ title: String) -> some View {
        switch item.layout {
        case .standard:
            Text(title)
                .textStyle(.buttonSmall)
        case .promotion:
            Text(title)
                .textStyle(.buttonSmall)
        }
    }
    
    var backgroundStyle: ThemeStyle {
        switch item.style {
        case .standard:
                .theme.background.message
        case .error:
                .theme.background.messageError
        }
    }
    
    var buttonStyle: ThemeStyle {
        switch item.style {
        case .standard:
                .theme.text.toastButton
        case .error:
                .theme.text.defaultInverse
        }
    }
    
    var contentStyle: ThemeStyle {
        switch item.style {
        case .standard:
                .theme.text.defaultReverse
        case .error:
                .theme.text.defaultInverse
        }
    }
    
    func dismiss() {
        snackbar.dismiss(item)
    }
}

extension MessageSnackbar {
    struct Localizable {
        
        static var dismiss: LocalizedStringResource {
            .init(
                "dismiss",
                defaultValue: "Dismiss",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Dismiss"
            )
        }
    }
}

@Observable
public final class Snackbar: @unchecked Sendable {
    fileprivate var items: [MessageSnackbar.Item] = []
    
    public var defaultBottomPadding: CGFloat = 0
    
    private func show(_ item: MessageSnackbar.Item) {
        withAnimation(.easeInOut) {
            items.append(item)
        }
    }
    
    public func show(
        message: String,
        icon: Icon? = nil,
        style: MessageSnackbar.Style = .standard,
        duration: MessageSnackbar.Duration = .automatic,
        actions: [MessageSnackbar.Action] = [],
        layout: MessageSnackbar.Layout = .standard
    ) {
        show(
            .init(
                message: message,
                icon: icon,
                style: style,
                duration: duration,
                actions: actions,
                layout: layout
            )
        )
    }
    
    public func dismiss(_ item: MessageSnackbar.Item) {
        withAnimation(.easeInOut) {
            items.removeAll(where: { $0.id == item.id })
        }
    }
    
    public func dismissAll() {
        items.removeAll()
    }
}

private struct SnackbarContainerModifier: ViewModifier {
    @State private var controller: Snackbar = .init()
    
    func body(content: Content) -> some View {
        ZStack(alignment: .bottom) {
            content.onDisappear() {
                controller.defaultBottomPadding = 0
            }
            VStack(spacing: .space.large) {
                ForEach(controller.items) { item in
                    MessageSnackbar(item: item)
                }
            }
            .padding(.bottom, controller.defaultBottomPadding)
        }
        .environment(\.snackbar, controller)
    }
}

extension EnvironmentValues {
    @Entry public var snackbar: Snackbar = defaultSnackbar
    private static let defaultSnackbar = Snackbar()
}

extension View {
    public func snackbarContainer() -> some View {
        modifier(SnackbarContainerModifier())
    }
}

#Preview(traits: .chinese) {
    ScrollView {
        VStack(spacing: 16) {
            // Multipal lines
            MessageSnackbar(
                item: .init(
                    message: "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Ut pulvinar et dolor a hendrerit. Sed purus augue, fermentum at sagittis sed, pharetra eu ex.",
                    actions: [.dismiss]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!"
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    icon: nil
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [.dismiss]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [.dismiss]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [
                        .dismiss,
                        .button(
                            title: "Action",
                            action: {
                            })
                    ]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    style: .error
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    style: .error,
                    actions: [.dismiss]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    style: .error,
                    actions: [
                        .dismiss,
                        .button(
                            title: "Action",
                            action: {
                            })
                    ]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [
                        .button(icon: .system(type: .clear))
                    ]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [
                        .button(title: "Action")
                    ]
                )
            )
            
            MessageSnackbar(
                item: .init(
                    message: "Hello World!",
                    actions: [
                        .button(
                            title: "Action",
                            icon: .system(type: .clear)
                        )
                    ]
                )
            )
        }
        .padding(16)
        .previewFontLoading()
    }
}
