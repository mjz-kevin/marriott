//
//  FeatureValue.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//


struct FeatureValue: Identifiable, Equatable {
    var id: String { code }
    
    var code: String
    var label: String
    
    /// Equatable
    static func == (lhs: FeatureValue, rhs: FeatureValue) -> Bool {
        lhs.code == rhs.code
    }
}

extension FeatureValue: Samplable {
    static var sample: Self {
        .init(code: "ENTHU", label: "Enthusiast")
    }
    
    static var samples: [Self] {
        [.sample,
         .init(code: "CASUAL", label: "Casual"),
         .init(code: "NOINTR", label: "No Interested")
        ]
    }
}
