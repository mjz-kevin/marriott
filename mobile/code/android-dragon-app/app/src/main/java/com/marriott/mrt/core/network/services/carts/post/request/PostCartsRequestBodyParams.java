package com.marriott.mrt.core.network.services.carts.post.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardCertificate;

import java.util.ArrayList;
import java.util.List;

public class PostCartsRequestBodyParams extends GsonObject {

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("productId")
    private String productId;

    @SerializedName("confirmationNumber")
    private String confirmationNumber;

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

    public PostCartsRequestBodyParams() {
        super();
        addOns = new ArrayList<>();
    }

    public static class Builder {
        public PostCartsRequestBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new PostCartsRequestBodyParams();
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

        public Builder setConfirmationNumber(String confirmationNumber) {
            bodyParams.confirmationNumber = confirmationNumber;
            return this;
        }

        public Builder setConsumerId(String consumerId) {
            bodyParams.consumerId = consumerId;
            return this;
        }

        public PostCartsRequestBodyParams build() {
            return bodyParams;
        }

        public Builder setLineItem(Integer lineItem) {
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

        public PostCartsRequestBodyParams.Builder setCertificates(List<FreeNightAwardCertificate> certificates) {
            bodyParams.certificates = certificates;
            return this;
        }
    }

    public void setConsumerId(String consumerId) {
        this.consumerId = consumerId;
    }

    public String getProductId() {
        return productId;
    }

    public Boolean isCertificateOptionEnabled() {
        return Boolean.parseBoolean(certificateOption);
    }

    @Override
    public String toString() {
        return "PostCartsRequestBodyParams{" +
                "quantity=" + quantity +
                ", productId='" + productId + '\'' +
                ", confirmationNumber='" + confirmationNumber + '\'' +
                ", addOns=" + addOns +
                ", consumerId='" + consumerId + '\'' +
                ", lineItem=" + lineItem +
                ", certificateOption='" + certificateOption + '\'' +
                ", fnaTopOffOption='" + fnaTopOffOption + '\'' +
                ", certificates=" + certificates +
                '}';
    }
}
