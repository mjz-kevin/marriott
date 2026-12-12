//
//  ConsentView.swift
//  MarriottBooking
//
//  Created by Ethan on 2025/8/15.
//

import SwiftUI
import CommonUI
import Combine

struct ConsentView: View {
    @Environment(BookingState.self) var state
    
    @Binding var showMissingConsentError: Bool
    @State var coreConsentsAccepted = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var proposal: Bool? = nil
    
    let isHighlighted: Bool
    
    var body: some View {
        @Bindable var state = state
        VStack(alignment: .leading, spacing: 0) {
            if showMissingConsentError && !coreConsentsAccepted.checked {
                MessageInline(message: LocalizedStringResource.Consent.errorMessage.toString())
                    .accessibilityIdentifier("consentErrorMessage")
                    .padding([.horizontal, .bottom], .space.xLarge)
                    .background(.theme.background.content)
            }
            
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.Consent.consentsTitle)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                
                ConsentCheckbox(label: .Consent.agreeAllConsents, selection: $coreConsentsAccepted)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                
                HorizontalDivider().padding(.vertical, with: .spaceMedium)
                
                CoreRequiredConsentsView(
                    proposal: proposal,
                    isHighlighted: .constant(isHighlighted)
                ) { allChecked in
                    coreConsentsAccepted = ConsentCheckbox.Selection(checked: allChecked, isManually: false)
                    proposal = nil
                }
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.alternate)
            }
            .padding(.space.xLarge)
            .id("consentView")
            .onChange(of: coreConsentsAccepted) { _, newValue in
                state.consent.coreConsentsAccepted = newValue.checked
                if newValue.isManually {
                    proposal = newValue.checked
                }
            }
        }
    }
}

#Preview(traits: .chinese) {
    @Previewable @State var state = BookingState()
    
    VStack {
        ConsentView(showMissingConsentError: .constant(true), isHighlighted: true)
        Button("Check") {
//            viewModel.checkTerms()
        }
    }
    .previewFontLoading()
    .environment(state)
}
