//
//  DiningDefaultImage.swift
//  CommonUI
//
//  Created by John Suarez on 9/29/25.
//

import SwiftUI

public struct DiningDefaultImage: View {
    let index: Int
    
    public init(index: Int) {
        self.index = index
    }
    
    public var body: some View {
        switch index {
        case 0:
            Image("DefaultImages/dining_default_1", bundle: .module)
        case 1:
            Image("DefaultImages/dining_default_2", bundle: .module)
        default:
            Image("DefaultImages/dining_default_3", bundle: .module)
        }
    }
}
