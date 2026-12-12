//
//  CoordinateExtensionTests.swift
//  Common
//
//  Created by Bain Kennedy on 6/20/25.
//

import Testing
import CoreLocation

@testable import Common

@Suite("CoreLocation Coordinate Extension Tests")
struct CoordinateExtensionTests {
    @Test("Distance between same coordinates should be zero")
    func distanceBetweenSameCoordinates() {
        let coord = CLLocationCoordinate2D(latitude: 40.7128, longitude: -74.0060)
        let distance = coord.distance(to: coord)
        #expect(abs(distance - 0) < 0.1)
    }
    
    @Test("Distance between NYC and LA")
    func distanceBetweenNYCAndLA() {
        let nyc = CLLocationCoordinate2D(latitude: 40.7128, longitude: -74.0060)
        let la = CLLocationCoordinate2D(latitude: 34.0522, longitude: -118.2437)
        let distance = nyc.distance(to: la)
        
        // Expected distance is approximately 3,944 km (3,944,000 meters)
        #expect(abs(distance - 3_944_000) < 10_000)
    }
    
    @Test("Distance between London and Paris")
    func distanceBetweenLondonAndParis() {
        let london = CLLocationCoordinate2D(latitude: 51.5074, longitude: -0.1278)
        let paris = CLLocationCoordinate2D(latitude: 48.8566, longitude: 2.3522)
        let distance = london.distance(to: paris)
        
        // Expected distance is approximately 344 km (344,000 meters)
        #expect(abs(distance - 344_000) < 5_000)
    }
    
    @Test("Distance calculation is symmetric")
    func distanceIsSymmetric() {
        let coord1 = CLLocationCoordinate2D(latitude: 37.7749, longitude: -122.4194) // San Francisco
        let coord2 = CLLocationCoordinate2D(latitude: 47.6062, longitude: -122.3321) // Seattle
        
        let distance1to2 = coord1.distance(to: coord2)
        let distance2to1 = coord2.distance(to: coord1)
        
        #expect(abs(distance1to2 - distance2to1) < 0.1)
    }

}
