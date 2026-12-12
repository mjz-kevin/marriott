//
//  iOSChinaMutateCustomerPasswordMutation+ElevatedToken.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/6/25.
//

import UXL

extension LoyaltyUXLGraph.IOSChinaMutateCustomerPasswordMutation: ElevatedTokenOperation {
    public static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
        guard let typedData = data as? Data else {
            return nil
        }

        guard let highRiskTransaction = typedData.highRiskTransaction,
              let updateCustomerAuthPreference = highRiskTransaction.updateCustomerPassword else {
            return nil
        }

        return updateCustomerAuthPreference.extractElevatedTokenError()
    }
}

extension LoyaltyUXLGraph.IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword: ElevatedTokenErrorExtractable {
    public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
        guard let error = asElevatedTokenRequiredError else {
            return nil
        }
        return error.fragments.iOSChinaElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
    }
}
