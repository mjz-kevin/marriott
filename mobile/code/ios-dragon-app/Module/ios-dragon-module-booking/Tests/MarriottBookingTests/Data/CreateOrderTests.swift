//
//  CreateOrderTests.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/8/14.
//
import Testing
@testable import MarriottBooking
import UXL

@Suite("Create order tests")
struct CreateOrderTests {
    @Test
    func createOrder() async throws {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        let credentialManager = UXLCredentialManager()
        let apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
        let result = try await apolloService.perform(mutation: BookingUXLGraph.DragonCreateOrderMutation(input:
                .init(cartId: "e6c4b27d-addc-4c4a-8b5d-c41f4f8bb6f4",
                      paymentTrackingId: "2025-08-19T15:06:31Z_LAXBW_20250819-00",
                      cartLineItemGroups: [
                        .init(cartLineItemGroupId: "1", cartLineItems: [
                            .init(cartLineItemId: "1", isAcceptedTermsAndConditions: true, paymentMethods: [
                                .init(id: "OWRmNmM1OTgtYTkyMC00YzRjLWFiODUtNWJmMjQ5N2JkMDkwLkNDUkR8Rjk0NDIyMTU4ODgwODAwMTBNMjYzMjY2MzAyNTU4MTM0MHwxMjI1fFZ8MDAxMA",
                                     asPayment: false)
                            ])
                        ], isDeductPoints: false)
                      ], notifications: .some(.init(deliveryMethods: .some([
                        .init(deliveryMethod: .init(.email),
                              locale: .some(.init(languageCode: "zh")),
                              recipients: ["UPDQU.LOZXU@MARRIOTT.COM"])
                      ]), sendEmailNotifications: true)))))
        print(result.debugDescription)
    }
}
