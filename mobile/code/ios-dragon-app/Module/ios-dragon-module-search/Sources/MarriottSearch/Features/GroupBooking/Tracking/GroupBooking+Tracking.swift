//
//  GroupBooking+Tracking.swift
//  MarriottSearch
//

import Common
import Foundation

extension GroupBooking {
    enum Tracking {
        static let pageName = "Group_Event_Landing"

        static let headerExposure = "group_event_header_exposure"
        static let carouselSwipe = "group_event_carousel_swipe"
        static let descriptionExpand = "group_event_description_expand"
        static let customLinkClick = "group_event_custom_link_click"
        static let goBackClick = "group_event_go_back_click"

        enum Attribute {
            static let eventId = "event_id"
            static let reslinkType = "reslink_type"
            static let propertyType = "property_type"
            static let imageCount = "image_count"
            static let fromIndex = "from_index"
            static let toIndex = "to_index"
            static let linkPosition = "link_position"
            static let buttonPosition = "button_position"
        }

        enum PropertyTypeValue {
            static let single = "single"
            static let multiple = "multiple"
        }

        enum ButtonPosition {
            static let hero = "hero"
            static let topBar = "top_bar"
        }

        static let allowedAttributeKeys: Set<String> = [
            Attribute.eventId,
            Attribute.reslinkType,
            Attribute.propertyType,
            Attribute.imageCount,
            Attribute.fromIndex,
            Attribute.toIndex,
            Attribute.linkPosition,
            Attribute.buttonPosition,
        ]

        static func eventId(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters
        ) -> String? {
            if let loaded = event?.id, !loaded.isEmpty {
                return loaded
            }
            return parameters.eventId.isEmpty ? nil : parameters.eventId
        }

        static func propertyType(from event: GroupsReslinkEvent?) -> String? {
            guard let event else { return nil }
            if event.properties.isEmpty {
                Log.os.warning("GroupBooking tracking: empty properties")
                return PropertyTypeValue.single
            }
            let distinctCount = Set(event.properties.map(\.propertyId)).count
            return distinctCount >= 2 ? PropertyTypeValue.multiple : PropertyTypeValue.single
        }

        static func commonAttributes(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters
        ) -> TrackingAttributes {
            var attributes: TrackingAttributes = [:]
            setIfPresent(&attributes, Attribute.eventId, eventId(event: event, parameters: parameters))
            setIfPresent(&attributes, Attribute.reslinkType, parameters.reslinkType.rawValue)
            return attributes
        }

        static func headerExposureAttributes(
            event: GroupsReslinkEvent,
            parameters: ReslinkParameters
        ) -> TrackingAttributes {
            var attributes = commonAttributes(event: event, parameters: parameters)
            setIfPresent(&attributes, Attribute.propertyType, propertyType(from: event))
            attributes[Attribute.imageCount] = event.imageURLs.count
            return attributes
        }

        static func carouselSwipeAttributes(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters,
            fromIndex: Int,
            toIndex: Int,
            imageCount: Int
        ) -> TrackingAttributes {
            var attributes = commonAttributes(event: event, parameters: parameters)
            attributes[Attribute.fromIndex] = fromIndex
            attributes[Attribute.toIndex] = toIndex
            attributes[Attribute.imageCount] = imageCount
            return attributes
        }

        static func descriptionExpandAttributes(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters
        ) -> TrackingAttributes {
            commonAttributes(event: event, parameters: parameters)
        }

        static func customLinkClickAttributes(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters,
            linkPosition: Int
        ) -> TrackingAttributes {
            var attributes = commonAttributes(event: event, parameters: parameters)
            attributes[Attribute.linkPosition] = linkPosition
            return attributes
        }

        static func goBackAttributes(
            event: GroupsReslinkEvent?,
            parameters: ReslinkParameters,
            buttonPosition: String
        ) -> TrackingAttributes {
            var attributes = commonAttributes(event: event, parameters: parameters)
            setIfPresent(&attributes, Attribute.propertyType, propertyType(from: event))
            setIfPresent(&attributes, Attribute.buttonPosition, buttonPosition)
            return attributes
        }

        static func carouselSwipeChange(
            previousIndex: Int?,
            currentIndex: Int?,
            imageCount: Int
        ) -> (fromIndex: Int, toIndex: Int)? {
            guard imageCount >= 2, let previousIndex, let currentIndex, previousIndex != currentIndex else {
                return nil
            }
            return (previousIndex + 1, currentIndex + 1)
        }

        static func shouldTrackDescriptionExpand(wasExpanded: Bool) -> Bool {
            !wasExpanded
        }

        private static func setIfPresent(
            _ attributes: inout TrackingAttributes,
            _ key: String,
            _ value: String?
        ) {
            guard let value, !value.isEmpty else { return }
            attributes[key] = value
        }
    }
}

struct GroupBookingHeaderTracker {
    let parameters: ReslinkParameters
    let event: GroupsReslinkEvent?
    let send: (String, TrackingAttributes) -> Void

    init(
        parameters: ReslinkParameters,
        event: GroupsReslinkEvent?,
        send: @escaping (String, TrackingAttributes) -> Void
    ) {
        self.parameters = parameters
        self.event = event
        self.send = send
    }

    init(parameters: ReslinkParameters, event: GroupsReslinkEvent?, tracker: Tracker) {
        self.init(
            parameters: parameters,
            event: event,
            send: { eventName, attributes in
                tracker.track(
                    event: eventName,
                    pageName: GroupBooking.Tracking.pageName,
                    channel: .qt,
                    attributes: attributes
                )
            }
        )
    }

    func trackHeaderExposure() {
        guard let event else { return }
        send(
            GroupBooking.Tracking.headerExposure,
            GroupBooking.Tracking.headerExposureAttributes(event: event, parameters: parameters)
        )
    }

    func trackCarouselSwipe(fromIndex: Int, toIndex: Int, imageCount: Int) {
        send(
            GroupBooking.Tracking.carouselSwipe,
            GroupBooking.Tracking.carouselSwipeAttributes(
                event: event,
                parameters: parameters,
                fromIndex: fromIndex,
                toIndex: toIndex,
                imageCount: imageCount
            )
        )
    }

    func trackDescriptionExpand() {
        send(
            GroupBooking.Tracking.descriptionExpand,
            GroupBooking.Tracking.descriptionExpandAttributes(event: event, parameters: parameters)
        )
    }

    func trackCustomLinkClick(linkPosition: Int) {
        send(
            GroupBooking.Tracking.customLinkClick,
            GroupBooking.Tracking.customLinkClickAttributes(
                event: event,
                parameters: parameters,
                linkPosition: linkPosition
            )
        )
    }

    func trackGoBack(buttonPosition: String) {
        send(
            GroupBooking.Tracking.goBackClick,
            GroupBooking.Tracking.goBackAttributes(
                event: event,
                parameters: parameters,
                buttonPosition: buttonPosition
            )
        )
    }
}
