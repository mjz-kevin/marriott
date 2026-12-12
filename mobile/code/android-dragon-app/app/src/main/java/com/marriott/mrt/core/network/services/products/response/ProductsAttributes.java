package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.common.models.RoomAttributes;

import java.util.ArrayList;
import java.util.List;

public class ProductsAttributes extends IncludeResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("roomAttributes")
    private List<RoomAttributes> roomAttributes = new ArrayList();

    private ProductsAttributes(Parcel in) {
        super(in);
        in.readList(roomAttributes, RoomAttributes.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(roomAttributes);
    }

    public static final Creator<ProductsAttributes> CREATOR = new Creator<ProductsAttributes>() {
        @Override
        public ProductsAttributes createFromParcel(Parcel in) {
            return new ProductsAttributes(in);
        }

        @Override
        public ProductsAttributes[] newArray(int size) {
            return new ProductsAttributes[size];
        }
    };

    public String getId() {
        return id;
    }

    public List<RoomAttributes> getRoomAttributes() {
        return roomAttributes;
    }
}
