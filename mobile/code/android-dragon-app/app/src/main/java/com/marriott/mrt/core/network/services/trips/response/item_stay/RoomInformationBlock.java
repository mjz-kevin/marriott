package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jgarduno on 1/18/18.
 */

public class RoomInformationBlock extends GsonObject implements Parcelable {

    @SerializedName("key")
    private RoomInformationItem key;

    @SerializedName("value")
    private String value;

    public RoomInformationBlock(RoomInformationItem key, String value) {
        this.key = key;
        this.value = value;
    }

    protected RoomInformationBlock(Parcel in) {
        key = in.readParcelable(RoomInformationItem.class.getClassLoader());
        value = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(key, flags);
        dest.writeString(value);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<RoomInformationBlock> CREATOR = new Creator<RoomInformationBlock>() {
        @Override
        public RoomInformationBlock createFromParcel(Parcel in) {
            return new RoomInformationBlock(in);
        }

        @Override
        public RoomInformationBlock[] newArray(int size) {
            return new RoomInformationBlock[size];
        }
    };

    public RoomInformationItem getRoomInformationItem() {
        return key;
    }

    public String getRoomInformationCode() {
        return (key == null ? "" : key.getCode());
    }

    public String getValue() {
        return value;
    }
}