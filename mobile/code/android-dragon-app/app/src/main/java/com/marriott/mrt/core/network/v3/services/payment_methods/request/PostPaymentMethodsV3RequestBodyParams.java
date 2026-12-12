package com.marriott.mrt.core.network.v3.services.payment_methods.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentProcessAttribute;
import com.marriott.mrt.core.network.v3.services.payment_methods.model.CreditCardV3Request;
import com.marriott.mrt.core.util.IntegerConstants;
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Request body params used for POST v3/payment-methods
 * <p>
 * Created by vjoy121 on 12/24/20.
 */
public class PostPaymentMethodsV3RequestBodyParams extends GsonObject {

    @SerializedName("type")
    private CodeType type;

    @SerializedName("creditCards")
    private ArrayList<CreditCardV3Request> creditCards;

    @SerializedName("billingAddress")
    private BillingAddress billingAddress;

    @SerializedName("paymentProcessingAttributes")
    private List<PaymentProcessAttribute> paymentProcessAttributes;

    public PostPaymentMethodsV3RequestBodyParams() {
        super();
    }

    public void setType(CodeType type) {
        this.type = type;
    }

    public void setCreditCards(ArrayList<CreditCardV3Request> creditCards) {
        this.creditCards = creditCards;
    }

    public void setBillingAddress(BillingAddress billingAddress) {
        this.billingAddress = billingAddress;
    }

    public void setPaymentProcessAttribute(PaymentProcessAttribute paymentProcessAttribute) {
        if (paymentProcessAttributes == null) {
            paymentProcessAttributes = new ArrayList<>();
        }
        paymentProcessAttributes.add(paymentProcessAttribute);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof PostPaymentMethodsV3RequestBodyParams)) {
            return false;
        }

        PostPaymentMethodsV3RequestBodyParams that = (PostPaymentMethodsV3RequestBodyParams) o;

        return new EqualsBuilder()
                .appendSuper(super.equals(o))
                .append(type, that.type)
                .append(creditCards, that.creditCards)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .appendSuper(super.hashCode())
                .append(type)
                .append(creditCards)
                .toHashCode();
    }
}
