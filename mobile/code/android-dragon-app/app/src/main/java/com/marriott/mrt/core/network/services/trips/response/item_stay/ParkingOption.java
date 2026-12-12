package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by vjoy121 (Vimal Joy) on 5/3/2017.
 */

public class ParkingOption extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("location")
    private String location;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private String price;

    @SerializedName("selected")
    private boolean selected;

    protected ParkingOption(Parcel in) {
        code = in.readString();
        location = in.readString();
        description = in.readString();
        price = in.readString();
        selected = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(location);
        dest.writeString(description);
        dest.writeString(price);
        dest.writeByte((byte) (selected ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ParkingOption> CREATOR = new Creator<ParkingOption>() {
        @Override
        public ParkingOption createFromParcel(Parcel in) {
            return new ParkingOption(in);
        }

        @Override
        public ParkingOption[] newArray(int size) {
            return new ParkingOption[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getPrice() {
        return price;
    }

    public boolean isSelected() {
        return selected;
    }

}
