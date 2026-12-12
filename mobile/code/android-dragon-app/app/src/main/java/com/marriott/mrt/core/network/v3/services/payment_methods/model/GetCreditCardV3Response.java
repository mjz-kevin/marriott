package com.marriott.mrt.core.network.v3.services.payment_methods.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.CreditCardV3Object;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Card details from GET v3/payment-methods/{id} API
 */
public class GetCreditCardV3Response extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("type")
    private Type type;

    @SerializedName("description")
    private String description;

    @SerializedName("creditCards")
    private List<CreditCardV3Object> creditCards = new ArrayList<>();

    public GetCreditCardV3Response() {
        super();
    }

    protected GetCreditCardV3Response(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.description = in.readString();
        in.readList(creditCards, CreditCardV3Object.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(type, flags);
        dest.writeString(description);
        dest.writeList(creditCards);
    }

    public static final Creator<GetCreditCardV3Response> CREATOR = new Creator<GetCreditCardV3Response>() {
        @Override
        public GetCreditCardV3Response createFromParcel(Parcel in) {
            return new GetCreditCardV3Response(in);
        }

        @Override
        public GetCreditCardV3Response[] newArray(int size) {
            return new GetCreditCardV3Response[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public List<CreditCardV3Object> getCreditCards() {
        return creditCards;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GetCreditCardV3Response that = (GetCreditCardV3Response) o;
        return Objects.equals(id, that.id) && Objects.equals(href, that.href) && Objects.equals(type, that.type) && Objects.equals(description, that.description) && Objects.equals(creditCards, that.creditCards);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, href, type, description, creditCards);
    }
}
