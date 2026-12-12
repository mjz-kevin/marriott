package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.List;

/**
 * Created by jmcbride on 8/8/16.
 */
public class Sort extends GsonObject implements Parcelable {

    @SerializedName("code")
    private List<String> code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    protected Sort(Parcel in) {
        in.readList(code, String.class.getClassLoader());
        description = in.readString();
        lookup = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeList(code);
        parcel.writeString(description);
        parcel.writeString(lookup);
    }

    public static final Creator<Sort> CREATOR = new Creator<Sort>() {
        @Override
        public Sort createFromParcel(Parcel in) {
            return new Sort(in);
        }

        @Override
        public Sort[] newArray(int size) {
            return new Sort[size];
        }
    };

    public List<String> getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }
}
