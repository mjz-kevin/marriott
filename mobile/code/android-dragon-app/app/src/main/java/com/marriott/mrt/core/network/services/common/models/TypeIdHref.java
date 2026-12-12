package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 7/21/16.
 */
public class TypeIdHref extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String hRef;

    public TypeIdHref(String id) {
        this.id = id;
    }

    protected TypeIdHref(Parcel in) {
        this.id = in.readString();
        this.hRef = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(hRef);
    }

    public static final Creator<TypeIdHref> CREATOR = new Creator<TypeIdHref>() {
        @Override
        public TypeIdHref createFromParcel(Parcel in) {
            return new TypeIdHref(in);
        }

        @Override
        public TypeIdHref[] newArray(int size) {
            return new TypeIdHref[size];
        }
    };

    public String getId() {
        return id;
    }

    public String gethRef() {
        return hRef;
    }
}
