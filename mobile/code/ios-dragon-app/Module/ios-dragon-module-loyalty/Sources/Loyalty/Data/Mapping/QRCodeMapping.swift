//
//  QRCodeMapping.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/18/25.
//

import Foundation

typealias UXLQRCode = LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery.Data.Customer.QrCode

extension UXLQRCode {
    var qrCodeString: String {
        let qrCodeDict: [String: String?] = [
            "encryptedPayLoad": encryptedPayLoad,
            "expireDateTime": expireDateTime,
            "frstn": frstn,
            "lstn": lstn,
            "lvlTypeId": lvlTypeId,
            "refId": refId,
            "eliteLvl": eliteLvl,
            "acctStat": acctStat,
            "accountId": accountId,
            "dateDTM": dateDTM
        ]
        
        do {
            let qrCodeData = try JSONSerialization.data(withJSONObject: qrCodeDict)
            let qrCodeString = String(data: qrCodeData, encoding: .utf8)
            
            return qrCodeString ?? ""
        } catch {
            return ""
        }
    }
}
