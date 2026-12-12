//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/7/25.
//

import Foundation

extension UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery.Data.Property {
    func mapFacilitiesInformation() -> [FacilityService] {
        guard let facilitiesAndServices = ifIncludeFacilities?.facilitiesAndServices else { return [] }
        
        let mappedData = facilitiesAndServices.compactMap { data -> FacilityService? in
            guard let categoryType = data?.categoryType?.code,
                  let description = data?.description else {
                print("facility data missing required fields")
                return nil
            }
            
            let details = Array(data?.details ?? []).compactMap { detailData -> FacilityService.DetailItem? in
                guard let key = detailData?.key else {
                    print("detail data missing required fields")
                    return nil
                }
                
                let value = detailData?.value ?? ""
                let lookupId = detailData?.lookupId ?? ""
                
                return (key: key, value: value, lookupId: lookupId)
            }
            
            return FacilityService(categoryType: categoryType, description: description, details: details)
        }
        
        return mappedData
    }
    
    func mapFitnessInformation() -> [FitnessInformationItem] {
        guard let fitnessData = ifIncludeFitness?.fitness else { return [] }
            
        let mappedData = fitnessData.edges
            .compactMap(\.?.node)
            .compactMap { data -> FitnessInformationItem? in
                guard let id = data.id,
                      let name = data.name,
                      let categoryCode = data.category?.code,
                      let categoryDescription = data.category?.description else {
                    print("fitness data missing required fields")
                    return nil
                }
                
                var contactInformation: AdditionalInformation.Contact? = nil
                if let address = data.contactInformation?.address?.line1,
                   let city = data.contactInformation?.address?.city,
                   let stateProvince = data.contactInformation?.address?.stateProvince,
                   let countryCode = data.contactInformation?.address?.country?.code,
                   let country = data.contactInformation?.address?.country?.description,
                   let postalCode = data.contactInformation?.address?.postalCode {
                    let emails = data.contactInformation?.emails?.compactMap(\.self) ?? []
                    let phones = data.contactInformation?.phones?.compactMap(\.self) ?? []
                    contactInformation = .init(address: address, city: city, stateProvince: stateProvince, countryCode: countryCode, country: country, postalCode: postalCode, emails: emails, phones: phones)
                }
                
                var distanceInformation: AdditionalInformation.Distance? = nil
                if let description = data.distanceDetails?.description,
                   let direction = data.distanceDetails?.direction,
                   let unitCode = data.distanceDetails?.unit?.code,
                   let unitDescription = data.distanceDetails?.unit?.description,
                   let value = data.distanceDetails?.value {
                    distanceInformation = .init(description: description, direction: direction, unitCode: unitCode, unitDescription: unitDescription, value: value)
                }
                
                let operationHours = data.operationHours
                let details = data.fitnessDetails?.map { fitnessDetailData -> FitnessDetail in
                    return FitnessDetail(cardioEquipmentDescription: fitnessDetailData?.cardioEquip, classesDescription: fitnessDetailData?.classes, availableEquipmentDescription: fitnessDetailData?.equipment, freeWeightsDescription: fitnessDetailData?.freeWeights, guestPrivilegesDescription: fitnessDetailData?.guestPriv, operationHoursDescription: operationHours, otherServicesDescription: fitnessDetailData?.services, contactInformation: contactInformation, distanceInformation: distanceInformation)
                }
                
                return FitnessInformationItem(id: id, name: name, onProperty: data.onProperty ?? false, url: data.url, categoryCode: categoryCode, categoryDescription: categoryDescription, featured: data.featured ?? false, details: details ?? [], description: data.description)
            }
        
        return mappedData
    }
    
    func mapPolicyInformation() -> Policy? {
        guard let policyData = ifIncludePolicies?.policies,
              let checkInTime = policyData.checkInTime,
              let checkOutTime = policyData.checkOutTime else {
            print("Policy data missing required fields")
            return nil
        }
        
        let petPolicies = policyData.petsPolicyDetails?.map { petPolicy -> Policy.PetPolicy in
            (refundableFee: petPolicy?.refundableFee, nonRefundableFee: petPolicy?.nonRefundableFee, numberAllowed: petPolicy?.numberAllowed, additionalPetFee: petPolicy?.additionalPetFee, maxWeight: petPolicy?.maxWeight)
        }
        
        return Policy(checkInTime: checkInTime, checkOutTime: checkOutTime, petsAllowed: policyData.petsAllowed ?? true, petsPolicyDescription: policyData.petsPolicyDescription, petPolicies: petPolicies ?? [])
    }
    
    func mapTransportationInformation() -> [TransportationInformationItem] {
        guard let transportationData = ifIncludeTransportation?.transportation else { return [] }
        
        let mappedData = transportationData.compactMap { data -> TransportationInformationItem? in
            guard let data,
                  let id = data.id,
                  let typeCode = data.type?.code,
                  let typeDescription = data.type?.description else {
                print("Transportation data missing required fields")
                return nil
            }
            
            let name = data.name ?? ""
            
            var contactInformation: AdditionalInformation.Contact? = nil
            if let address = data.contactInformation?.address?.line1,
               let city = data.contactInformation?.address?.city,
               let stateProvince = data.contactInformation?.address?.stateProvince,
               let countryCode = data.contactInformation?.address?.country?.code,
               let country = data.contactInformation?.address?.country?.description,
               let postalCode = data.contactInformation?.address?.postalCode {
                let emails = data.contactInformation?.emails?.compactMap(\.self) ?? []
                let phones = data.contactInformation?.phones?.compactMap(\.self) ?? []
                contactInformation = .init(address: address, city: city, stateProvince: stateProvince, countryCode: countryCode, country: country, postalCode: postalCode, emails: emails, phones: phones)
            }
            
            return TransportationInformationItem(id: id, attribute: data.attribute, description: data.description, distance: data.distance, name: name, isPrimaryAirportForProperty: data.primaryAirport ?? false, typeCode: typeCode, typeDescription: typeDescription, url: data.url, vacationsByMarriottAirport: data.vacationsByMarriottAirport ?? false, contactInformation: contactInformation)
        }
        
        return mappedData
    }
    
    func mapAirportInformation() -> [AirportInformationItem] {
        guard let airportData = ifIncludeAirport?.airports else { return [] }
        
        let mappedData = airportData.compactMap { data -> AirportInformationItem? in
            guard let data,
                  let id = data.id
                else {
                print("Airport data missing required fields")
                return nil
            }
            
            let shuttlePhone = data.shuttlePhone
            let shuttleHours = data.shuttleOperationHours
            
            if (shuttlePhone != nil || shuttleHours != nil) {
                return AirportInformationItem(id: id, shuttlePhone: shuttlePhone, shuttleOperationHours: shuttleHours)
            }
            else {
                return nil
            }
        }
        
        return mappedData
    }
    
    func mapAttractionInformation() -> [AttractionInformationItem] {
        guard let attractionData = ifIncludeAttraction?.attractions else { return [] }
        
        let mappedData = attractionData.edges.compactMap { data -> AttractionInformationItem? in
            guard let data,
                  let id = data.node?.id,
                  let name = data.node?.name else {
                print("Attraction data missing required fields")
                return nil
            }
            
            let description = data.node?.category?.description
            let url = data.node?.url
            let phone = data.node?.contactInformation?.phones?.first ?? ""
                
            return AttractionInformationItem(id: id, name: name, category: description, url: url, phone: phone)
        }
        
        return mappedData
    }
    
    func mapSwimmingInformation() -> [SwimmingInformationItem] {
        guard let swimmingData = ifIncludeSwimming?.swimming else { return [] }
        
        let mappedData = swimmingData.edges
            .compactMap(\.?.node)
            .compactMap { data -> SwimmingInformationItem? in
                guard let id = data.id,
                      let name = data.name,
                      let categoryCode = data.category?.code,
                      let categoryDescription = data.category?.description else {
                    print("Swimming data missing required fields")
                    return nil
                }
                
                let details = data.details?.compactMap(\.self) ?? []
                
                var contactInformation: AdditionalInformation.Contact? = nil
                if let address = data.contactInformation?.address?.line1,
                   let city = data.contactInformation?.address?.city,
                   let stateProvince = data.contactInformation?.address?.stateProvince,
                   let countryCode = data.contactInformation?.address?.country?.code,
                   let country = data.contactInformation?.address?.country?.description,
                   let postalCode = data.contactInformation?.address?.postalCode {
                    let emails = data.contactInformation?.emails?.compactMap(\.self) ?? []
                    let phones = data.contactInformation?.phones?.compactMap(\.self) ?? []
                    contactInformation = .init(address: address, city: city, stateProvince: stateProvince, countryCode: countryCode, country: country, postalCode: postalCode, emails: emails, phones: phones)
                }
                
                var distanceInformation: AdditionalInformation.Distance? = nil
                if let description = data.distanceDetails?.description,
                   let direction = data.distanceDetails?.direction,
                   let unitCode = data.distanceDetails?.unit?.code,
                   let unitDescription = data.distanceDetails?.unit?.description,
                   let value = data.distanceDetails?.value {
                    distanceInformation = .init(description: description, direction: direction, unitCode: unitCode, unitDescription: unitDescription, value: value)
                }
                
                return SwimmingInformationItem(id: id, name: name, onProperty: data.onProperty ?? false, oeprationHoursDescription: data.operationHours, featured: data.featured ?? false, description: data.description, details: details, categoryCode: categoryCode, categoryDescription: categoryDescription, contactInformation: contactInformation, distanceInformation: distanceInformation)
            }
        
        return mappedData
    }
    
    func mapSpaInformation() -> [SpaInformationItem] {
        guard let spaData = ifIncludeSpa?.spa else { return [] }
        
        let mappedData = spaData.edges
            .compactMap(\.?.node)
            .compactMap { data -> SpaInformationItem? in
                guard let id = data.id,
                      let name = data.name else {
                    print("Spa data missing required fields")
                    return nil
                }
                
                var contactInformation: AdditionalInformation.Contact? = nil
                if let address = data.contactInformation?.address?.line1,
                   let city = data.contactInformation?.address?.city,
                   let stateProvince = data.contactInformation?.address?.stateProvince,
                   let countryCode = data.contactInformation?.address?.country?.code,
                   let country = data.contactInformation?.address?.country?.description,
                   let postalCode = data.contactInformation?.address?.postalCode {
                    let emails = data.contactInformation?.emails?.compactMap(\.self) ?? []
                    let phones = data.contactInformation?.phones?.compactMap(\.self) ?? []
                    contactInformation = .init(address: address, city: city, stateProvince: stateProvince, countryCode: countryCode, country: country, postalCode: postalCode, emails: emails, phones: phones)
                }
                
                var distanceInformation: AdditionalInformation.Distance? = nil
                if let description = data.distanceDetails?.description,
                   let direction = data.distanceDetails?.direction,
                   let unitCode = data.distanceDetails?.unit?.code,
                   let unitDescription = data.distanceDetails?.unit?.description,
                   let value = data.distanceDetails?.value {
                    distanceInformation = .init(description: description, direction: direction, unitCode: unitCode, unitDescription: unitDescription, value: value)
                }
                
                let spaServices = data.spaServices?.compactMap(\.self) ?? []
                
                return SpaInformationItem(id: id, appointmentRequired: data.appointmentRequired ?? false, bookNowUrl: data.bookNowURL, url: data.url, featured: data.featured ?? false, name: name, onProperty: data.onProperty ?? false, operationHoursDescription: data.operationHours, spaServices: spaServices, contactInformation: contactInformation, distanceInformation: distanceInformation)
            }
        
        return mappedData
    }
}

extension UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery.Data.Property.Messages {
    func mapMessagesInformation() -> [MessageInformationItem] {
        let mappedData = ifIncludeMessages?.edges
            .compactMap(\.?.node)
            .compactMap { data -> MessageInformationItem? in
                let categories = data.categoryTypes?.compactMap { category -> MessageInformationItem.Category? in
                    guard let code = category?.code,
                          let description = category?.description else {
                        print("Message category data missing required fields")
                        return nil
                    }
                    
                    return (code: code, description: description)
                }
                
                return MessageInformationItem(categoryTypes: categories ?? [], image: data.image, alternateImageText: data.alternateImageText, text: data.text, title: data.title, url: data.url)
            }
        
        return mappedData ?? []
    }
}
