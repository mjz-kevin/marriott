//
//  File.swift
//  MarriottBooking
//
//  Created by Tao on 2025/10/24.
//  

import SwiftUI
import CommonUI
import Combine

struct CoreRequiredConsentsView: View {
    @Environment(\.appConfig) var appConfig
    @Binding var isHighlighted: Bool
    
    @State var isTermsConditionsChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isCrossBorderDataTransferChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isSensitiveConsentUsageChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isPersonalizedInfoExportChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    
    let proposal: Proposal
    let callback: (Bool) -> Void
    
    public init(proposal: Bool? = nil, isHighlighted: Binding<Bool>, callback: @escaping (Bool) -> Void) {
        self.proposal = Proposal(proposal)
        self._isHighlighted = isHighlighted
        self.callback = callback
    }
    
    var body: some View {
        Group {
            if let termsOfUseUrl = appConfig.link(for: .termsConditionPageTermsOfUseUrl),
               let termsUrl = appConfig.link(for: .termsConditionPageTermsUrl),
               let privacyUrl = appConfig.link(for: .aboutPrivacyUrl){
                ConsentCheckbox(
                    label: .Consent.joinInfoText(termsOfUseUrl, termsUrl, privacyUrl),
                    selection:  $isTermsConditionsChecked,
                    highlight: isHighlighted
                )
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("consentJoinCheckbox")
            }
            
            ConsentCheckbox(
                label: .Consent.crossBorderDataTransfer,
                selection:  $isCrossBorderDataTransferChecked,
                highlight: isHighlighted
            )
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("consentDataTransferCheckbox")
            
            ConsentCheckbox(
                label: .Consent.sensitiveConsentUsageText,
                selection:  $isSensitiveConsentUsageChecked,
                highlight: isHighlighted
            )
            .accessibilityElement(children: .contain)
            
            ConsentCheckbox(
                label: .Consent.personalizedInfoExportText,
                selection:  $isPersonalizedInfoExportChecked,
                highlight: isHighlighted
            )
            .accessibilityElement(children: .contain)
        }
        .onChange(of: proposal) { oldValue, newValue in
            guard newValue != .none else { return }
            
            let checked = newValue == .checked
            isTermsConditionsChecked = ConsentCheckbox.Selection(checked: checked, isManually: false)
            isCrossBorderDataTransferChecked = ConsentCheckbox.Selection(checked: checked, isManually: false)
            isSensitiveConsentUsageChecked = ConsentCheckbox.Selection(checked: checked, isManually: false)
            isPersonalizedInfoExportChecked = ConsentCheckbox.Selection(checked: checked, isManually: false)
        }
        .onChange(of: allConsentsChecked()) { _, newValue in
            callback(newValue)
        }
    }
    
    func allConsentsChecked() -> Bool {
        isTermsConditionsChecked.checked &&
        isCrossBorderDataTransferChecked.checked &&
        isSensitiveConsentUsageChecked.checked &&
        isPersonalizedInfoExportChecked.checked
    }
}

extension CoreRequiredConsentsView {
    enum Proposal: Equatable {
        case checked
        case unchecked
        case none
        
        init(_ checked: Bool?) {
             self = switch checked {
             case true: .checked
             case false: .unchecked
             case nil: .none
            }
        }
    }
}

struct ConsentCheckbox: View {
    struct Selection: Equatable {
        let checked: Bool
        let isManually: Bool
    }
    
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    @Binding var selection: Selection
    @State var isTruncated: Bool = false
    
    var highlight: Bool = false
    
    var body: some View {
        HStack(alignment: isTruncated ? .top : .center, space: .spaceLarge) {
            TruncatedTextView(isTruncated: $isTruncated) {
                Text(label)
                    .tint(Color.theme.text.default)
                    .accessibilityIdentifier("consentCheckboxLabel")
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            
            Checkbox(isChecked: .constant(selection.checked))
                .checkboxColor(
                    selection.checked ? nil : (highlight ? colorTheme.textColor.errorText.colorValue : nil)
                )
                .allowsHitTesting(false)
        }
        .background(.theme.background.base) /// Add this background to make the Checkbox area tappable, clear color dose not work
        .onTapGesture {
            selection = Selection(checked: !selection.checked, isManually: true)
        }
    }
}

struct TruncatedTextView<Content: View>: View {
    let content: Content
    
    @State var size: CGSize?
    @State var fixedSize: CGSize?
    
    @Binding var isTruncated: Bool
    
    init(isTruncated: Binding<Bool>, @ViewBuilder content: @escaping () -> Content) {
        self.content = content()
        self._isTruncated = isTruncated
    }
    
    var body: some View {
        content
            .background {
                content.fixedSize()
                    .opacity(0)
                    .allowsHitTesting(false)
                    .onGeometryChange(for: CGSize.self, of: \.size) { newValue in
                        fixedSize = newValue
                    }
            }
            .contentShape(Rectangle())
            .onGeometryChange(for: CGSize.self, of: \.size) { newValue in
                size = newValue
            }
            .onChange(of: [size, fixedSize]) { oldValue, newValue in
                guard let `size` = newValue.first.flatMap(\.self), let fixedSize = newValue.last.flatMap(\.self) else {
                    return
                }
                isTruncated = fixedSize.height < size.height
            }
    }
}


