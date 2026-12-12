//
//  AdditionalInformationExtensions.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import CommonData

extension AdditionalInformation {
    func extractHousekeeping() -> PropertyHousekeeping? {
        guard let housekeepingFacility = facilitiesInformation.first(where: { $0.categoryType == HousekeepingConstants.housekeepingTypeCode }) else {
            return nil
        }

        let details = housekeepingFacility.details.map { detail in
            PropertyHousekeeping.HousekeepingDetail(
                key: detail.key,
                value: detail.value,
                lookupId: detail.lookupId
            )
        }

        return PropertyHousekeeping(details: details)
    }
}
