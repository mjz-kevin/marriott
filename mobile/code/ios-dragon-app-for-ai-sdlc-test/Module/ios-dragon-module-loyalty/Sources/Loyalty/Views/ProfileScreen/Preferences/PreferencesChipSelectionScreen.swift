//
//  PreferencesChipSelectionScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//

import SwiftUI
import CommonUI


struct PreferencesChipSelectionScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    
    let preference: PrefSelectionGroup
    
    var prefGroup: PreferenceFeatureGroup { preference.preference }
    var featureValues: [FeatureValue] {
        preference.lookupGroup.lookupItems.compactMap {
            FeatureValue(code: $0.code, label: $0.label ?? $0.description ?? "")
        }
    }
    
    
    @State var selectionCodes: Set<String>? = nil
    @State var submitted: Bool = false
    
    
    var body: some View {
        TrackableScrollView(title: prefGroup.title) {
            VStack(alignment: .leading, space: .spaceXLarge) {
                Text(subTitle)
                    .textStyle(.bodyMedium)
                    .accessibilityIdentifier("chipSelectionSubtitle")
                FlowLayout(spacing: 8) {
                    ForEach(featureValues) { value in
                        selectionChip(for: value)
                            .accessibilityIdentifier("selectionChip")
                    }
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("selectionChipView")
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .appMargin()
            
        }
        .bottomActionOverlay(disabled: submitted) {
            Task {
                submitted = true
                defer { submitted = false }
            
                let selectionCodes = self.selectionCodes ?? []
                
                do {
                    _ = try await loyaltyEnvironment.updateCurrentFeature(featureGroup: preference.preference, lookupCodes: selectionCodes.sorted())
                    snackbar.show(message: LocalizedStringResource.Preferences.preferencesUpdateSuccessMessage.toString(),
                                  duration: .interactive,
                                  actions: [.dismiss])
                } catch {
                    snackbar.show(message: error.localizedDescription,
                                  icon: Icon.system(type: .alert),
                                  style: .error,
                                  duration: .interactive,
                                  actions: [.dismiss])
                }
                
                dismiss()
            }
        }
        .hideBonvoyTabBar()
        .task {
            guard selectionCodes == nil else { return }
            self.selectionCodes = Set(self.preference.selection.compactMap(\.code))
        }
    }
    
    var subTitle: LocalizedStringResource {
        if prefGroup == .fitness {
            return LocalizedStringResource("Select the fitness activities you enjoy.", table: "Preferences", bundle: .atURL(Bundle.module.bundleURL))
        } else {
            return LocalizedStringResource("Select which \(String(localized: prefGroup.title).lowercased()) you enjoy.", table: "Preferences", bundle: .atURL(Bundle.module.bundleURL))
        }
    }
    
    /// This doesn't actually use "SelectionChip"s, another win for UI Consistency
    @ViewBuilder
    func selectionChip(for value: FeatureValue) -> some View {
        SmallSelectionChip(value: value,
                           selected: Binding(
                                get: { selectionCodes?.contains(value.code) ?? false },
                                set: { _ in
                                    if selectionCodes?.contains(value.code) ?? false {
                                        selectionCodes?.remove(value.code)
                                    } else {
                                        selectionCodes?.insert(value.code)
                                    }
                                }
        ))     
    }
}

struct SmallSelectionChip: View {
    @Environment(\.colorTheme) var colorTheme
    
    var value: FeatureValue
    @Binding var selected: Bool
 
    var borderColor: Color { selected ? colorTheme.borderColor.actionBorder.colorValue : colorTheme.borderColor.borderAlternate.colorValue }
    var backgroundColor: Color { selected ? colorTheme.backgroundColor.actionTertiary.colorValue : .clear }
    var borderRadius: BorderStyleModifier.BorderRadius { .borderRadiusSmall }
    
    var body: some View {
        Button {
            selected.toggle()
        } label: {
            HStack(space: .spaceSmall) {
                if selected {
                    Image.systemIcon(type: .check)
                        .resizable()
                        .frame(width: 16, height: 16)
                }
                Text(value.label)
                    .textStyle(.bodySmall)
            }
            .padding(.vertical, with: .spaceMedium)
            .padding(.horizontal, with: .spaceLarge)
            .background { backgroundColor }
            .cornerRadius( borderRadius.radius)
            .overlay {
                EmptyView()
                    .border(color: borderColor, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: borderRadius )

            }
        }
        .buttonStyle(.plain)
    }
}


struct BottomOverlayAction: ViewModifier {
    var title: LocalizedStringResource
    var showOverlay: Bool = true
    var disabled: Bool = false
    var isLoading: Bool = false
    var action: () -> Void
    
    
    func body(content: Content) -> some View {
        content
            .safeAreaInset(edge: .bottom) {
                VStack {
                    if showOverlay {
                        VStack(space: .spaceLarge) {
                            HorizontalDivider()
                            PrimaryButton(title, isLoading: isLoading) {
                                action()
                            }
                            .disabled(disabled)
                            .appMargin()
                            .accessibilityIdentifier("saveButton")
                        }
                        .background(.theme.background.content)
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                    }
                }
                .animation(.default, value: showOverlay)
            }
    }
}

extension View {
    func bottomActionOverlay(_ title: LocalizedStringResource = PreferencesChipSelectionScreen.Localizable.doneButton, showOverlay: Bool = true, disabled: Bool = false, isLoading: Bool = false, action: @escaping () -> Void) -> some View {
        modifier(BottomOverlayAction(title: title, showOverlay: showOverlay, disabled: disabled, isLoading: isLoading, action: action))
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier(disabled ? "ctaDisable" : "ctaEnabled")
    }
}

extension PreferencesChipSelectionScreen {
    
    struct Localizable {
        
        static var doneButton: LocalizedStringResource {
            .init(
                "preference_select_done_button",
                defaultValue: "Done",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Preferences Done button"
            )
        }
    }
}


