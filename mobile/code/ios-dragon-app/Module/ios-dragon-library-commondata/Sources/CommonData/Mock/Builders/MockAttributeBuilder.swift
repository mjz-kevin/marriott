//
//  MockAttributeBuilder.swift
//  CommonData
//
//  Created by Paul Kim on 6/9/25.
//

import Foundation

extension MockProperty.Attribute {
    
    /// A builder for creating mock Attribute objects using method chaining.
    public struct Builder {
        
        // MARK: - Properties
        
        private var attribute: String?
        private var name: String?
        private var category: String?
        private var description: String?
        private var fee: AttributeFee?
        private var groupId: String?
        private var groupName: String?
        private var typeCode: String?
        private var typeDescription: String?
        
        // MARK: - Initialization
        
        public init() {}
        
        // MARK: - Basic Configuration
        
        public func attribute(_ attribute: String) -> Builder {
            var builder = self
            builder.attribute = attribute
            return builder
        }
        
        public func name(_ name: String) -> Builder {
            var builder = self
            builder.name = name
            return builder
        }
        
        public func category(_ category: String) -> Builder {
            var builder = self
            builder.category = category
            return builder
        }
        
        public func description(_ description: String) -> Builder {
            var builder = self
            builder.description = description
            return builder
        }
        
        // MARK: - Fee Configuration
        
        public func fee(
            amount: Double,
            currencyCode: String,
            value: String,
            valueDecimalPoint: Int,
            description: String
        ) -> Builder {
            var builder = self
            builder.fee = AttributeFee(
                fee: amount,
                currencyCode: currencyCode,
                value: value,
                valueDecimalPoint: valueDecimalPoint,
                description: description
            )
            return builder
        }
        
        public func noFee() -> Builder {
            var builder = self
            builder.fee = nil
            return builder
        }
        
        // MARK: - Group Configuration
        
        public func group(id: String, name: String?) -> Builder {
            var builder = self
            builder.groupId = id
            builder.groupName = name
            return builder
        }
        
        // MARK: - Type Configuration
        
        public func type(code: String, description: String?) -> Builder {
            var builder = self
            builder.typeCode = code
            builder.typeDescription = description
            return builder
        }
        
        // MARK: - Building
        
        public func build() throws -> CommonData.Attribute {
            // Ensure we have all required fields
            guard let attribute else { throw BuilderError.missingAttribute }
            
            return CommonData.Attribute(
                attribute: attribute,
                name: name,
                category: category,
                description: description,
                fee: fee,
                groupId: groupId,
                groupName: groupName,
                typeCode: typeCode,
                typeDescription: typeDescription
            )
        }
    }
}

// MARK: - Builder Error

extension MockProperty.Attribute.Builder {
    
    public enum BuilderError: Error {
        case missingAttribute
        case missingName
        case missingCategory
        case missingDescription
    }
}

// MARK: - Array Builder Support

extension MockProperty.Attribute {
    
    @resultBuilder
    public struct ArrayBuilder {
        public static func buildBlock(_ components: CommonData.Attribute...) -> [CommonData.Attribute] {
            components
        }
    }
}
