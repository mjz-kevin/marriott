//
//  RoomPreferenceSelection.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 2025/12/29.
//

import Foundation
import CommonData

/// Manages the selection state of room preferences for single or multi-room bookings
public struct RoomPreferenceSelection: Sendable, Equatable {
    /// Current room index being edited: 0 = All Rooms UI mode, 1+ = specific room number
    public var selectedRoomIndex: Int = 0

    /// Whether UI is in "All Rooms" mode (affects display and batch operations)
    public var applyToAllRooms: Bool = true

    /// Tracks the last selected individual room (used when toggling out of "All Rooms" mode)
    public var lastSelectedRoomIndex: Int = 1

    /// Hardcoded preferences selected per room. Key: actual room number (1, 2, 3...), Value: set of preferences
    /// Used for: extra towels, refrigerator, crib, rollaway bed, feather-free room, pillow types
    /// Note: Room 0 should NEVER be used - "All Rooms" is a UI mode, not a data structure
    public var preferencesByRoom: [Int: Set<RoomPreference>] = [:]

    /// Dynamic preferences selected per room. Key: room number, Value: map of category to selected add-on
    /// Used for: accessibility, floor, bed, smoking (API-driven pickers)
    public var dynamicPreferencesByRoom: [Int: [RoomPreferenceCategory: DynamicRoomAddOn]] = [:]

    /// Housekeeping acceptance per room. Key: room number (1-based), Value: true = accept, false = decline
    public var housekeepingAcceptsByRoom: [Int: Bool] = [:]

    public init() {}

    /// Toggle a preference, applying to all rooms if in "All Rooms" mode
    public mutating func togglePreference(_ pref: RoomPreference, for roomIndex: Int, numberOfRooms: Int = 1, isSelected: Bool) {
        if applyToAllRooms {
            // Apply to ALL actual rooms (1, 2, 3...)
            for room in 1...numberOfRooms {
                var roomPrefs = preferencesByRoom[room] ?? []

                if isSelected {
                    roomPrefs.insert(pref)
                    if let exclusive = pref.exclusiveWith {
                        roomPrefs.remove(exclusive)
                    }
                } else {
                    roomPrefs.remove(pref)
                }

                preferencesByRoom[room] = roomPrefs
            }
        } else {
            // Apply to single room only
            var roomPrefs = preferencesByRoom[roomIndex] ?? []

            if roomPrefs.contains(pref) {
                roomPrefs.remove(pref)
            } else {
                roomPrefs.insert(pref)
                if let exclusive = pref.exclusiveWith {
                    roomPrefs.remove(exclusive)
                }
            }

            preferencesByRoom[roomIndex] = roomPrefs
        }
    }

    /// Check if a preference is selected. In "All Rooms" mode, returns true only if ALL rooms have it.
    public func isSelected(_ pref: RoomPreference, for roomIndex: Int, numberOfRooms: Int = 1) -> Bool {
        if applyToAllRooms {
            // Preference is selected if ALL rooms have it
            for room in 1...numberOfRooms {
                if !(preferencesByRoom[room]?.contains(pref) ?? false) {
                    return false
                }
            }
            return true
        } else {
            return preferencesByRoom[roomIndex]?.contains(pref) ?? false
        }
    }

    /// Get merged preferences for "All Rooms" display (intersection of all room preferences)
    public func getMergedPreferences(numberOfRooms: Int) -> Set<RoomPreference> {
        guard numberOfRooms > 0 else { return [] }

        // Start with Room 1's preferences
        var merged = preferencesByRoom[1] ?? []

        // Keep only preferences that exist in ALL rooms
        for room in 2...numberOfRooms {
            let roomPrefs = preferencesByRoom[room] ?? []
            merged = merged.intersection(roomPrefs)
        }

        return merged
    }

    // MARK: - Dynamic Preference Methods

    /// Select a dynamic preference for a picker category
    public mutating func selectDynamicPreference(
        _ addOn: DynamicRoomAddOn?,
        for category: RoomPreferenceCategory,
        roomIndex: Int,
        numberOfRooms: Int = 1
    ) {
        if applyToAllRooms {
            // Apply to ALL rooms
            for room in 1...numberOfRooms {
                var roomDynamic = dynamicPreferencesByRoom[room] ?? [:]
                if let addOn = addOn {
                    roomDynamic[category] = addOn
                } else {
                    roomDynamic.removeValue(forKey: category)
                }
                dynamicPreferencesByRoom[room] = roomDynamic
            }
        } else {
            // Apply to single room
            var roomDynamic = dynamicPreferencesByRoom[roomIndex] ?? [:]
            if let addOn = addOn {
                roomDynamic[category] = addOn
            } else {
                roomDynamic.removeValue(forKey: category)
            }
            dynamicPreferencesByRoom[roomIndex] = roomDynamic
        }
    }

    /// Get selected dynamic preference for a picker category
    public func getDynamicPreference(
        for category: RoomPreferenceCategory,
        roomIndex: Int,
        numberOfRooms: Int = 1
    ) -> DynamicRoomAddOn? {
        if applyToAllRooms {
            // Show only if ALL rooms have the SAME selection
            let firstRoomSelection = dynamicPreferencesByRoom[1]?[category]
            for room in 2...numberOfRooms {
                if dynamicPreferencesByRoom[room]?[category] != firstRoomSelection {
                    return nil  // Mixed selections
                }
            }
            return firstRoomSelection
        } else {
            return dynamicPreferencesByRoom[roomIndex]?[category]
        }
    }

    // MARK: - Room Add-On Conversion

    /// Convert selections to CommerceCart.RoomAddOn format for API submission
    /// ALWAYS creates duplicate entries for each room with distinct ordinals (matching Android behavior)
    func toRoomAddOns(numberOfRooms: Int) -> [CommerceCart.RoomAddOn] {
        var result: [CommerceCart.RoomAddOn] = []

        // ALWAYS iterate through actual room numbers (1, 2, 3...)
        // applyToAllRooms only affects whether rooms have identical preferences
        for roomNumber in 1...numberOfRooms {
            // Add hardcoded preferences using eAPI codes
            if let roomPrefs = preferencesByRoom[roomNumber] {
                for pref in roomPrefs {
                    result.append(CommerceCart.RoomAddOn(
                        id: pref.rawValue,
                        description: pref.localizedTitle.key,
                        statusCode: nil,
                        ordinal: String(roomNumber)
                    ))
                }
            }

            // Add dynamic preferences
            if let dynamicPrefs = dynamicPreferencesByRoom[roomNumber] {
                for (_, addOn) in dynamicPrefs {
                    result.append(CommerceCart.RoomAddOn(
                        id: addOn.id,
                        description: addOn.description,
                        statusCode: addOn.statusCode,
                        ordinal: String(roomNumber)
                    ))
                }
            }
        }

        return result
    }

    /// Initialize from existing room add-ons (e.g., from cart)
    static func from(
        roomAddOns: [CommerceCart.RoomAddOn],
        numberOfRooms: Int,
        availableAddOnsByCategory: [RoomPreferenceCategory: [DynamicRoomAddOn]]
    ) -> RoomPreferenceSelection {
        var selection = RoomPreferenceSelection()

        if roomAddOns.isEmpty && numberOfRooms > 1 {
            selection.applyToAllRooms = false
            selection.selectedRoomIndex = 1
            selection.lastSelectedRoomIndex = 1
            return selection
        }

        // Build a lookup map from ID to category for all available dynamic add-ons
        var idToCategoryMap: [String: RoomPreferenceCategory] = [:]
        var idToAddOnMap: [String: DynamicRoomAddOn] = [:]
        for (category, addOns) in availableAddOnsByCategory {
            for addOn in addOns {
                idToCategoryMap[addOn.id] = category
                idToAddOnMap[addOn.id] = addOn
            }
        }

        // Parse room add-ons into per-room preferences
        for roomNumber in 1...numberOfRooms {
            let roomAddOnsForThisRoom = roomAddOns.filter { $0.ordinal == String(roomNumber) }
            var roomPrefs: Set<RoomPreference> = []
            var dynamicPrefs: [RoomPreferenceCategory: DynamicRoomAddOn] = [:]

            for addOn in roomAddOnsForThisRoom {
                if let pref = RoomPreference(fromAddOnId: addOn.id), !pref.category.isDynamic {
                    // Known hardcoded preference
                    roomPrefs.insert(pref)
                } else if let matchedAddOn = idToAddOnMap[addOn.id], let category = idToCategoryMap[addOn.id] {
                    // Dynamic add-on with known category from availableAddOns
                    dynamicPrefs[category] = matchedAddOn
                }
            }

            if !roomPrefs.isEmpty {
                selection.preferencesByRoom[roomNumber] = roomPrefs
            }
            if !dynamicPrefs.isEmpty {
                selection.dynamicPreferencesByRoom[roomNumber] = dynamicPrefs
            }
        }

        // Determine if "All Rooms" mode by checking if all rooms have identical preferences
        let hasAllRoomsMode = selection.areAllRoomsIdentical(numberOfRooms: numberOfRooms)
        selection.applyToAllRooms = hasAllRoomsMode

        if hasAllRoomsMode {
            selection.selectedRoomIndex = 0
            selection.lastSelectedRoomIndex = 1
        } else {
            selection.selectedRoomIndex = 1
            selection.lastSelectedRoomIndex = 1
        }

        return selection
    }

    /// Check if all rooms have identical preferences (both hardcoded and dynamic)
    private func areAllRoomsIdentical(numberOfRooms: Int) -> Bool {
        guard numberOfRooms > 1 else { return false }

        let room1Prefs = preferencesByRoom[1] ?? []
        let room1Dynamic = dynamicPreferencesByRoom[1] ?? [:]

        for room in 2...numberOfRooms {
            let roomPrefs = preferencesByRoom[room] ?? []
            let roomDynamic = dynamicPreferencesByRoom[room] ?? [:]

            if room1Prefs != roomPrefs || room1Dynamic != roomDynamic {
                return false
            }
        }

        return true
    }

    /// Set housekeeping selection for a room (or all rooms if in all-rooms mode)
    public mutating func setHousekeeping(_ accept: Bool, for roomNumber: Int, numberOfRooms: Int = 1) {
        if applyToAllRooms {
            // Set for ALL actual rooms
            for room in 1...numberOfRooms {
                housekeepingAcceptsByRoom[room] = accept
            }
        } else {
            housekeepingAcceptsByRoom[roomNumber] = accept
        }
    }

    /// Get housekeeping selection for a room
    public func getHousekeeping(for roomNumber: Int) -> Bool? {
        return housekeepingAcceptsByRoom[roomNumber]
    }
}
