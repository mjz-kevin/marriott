package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/1/16.
 */
public class LookupType extends IncludeResponse implements Parcelable {

    @SerializedName("label")
    private String label;

    @SerializedName("data")
    private List<Data> data;

    protected LookupType(Parcel in) {
        super(in);
        // initialize IncludeResponse Lists
        data = new ArrayList<>();

        label = in.readString();
        in.readList(data, Data.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        super.writeToParcel(parcel, flags);
        parcel.writeString(label);
        parcel.writeList(data);
    }

    public static final Creator<LookupType> CREATOR = new Creator<LookupType>() {
        @Override
        public LookupType createFromParcel(Parcel in) {
            return new LookupType(in);
        }

        @Override
        public LookupType[] newArray(int size) {
            return new LookupType[size];
        }
    };

    public String getLabel() {
        return label;
    }

    public List<Data> getData() {
        return data;
    }
}
