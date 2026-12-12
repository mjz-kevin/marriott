package com.marriott.mrt.core.network.v3.services.consumer_payment_methods.save_profile.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.CoBrand;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.Expiration;
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.MemberInformation;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class PostConsumerPaymentMethodV3RequestBodyParams extends GsonObject {

    @SerializedName("memberInformation")
    private MemberInformation memberInformation;

    @SerializedName("paymentMethodType")
    private Type paymentMethodType;

    @SerializedName("preferred")
    private Boolean preferred;

    @SerializedName("paymentIssuerType")
    private Type paymentIssuerType;

    @SerializedName("cobrand")
    private CoBrand cobrand;

    @SerializedName("panLast4")
    private String panLast4;

    @SerializedName("expiration")
    private Expiration expiration;

    @SerializedName("ccNumber")
    private String ccNumber;

    @SerializedName("cvvCode")
    private String cvvCode;

    @SerializedName("nickname")
    private String nickname;

    @SerializedName("purpose")
    private Type purpose;

    @SerializedName("revisionToken")
    private String revisionToken;

    @SerializedName("billingAddress")
    private BillingAddress billingAddress;

    public PostConsumerPaymentMethodV3RequestBodyParams() {
    }

    public static class Builder {
        public PostConsumerPaymentMethodV3RequestBodyParams mPostPaymentMethodRequestBodyParams;

        public Builder() {
            super();
            mPostPaymentMethodRequestBodyParams = new PostConsumerPaymentMethodV3RequestBodyParams();
        }

        public Builder setPreferred(boolean preferred) {
            mPostPaymentMethodRequestBodyParams.preferred = preferred;
            return this;
        }

        public Builder setRevisionToken(String revisionToken) {
            mPostPaymentMethodRequestBodyParams.revisionToken = revisionToken;
            return this;
        }

        public Builder setNickname(String nickName) {
            mPostPaymentMethodRequestBodyParams.nickname = nickName;
            return this;
        }

        public Builder setExpiration(Expiration expiration) {
            mPostPaymentMethodRequestBodyParams.expiration = expiration;
            return this;
        }

        public Builder setPurpose(String cardCode) {
            mPostPaymentMethodRequestBodyParams.purpose = new Type(cardCode);
            return this;
        }

        public Builder setPaymentMethodType(String paymentMethodCode) {
            mPostPaymentMethodRequestBodyParams.paymentMethodType = new Type(paymentMethodCode);
            return this;
        }

        public Builder setPaymentIssuerType(String paymentIssuerType) {
            mPostPaymentMethodRequestBodyParams.paymentIssuerType = new Type(paymentIssuerType);
            return this;
        }

        public Builder setPanLast4(String panLast4) {
            mPostPaymentMethodRequestBodyParams.panLast4 = panLast4;
            return this;
        }

        public Builder setCcNumber(String ccNumber) {
            mPostPaymentMethodRequestBodyParams.ccNumber = ccNumber;
            return this;
        }

        public Builder setCvv(String cvv) {
            mPostPaymentMethodRequestBodyParams.cvvCode = cvv;
            return this;
        }

        public Builder setMemberInformation(MemberInformation memberInformation) {
            mPostPaymentMethodRequestBodyParams.memberInformation = memberInformation;
            return this;
        }

        public Builder setBillingAddress(BillingAddress billingAddress) {
            mPostPaymentMethodRequestBodyParams.billingAddress = billingAddress;
            return this;
        }

        public PostConsumerPaymentMethodV3RequestBodyParams build() {
            return mPostPaymentMethodRequestBodyParams;
        }
    }

    @Override
    public String toString() {
        return "PostConsumerPaymentMethodV3RequestBodyParams{" +
                "memberInformation=" + memberInformation +
                ", paymentMethodType=" + paymentMethodType +
                ", preferred=" + preferred +
                ", paymentIssuerType=" + paymentIssuerType +
                ", cobrand=" + cobrand +
                ", panLast4='" + panLast4 + '\'' +
                ", expiration=" + expiration +
                ", ccNumber='" + ccNumber + '\'' +
                ", nickname='" + nickname + '\'' +
                ", purpose=" + purpose +
                ", revisionToken='" + revisionToken + '\'' +
                ", billingAddress=" + billingAddress +
                '}';
    }
}
