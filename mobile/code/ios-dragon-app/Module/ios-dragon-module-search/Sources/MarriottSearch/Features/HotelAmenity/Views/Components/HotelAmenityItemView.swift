//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/17.
//

import Foundation
import CommonUI
import SwiftUI

extension HotelAmenity {
    struct AmenityGroupContentView: View {
        let group: AmenityItemGroup
        
        var body: some View {
            VStack(alignment: .leading) {
                ForEach(Array(group.items.enumerated()), id: \.offset) { (index, item) in
                    HStack(alignment: .top) {
                        Text("•").textStyle(.bodySmall)
                        Text(item.description ?? "Empty")
                            .textStyle(
                                .bodySmall
                            )
                    }
                    .padding(.top, .space.medium)
                }
            }
        }
    }
}

