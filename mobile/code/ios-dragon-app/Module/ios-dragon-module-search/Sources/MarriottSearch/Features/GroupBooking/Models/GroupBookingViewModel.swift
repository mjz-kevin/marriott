//
//  GroupBookingViewModel.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/16.
//

import Foundation
import Observation

@MainActor
@Observable
final class GroupBookingViewModel {
    private let parameters: ReslinkParameters
    private let service: GroupBookingService

    var event: GroupsReslinkEvent?
    var loadError: Error?

    init(parameters: ReslinkParameters, service: GroupBookingService) {
        self.parameters = parameters
        self.service = service
    }

    func loadEvent() async {
        loadError = nil
        do {
            event = try await service.loadEvent(for: parameters)
        } catch {
            loadError = error
            event = nil
        }
    }
}
