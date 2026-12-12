package com.marriott.mrt.core.network.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/25/16.
 */
public class PaymentMethods extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("creditCards")
    private List<CreditCard> creditCards = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected PaymentMethods(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(creditCards, CreditCard.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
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
        dest.writeList(creditCards);
        dest.writeList(links);
    }

    public static final Creator<PaymentMethods> CREATOR = new Creator<PaymentMethods>() {
        @Override
        public PaymentMethods createFromParcel(Parcel in) {
            return new PaymentMethods(in);
        }

        @Override
        public PaymentMethods[] newArray(int size) {
            return new PaymentMethods[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<CreditCard> getCreditCards() {
        return creditCards;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
