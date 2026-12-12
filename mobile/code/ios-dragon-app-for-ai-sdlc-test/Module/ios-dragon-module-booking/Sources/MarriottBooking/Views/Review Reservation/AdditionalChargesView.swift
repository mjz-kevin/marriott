//
//  AdditionalChargesView.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import SwiftUI
import CommonUI
import CommonData
import UXL

struct AdditionalChargesView: View {
    let transportationCharges: String?
    let petPolicy: Policy?
    let isOTA: Bool
    
    @State var description: String = ""

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            if !isOTA {
                Text(.additionalCharges)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Text(description)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
        .task {
            var charges: [String] = []

            if let transportationCharges {
                charges.append(transportationCharges)
            }
            
            charges.append(LocalizedStringResource.changesInTaxesOrFeesImplementedAfterBookingWillAffectTheTotalRoomPrice.toString())

            if let petPolicyText = getPetPolicy() {
                charges.append(petPolicyText)
            }

            description = charges.joined(separator: "\n")
        }
    }

    private func getPetPolicy() -> String? {
        guard let policy = petPolicy, policy.petsAllowed, !policy.petPolicies.isEmpty else {
            return nil
        }

        var petPolicyText: [String] = []

        if let description = policy.petsPolicyDescription, !description.isEmpty {
            petPolicyText.append(description)
        }

        if let firstPetPolicy = policy.petPolicies.first {
            if let refundableFee = firstPetPolicy.refundableFee {
                petPolicyText.append("Pet Policy Refundable Fee: \(formatNumber(refundableFee))".localized)
            }

            if let nonRefundableFee = firstPetPolicy.nonRefundableFee {
                petPolicyText.append("Pet Policy Non-Refundable Fee: \(formatNumber(nonRefundableFee))".localized)
            }

            if let numberAllowed = firstPetPolicy.numberAllowed {
                petPolicyText.append("Pet Policy Number Allowed: \(numberAllowed)".localized)
            }

            if let additionalFee = firstPetPolicy.additionalPetFee {
                petPolicyText.append("Pet Policy Additional Fee: \(formatNumber(additionalFee))".localized)
            }

            if let maxWeight = firstPetPolicy.maxWeight {
                petPolicyText.append("Pet Policy Max Weight: \(formatNumber(Double(maxWeight)))".localized)
            }
        }

        return petPolicyText.isEmpty ? nil : petPolicyText.joined(separator: "\n")
    }

    private func formatNumber(_ value: Double) -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        formatter.maximumFractionDigits = 2
        return formatter.string(from: NSNumber(value: value)) ?? ""
    }
}

#Preview("With Transportation and Pet Policy") {
    AdditionalChargesView(
        transportationCharges: "On-site parking, fee: 18.00 USD daily",
        petPolicy: Policy(
            checkInTime: "3:00 PM",
            checkOutTime: "12:00 PM",
            petsAllowed: true,
            petsPolicyDescription: "Pets are welcome at this property",
            petPolicies: [(
                refundableFee: 50.0,
                nonRefundableFee: 25.0,
                numberAllowed: 2,
                additionalPetFee: 10.0,
                maxWeight: 50
            )]
        ),
        isOTA: false
    )
    .padding()
}

#Preview("Transportation Only") {
    AdditionalChargesView(
        transportationCharges: "Valet parking, fee: 35.00 USD daily",
        petPolicy: nil,
        isOTA: false
    )
    .padding()
}

#Preview("OTA Booking (Hidden)") {
    AdditionalChargesView(
        transportationCharges: "On-site parking, fee: 18.00 USD daily",
        petPolicy: Policy(
            checkInTime: "3:00 PM",
            checkOutTime: "12:00 PM",
            petsAllowed: true,
            petsPolicyDescription: "Pets are welcome",
            petPolicies: [(
                refundableFee: 50.0,
                nonRefundableFee: nil,
                numberAllowed: 2,
                additionalPetFee: nil,
                maxWeight: nil
            )]
        ),
        isOTA: true
    )
    .padding()
}

#Preview("No Data") {
    AdditionalChargesView(
        transportationCharges: nil,
        petPolicy: nil,
        isOTA: false
    )
    .padding()
}
