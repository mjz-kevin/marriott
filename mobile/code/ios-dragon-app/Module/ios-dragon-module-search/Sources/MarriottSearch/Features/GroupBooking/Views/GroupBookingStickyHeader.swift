//
//  GroupBookingStickyHeader.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/17.
//  
//
    

import Foundation
import SwiftUI
import CommonUI

extension GroupBooking.Screen {
    struct StickyHeader: View {
        let title: String
        let onBack: () -> Void

        var body: some View {
            AppBar(
                title: title,
                leading: .back(action: onBack),
                isShowDivider: true
            )
        }
    }
}
