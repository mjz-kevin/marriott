//
//  AppMargin.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 8/15/25.
//

import SwiftUI

extension View {
    public func appMargin() -> some View {
        self.safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
    }
}
