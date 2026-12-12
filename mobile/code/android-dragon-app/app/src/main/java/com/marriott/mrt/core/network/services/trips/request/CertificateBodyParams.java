package com.marriott.mrt.core.network.services.trips.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.List;
import java.util.Objects;

public class CertificateBodyParams extends GsonObject {
    @SerializedName("cartItem")
    private Integer cartItem;

    @SerializedName("certificateIds")
    private List<Integer> certificateIds;

    public CertificateBodyParams() {
    }

    public CertificateBodyParams(Integer cartItem, List<Integer> certificateIds) {
        this.cartItem = cartItem;
        this.certificateIds = certificateIds;
    }

    public Integer getCartItem() {
        return cartItem;
    }

    public void setCartItem(Integer cartItem) {
        this.cartItem = cartItem;
    }

    public List<Integer> getCertificateIds() {
        return certificateIds;
    }

    public void setCertificateIds(List<Integer> certificateIds) {
        this.certificateIds = certificateIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CertificateBodyParams that = (CertificateBodyParams) o;
        return Objects.equals(cartItem, that.cartItem) && Objects.equals(certificateIds, that.certificateIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cartItem, certificateIds);
    }
}
