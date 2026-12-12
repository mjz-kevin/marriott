//
//  ElevatedTokenErrorFragment.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/6/25.
//

import UXL


extension LoyaltyUXLGraph.IOSChinaElevatedTokenRequiredErrorFragment {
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
