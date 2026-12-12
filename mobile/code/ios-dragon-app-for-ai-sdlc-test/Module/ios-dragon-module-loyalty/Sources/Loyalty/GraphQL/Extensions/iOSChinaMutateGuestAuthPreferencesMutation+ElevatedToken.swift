//
//  iOSChinaMutateGuestAuthPreferencesMutation+ElevatedToken.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/6/25.
//

import Foundation
import UXL

extension LoyaltyUXLGraph.IOSChinaLoyaltyMutateGuestAuthPreferencesMutation: ElevatedTokenOperation {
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

extension LoyaltyUXLGraph.IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference: ElevatedTokenErrorExtractable {
    public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
        guard let error = asElevatedTokenRequiredError else {
            return nil
        }
        return error.fragments.iOSChinaElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
    }
}


