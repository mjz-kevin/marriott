package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jgarduno on 1/18/18.
 */

public class RoomInformationItem extends GsonObject implements Parcelable {

    public static final String ROOM_INFORMATION_LOCK_VENDOR = "lockVendor";
    public static final String ROOM_INFORMATION_ROOM_NUMBER = "room";
    public static final String ROOM_INFORMATION_APLHA_NUMERIC_ROOM_NUMBER = "roomDescription";
    public static final String ROOM_INFORMATION_KEY_TIME_ISSUED = "keyIssuedTimestamp";
    public static final String ROOM_INFORMATION_ALT_ROOM_NUM = "altRoomLockNum";
    public static final String ROOM_INFORMATION_TOWER = "tower";
    public static final String ROOM_INFORMATION_FLOOR = "floor";
    public static final String ROOM_INFORMATION_BLE = "ble";
    public static final String ROOM_INFORMATION_NONE = "none";

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    public RoomInformationItem(String code) {
        this.code = code;
    }

    private RoomInformationItem(Parcel in) {
        code = in.readString();
        description = in.readString();
        lookup = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<RoomInformationItem> CREATOR = new Creator<RoomInformationItem>() {
        @Override
        public RoomInformationItem createFromParcel(Parcel in) {
            return new RoomInformationItem(in);
        }

        @Override
        public RoomInformationItem[] newArray(int size) {
            return new RoomInformationItem[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }
}