//
//  IntExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/8/6.
//

import Foundation

extension Int {
    // convert points to displayed text, like "48,000 Points"
    func toDisplayedText() -> String {
        return self.formatted(.number) + " " + LocalizedStringResource.points.toString()
    }
}
