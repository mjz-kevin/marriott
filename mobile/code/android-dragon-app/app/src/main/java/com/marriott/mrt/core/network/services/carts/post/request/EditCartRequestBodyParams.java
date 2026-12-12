package com.marriott.mrt.core.network.services.carts.post.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardCertificate;

import java.util.ArrayList;
import java.util.List;

public class EditCartRequestBodyParams {

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("productId")
    private String productId;

    @SerializedName("addOns")
    private List<RoomPreference> addOns;

    @SerializedName("consumerId")
    private String consumerId;

    @SerializedName("lineItem")
    private Integer lineItem;

    @SerializedName("certificateOption")
    private String certificateOption;

    @SerializedName("fnaTopOff")
    private String fnaTopOffOption;

    @SerializedName("certificates")
    private List<FreeNightAwardCertificate> certificates;

    public EditCartRequestBodyParams() {
        super();
        addOns = new ArrayList<>();
    }

    public static class Builder {
        public EditCartRequestBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new EditCartRequestBodyParams();
        }

        public Builder setQuantity(Integer quantity) {
            bodyParams.quantity = quantity;
            return this;
        }

        public Builder setAddOns(List<RoomPreference> addOns) {
            bodyParams.addOns = addOns;
            return this;
        }

        public Builder setProductId(String productId) {
            bodyParams.productId = productId;
            return this;
        }

        public Builder setConsumerId(String consumerId) {
            bodyParams.consumerId = consumerId;
            return this;
        }

        public Builder setLineItem(int lineItem) {
            bodyParams.lineItem = lineItem;
            return this;
        }

        public Builder setCertificateOption(Boolean certificateOption) {
            bodyParams.certificateOption = certificateOption.toString();
            return this;
        }

        public Builder setFNATopOffOption(Boolean fnaTopOffOption) {
            bodyParams.fnaTopOffOption = fnaTopOffOption.toString();
            return this;
        }

        public Builder setCertificates(List<FreeNightAwardCertificate> certificates) {
            bodyParams.certificates = certificates;
            return this;
        }

        public EditCartRequestBodyParams build() {
            return bodyParams;
        }
    }

    public void setConsumerId(String consumerId) {
        this.consumerId = consumerId;
    }

    @Override
    public String toString() {
        return "EditCartRequestBodyParams{" +
                "quantity=" + quantity +
                ", productId='" + productId + '\'' +
                ", addOns=" + addOns +
                ", consumerId='" + consumerId + '\'' +
                ", lineItem=" + lineItem +
                ", certificateOption='" + certificateOption + '\'' +
                ", fnaTopOffOption='" + fnaTopOffOption + '\'' +
                ", certificates=" + certificates +
                '}';
    }
}
