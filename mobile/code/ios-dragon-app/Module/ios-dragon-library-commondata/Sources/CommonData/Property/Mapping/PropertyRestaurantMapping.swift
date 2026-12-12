//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/11/25.
//

import Foundation

extension UXLCommonGraph.IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants {
    func restaurants(propertyId: String) -> [Property.Restaurant] {
        return edges.compactMap(\.self?.node)
            .compactMap { itemData -> Property.Restaurant? in
                guard
                    let id = itemData.id,
                      let name = itemData.basicInformation?.name ?? itemData.name,
                      let productId = itemData.productId else {
                    print("Restaurant data missing required fields")
                    return nil
                }
                
                let description = itemData.basicInformation?.shortDescription ?? itemData.description ?? "temp description"
                let servesBreakfast = itemData.diningExperience?.mealsOffered?.isOpenForBreakfast ?? false
                let servesLunch = itemData.diningExperience?.mealsOffered?.isOpenForLunch ?? false
                let servesDinner = itemData.diningExperience?.mealsOffered?.isOpenForDinner ?? false
                let propertiesNode = itemData.properties?.edges?.first(where: { edge in
                    edge?.node?.property?.id == propertyId
                })??.node
                let onProperty = propertiesNode?.onProperty ?? false
                var distance: Double? = nil
                if let restaurantDistance = propertiesNode?.distance {
                    distance = Double(restaurantDistance)
                }
                
                let featured = itemData.basicInformation?.isFeatured ?? false
                let reservationRequired = itemData.operationalDetails?.requiresReservation ?? false
                
                var contactInformation: Property.Contact? = nil
                if let address = itemData.contactInfo?.address?.line1,
                   let city = itemData.contactInfo?.address?.city,
                   let postalCode = itemData.contactInfo?.address?.postalCode {
                    
                    let emails = itemData.contactInfo?.emails?.compactMap(\.self) ?? []
                    let phones = itemData.contactInfo?.contactNumbers?.compactMap { phone in
                        phone?.phoneNumber?.display ?? nil
                    } ?? []
                    
                    contactInformation = Property.Contact(
                        address: Property.Address(
                            country: Property.Lookup(
                                code: itemData.contactInfo?.address?.country?.code,
                                desc: itemData.contactInfo?.address?.country?.description
                            ),
                            stateProvince: Property.Lookup(code: nil, desc: itemData.contactInfo?.address?.stateProvince),
                            city: city,
                            line1: address,
                            postalCode: postalCode
                        ),
                        numbers: phones.map {
                            Property.Contact.Number(code: "", phoneNumber: $0, desc: nil)
                        }
                    )
                }

                var hours: Property.Restaurant.OperatingHours
                if let scheduleData = itemData.operationalDetails?.schedule {
                    hours = scheduleData.mapHours()
                } else {
                    hours = .init(sunday: [], monday: [], tuesday: [], wednesday: [], thursday: [], friday: [], saturday: [])
                }
                
                let mappedImages = itemData.media?.imageConnection?.edges?.compactMap(\.self?.node)
                    .compactMap { imageData -> Property.Restaurant.Image? in
                        guard let url = imageData?.imageUrls?.classicHorizontal else { return nil }
                        return Property.Restaurant.Image(
                            title: imageData?.title,
                            alternateDescription: imageData?.alternateDescription,
                            caption: imageData?.caption,
                            marketingCaption: imageData?.marketingCaption,
                            isPrimary: imageData?.isPrimary ?? false,
                            url: url
                        )
                    }
                
                let cuisineDescription: String? = itemData.diningExperience?.cuisines?.compactMap(\.self).joined(separator: ", ")
                
                return Property.Restaurant(
                    id: id,
                    name: name,
                    productId: productId,
                    desc: description,
                    sittingServedSummary: itemData.operationalDetails?.sittingServed,
                    distance: distance,
                    servesBreakfast: servesBreakfast,
                    servesLunch: servesLunch,
                    servesDinner: servesDinner,
                    attireDescription: itemData.basicInformation?.attire,
                    cuisineDescription: cuisineDescription,
                    onProperty: onProperty,
                    featured: featured,
                    reservationRequired: reservationRequired,
                    url: itemData.basicInformation?.url,
                    reservationUrl: itemData.basicInformation?.reservationURL,
                    operatingHours: hours,
                    contactInformation: contactInformation,
                    images: mappedImages ?? []
                )
            } ?? []
    }
}

extension UXLCommonGraph.IOSChinaPropertyRestaurantsQuery.Data.Property {
    func mapToPropertyRestaurants(propertyId: String) -> [PropertyRestaurant] {
        let mappedData = restaurants?.edges
            .compactMap(\.self)
            .compactMap(\.node)
            .compactMap(\.self)
            .compactMap { itemData -> PropertyRestaurant? in
                guard let id = itemData.id,
                      let name = itemData.basicInformation?.name ?? itemData.name,
                      let productId = itemData.productId else {
                    print("Restaurant data missing required fields")
                    return nil
                }
                
                let description = itemData.basicInformation?.shortDescription ?? itemData.description ?? "temp description"
                let servesBreakfast = itemData.diningExperience?.mealsOffered?.isOpenForBreakfast ?? false
                let servesLunch = itemData.diningExperience?.mealsOffered?.isOpenForLunch ?? false
                let servesDinner = itemData.diningExperience?.mealsOffered?.isOpenForDinner ?? false
                let propertiesNode = itemData.properties?.edges?.first(where: { edge in
                    edge?.node?.property?.id == propertyId
                })??.node
                let onProperty = propertiesNode?.onProperty ?? false
                var distance: Double? = nil
                if let restaurantDistance = propertiesNode?.distance {
                    distance = Double(restaurantDistance)
                }
                
                let featured = itemData.basicInformation?.isFeatured ?? false
                let reservationRequired = itemData.operationalDetails?.requiresReservation ?? false
                
                var contactInformation: AdditionalInformation.Contact? = nil
                if let address = itemData.contactInfo?.address?.line1,
                   let city = itemData.contactInfo?.address?.city,
                   let stateProvince = itemData.contactInfo?.address?.stateProvince,
                   let countryCode = itemData.contactInfo?.address?.country?.code,
                   let country = itemData.contactInfo?.address?.country?.description,
                   let postalCode = itemData.contactInfo?.address?.postalCode {
                    let emails = itemData.contactInfo?.emails?.compactMap(\.self) ?? []
                    let phones = itemData.contactInfo?.contactNumbers?.compactMap { phone in
                        phone?.phoneNumber?.display ?? nil
                    } ?? []
                    contactInformation = .init(address: address, city: city, stateProvince: stateProvince, countryCode: countryCode, country: country, postalCode: postalCode, emails: emails, phones: phones)
                }

                var hours: PropertyRestaurant.OperatingHours
                if let scheduleData = itemData.operationalDetails?.schedule {
                    hours = scheduleData.mapHours()
                } else {
                    hours = .init(sunday: [], monday: [], tuesday: [], wednesday: [], thursday: [], friday: [], saturday: [])
                }
                
                let mappedImages = itemData.media?.imageConnection?.edges?
                    .compactMap(\.self)
                    .compactMap(\.node)
                    .compactMap(\.self)
                    .compactMap { imageData -> PropertyRestaurant.RestaurantImage? in
                        guard let url = imageData?.imageUrls?.classicHorizontal else {
                            return nil
                        }
                        
                        return PropertyRestaurant.RestaurantImage(title: imageData?.title, alternateDescription: imageData?.alternateDescription, caption: imageData?.caption, marketingCaption: imageData?.marketingCaption, isPrimary: imageData?.isPrimary ?? false, url: url)
                    }
                
                let cuisineDescription: String? = itemData.diningExperience?.cuisines?.compactMap(\.self).joined(separator: ", ")
                
                
                return PropertyRestaurant(id: id, name: name, productId: productId, description: description, sittingServedSummary: itemData.operationalDetails?.sittingServed, distance: distance, servesBreakfast: servesBreakfast, servesLunch: servesLunch, servesDinner: servesDinner, attireDescription: itemData.basicInformation?.attire, cuisineDescription: cuisineDescription, onProperty: onProperty, featured: featured, reservationRequired: reservationRequired, url: itemData.basicInformation?.url, reservationUrl: itemData.basicInformation?.reservationURL, operatingHours: hours, contactInformation: contactInformation, images: mappedImages ?? [])
            }
        
        return mappedData ?? []
    }
}

extension UXLCommonGraph.IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule {
    func mapHours() -> Property.Restaurant.OperatingHours {
        let sundayHours = sunday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let mondayHours = monday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let tuesdayHours = tuesday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let wednesdayHours = wednesday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let thursdayHours = thursday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let fridayHours = friday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        let saturdayHours = saturday?.hours?.compactMap(\.self).compactMap(Property.Restaurant.OperatingHours.Segment.init(hours:))
        
        return Property.Restaurant.OperatingHours(
            sunday: sundayHours ?? [],
            monday: mondayHours ?? [],
            tuesday: tuesdayHours ?? [],
            wednesday: wednesdayHours ?? [],
            thursday: thursdayHours ?? [],
            friday: fridayHours ?? [],
            saturday: saturdayHours ?? []
        )
    }
    
    func mapHours() -> PropertyRestaurant.OperatingHours {
        let sundayHours = sunday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let mondayHours = monday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let tuesdayHours = tuesday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let wednesdayHours = wednesday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let thursdayHours = thursday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let fridayHours = friday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        let saturdayHours = saturday?.hours?.compactMap { hour -> PropertyRestaurant.OperatingHourSegment? in
            guard let open = hour?.open,
                  let close = hour?.close else {
                return nil
            }
            
            return .init(open: open, close: close)
        }
        
        return PropertyRestaurant.OperatingHours(sunday: sundayHours ?? [], monday: mondayHours ?? [], tuesday: tuesdayHours ?? [], wednesday: wednesdayHours ?? [], thursday: thursdayHours ?? [], friday: fridayHours ?? [], saturday: saturdayHours ?? [])
    }
}


extension Property.Restaurant.OperatingHours.Segment {
    init?(hours: UXLCommonGraph.IOSChinaDailyOperatingHoursFragment.Hour) {
        guard let open = hours.open, let close = hours.close else { return nil }
        self = .init(open: open, close: close)
    }
}
