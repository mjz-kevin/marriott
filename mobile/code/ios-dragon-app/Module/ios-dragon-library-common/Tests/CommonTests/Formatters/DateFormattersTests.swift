//
//  DateFormattersTests.swift
//  Common
//
//  Created by Bain Kennedy on 5/9/25.
//

import Testing
import Common
import Foundation

@Test func stringDateOutputTest() async throws {
    // Write your test here and use APIs like `#expect(...)` to check expected conditions.
    
    let string = String.currentDate
    
    print("String: \(string)")
    
    let date = Date()
    print("Date: \(date.mmddyyyy)")
    print("Another Date: \(date.iso8601WithFractional)")
}


