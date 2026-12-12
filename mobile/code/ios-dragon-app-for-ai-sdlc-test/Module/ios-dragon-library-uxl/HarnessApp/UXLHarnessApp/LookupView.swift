//
//  LookupView.swift
//  UXL
//
//  Created by James Kennedy on 12/13/24.
//

import SwiftUI
import CommonUI
import UXL

struct LookupView: View {
    
    var gqlService: ApolloGQLService
    
    @State var lookupType: UXLGraph.LookupType?
    
    @State var items: [UXLGraph.IOSChinaLookupsByTypeQuery.Data.LookupsByType.Lookup] = []
    
    @State var error: String?
    
    var body: some View {
        VStack {
            Picker("Lookup Type:", selection: $lookupType) {
                ForEach(UXLGraph.LookupType.allCases, id: \.rawValue) { type in
                    Text(type.rawValue).tag(type)
                }
            }
            .padding(.bottom)
            .background(Color.primary.opacity(0.1))
            
            if let error {
                Text("Could Not Fetch: \(error)")
            } else {
                List(items, id: \.self) { item in
                    Text("\(item.code) - \(item.label ?? "")")
                }
            }
            
            
            Spacer()
        }
        .safeAreaPadding()
        .onChange(of: lookupType) {
            guard let lookupType else { return  }
            error = nil
            Task {
                let query = UXLGraph.IOSChinaLookupsByTypeQuery(types: [.case(lookupType)])

                let result = try? await gqlService.fetch(query: query)
                
                let data = result?.data
                
                if let lookupsByTypes = data?.lookupsByTypes {
                    lookupsByTypes.forEach { lookupType in
                        if let lookups = lookupType?.lookups {
                            items = lookups.compactMap { $0 }
                        }
                    }
                }
                
                
            }
        
        }
    }
}




#Preview {
    @Previewable @State var gqlService: ApolloGQLService?
    
    NavigationStack {
        if let gqlService {
            LookupView(gqlService: gqlService)
        } else {
            ProgressView()
        }
    }
    .task {
        let config: ApolloGQLServiceConfiguration  = .tst1Environment
        let graphQLService = try! ApolloGQLService(configuration: config, credentialManager: CredentialManagerActor.noStorage)
        
        gqlService = graphQLService
    }
}
