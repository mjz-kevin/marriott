//
//  MockGuestQRCode.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/3/25.
//
import UXL

struct MockGuestQRCode: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery
    
    
    func mock(from query: LoyaltyUXLGraph.IOSChinaGuestQRCodeQuery) -> String {
        if query.customerId == "SAMSON" {
            return Self.mockResultString
        }
        
        return Self.mockResultString
    }
    
    static var mockResultString: String {
        """
        {
          "data": {
            "customer": {
              "__typename": "Customer",
              "qrCode": {
                "__typename": "AccountQrCode",
                "encryptedPayLoad": "n/a",
                "expireDateTime": "2025-05-09T16:59:53.0075202Z",
                "frstn": "BAIN",
                "lstn": "KENNEDY",
                "lvlTypeId": "MRD",
                "refId": "EEfzVeXhWv3ppiUojf6dIHr2eBQAAAAAy9DYsYTccIm9g+UEXABH8W8PuyCd/Lbs",
                "eliteLvl": "Member",
                "acctStat": "Active",
                "accountId": "558456812",
                "dateDTM": "2025-05-06T16:59:52.957Z"
              }
            }
          }
        }
        """
    }
}
