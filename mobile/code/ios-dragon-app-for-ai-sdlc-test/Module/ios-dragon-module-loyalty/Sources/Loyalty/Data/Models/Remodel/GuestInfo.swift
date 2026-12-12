//
//  GuestInfo.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/16/25.
//

struct UserInfo: Identifiable {
    var id: String { customerId }
    
    // IDs
    let customerId: String
    let altCustomerId: String
    
    let givenName: String
    let lastName: String
    
    let localizedGivenName: String?
    let localizedLastName: String?
    
    let isEmailSubscribed: Bool
    let isNotificationSubscribed: Bool
    
}

extension UserInfo: Samplable {
    static var sample: Self {
        return .init(
            customerId: "2342345235",
            altCustomerId: "ALT_CUST_ID",
            givenName: "Liu",
            lastName: "Kang",
            localizedGivenName: "抗",
            localizedLastName: "六",
            isEmailSubscribed: true,
        isNotificationSubscribed: true
        )
    }
}
