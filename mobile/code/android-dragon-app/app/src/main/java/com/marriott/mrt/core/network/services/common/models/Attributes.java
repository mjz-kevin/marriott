package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

public class Attributes extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("description")
    private String description;

    @SerializedName("category")
    private Type category;

    protected Attributes(Parcel in) {
        id = in.readString();
        description = in.readString();
        category = in.readParcelable(Type.class.getClassLoader());
    }

    public static final Creator<Attributes> CREATOR = new Creator<Attributes>() {
        @Override
        public Attributes createFromParcel(Parcel in) {
            return new Attributes(in);
        }

        @Override
        public Attributes[] newArray(int size) {
            return new Attributes[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(id);
        parcel.writeString(description);
        parcel.writeParcelable(category, i);
    }

    public String getDescription() {
        return description;
    }

    public Type getCategory() {
        return category;
    }

    public String getId() {
        return id;
    }
}
