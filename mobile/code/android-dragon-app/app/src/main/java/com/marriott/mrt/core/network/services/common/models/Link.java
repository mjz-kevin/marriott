package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 7/20/16.
 */
public class Link extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("rel")
    private String rel;

    public Link(String id, String rel) {
        this.id = id;
        this.rel = rel;
    }

    protected Link(Parcel in) {
        id = in.readString();
        rel = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(rel);
    }

    public static final Creator<Link> CREATOR = new Creator<Link>() {
        @Override
        public Link createFromParcel(Parcel in) {
            return new Link(in);
        }

        @Override
        public Link[] newArray(int size) {
            return new Link[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getRel() {
        return rel;
    }
}
