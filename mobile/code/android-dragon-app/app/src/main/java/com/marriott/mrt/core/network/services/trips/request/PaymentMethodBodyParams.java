package com.marriott.mrt.core.network.services.trips.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.Objects;

/**
 * Created by sbagu369 on 4/18/17.
 */
public class PaymentMethodBodyParams extends GsonObject {
    @SerializedName("id")
    private String id;

    @SerializedName("asPayment")
    private Boolean asPayment;

    public PaymentMethodBodyParams() {
    }

    public PaymentMethodBodyParams(String id, Boolean asPayment) {
        this.id = id;
        this.asPayment = asPayment;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Boolean getAsPayment() {
        return asPayment;
    }

    public void setAsPayment(Boolean asPayment) {
        this.asPayment = asPayment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentMethodBodyParams that = (PaymentMethodBodyParams) o;
        return Objects.equals(id, that.id) && Objects.equals(asPayment, that.asPayment);
    }
}
