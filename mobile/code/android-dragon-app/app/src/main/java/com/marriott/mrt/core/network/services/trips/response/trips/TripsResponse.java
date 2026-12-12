package com.marriott.mrt.core.network.services.trips.response.trips;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class TripsResponse extends NetworkResponse implements Parcelable {

    // This id represents the trip id
    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmounts = new ArrayList<>();

    @SerializedName("items")
    private List<Item> items = new ArrayList<>();

    public TripsResponse() {

    }

    protected TripsResponse(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(rateAmounts, RateAmount.class.getClassLoader());
        in.readList(items, Item.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return super.describeContents();
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(rateAmounts);
        dest.writeList(items);
    }

    public static final Creator<TripsResponse> CREATOR = new Creator<TripsResponse>() {
        @Override
        public TripsResponse createFromParcel(Parcel in) {
            return new TripsResponse(in);
        }

        @Override
        public TripsResponse[] newArray(int size) {
            return new TripsResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<RateAmount> getRateAmounts() {
        return rateAmounts;
    }

    public List<Item> getItems() {
        return items;
    }


    public String getMarshaCode() {
        if (items != null) {
            for (Item item : items) {
                if (item.getLinks() != null) {
                    for (InternalLink propertyLink : item.getLinks()) {
                        if (StringUtils.equalsIgnoreCase(
                                propertyLink.getRel(), "properties")) {
                            return propertyLink.getMarshaCode();
                        }
                    }
                }
            }
        }
        return StringConstants.EMPTY_STRING;
    }

    public String getProductId() {
        if (items != null) {
            for (Item item : items) {
                if (item.getLinks() != null) {
                    for (InternalLink propertyLink : item.getLinks()) {
                        if (StringUtils.equalsIgnoreCase(
                                propertyLink.getRel(), "products")) {
                            return propertyLink.getProductId();
                        }
                    }
                }
            }
        }
        return StringConstants.EMPTY_STRING;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getEncodedConfirmationId() {
        if (items == null || items.isEmpty()) {
            return StringConstants.EMPTY_STRING;
        }

        Item item = items.get(0);
        return item.getId().substring(item.getId().indexOf('.'));
    }
}
