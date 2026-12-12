package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request.PostConsumerPaymentMethodV3RequestBodyParams;
import com.marriott.mrt.core.network.v3.services.payment_methods.request.PostPaymentMethodsV3RequestBodyParams;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Request body class used under {@link PostPaymentMethodsV3RequestBodyParams} and {@link
 * PostConsumerPaymentMethodV3RequestBodyParams}
 */
public class BillingAddress extends GsonObject {

    @SerializedName("postalCode")
    private String postalCode;

    public BillingAddress(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof BillingAddress)) {
            return false;
        }

        BillingAddress that = (BillingAddress) o;

        return new EqualsBuilder()
                .appendSuper(super.equals(o))
                .append(postalCode, that.postalCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .appendSuper(super.hashCode())
                .append(postalCode)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "BillingAddress{" +
                "postalCode='" + postalCode + '\'' +
                '}';
    }
}
