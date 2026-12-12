package com.marriott.mrt.core.network.services.trips.response.trips;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.products.response.Products;
import com.marriott.mrt.core.network.services.trips.response.item_stay.Status;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vjoy121 (Vimal Joy) on 5/3/2017.
 */

public class ProductsBasicInformation extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("category")
    private Status category;

    @SerializedName("status")
    private Status status;

    @SerializedName("type")
    private Products type;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("endDate")
    private String endDate;

    @SerializedName("lengthOfStay")
    private String lengthOfStay;

    @SerializedName("freeCancellationUntil")
    private String freeCancellationUntil;

    @SerializedName("membersOnly")
    private boolean membersOnly;

    @SerializedName("isRedemption")
    private Boolean isRedemption;

    @SerializedName("oldRates")
    private boolean oldRates;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    public ProductsBasicInformation() {

    }

    protected ProductsBasicInformation(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        category = in.readParcelable(Status.class.getClassLoader());
        status = in.readParcelable(Status.class.getClassLoader());
        type = in.readParcelable(Products.class.getClassLoader());
        name = in.readString();
        description = in.readString();
        startDate = in.readString();
        endDate = in.readString();
        lengthOfStay = in.readString();
        freeCancellationUntil = in.readString();
        membersOnly = in.readByte() != 0;
        isRedemption = in.readByte() != 0;
        oldRates = in.readByte() != 0;
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(category, flags);
        dest.writeParcelable(status, flags);
        dest.writeParcelable(type, flags);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeString(lengthOfStay);
        dest.writeString(freeCancellationUntil);
        dest.writeByte((byte) (membersOnly ? 1 : 0));
        dest.writeByte((byte) (isRedemption == null ? 0 : isRedemption ? 1 : 0));
        dest.writeByte((byte) (oldRates ? 1 : 0));
        dest.writeList(links);
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    public static final Creator<ProductsBasicInformation> CREATOR = new Creator<ProductsBasicInformation>() {
        @Override
        public ProductsBasicInformation createFromParcel(Parcel in) {
            return new ProductsBasicInformation(in);
        }

        @Override
        public ProductsBasicInformation[] newArray(int size) {
            return new ProductsBasicInformation[size];
        }
    };

    public void setType(Products type) {
        this.type = type;
    }

    public void setRedemption(Boolean redemption) {
        isRedemption = redemption;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Status getCategory() {
        return category;
    }

    public Status getStatus() {
        return status;
    }

    public Products getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getLengthOfStay() {
        return lengthOfStay;
    }

    public String getFreeCancellationUntil() {
        return freeCancellationUntil;
    }

    public boolean isMembersOnly() {
        return membersOnly;
    }

    public Boolean getIsRedemption() {
        return isRedemption;
    }

    public Boolean isERSReservation() {
        return !oldRates;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
