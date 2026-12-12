//
//  iOSChinaHrtGiftCardInfoQuery+ElevatedToken.swift
//  Loyalty
//
//  Created by mhou516 on 5/27/26.
//

import UXL

extension LoyaltyUXLGraph.IOSChinaHrtGiftCardInfoQuery: ElevatedTokenOperation {
    public static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
        guard let typedData = data as? Data else {
            return nil
        }

        return typedData.commerce.payment.giftcard.hrtGiftCardInfo.extractElevatedTokenError()
    }
}

extension LoyaltyUXLGraph.IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo: ElevatedTokenErrorExtractable {
    public func extractElevatedTokenError() -> ElevatedTokenErrorData? {
        guard let error = asElevatedTokenRequiredError else {
            return nil
        }
        return error.fragments.iOSChinaElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
    }
}
