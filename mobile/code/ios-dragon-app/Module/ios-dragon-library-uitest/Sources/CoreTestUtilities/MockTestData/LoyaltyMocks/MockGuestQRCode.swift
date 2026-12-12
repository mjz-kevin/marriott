//
//  MockGuestQRCode.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/19/25.
//

import Foundation

public struct MockGuestQRCode {
    public static func eliteUser() -> [String: Any] {
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "qrCode": [
                        "__typename": "AccountQrCode",
                        "encryptedPayLoad": "n/a",
                        "expireDateTime": "2025-05-19T18:34:47.8758935Z",
                        "frstn": "TATYANA",
                        "lstn": "HERMANN",
                        "lvlTypeId": "PAC",
                        "refId": "GAPzVeXh4SjNxeI+AdbnfsCAmlYAAAAAoAItQdnAklqHNAqif4PVLMtym7EWVi7R",
                        "eliteLvl": "Platinum Elite",
                        "acctStat": "Active",
                        "accountId": "590832236",
                        "dateDTM": "2025-05-16T18:34:47.805Z"
                    ]
                ]
            ]
        ]
    }
}

