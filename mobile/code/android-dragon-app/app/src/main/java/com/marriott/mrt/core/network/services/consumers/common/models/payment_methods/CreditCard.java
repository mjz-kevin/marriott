package com.marriott.mrt.core.network.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/25/16.
 */
@Deprecated
public class CreditCard extends GsonObject implements Parcelable {

    private static final String TAG = CreditCard.class.getSimpleName();
    public static final String DATE_FORMAT_EXPIRY = "yyyy-MM";

    public static final String CODE_AMERICAN_EXPRESS = "A";
    public static final String CODE_CARTE_BLANCHE = "C";
    public static final String CODE_DINERS_CLUB = "D";
    public static final String CODE_ENROUTE = "E";
    public static final String CODE_JAPANESE_CREDIT_BUREAU = "J";
    public static final String CODE_MASTERCARD = "M";
    public static final String CODE_AIR_PLUS = "P";
    public static final String CODE_DISCOVER = "R";
    public static final String CODE_MARRIOTT_REWARDS_VISA = "MR";
    public static final String CODE_VISA = "V";
    // Noticed this credit card code coming from a Valhalla reservation in the AllReservationStay response
    public static final String CODE_CHINA_UNIONPAY = "UP";

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("number")
    private String number;

    @SerializedName("lastFourDigits")
    private String lastFourDigits;

    @SerializedName("expiryDate")
    private String expiryDate;

    @SerializedName("cvvCode")
    private String cvvCode;

    @SerializedName("preferred")
    private Boolean preferred;

    @SerializedName("type")
    private Type type;

    @SerializedName("purpose")
    private Type purpose;

    @SerializedName("alias")
    private String alias;

    @SerializedName("cardHolderName")
    private String cardHolderName;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected CreditCard(Parcel in) {
        this.id = in.readString();
        this.href = in.readString();
        this.number = in.readString();
        this.lastFourDigits = in.readString();
        this.expiryDate = in.readString();
        this.cvvCode = in.readString();
        this.preferred = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.purpose = in.readParcelable(Type.class.getClassLoader());
        this.alias = in.readString();
        this.cardHolderName = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(href);
        dest.writeString(number);
        dest.writeString(lastFourDigits);
        dest.writeString(expiryDate);
        dest.writeString(cvvCode);
        dest.writeValue(preferred);
        dest.writeParcelable(type, flags);
        dest.writeParcelable(purpose, flags);
        dest.writeString(alias);
        dest.writeString(cardHolderName);
        dest.writeList(links);
    }

    public static final Creator<CreditCard> CREATOR = new Creator<CreditCard>() {
        @Override
        public CreditCard createFromParcel(Parcel in) {
            return new CreditCard(in);
        }

        @Override
        public CreditCard[] newArray(int size) {
            return new CreditCard[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getNumber() {
        return number;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getCvvCode() {
        return cvvCode;
    }

    public Boolean getPreferred() {
        return preferred;
    }

    public Type getType() {
        return type;
    }

    public Type getPurpose() {
        return purpose;
    }

    public String getAlias() {
        return alias;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setLastFourDigits(String lastFourDigits) {
        this.lastFourDigits = lastFourDigits;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setCvvCode(String cvvCode) {
        this.cvvCode = cvvCode;
    }

    public void setPreferred(Boolean preferred) {
        this.preferred = preferred;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setPurpose(Type purpose) {
        this.purpose = purpose;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public void setLinks(List<InternalLink> links) {
        this.links = links;
    }

    public CreditCard(String id, String href, String number, String lastFourDigits,
                      String expiryDate, String cvvCode, Boolean preferred, Type type, Type purpose,
                      String alias, String cardHolderName, List<InternalLink> links) {
        this.id = id;
        this.href = href;
        this.number = number;
        this.lastFourDigits = lastFourDigits;
        this.expiryDate = expiryDate;
        this.cvvCode = cvvCode;
        this.preferred = preferred;
        this.type = type;
        this.purpose = purpose;
        this.alias = alias;
        this.cardHolderName = cardHolderName;
        this.links = links;
    }
}
