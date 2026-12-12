//
//  ChipList.swift
//  Common
//
//  Created by Bain Kennedy on 10/23/24.
//

import SwiftUI
import CommonUI


struct ListListView: View {
    
    var body: some View {
        List {
            Section("ListInlineAddress") {
                ListInlineAddress(
                    addressLine1: "1234 Broadway Avenue",
                    addressLine2: "New York, NY 10036",
                    phoneNumber: "+12345678901",
                    phoneNumberCountryCode: "US"
                )
                .environment(\.hotelBrand, .moxyHotels)
            }
        }
        .listStyle(.plain)
        .navigationTitle(Text("List"))
    }
}


#Preview {
    NavigationStack {
        CardListView()
    }
}
