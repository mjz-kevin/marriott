package com.marriott.mrt.core.network.services.trips.response;

/**
 * Created by sbagu369 on 4/16/17.
 */

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;
import com.marriott.mrt.core.network.services.trips.response.trips.Item;

import java.util.ArrayList;
import java.util.List;

public class PostTripBookResponse extends NetworkResponse implements Parcelable {
    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("name")
    private String name;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmounts = new ArrayList<>();

    @SerializedName("items")
    private List<Item> items = new ArrayList<>();

    public PostTripBookResponse() {
    }

    private PostTripBookResponse(Parcel in) {
        super(in);

        id = in.readString();
        href = in.readString();
        name = in.readString();
        in.readList(rateAmounts, RateAmount.class.getClassLoader());
        in.readList(items, Item.class.getClassLoader());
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
        dest.writeString(name);
        dest.writeList(rateAmounts);
        dest.writeList(items);
    }

    public static final Creator<PostTripBookResponse> CREATOR = new Creator<PostTripBookResponse>() {
        @Override
        public PostTripBookResponse createFromParcel(Parcel in) {
            return new PostTripBookResponse(in);
        }

        @Override
        public PostTripBookResponse[] newArray(int size) {
            return new PostTripBookResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getName() {
        return name;
    }

    public List<RateAmount> getRateAmounts() {
        return rateAmounts;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setId(String id) {
        this.id = id;
    }
}

