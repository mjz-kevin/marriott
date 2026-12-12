package com.marriott.mrt.core.network.services.consumers.common.models.affiliates;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.KeyValue;
import com.marriott.mrt.core.network.common.models.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/28/16.
 */
public class Affiliate extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("affiliate")
    private Type affiliate;

    @SerializedName("type")
    private Type type;

    @SerializedName("name")
    private String name;

    @SerializedName("accountNumber")
    private String accountNumber;

    @SerializedName("creationDate")
    private String creationDate;

    @SerializedName("integrationPartner")
    private String integrationPartner;

    @SerializedName("accountInfo")
    private List<KeyValue> accountInfo = new ArrayList<>();

    @SerializedName("total")
    private int total;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Affiliate(Parcel in) {
        this.id = in.readString();
        this.href = in.readString();
        this.affiliate = in.readParcelable(Type.class.getClassLoader());
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.name = in.readString();
        this.accountNumber = in.readString();
        this.creationDate = in.readString();
        this.integrationPartner = in.readString();
        in.readList(accountInfo, KeyValue.class.getClassLoader());
        this.total = in.readInt();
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
        dest.writeParcelable(affiliate, flags);
        dest.writeParcelable(type, flags);
        dest.writeString(name);
        dest.writeString(accountNumber);
        dest.writeString(creationDate);
        dest.writeString(integrationPartner);
        dest.writeList(accountInfo);
        dest.writeInt(total);
        dest.writeList(links);
    }

    public static final Creator<Affiliate> CREATOR = new Creator<Affiliate>() {
        @Override
        public Affiliate createFromParcel(Parcel in) {
            return new Affiliate(in);
        }

        @Override
        public Affiliate[] newArray(int size) {
            return new Affiliate[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getAffiliate() {
        return affiliate;
    }

    public Type getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public String getIntegrationPartner() {
        return integrationPartner;
    }

    public List<KeyValue> getAccountInfo() {
        return accountInfo;
    }

    public int getTotal() {
        return total;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
