//
//  OnePageStickyRoomPresentation.swift
//  MarriottBooking
//

struct OnePageStickyRoomPresentation: Equatable {
    typealias Generation = UInt

    enum Phase: Equatable {
        case hidden
        case inserted
        case visible
        case disappearing
    }

    private(set) var phase: Phase = .hidden
    private(set) var displayedRoomType: String?

    private var generation: Generation = 0

    init() {}

    var isVisible: Bool {
        phase == .visible
    }

    var isInteractive: Bool {
        isVisible && displayedRoomType != nil
    }

    /// Inserts a new room without animation, or updates an existing presentation
    /// without passing through an empty state. A returned generation must be used
    /// to finish the initial reveal on the next main-thread update.
    @discardableResult
    mutating func prepareReveal(roomType: String) -> Generation? {
        switch phase {
        case .hidden:
            displayedRoomType = roomType
            phase = .inserted
            return advanceGeneration()

        case .inserted:
            guard displayedRoomType != roomType else {
                return nil
            }

            displayedRoomType = roomType
            return advanceGeneration()

        case .visible:
            displayedRoomType = roomType
            return nil

        case .disappearing:
            advanceGeneration()
            displayedRoomType = roomType
            phase = .visible
            return nil
        }
    }

    @discardableResult
    mutating func finishReveal(generation expectedGeneration: Generation) -> Bool {
        guard generation == expectedGeneration,
              phase == .inserted,
              displayedRoomType != nil
        else {
            return false
        }

        phase = .visible
        return true
    }

    /// Starts fading the complete sticky surface. The room remains available until
    /// `finishHide(generation:)` accepts the returned generation.
    @discardableResult
    mutating func beginHide() -> Generation? {
        guard phase == .inserted || phase == .visible,
              displayedRoomType != nil
        else {
            return nil
        }

        let hideGeneration = advanceGeneration()
        phase = .disappearing
        return hideGeneration
    }

    @discardableResult
    mutating func finishHide(generation expectedGeneration: Generation) -> Bool {
        guard generation == expectedGeneration,
              phase == .disappearing
        else {
            return false
        }

        displayedRoomType = nil
        phase = .hidden
        return true
    }

    @discardableResult
    private mutating func advanceGeneration() -> Generation {
        generation &+= 1
        return generation
    }
}
