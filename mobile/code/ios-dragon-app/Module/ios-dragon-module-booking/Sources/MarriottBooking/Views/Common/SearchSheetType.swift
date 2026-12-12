//
//  SearchSheetType.swift
//  MarriottBooking
//
//  Created by Ethan on 2025/11/2.
//

import Foundation

enum SearchSheetType: String, Identifiable {
    
    var id: String { rawValue }
    
    case checkInCheckOutDates
    case roomsAndGuests
    case specialRates
}
