//
//  CobrandService.swift
//  MarriottShop
//
//  Created by Ethan on 2025/10/13.
//

import Foundation
import UXL
import MBoxes
import CommonData
import JavaScriptCore
import AEPIdentity

struct CobrandService {
    struct Error: Swift.Error {
        let message: String?
    
        static let emptyPlacement = Error(message: "Empty Placement Response")
        static let emptyPrequal = Error(message: "Empty Prequal Response")
    }
    
    private let fetcher: FetcherAsync
    
    init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }
    
    @concurrent func fetchCobrand(
        placement: Mbox.Name,
        offerIdentifier: String,
        altCustomerId: String?,
        prequalFilter: String,
        mboxParameters: [Mbox.Parameter: String] = [:]
    ) async throws -> CobrandModel {
        let placementResult: ContentBaseModel<BlankModel> = try await Mbox.shared.fetchMBox(with: .init(name: placement))
        guard let contentMboxName = placementResult.lineupItems?.first?.sourceSubIdentifier,
              let sourceIdentifier = placementResult.lineupItems?.first?.sourceIdentifier else {
            throw Error.emptyPlacement
        }
        
        let prequalQuery = ShopUXLGraph.IOSChinaCobrandPrequalQuery(
            id: altCustomerId ?? "",
            input: ShopUXLGraph.PrequalInput(
                offerIdentifier: offerIdentifier,
                placementGroup: .some(sourceIdentifier)
            )
        )
        
        let prequal =  try? await fetcher.fetch(query: prequalQuery).data?.customer.coBrand.prequal
        let firmOfferOfCreditComplete = prequal?.firmOfferOfCreditComplete
        let jsContext = JSContext(virtualMachine: JSVirtualMachine())
        
        let modelOutput = prequal?.modelOutputs?.compactMap(\.self)
            .first { modelOutput in
                modelOutput.parameter?.localizedCaseInsensitiveContains(prequalFilter) ?? false
            }
        
        let rpcCode: String?
        let offerCode: String?
        if let parameterValue = modelOutput?.parameterValue,
           let result = jsContext?.evaluateScript("let obj = \(parameterValue);obj;").toDictionary(),
           let rpc = (result[AnyHashable("RPC")] as? String)?.trimmingCharacters(in: .whitespaces), !rpc.isEmpty,
           let offer = (result[AnyHashable("OFFER")] as? String)?.trimmingCharacters(in: .whitespaces), !offer.isEmpty {
            (rpcCode, offerCode) = (rpc, offer)
        } else {
            (rpcCode, offerCode) = (nil, nil)
        }
        
        let ecid: String? = await withCheckedContinuation { continuation in
            AEPIdentity.Identity.getExperienceCloudId { ecid, _ in
                continuation.resume(returning: ecid)
            }
        }
        let parameters = [Mbox.Parameter: String]().also {
            $0[.altcustID] = altCustomerId
            $0[.rpcCode] = rpcCode
            $0[.offerCode] = offerCode
            $0[.ecid] = ecid
        }
        
        let cobrand: CobrandModel = try await Mbox.shared.fetchMBox(
            with: Mbox.Request(
                name: Mbox.Name(stringLiteral: contentMboxName),
                parameters: parameters.merging(mboxParameters, uniquingKeysWith: { _, last in last })
            )
        )
        if let firmOfferOfCreditComplete, !firmOfferOfCreditComplete {
            Task.detached {
                let foc = ShopUXLGraph.IOSChinaCobrandFOCMutation(id: altCustomerId ?? "", offerId: offerIdentifier)
                _ = try? await fetcher.perform(mutation: foc)
            }
        }
        
        return cobrand
    }
    
    @concurrent func fetchGuestCobrand(placement: Mbox.Name) async throws -> CobrandModel {
        let cobrand: CobrandModel = try await Mbox.shared.fetchMBox(
            with: Mbox.Request(
                name: Mbox.Name(stringLiteral: placement.rawValue),
            )
        )
        return cobrand
    }
}

extension CobrandModel: @retroactive MboxComponent { }
