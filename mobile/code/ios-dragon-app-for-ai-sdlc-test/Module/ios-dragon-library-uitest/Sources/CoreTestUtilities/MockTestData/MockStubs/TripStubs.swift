//
//  TripStubs.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/22/25.
//

import Foundation

public enum CommerceOrderStatus: String, CaseIterable {
    case active = "ACTIVE"
    case cancelled = "CANCELLED"
}

public enum ReservationStatus: String, CaseIterable {
    case reserved = "Reserved"
    case cancelled = "cancelled"

    var description: String {
        switch self {
        case .reserved: return "预订已完成"
        case .cancelled: return "预订已取消。"
        }
    }

    var lookupObject: [String: Any] {
        return [
            "__typename": "Lookup",
            "code": rawValue,
            "label": NSNull(),
            "description": description,
            "enumCode": NSNull(),
        ]
    }
}

public enum CommerceHotelBrand: String, CaseIterable {
    case marriottHotels = "MC"
    case marriottSeries = "SE"
    case jw = "JW"
    case autograph = "AK"

    var hotelId: String {
        switch self {
        case .marriottHotels: return "NYCMQ"
        case .marriottSeries: return "AQASE"
        case .jw: return "SHAJW"
        case .autograph: return "LASCO"
        }
    }
    var name: String {
        switch self {
        case .marriottHotels: return "纽约马奎斯万豪酒店"
        case .marriottSeries: return "SE Growth Test Hotel"
        case .jw: return "JW Marriott® Hotel Shanghai at Tomorrow Square"
        case .autograph:
            return "The Cosmopolitan of Las Vegas, Autograph Collection"
        }
    }

    var brandName: String {
        switch self {
        case .marriottHotels: return "万豪酒店"
        case .marriottSeries: return "Series by Marriott"
        case .jw: return "JW万豪酒店"
        case .autograph: return "傲途格精选酒店"
        }
    }

    var description: Any {
        switch self {
        case .marriottHotels:
            return
                "万豪酒店周到考量每处细节，让您在世界各地享受宾至如归的住宿体验，同时满足您的各项需求，让您自在探索。无论您想与朋友细细品味珍馐美食，增加知识与阅历，还是单纯放松休闲，我们酒店都是您的理想选择，随时准备为您服务。"
        case .marriottSeries: return NSNull()
        case .jw:
            return
                "秉承着对工作充满热忱的员工才能缔造真正奢华即“JW非凡款待”这个品牌哲学理念，JW万豪酒店为宾客提供细意雕琢且恰到好处的住宿服务。"
        case .autograph:
            return
                "您不只是一个人， 而我们也不仅仅是酒店。 我们是科罗拉多州只有 15 间客房的精品垂钓小屋， 也是拉斯维加斯大道上拥有 3,000 间客房的豪华摩天大楼。 我们谢绝毫无新意的简单模仿， 立志打造独树一帜的别致体验。 我们同属傲途格旗下， 但每家酒店又各有千秋。"
        }
    }

    var brandObject: [String: Any] {
        return [
            "__typename": "Brand",
            "id": rawValue,
            "code": NSNull(),
            "name": name,
            "description": description,
        ]
    }
    
    var gmtOffset: String {
        switch self {
            case .marriottHotels:
                return "-8:00"
            case .marriottSeries:
                return "-6:00"
            case .jw:
                return "+7:00"
            case .autograph:
                return "-8:00"
        }
    }
}

public struct CommerceOrderScenario {
    private static func formattedDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    private let orderEdges: [[String: Any]]

    public init(
        orderEdges: [[String: Any]]
    ) {
        self.orderEdges = orderEdges
    }

    private static func buildOrder(
        id: String = "80104049",
        status: CommerceOrderStatus = .active,
        reservationStatus: ReservationStatus = .reserved,
        dates: TripTestDates = .current,
        numberOfNights: Int = 1,
        isCancellable: Bool = true,
        isModifiable: Bool = true,
        hotel: CommerceHotelBrand = .marriottSeries,
        gmtOffset: String = "-8:00"
    ) -> [String: Any] {
        return [
            "__typename": "CommerceOrderEdge",
            "node": [
                "__typename": "CommerceOrder",
                "id": id,
                "items": [
                    [
                        "__typename": "CommerceOrderItem",
                        "basicInformation": [
                            "__typename":
                                "CommerceOrderItemBasicInformation",
                            "cancellationNumber": status == .cancelled
                                ? "59952075" : NSNull(),
                            "confirmationNumber": id,
                            "id": "ODAxMDQwNDlfaXRlbQ==.basic-information",
                            "status": reservationStatus.lookupObject,
                            "startDate":
                                CommerceOrderScenario.formattedDate(
                                    dates.startDate()
                                ),
                            "endDate": CommerceOrderScenario.formattedDate(
                                dates.endDate(
                                    duration: TimeInterval(
                                        86400 * numberOfNights
                                    )
                                )
                            ),
                            "lengthOfStay": numberOfNights,
                            "numberOfNights": numberOfNights,
                            "isRedemption": false,
                            "isCancellable": isCancellable,
                            "isModifiable": isModifiable,
                        ],
                        "id": "ODAxMDQwNDlfaXRlbQ==",
                        "quantity": 1,
                        "productType": [
                            "__typename":
                                "CommerceOrderItemProductTypeHotelRoom",
                            "sleepingRoomSegment": [
                                "__typename":
                                    "CommerceOrderItemProductHotelSleepingRoomSegment",
                                "product": [
                                    "__typename":
                                        "CommerceOrderProductHotelRoom",
                                    "id":
                                        "U0VBV0Z8RDAwMDAwMDAwMnxHRU5SfDIwMjUtMDktMjF8MjAyNS0wOS0yM3xiMmFkMjYzNC1lZWJmLTQ1YjEtODU5Ny1kMWE1NjY1M2FlMmM",
                                    "basicInformation": nil,
                                ],
                            ],
                        ],
                        "property": [
                            "__typename": "Hotel",
                            "id": hotel.hotelId,
                            "media": [
                                "__typename": "HotelMediaContent",
                                "primaryImage": [
                                    "__typename": "ProductImageConnection",
                                    "edges": [
                                        [
                                            "__typename":
                                                "ProductImageConnectionEdge",
                                            "node": [
                                                "__typename":
                                                    "ProductImage",
                                                "id": nil,
                                                "isPrimary": true,
                                                "imageSrc":
                                                    "/content/dam/marriott-digital/se/us-canada/hws/a/aqase/en_us/photo/unlimited/assets/se-aqase-getty2207426322-edit-21502.jpg",
                                                "imageUrls": [
                                                    "__typename":
                                                        "ImageRendition",
                                                    "panoramicHorizontal":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Pano-Hor",
                                                    "panoramicVertical":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Pano-Ver",
                                                    "wideHorizontal":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Wide-Hor",
                                                    "wideVertical":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Wide-Ver",
                                                    "featureHorizontal":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Feature-Hor",
                                                    "featureVertical":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Feature-Ver",
                                                    "classicHorizontal":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Classic-Hor",
                                                    "classicVertical":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Classic-Ver",
                                                    "standardHorizontal":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Standard-Hor",
                                                    "standardVertical":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Standard-Ver",
                                                    "square":
                                                        "/is/image/marriotts7prod/se-getty2207426322-edit-21502:Square",
                                                    "deviceSmall": nil,
                                                    "flex": nil,
                                                ],
                                                "sortOrder": 3,
                                            ],
                                        ]
                                    ],
                                ],
                            ],
                            "basicInformation": [
                                "__typename": "HotelBasicInformation",
                                "name": hotel.name,
                                "displayName": nil,
                                "gmtOffset": hotel.gmtOffset,
                                "brand": hotel.brandObject,
                            ],
                        ],
                        "orderId": id,
                        "reserverCustomerId": nil,
                        "primaryTravelerCustomerId": nil
                    ]
                ],
                "status": status.rawValue,
            ],
        ]
    }

    public func buildOrdersByStatus() -> [String: Any] {
        var ordersData: [String: Any] = [:]
        ordersData["__typename"] = "CommerceOrderConnection"
        ordersData["pageInfo"] = [
            "__typename": "PageInfo",
            "hasNextPage": true,
            "hasPreviousPage": false,
            "previousOffset": nil,
            "currentOffset": 0,
            "nextOffset": 5,
        ]
        ordersData["total"] = orderEdges.count
        ordersData["edges"] = orderEdges
        return ordersData
    }
}

extension CommerceOrderScenario {
    
    public static func empty() -> CommerceOrderScenario {
        return CommerceOrderScenario(orderEdges: [])
    }
    
    public static func upcomingReservation(
        id: String,
        dates: TripTestDates = .current,
        nights: Int = 2,
        hotel: CommerceHotelBrand = .jw
    ) -> CommerceOrderScenario {
        let order = buildOrder(id: id, dates: dates, numberOfNights: nights, hotel: hotel)
        return CommerceOrderScenario(orderEdges: [order])
    }

    public static func pastReservation(
        dates: TripTestDates = .pastMonth,
        hotel: CommerceHotelBrand = .marriottSeries
    ) -> CommerceOrderScenario {
        let order = buildOrder(dates: dates, hotel: hotel)
        return CommerceOrderScenario(orderEdges: [order])
    }

    public static func cancelledReservation(
        dates: TripTestDates = .nextWeek,
        hotel: CommerceHotelBrand = .marriottHotels,
        status: CommerceOrderStatus = .cancelled
    ) -> CommerceOrderScenario {
        let order = buildOrder(status: status, dates: dates, hotel: hotel)
        return CommerceOrderScenario(orderEdges: [order])
    }

    public static func multipleUpcomingReservation() -> CommerceOrderScenario {
        let orders = [
            // Day of
            buildOrder(
                id: "80131135",
                dates: .tomorrow,
                numberOfNights: 2,
                hotel: .jw
            ),
            // Checkout eligible
            buildOrder(
                id: "80130087",
                dates: .yesterday,
                numberOfNights: 1,
                hotel: .marriottHotels                
            ),
            // In Stay
            buildOrder(
                id: "80131968",
                dates: .yesterday,
                numberOfNights: 5,
                hotel: .marriottSeries
            ),
            // Future
            buildOrder(
                id: "80047925",
                dates: .nextWeek,
                numberOfNights: 3,
                hotel: .autograph
            ),
        ]

        return CommerceOrderScenario(orderEdges: orders)
    }
}
