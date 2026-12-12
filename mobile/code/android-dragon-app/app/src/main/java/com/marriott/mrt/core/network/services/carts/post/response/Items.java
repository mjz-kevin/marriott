package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.TypeIdHref;
import com.marriott.mrt.core.network.services.products.response.AddOns;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 2/3/17.
 */

public class Items extends GsonObject implements Parcelable {

    @SerializedName("lineItem")
    private Integer lineItem;

    @SerializedName("links")
    private List<TypeIdHref> linksList = new ArrayList<>();

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("addOns")
    private List<AddOns> addOnsList = new ArrayList<>();

    protected Items(Parcel in) {
        lineItem = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(linksList, TypeIdHref.class.getClassLoader());
        quantity = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(addOnsList, AddOns.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(lineItem);
        dest.writeList(linksList);
        dest.writeValue(quantity);
        dest.writeList(addOnsList);
    }

    public static final Creator<Items> CREATOR = new Creator<Items>() {
        @Override
        public Items createFromParcel(Parcel in) {
            return new Items(in);
        }

        @Override
        public Items[] newArray(int size) {
            return new Items[size];
        }
    };

    public Integer getLineItem() {
        return lineItem;
    }

    public List<TypeIdHref> getLinksList() {
        return linksList;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public List<AddOns> getAddOnsList() {
        return addOnsList;
    }
}
