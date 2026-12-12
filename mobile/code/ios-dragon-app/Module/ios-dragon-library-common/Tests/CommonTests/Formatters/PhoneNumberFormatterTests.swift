//
//  PhoneNumberFormatterTests.swift
//  Common
//
//  Created by Bain Kennedy on 1/28/25.
//

import Testing
import Common

struct PhoneNumberFormatterTests {
    
    @Test func phoneNumberFormatterTests() async throws {
        let phoneFormatter = try PhoneNumberFormatter()
            
        // Load runs once in background.
        
        // Once loaded, a formating attempting can start happening as soon as the user starts typing.
        let usPhone = phoneFormatter.format(number: "+18187062699", country: "us")
        
        #expect("\(usPhone)" == "+1 (818) 706-2699")
        
        let chinaPhone = phoneFormatter.format(number: "+86 135 1234 5678", country: "cn")
        
        #expect("\(chinaPhone)" == "+86 13512345678")

        
        print(usPhone.secureFormatForDisplay())
        print(chinaPhone.secureFormatForDisplay())
    }
}
