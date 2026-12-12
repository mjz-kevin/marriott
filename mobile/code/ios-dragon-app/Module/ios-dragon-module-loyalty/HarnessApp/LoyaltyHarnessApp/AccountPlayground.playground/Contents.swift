import Foundation
import PlaygroundSupport
@testable import UXL

let current = PlaygroundPage.current
current.needsIndefiniteExecution = true




let config = ApolloGQLServiceConfiguration(url: "https://gatewaydsaptst1.marriott.com/v1/graph", globalCachePolicy: .fetchIgnoringCacheCompletely)


Task {
//    let graphQLService = try! ApolloGQLService(configuration: config)
    
    
//    print("GraphQL Service: \(graphQLService)")
    
    
    current.finishExecution()
}
