//
//  MockGuestService.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/29/25.
//

import Foundation
import UXL
import Apollo

struct MockGuestService: GuestService {
    func guestAccountActivity() -> any AsyncSequence<AccountActivityResponse, any Error> {
        AsyncThrowingStream {
            let response = AccountActivityResponse(activities: .samples)
            $0.yield(response)
            $0.finish()
        }
    }
    
    func guestProfile() -> any AsyncSequence<GuestInformation, any Error> {
        AsyncThrowingStream {
            $0.yield(.sample)
            $0.finish()
        }
    }
    
    func guestQRCodeStream() -> any AsyncSequence<String, any Error> {
        AsyncThrowingStream {
            $0.yield(qrCodeString)
            $0.finish()
        }
    }
    
    
    let qrCodeString = """
        {"eliteLvl":"Member","frstn":"BAIN","lvlTypeId":"MRD","acctStat":"Active","encryptedPayLoad":"n/a","lstn":"KENNEDY","refId":"zlbzVeXht7DW4KxI34xmvBwnIQAAAAAEuHgtboXuLFVJDAejDLx+c5eEC1qwGf","dateDTM":"2025-04-28T23:57:09.072Z","expireDateTime":"2025-05-01T23:57:09.1248754Z","accountId":"558456812"}                
        """.trimmingCharacters(in: .whitespaces)
        
}
