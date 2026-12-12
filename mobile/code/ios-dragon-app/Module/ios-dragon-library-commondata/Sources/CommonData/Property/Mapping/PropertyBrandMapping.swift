//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/6/25.
//

import Foundation

extension UXLCommonGraph.IOSChinaBrandsQuery.Data {
    func mapToBrands() -> [PropertyBrand] {
        let brands = brands?.edges
            .compactMap(\.self)
            .compactMap(\.node)
            .compactMap { brandData -> PropertyBrand? in
                guard let name = brandData.name else {
                    print("Brand data mapping missing required fields")
                    return nil
                }
                
                return PropertyBrand(id: brandData.id, name: name)
            }
        
        return brands ?? []
    }
}
