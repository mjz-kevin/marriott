package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

import androidx.annotation.NonNull;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class PaymentMethod extends GsonObject implements Parcelable {

    private static final String TAG = PaymentMethod.class.getSimpleName();

    public static final String V3_PAYMENT_METHOD_TYPE_CODE = "CCRD";

    @SerializedName("encodedPaymentMethodData")
    private String encodedPaymentMethodData;

    @SerializedName("paymentMethodId")
    private String paymentMethodId;

    @SerializedName("href")
    private String href;

    @SerializedName("paymentMethodType")
    private Type paymentMethodType;

    @SerializedName("preferred")
    private Boolean preferred;

    @SerializedName("paymentMethodIssuerType")
    private Type paymentMethodIssuerType;

    @SerializedName("cobrand")
    private CoBrand cobrand;

    @SerializedName("panLast4")
    private String panLast4;

    @SerializedName("expiration")
    private Expiration expiration;

    @SerializedName("nickname")
    private String nickname;

    @SerializedName("tokenizedPAN")
    private String tokenizedPAN;

    @SerializedName("purpose")
    private Type purpose;

    @SerializedName("updateSource")
    private String updateSource;

    @SerializedName("updateSubsource")
    private String updateSubsource;

    @SerializedName("updateTimestamp")
    private String updateTimestamp;

    @SerializedName("createTimestamp")
    private String createTimestamp;

    @SerializedName("freedomPayToken")
    private String freedomPayToken;

    @SerializedName("revisionToken")
    private String revisionToken;

    protected PaymentMethod(Parcel in) {
        this.encodedPaymentMethodData = in.readString();
        this.paymentMethodId = in.readString();
        this.href = in.readString();
        this.paymentMethodType = in.readParcelable(Type.class.getClassLoader());
        this.preferred = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.paymentMethodIssuerType = in.readParcelable(Type.class.getClassLoader());
        this.cobrand = in.readParcelable(CoBrand.class.getClassLoader());
        this.panLast4 = in.readString();
        this.expiration = in.readParcelable(Expiration.class.getClassLoader());
        this.nickname = in.readString();
        this.tokenizedPAN = in.readString();
        this.purpose = in.readParcelable(Type.class.getClassLoader());
        this.updateSource = in.readString();
        this.updateSubsource = in.readString();
        this.updateTimestamp = in.readString();
        this.createTimestamp = in.readString();
        this.freedomPayToken = in.readString();
        this.revisionToken = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(encodedPaymentMethodData);
        dest.writeString(paymentMethodId);
        dest.writeString(href);
        dest.writeParcelable(paymentMethodType, flags);
        dest.writeValue(preferred);
        dest.writeParcelable(paymentMethodIssuerType, flags);
        dest.writeParcelable(cobrand, flags);
        dest.writeString(panLast4);
        dest.writeParcelable(expiration, flags);
        dest.writeString(nickname);
        dest.writeString(tokenizedPAN);
        dest.writeParcelable(purpose, flags);
        dest.writeString(updateSource);
        dest.writeString(updateSubsource);
        dest.writeString(updateTimestamp);
        dest.writeString(createTimestamp);
        dest.writeString(freedomPayToken);
        dest.writeString(revisionToken);
    }

    public static final Creator<PaymentMethod> CREATOR = new Creator<PaymentMethod>() {
        @Override
        public PaymentMethod createFromParcel(Parcel in) {
            return new PaymentMethod(in);
        }

        @Override
        public PaymentMethod[] newArray(int size) {
            return new PaymentMethod[size];
        }
    };

    public String getPaymentMethodId() {
        return paymentMethodId;
    }

    public String getHref() {
        return href;
    }

    public Type getPaymentMethodType() {
        return paymentMethodType;
    }

    public Boolean getPreferred() {
        return preferred;
    }

    public Type getPaymentMethodIssuerType() {
        return paymentMethodIssuerType;
    }

    public CoBrand getCobrand() {
        return cobrand;
    }

    public String getPanLast4() {
        return panLast4;
    }

    public Expiration getExpiration() {
        return expiration;
    }

    public String getNickname() {
        return nickname;
    }

    public String getTokenizedPAN() {
        return tokenizedPAN;
    }

    public Type getPurpose() {
        return purpose;
    }

    public String getUpdateSource() {
        return updateSource;
    }

    public String getUpdateSubsource() {
        return updateSubsource;
    }

    public String getUpdateTimestamp() {
        return updateTimestamp;
    }

    public String getCreateTimestamp() {
        return createTimestamp;
    }

    public String getRevisionToken() {
        return revisionToken;
    }

    public void setPaymentMethodId(String paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public void setPaymentMethodType(Type paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public void setPreferred(Boolean preferred) {
        this.preferred = preferred;
    }

    public void setPaymentMethodIssuerType(Type paymentMethodIssuerType) {
        this.paymentMethodIssuerType = paymentMethodIssuerType;
    }

    public void setCobrand(CoBrand cobrand) {
        this.cobrand = cobrand;
    }

    public void setPanLast4(String panLast4) {
        this.panLast4 = panLast4;
    }

    public void setExpiration(Expiration expiration) {
        this.expiration = expiration;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setTokenizedPAN(String tokenizedPAN) {
        this.tokenizedPAN = tokenizedPAN;
    }

    public void setPurpose(Type purpose) {
        this.purpose = purpose;
    }

    public void setUpdateSource(String updateSource) {
        this.updateSource = updateSource;
    }

    public void setUpdateSubsource(String updateSubsource) {
        this.updateSubsource = updateSubsource;
    }

    public void setUpdateTimestamp(String updateTimestamp) {
        this.updateTimestamp = updateTimestamp;
    }

    public void setCreateTimestamp(String createTimestamp) {
        this.createTimestamp = createTimestamp;
    }

    public void setEncodedPaymentMethodData(String encodedPaymentMethodData) {
        this.encodedPaymentMethodData = encodedPaymentMethodData;
    }

    public String getFreedomPayToken() {
        return freedomPayToken;
    }

    public void setFreedomPayToken(String freedomPayToken) {
        this.freedomPayToken = freedomPayToken;
    }

    public void setRevisionToken(String revisionToken) {
        this.revisionToken = revisionToken;
    }

    public String getEncodedPaymentMethodData() {
        return encodedPaymentMethodData;
    }
}
