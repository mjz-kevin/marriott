//
//  MRTKeyContext.swift
//  Marriott
//
//  Created by W. Ryan Walker on 2/6/16.
//  Swifted by Rod Spears on 7/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

struct MMKKeyContext {

    private let marshaPropertyCode: String
    private let confirmationCode: String
    private let identifier = UUID()

    init(confirmationCode: String, andProperty marshaPropertyCode: String) {
        self.marshaPropertyCode = marshaPropertyCode
        self.confirmationCode = confirmationCode
    }

//    func compare(otherContext: MRTKeyContext) -> NSComparisonResult {
//        var status:NSComparisonResult = NSOrderedSame
//        if (status = self.marshaPropertyCode.compare(otherContext.marshaPropertyCode)) == NSOrderedSame
//        {
//            if (status = self.confirmationCode.compare(otherContext.confirmationCode)) == NSOrderedSame
//            {
//                if self.identifier < otherContext.identifier
//                {
//                    return NSOrderedDescending
//                }
//                else if self.identifier > otherContext.identifier
//                {
//                    return NSOrderedAscending
//                }
//            }
//        }
//
//        return status
//    }
}
