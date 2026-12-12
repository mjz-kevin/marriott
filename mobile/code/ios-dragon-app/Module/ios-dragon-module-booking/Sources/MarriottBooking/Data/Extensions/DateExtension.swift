//
//  DateExtension.swift
//  MarriottBooking
//
//  Created by iwang632 on 2025/7/28.
//
import Common
import SwiftUI
import Foundation

extension Date {
    var displayedShortTime: String {
        string(format: .general, dateFormat: .localizedShortTimeStyle)
    }
}
