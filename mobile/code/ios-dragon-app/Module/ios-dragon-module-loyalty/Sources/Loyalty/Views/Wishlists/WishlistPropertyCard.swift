//
//  WishlistPropertyCard.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/12/25.
//

import SwiftUI
import CommonData
import CommonUI

struct WishlistPropertyCard: View {
    var property: PropertyData
    
    var body: some View {
        VStack(space: .spaceSmall) {
            Text("The St. Regis Bora Bora Resort")
            HStack {
                
            }
        }
    }
}




#Preview {
    NavigationStack {
        WishlistPropertyCard(property: .sample)
            .appMargin()
    }
    
}
