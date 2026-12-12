//
//  RateDetailsDisclosureGroup.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI

struct RateDetailsDisclosureGroup: View {
    
    @Environment(Trip.self) var trip
    
    var termsAndConditions: TermsAndConditions { trip.room.termsAndConditions }
    
    let cancellationPolicyRuleCodes: [TermsAndConditions.RuleCategory] = [.cancellationPolicy, .cancellationFee, .cancellationPolicyCompact]
    
    var rateName: String? {
        trip.room.rate.name
    }
    
    var rateDescription: String? {
        guard let rateFacts = termsAndConditions.rules.first(where: { $0.category.code == .rateFact }) else { return nil }
        return rateFacts.descriptions.joined(separator: " ")
    }
    
    var body: some View {
        DisclosureGroup(ReservationDetailsScreen.Localizable.rateDetailsLabel) {
            if let rateName {
                Text(rateName)
                    .textStyle(.subtitleSmall)
            }
            if let rateDescription {
                Text(rateDescription)
                    .disclosureAnchor()
            }
            
            if termsAndConditions.mustAcceptTermsAndConditions, termsAndConditions.verificationRequired {
                verificationTile()
            }
            modifyResverationTile()
            
            if let policyText = termsAndConditions.policyText {
                Group {
                    Text(.ReservationDetails.additionalInfoRateDetailsLabelCancellationPolicyTitle)
                        .textStyle(.subtitleSmall)
                    Text(policyText)
                        .textStyle(.bodySmall)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .lineSpacing(3)
        .textStyle(.bodySmall)
        .disclosureGroupStyle(.policy)
    }
    
    @ViewBuilder
    func tails(for rules: [TermsAndConditions.Rule]) -> some View {
        let filteredRules = rules.filter { !cancellationPolicyRuleCodes.contains($0.category.code) }
        
        ForEach(filteredRules) { rule in
            let additionalRateInformationTitle = LocalizedStringResource.ReservationDetails.additionalInfoRateDetailsAdditionalRateInformation
            let title = (rule.category.code == .rateFact && !rule.descriptions.isEmpty) ? additionalRateInformationTitle : rule.title.map(LocalizedStringResource.init(stringLiteral:))
            let description = rule.descriptions.joined(separator: " ")
            Group {
                Text(title ?? additionalRateInformationTitle)
                    .textStyle(.subtitleLarge)
                Text(description)
                    .textStyle(.bodySmall)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
    
    @ViewBuilder
    func verificationTile() -> some View {
        let title = LocalizedStringResource.ReservationDetails.additionalInfoRateDetailsVerificationTitle
        let description = ""
        Group {
            Text(title)
                .textStyle(.subtitleSmall)
            Text(description)
                .textStyle(.bodySmall)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder
    func modifyResverationTile() -> some View {
        let title = LocalizedStringResource.ReservationDetails.additionalInfoRateDetailsModifyResverationTitle
        let description = LocalizedStringResource.ReservationDetails.additionalInfoRateDetailsModifyResverationContent
        Group {
            Text(title)
                .textStyle(.subtitleSmall)
            Text(description)
                .textStyle(.bodySmall)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

#Preview {
    ScrollView {
        RateDetailsDisclosureGroup()
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.checkInEligible)
    }
}

