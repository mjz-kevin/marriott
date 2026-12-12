//
//  StayFolio.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/5/15.
//

import UXL

struct EAPIStayFolioResponse: Codable {
    struct Message: Codable {
        public var type: String
        public var field: String
        public var message: String
    }

    public var messages: [Message]
}

struct StayFolioRequestBody: Codable, HasDefaultValue {
    static var defaultValue: StayFolioRequestBody {
        .init(queries: [])
    }

    struct Queries: Codable {
        public var id: String
        public var values: [String]
    }

    public var queries: [Queries]

    init(propertyIdentifier: String,
         startDate: String,
         endDate: String,
         rewardsNumber: String?
    ) {
        self.queries = [
            .init(id: "properties",
                  values: [propertyIdentifier]
                 ),
            .init(id: "start-date",
                  values: [startDate]
                 ),
            .init(id: "end-date",
                  values: [endDate]
                 ),
            .init(id: "rewards-number",
                  values: [rewardsNumber ?? "" ]
                 ),
            .init(id: "generate-pdf",
                  values: ["false"]
                 ),
        ]
    }

    private init(queries: [Queries]) {
        self.queries = queries
    }
}
