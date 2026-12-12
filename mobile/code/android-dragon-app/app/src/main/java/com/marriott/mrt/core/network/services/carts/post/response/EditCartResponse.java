package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 2/3/17.
 */

public class EditCartResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmountsList = new ArrayList<>();

    @SerializedName("items")
    private List<Items> itemsList = new ArrayList<>();

    public EditCartResponse() {
    }

    private EditCartResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        in.readList(rateAmountsList, RateAmount.class.getClassLoader());
        in.readList(itemsList, Items.class.getClassLoader());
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
        dest.writeList(rateAmountsList);
        dest.writeList(itemsList);
    }

    public static final Creator<EditCartResponse> CREATOR = new Creator<EditCartResponse>() {
        @Override
        public EditCartResponse createFromParcel(Parcel in) {
            return new EditCartResponse(in);
        }

        @Override
        public EditCartResponse[] newArray(int size) {
            return new EditCartResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<RateAmount> getRateAmountsList() {
        return rateAmountsList;
    }

    public List<Items> getItemsList() {
        return itemsList;
    }
}
