//
//  RequestServicesResponse.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/9/25.
//

import Common

/// Result of an individual service request
//enum RequestItemResult: Sendable {
//    case confirmed(id: String)
//    case failed(id: String, errorCode: String, message: String?)
//}
//
//struct RequestServicesConfirmation: Sendable {
//    let results: [RequestItemResult]
//    
//    init(results: [RequestItemResult]) {
//        self.results = results
//    }
//}
//
//enum RequestServiceError: Error, Sendable {
//    case noData
//    case completeFailure(message: String?)
//}
//
//extension RequestItemResult {
//
//    init(from fragment: TripsUXLGraph.HotelOpsStayServiceRequestItemFragment) throws {
//        let mapper = Mapper(from: fragment)
//        let id = try mapper.id.getValue()
//        let statuses = mapper.status.fragments.responseStatusFragment.getValues()
//        
//        if let error = statuses.findFirstError() {
//            self = .failed(id: id, errorCode: error.code, message: error.message)
//        } else {
//            self = .confirmed(id: id)
//        }
//    }
//
//    init(from fragment: TripsUXLGraph.CreateOrderServiceRequestResponseItemFragment) throws {
//        let mapper = Mapper(from: fragment)
//        let id = try mapper.serviceRequestId.getValue()
//        let statuses = mapper.status.fragments.responseStatusFragment.getValues()
//    
//        if let error = statuses.findFirstError() {
//            self = .failed(id: id, errorCode: error.code, message: error.message)
//        } else {
//            self = .confirmed(id: id)
//        }
//    }
//
//}
//
//struct ResponseError: Sendable {
//    let code: String
//    let message: String?
//}
//
//extension Array where Element == TripsUXLGraph.ResponseStatusFragment {
//    func findFirstError() -> ResponseError? {
//        let networkErrors = self.filter { status in
//            guard let httpStatus = status.httpStatus else { return false }
//            return !(200...299).contains(httpStatus)
//        }
//        if let error = networkErrors.first?.errors?.first {
//            return ResponseError(code: error.code ?? "", message: error.message)
//        }
//
//        let marriottErrors = self.filter { status in
//            let httpStatus = status.httpStatus ?? 400
//            return httpStatus == 200
//        }
//        if let error = marriottErrors.first?.errors?.first {
//            return ResponseError(code: error.code ?? "", message: error.message)
//        }
//
//        return nil
//    }
//}


struct RequestServicesResponse: Sendable {
    let status: Status
    let items: [Item]
}

extension RequestServicesResponse {
    enum Status {
        case success
        case partial
        case failure
    }
    
    enum Item {
        case success(id: String)
        case failure(id: String?, errors: [ResponseError])
    }
}

struct ResponseError {
    let code: String
    let httpStatus: Int?
    let messages: [String]
}

extension ResponseError {

    init(from fragment: TripsUXLGraph.IOSChinaTripsResponseStatusFragment) throws {
        if let httpStatus = fragment.httpStatus, (200...299).contains(httpStatus) {
            throw ParseError.invalidValue("Cannot create ResponseError from success status")
        }
        self.code = fragment.code
        self.httpStatus = fragment.httpStatus
        self.messages = fragment.errors?.compactMap { $0.message } ?? []
    }
}

extension RequestServicesResponse.Item {

    init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsStayServiceRequestItemFragment) {
        let id = fragment.id
        let statusFragments = fragment.status?.compactMap { $0.fragments.iOSChinaTripsResponseStatusFragment } ?? []
        let errors = statusFragments.compactMap { try? ResponseError(from: $0) }

        if let id, errors.isEmpty {
            self = .success(id: id)
        } else {
            self = .failure(id: id, errors: errors)
        }
    }
}

extension RequestServicesResponse {
    init(from fragment: TripsUXLGraph.IOSChinaTripsHotelOpsCreateStayServiceRequestFragment) throws {
        guard let statusSummary = fragment.status?.value else {
            throw ParseError.missingValue("RequestServicesResponse.status")
        }
        self.status = Status(from: statusSummary)
        self.items = fragment.items?.compactMap { item in
            item?.fragments.iOSChinaTripsHotelOpsStayServiceRequestItemFragment
        }.map(Item.init) ?? []
    }
}

extension RequestServicesResponse.Status {

    init(from statusSummary: TripsUXLGraph.HotelOpsServiceRequestStatusSummary) {
        switch statusSummary {
        case .success:
            self = .success
        case .partial:
            self = .partial
        case .failed:
            self = .failure
        }
    }
}
