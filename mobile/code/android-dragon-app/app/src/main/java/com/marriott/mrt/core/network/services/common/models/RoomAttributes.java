package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

public class RoomAttributes extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("attributes")
    private List<Attributes> attributes = new ArrayList<>();

    protected RoomAttributes(Parcel in) {
        id = in.readString();
        href = in.readString();
        in.readList(attributes, RoomAttributes.class.getClassLoader());
    }

    public static final Creator<RoomAttributes> CREATOR = new Creator<RoomAttributes>() {
        @Override
        public RoomAttributes createFromParcel(Parcel in) {
            return new RoomAttributes(in);
        }

        @Override
        public RoomAttributes[] newArray(int size) {
            return new RoomAttributes[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(attributes);
    }

    public List<Attributes> getAttributes() {
        return attributes;
    }

    public String getId() {
        return id;
    }
}
