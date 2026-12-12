//
//  UXLTargetService.swift
//  MBoxes
//
//  Created by Bain Kennedy on 2/25/25.
//

import Foundation
import UXL
import WebKit

class UXLTargetService: TargetService {
    let uxlService: ApolloGQLService
    
    
    init(uxlService: ApolloGQLService) {
        self.uxlService = uxlService
    }
    
    
    func fetchMBox(with name: String,
                   parameters: [String: String]? = nil,
                   locale: Locale = .current) async throws -> [MBoxDataType]? {

        let userAgent = await WKWebView().value(forKey: "userAgent")
        
        let localeIdentifier = locale.identifier

        
        
        let inputParameters: GraphQLNullable<[MBoxUXLGraph.DCADynamicContentMboxParametersInput]> = parameters?.compactMap { key, value in
                MBoxUXLGraph.DCADynamicContentMboxParametersInput(name: key, value: value)
        } ?? .null
        
        
        
        let mboxInput = MBoxUXLGraph.DCADynamicContentMboxInput(name: name, localeOfContent: localeIdentifier, parameters: inputParameters)
        let propertyToken = MBoxUXLGraph.DCADynamicContentTargetPropertyInput(token: "2db70669-5edc-6f3f-b24c-584e184f7531")
        
        
        
        /*** Constructor for Context Input...
         public init(
           channel: GraphQLEnum<DCADynamicContentTargetChannelInput>,
           mobilePlatform: GraphQLNullable<DCADynamicContentTargetMobilePlatformInput> = nil,
           userAgent: GraphQLNullable<String> = nil,
           address: GraphQLNullable<DCADynamicContentTargetAddressInput> = nil,
           browser: GraphQLNullable<DCADynamicContentTargetBrowserInput> = nil,
           application: GraphQLNullable<DCADynamicContentTargetApplicationInput> = nil,
           screen: GraphQLNullable<DCADynamicContentTargetScreenInput> = nil,
           window: GraphQLNullable<DCADynamicContentTargetWindowInput> = nil,
           timeOffsetInMinutes: GraphQLNullable<Double> = nil
         )
         */
        
        /***
         "context": {
           "channel": "mobile",
           "application": {
             "id": "com.marriott.kony.iphonetest",
             "name": "Marriott-TST",
             "version": "2000"
           },
           "userAgent": "Mozilla/5.0 (iPhone; CPU OS 18_2 like Mac OS X; en-US)",
           "screen": {
             "colorDepth": 32,
             "width": 1179,
             "height": 2556,
             "orientation": "portrait"
           },
           "mobilePlatform": {
             "deviceName": "arm64",
             "deviceType": "phone",
             "platformType": "ios"
           },
           "timeOffsetInMinutes": 1740521564
         },
         */
        
        let contextInput = MBoxUXLGraph.DCADynamicContentTargetContextInput(channel: .case(.mobile),
                                                                            mobilePlatform: .some(.init(platformType: .case(.ios),
                                                                                                        deviceType: .case(.phone))),
                                                                            userAgent: .some(userAgent as? String ?? ""),
                                                                            application: .some(.init(id: "com.marriott.kony.iphonetest",
                                                                                                     name: "Marriott-TST",
                                                                                                     version: .some("2000"))),
                                                                            screen: .null
        )
                                                                       
        
        
        
        let input: MBoxUXLGraph.DCADynamicContentInput = .init(mboxes: [mboxInput], property: propertyToken, context: contextInput)
        let query = MBoxUXLGraph.IOSChinaDynamicContentQuery(input: input)
        let result = try await uxlService.fetch(query: query)
        
        guard let data = result.data else {
            return nil
        }
       
        // What do we do with the data here?
        
        /// Current Query Returns:
//        public var bullet1: String? { __data["bullet1"] }
//        public var bullet2: String? { __data["bullet2"] }
//        public var bullet3: String? { __data["bullet3"] }
//        public var callToActionText1: String? { __data["callToActionText1"] }
//        public var callToActionText2: String? { __data["callToActionText2"] }
//        public var caption: String? { __data["caption"] }
//        public var captionUrl: String? { __data["captionUrl"] }
//        public var descriptionLong: String? { __data["descriptionLong"] }
//        public var descriptionMedium: String? { __data["descriptionMedium"] }
//        public var descriptionShort: String? { __data["descriptionShort"] }
//        public var destinationUrl1: String? { __data["destinationUrl1"] }
//        public var destinationUrl2: String? { __data["destinationUrl2"] }
//        public var eyebrowText: String? { __data["eyebrowText"] }
//        public var headerLong: String? { __data["headerLong"] }
//        public var headerMedium: String? { __data["headerMedium"] }
//        public var headerShort: String? { __data["headerShort"] }
//        public var image: Image? { __data["image"] }
//        public var imageAssetId: String? { __data["imageAssetId"] }
//        public var legalLong: String? { __data["legalLong"] }
//        public var legalShort: String? { __data["legalShort"] }
//        public var localeOfContent: String? { __data["localeOfContent"] }
//        public var logo: Logo? { __data["logo"] }
//        public var logoAssetId: String? { __data["logoAssetId"] }
//        public var mathLabel1: String? { __data["mathLabel1"] }
//        public var mathLabel2: String? { __data["mathLabel2"] }
//        public var mathLabel3: String? { __data["mathLabel3"] }
//        public var mathTitle: String? { __data["mathTitle"] }
//        public var mathType: String? { __data["mathType"] }
//        public var mathValue: String? { __data["mathValue"] }
//        public var mboxName: String? { __data["mboxName"] }
//        public var metadata: MBoxUXLGraph.JSON? { __data["metadata"] }
//        public var promotionalTag: String? { __data["promotionalTag"] }
//        public var responseTokens: MBoxUXLGraph.JSON? { __data["responseTokens"] }
        
        
       
        // let's pretend we have a data type:
        guard let mbox = data.dynamicContentByChannelAndMboxes?.mboxes.first else {
            print("No MBox Found")
            return nil
        }
        
        guard let mboxName = mbox.mboxName,
                let title = mbox.headerLong,
                let destinationUrl = mbox.destinationUrl1,
                let imageUrl = mbox.image?.imageSrc else {
            print("Sample Data Missing for mbox: \(mbox)")
            return nil
        }
        
        print("Found Data for MBox: \(mboxName)")
        
        return [.destinationType(url: URL(string: destinationUrl)!, title: title, imageURL: URL(string: imageUrl)!)]
    }
    
}
