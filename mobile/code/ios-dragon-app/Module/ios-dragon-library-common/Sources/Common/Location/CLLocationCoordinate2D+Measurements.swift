//
//  CLLocationCoordinate2D+Measurements.swift
//  Common
//
//  Created by Bain Kennedy on 6/20/25.
//

import CoreLocation
import SwiftUI

// MARK: - CLLocationCoordinate2D Extension
public extension CLLocationCoordinate2D {
    func distance(to coordinate: CLLocationCoordinate2D) -> Double {
        let location1 = CLLocation(latitude: self.latitude, longitude: self.longitude)
        let location2 = CLLocation(latitude: coordinate.latitude, longitude: coordinate.longitude)
        return location1.distance(from: location2)
    }
}

// MARK: - Distance Formatter
public extension Measurement where UnitType == UnitLength {
    static func distance(_ meters: Double) -> Measurement<UnitLength> {
        return Measurement(value: meters, unit: UnitLength.meters)
    }
}

public extension CLLocationCoordinate2D {
    static var shanghaiCenter: CLLocationCoordinate2D {
        .init(latitude: 31.2304, longitude: 121.4737)
    }
}

public extension CLAuthorizationStatus {
    var isLocationAuthorized: Bool {
        [.authorizedAlways, .authorizedWhenInUse].contains(self)
    }
}

// Until Playgrounds Come

#Preview {
    let coord1 = CLLocationCoordinate2D(latitude: 40.7128, longitude: -74.0060) // NYC
    let coord2 = CLLocationCoordinate2D(latitude: 34.0522, longitude: -118.2437) // LA
    
    Text("Distance from NYC to LA:")
    Text(Measurement.distance(coord1.distance(to: coord2)),
                     format: .measurement(width: .abbreviated, usage: .asProvided))
        
}
