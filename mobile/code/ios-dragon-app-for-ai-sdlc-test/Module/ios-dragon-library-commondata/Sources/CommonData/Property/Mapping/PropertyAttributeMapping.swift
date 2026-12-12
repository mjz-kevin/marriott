//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/6/25.
//

import Foundation

extension UXLCommonGraph.IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute {
    func mapToPropertyAttribute() -> CommonData.Property.Attribute? {
        guard let attribute else {
            print("Attribute data missing required field attribute")
            return nil
        }
        let typeCode = type?.code
        let typeDescription = type?.description
        
        var attributeFee: CommonData.Property.Attribute.Fee? = nil
        if let fee = fee.flatMap(Int.init(_:)),
           let currency = feeDetails?.amount?.currency,
           let amount = feeDetails?.amount?.amount,
           let decimalPoint = feeDetails?.amount?.decimalPoint,
           let description = feeDetails?.description {
            attributeFee = CommonData.Property.Attribute.Fee(
                fee: fee,
                amount: amount,
                currency: currency,
                decimalPoint: decimalPoint,
                description: description
            )
        }
        
        return CommonData.Property.Attribute(
            name: name,
            attribute: attribute,
            category: attributeCategory,
            desc: description,
            fee: attributeFee,
            groupId: groupId,
            groupName: groupName,
            typeCode: typeCode,
            typeDescription: typeDescription
        )
    }
}

extension UXLCommonGraph.IOSChinaPropertyAttributesQuery.Data {
    func mapToAttributes() -> [Attribute] {
        let attributes = property?.asHotel?.attributes?.compactMap {
            attributeData -> Attribute? in
            guard let attribute = attributeData?.attribute else {
                print("Attribute data missing required field attribute")
                return nil
            }
            let attributeCategory = attributeData?.attributeCategory
            let description = attributeData?.description
            let name = attributeData?.name
            let groupId = attributeData?.groupId
            let groupName = attributeData?.groupName
            let typeCode = attributeData?.type?.code
            let typeDescription = attributeData?.type?.description

            var attributeFee: AttributeFee? = nil
            if let fee = attributeData?.fee,
                let currency = attributeData?.feeDetails?.amount?.currency,
                let value = attributeData?.feeDetails?.amount?.amount,
                let valueDecimalPoint = attributeData?.feeDetails?.amount?.decimalPoint,
                let description = attributeData?.feeDetails?.description
            {
                attributeFee = AttributeFee(
                    fee: fee,
                    currencyCode: currency,
                    value: value,
                    valueDecimalPoint: valueDecimalPoint,
                    description: description
                )
            }

            return Attribute(
                attribute: attribute,
                name: name,
                category: attributeCategory,
                description: description,
                fee: attributeFee,
                groupId: groupId,
                groupName: groupName,
                typeCode: typeCode,
                typeDescription: typeDescription
            )
        }

        return attributes ?? []
    }
}
