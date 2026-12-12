package com.marriott.mrt.core.network.services.trips.request;

import com.marriott.mrt.core.network.GsonObject;

import java.util.HashMap;
import java.util.List;

/**
 * Creted by sbagu369.
 * <p>
 * This method uses a hash map instead of instance variables to create the request. This is done as
 * there are scenarios where we would need extra request parameters like guestId and
 * acceptTermsAndCondition, based on users action.
 */
public class PostTripsBookingRequestBodyParams extends GsonObject {
    private static final String GUESTS_ID = "guestsId";
    private static final String ACCEPTED_TERMS_AND_CONDITIONS = "acceptedTermsAndConditions";
    private static final String CART_ID = "cartId";
    private static final String AGENT = "agent";
    private static final String PRODUCT_ID = "productId";
    private static final String PAYMENT_METHODS = "paymentMethods";
    private static final String NOTIFICATIONS = "notifications";
    public static final String SEND_EMAIL_NOTIFICATION = "sendEmailNotification";
    public static final String DELIVERY_METHODS = "deliveryMethods";
    public static final String NOTIFICATION_EMAIL = "email";
    public static final String NOTIFICATION_TYPE = "type";
    public static final String NOTIFICATION_TYPE_ECONFO = "econfo";
    private static final String DEDUCT_POINTS = "deductPoints";
    private static final String CONFIRM = "confirm";
    public static final String IATA_CODE = "iata";
    public static final String PROPERTY_GMT_OFFSET = "gmtOffset";
    public static final String CERTIFICATES = "certificates";
    private HashMap<String, Object> bodyParams;

    public PostTripsBookingRequestBodyParams() {
        super();
        bodyParams = new HashMap<>();
    }

    public void setGuestsId(String guestsId) {
        bodyParams.put(GUESTS_ID, guestsId);
    }

    public void setConfirm(boolean confirm) {
        bodyParams.put(CONFIRM, confirm);
    }

    public void setAcceptedTermsAndConditions(boolean acceptedTermsAndConditions) {
        bodyParams.put(ACCEPTED_TERMS_AND_CONDITIONS, acceptedTermsAndConditions);
    }

    public HashMap<String, Object> getBodyParams() {
        return bodyParams;
    }

    public void setBodyParams(HashMap<String, Object> bodyParams) {
        this.bodyParams = bodyParams;
    }

    public void setCartId(String cartId) {
        bodyParams.put(CART_ID, cartId);
    }

    public void setPropertyGmtOffset(String propertyGmtOffset) {
        bodyParams.put(PROPERTY_GMT_OFFSET, propertyGmtOffset);
    }

    public void setProductId(String productId) {
        bodyParams.put(PRODUCT_ID, productId);
    }

    public void setPaymentMethods(List<PaymentMethodBodyParams> paymentMethods) {
        bodyParams.put(PAYMENT_METHODS, paymentMethods);
    }

    public void setNotifications(HashMap<String, Object> notifications) {
        bodyParams.put(NOTIFICATIONS, notifications);
    }

    public void setDeductPoints(boolean deductPoints) {
        bodyParams.put(DEDUCT_POINTS, deductPoints);
    }

    public void setAgent(AgentBodyParams agentBodyParams) {
        bodyParams.put(AGENT, agentBodyParams);
    }

    public void setCertificates(List<CertificateBodyParams> certificateBodyParams) {
        bodyParams.put(CERTIFICATES, certificateBodyParams);
    }

    public String getGuestsId() {
        return (String) bodyParams.get(GUESTS_ID);
    }
}
