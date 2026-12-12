// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension BookingUXLGraph {
  /// The type of non-credit card payment method intended for creation
  enum CommercePaymentMethodTypeEnum: String, EnumType {
    case cashDeposit = "CASH_DEPOSIT"
    case checkDeposit = "CHECK_DEPOSIT"
    case collectUponArrival = "COLLECT_UPON_ARRIVAL"
    case creditCardDeposit = "CREDIT_CARD_DEPOSIT"
    case creditCardType = "CREDIT_CARD_TYPE"
    case directBillGuarantee = "DIRECT_BILL_GUARANTEE"
    case groupMasterGuarantee = "GROUP_MASTER_GUARANTEE"
    case guaranteeToCompany = "GUARANTEE_TO_COMPANY"
    case guaranteeToProperty = "GUARANTEE_TO_PROPERTY"
    case hold = "HOLD"
    case moneyOrderDeposit = "MONEY_ORDER_DEPOSIT"
    case none = "NONE"
    case otherGuarantee = "OTHER_GUARANTEE"
    case others = "OTHERS"
    case overrideGuaranteeInformation = "OVERRIDE_GUARANTEE_INFORMATION"
    case preferencePlusGuarantee = "PREFERENCE_PLUS_GUARANTEE"
    case redemption = "REDEMPTION"
    case rewardsGuarantee = "REWARDS_GUARANTEE"
    case signCharges = "SIGN_CHARGES"
    case thirdPartyCcAuth = "THIRD_PARTY_CC_AUTH"
    case travelAgentGuarantee = "TRAVEL_AGENT_GUARANTEE"
    case voucherGuarantee = "VOUCHER_GUARANTEE"
    case wholesalerGuarantee = "WHOLESALER_GUARANTEE"
  }

}