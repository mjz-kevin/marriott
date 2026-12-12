//
//  AppMargin.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/30/25.
//

import SwiftUI
import CommonUI


public extension View {
    
    @ViewBuilder
    func screenPadding() -> some View {
        safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
    }
}
