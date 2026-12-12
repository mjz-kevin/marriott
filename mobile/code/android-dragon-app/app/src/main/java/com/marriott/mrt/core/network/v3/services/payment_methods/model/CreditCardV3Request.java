package com.marriott.mrt.core.network.v3.services.payment_methods.model;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.Expiration;
import com.marriott.mrt.core.util.IntegerConstants;
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Card details we need to use when we call POST v3/payment-methods
 * <p>
 * Created by vjoy121 on 12/24/20.
 */
public class CreditCardV3Request extends GsonObject {

    @SerializedName("number")
    private String number;

    @SerializedName("cvvCode")
    private String cvvCode;

    @SerializedName("expiration")
    private Expiration expiration;

    @SerializedName("type")
    private CodeType type;

    @SerializedName("creditCardDescription")
    private String creditCardDescription;

    @SerializedName("cardHolderName")
    private String cardHolderName;

    public CreditCardV3Request(String number, String cvvCode, Expiration expiration, String cardHolderName, CodeType type) {
        this.number = number;
        this.cvvCode = cvvCode;
        this.expiration = expiration;
        this.cardHolderName = cardHolderName;
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getCvvCode() {
        return cvvCode;
    }

    public void setCvvCode(String cvvCode) {
        this.cvvCode = cvvCode;
    }

    public Expiration getExpiration() {
        return expiration;
    }

    public void setExpiration(Expiration expiration) {
        this.expiration = expiration;
    }

    public String getCreditCardDescription() {
        return creditCardDescription;
    }

    public void setCreditCardDescription(String creditCardDescription) {
        this.creditCardDescription = creditCardDescription;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public CodeType getType() {
        return type;
    }

    public void setType(CodeType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof CreditCardV3Request)) {
            return false;
        }

        CreditCardV3Request that = (CreditCardV3Request) o;

        return new EqualsBuilder()
                .appendSuper(super.equals(o))
                .append(number, that.number)
                .append(cvvCode, that.cvvCode)
                .append(expiration, that.expiration)
                .append(type, that.type)
                .append(creditCardDescription, that.creditCardDescription)
                .append(cardHolderName, that.cardHolderName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .appendSuper(super.hashCode())
                .append(number)
                .append(cvvCode)
                .append(expiration)
                .append(type)
                .append(creditCardDescription)
                .append(cardHolderName)
                .toHashCode();
    }
}
