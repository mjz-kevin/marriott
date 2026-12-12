//
//  UXLGraphElevatedTokenExtensions.swift
//  UXL
//
//  Created by Bain Kennedy on 2025-10-28.
//  Copyright © 2025 Marriott International. All rights reserved.
//

import Foundation
import Apollo
import ApolloAPI

extension UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation: ElevatedTokenOperation {
    public static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
        guard let typedData = data as? Data else {
            return nil
        }

        guard let highRiskTransaction = typedData.highRiskTransaction,
              let updateCustomerAuthPreference = highRiskTransaction.updateCustomerAuthPreference else {
            return nil
        }

        return updateCustomerAuthPreference.extractElevatedTokenError()
    }
}

extension UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference: ElevatedTokenErrorExtractable {
    public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
        guard let error = asElevatedTokenRequiredError else {
            return nil
        }
        return error.fragments.iOSChinaUXLElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
    }
}

extension UXLGraph.IOSChinaUXLElevatedTokenRequiredErrorFragment {
    public func toElevatedTokenErrorData() -> ElevatedTokenErrorData {
        let phoneData: [PhoneData] = (phones ?? []).compactMap { phone in
            guard let phone = phone else { return nil }

            let phoneNumberData: PhoneNumberData?
            if let number = phone.number {
                phoneNumberData = PhoneNumberData(
                    phoneNumber: number.number,
                    formatted: number.display
                )
            } else {
                phoneNumberData = nil
            }

            let phoneType = phone.type?.code
            return PhoneData(number: phoneNumberData, type: phoneType)
        }

        let mfaOptionsList = (mfaOptions ?? []).compactMap { $0 }

        return ElevatedTokenErrorData(
            sessionId: sessionId,
            emailAddress: emailAddress,
            phones: phoneData,
            mfaOptions: mfaOptionsList
        )
    }
}

// MARK: - Pattern for Future Operations
/*
 extension UXLGraph.SomeNewMutation: ElevatedTokenOperation {}

 extension UXLGraph.SomeNewMutation.Data.SomeField: ElevatedTokenErrorExtractable {
     public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
         guard let error = asElevatedTokenRequiredError else { return nil }
         return error.fragments.fragmentElevatedTokenRequiredError.toElevatedTokenErrorData()
     }
 }

 extension UXLGraph.SomeNewMutation {
     static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
         guard let typedData = data as? Data,
               let someField = typedData.someField else {
             return nil
         }
         return someField.extractElevatedTokenError()
     }
 }
 */
