////
////  ReviewReservationViewModel.swift
////  MarriottBooking
////
////  Created by lyang008 on 2025/7/30.
////
//
//import CommonData
//import Observation
//import UXL
//import CommonUI
//
//enum CommerceCartLoadingState {
//    case success(CommerceCart)
//    case loading
//    case error
//    
//    var isSuccessful: Bool {
//        switch self {
//        case .success: return true
//        case .loading, .error: return false
//        }
//    }
//}
//
//@Observable
//@MainActor
//final class ReviewReservationViewModel: Sendable {
////    var commerceCartLoadingState: CommerceCartLoadingState = .loading
////    var submitState: ViewState = .success
////    @ObservationIgnored private var commerceCartService: CommerceCartService? = nil
////    @ObservationIgnored private var paymentMethodService: EAPIPaymentMethodService? = nil
////    var payment: PaymentMethod?
////    var guestProfile: GuestProfile = .default
////    var propertyAdditionalInformation: AdditionalInformation?
////    private var customerId: String? = nil
////    private var rate: Rate
//    
////    let consentViewModel = ConsentViewModel()
//    
////    init(rate: Rate, configuration: BookingModuleConfiguration?) {
////        
////        self.rate = rate
////        if let configuration {
////            commerceCartService = CommerceCartService(
////                uxl: configuration.uxlClient
////            )
////
////            paymentMethodService = EAPIPaymentMethodService(restAsync: configuration.uxlClient)
////
////            if case .signedIn(let guestData) = configuration.authEnvironment.guestDataState {
////                customerId = guestData.altCustomerId
////            }
////        }
////    }
//    
////    func createCommerceCart() async {
////        do {
////            let item: BookingUXLGraph.CommerceCreateCartItemGroupInput = .init(
////                productId: rate.id,
////                isFullPointsRequired: {
////                    if case .points = rate.payment { return true }
////                    return false
////                }()
////            )
////            
////            let commerceCart = try await commerceCartService?
////                .createCart(
////                    input: .init(
////                        customerId: GraphQLNullable(optional: customerId),
////                        itemGroups: [item]
////                    )
////                )
////            
////            if let commerceCart {
////                commerceCartLoadingState = .success(commerceCart)
////            } else {
////                commerceCartLoadingState = .error
////            }
////        } catch {
////            commerceCartLoadingState = .error
////        }
////    }
////    
////    func deleteCart() async {
////        do {
////            if case .success(let commerceCart) = commerceCartLoadingState {
////                try await commerceCartService?
////                    .deleteCart(for: commerceCart.id)
////            }
////        } catch {
////            // TODO: catch error
////            print(error)
////        }
////    }
////    
////    func checkAllStatus() -> Bool {
////        let isConsentValid = consentViewModel.checkTerms()
////        let hasGuestInfo = !guestProfile.isEmpty
////        let hasPaymentMethod = payment != nil
////        // TODO: add other checks
////        return isConsentValid && hasGuestInfo && hasPaymentMethod
////    }
////
////    func fetchDefaultPaymentMethod() async {
////        guard let customerId else { return }
////        do {
////            payment = try await paymentMethodService?.fetchPaymentMethods(
////                customerId: customerId
////            )
////            .preferred()?.toPaymentMethodInfo()
////        } catch {
////
////        }
////    }
////
////    func createOrder() async -> CommerceOrder? {
////        typealias CommerceCreateOrderLineItemInput = BookingUXLGraph.CommerceCreateOrderLineItemInput
////        guard let itemGroup = commerceCart?.itemGroups.first,
////              let payment = payment
////        else { return nil }
////        do {
////            guard let commerceCart else { return nil }
////            let cartLineItemGroups: [BookingUXLGraph.CommerceCreateOrderLineItemGroupInput] = [
////                .init(cartLineItemGroupId: .some(itemGroup.id), cartLineItems: itemGroup.items.map({ item in
////                    CommerceCreateOrderLineItemInput(cartLineItemId: item.id ?? "1",
////                                                     guestsIds: guestProfile.id.map { [$0] } ?? .null,
////                                                     isAcceptedTermsAndConditions: true,
////                                                     paymentMethods: [
////                                                        .init(id: payment.id, asPayment: false),
////                                                     ]
////                    )
////                }), isDeductPoints: false)
////              ]
////            let notifications: GraphQLNullable<BookingUXLGraph.CommerceOrderNotificationInput> = .some(.init(deliveryMethods: .some([
////                .init(deliveryMethod: .init(.email),
////                      locale: .some(.init(languageCode: "zh")),
////                      recipients: ["UPDQU.LOZXU@MARRIOTT.COM"])
////              ]), sendEmailNotifications: true))
////
////            let input: BookingUXLGraph.CommerceCreateOrderInput = .init(cartId: commerceCart.id,
////                                                                        paymentTrackingId: "xxx",
////                                                                        cartLineItemGroups: cartLineItemGroups,
////                                                                        notifications: notifications )
////            submitState = .loading
////            return try await commerceCartService?.createOrder(input: input)
////            submitState = .success
////        } catch {
////            return nil
////        }
////    }
//}
//
//extension ReviewReservationViewModel {
//    var commerceCart: CommerceCart? {
//        switch commerceCartLoadingState {
//        case .success(let commerceCart):
//            return commerceCart
//        case .loading, .error:
//            return nil
//        }
//    }
//}
//
//extension BookingUXLGraph.CommerceCreateCartInput: @unchecked Sendable { }
//extension BookingUXLGraph.CommerceCreateOrderInput: @unchecked Sendable { }
