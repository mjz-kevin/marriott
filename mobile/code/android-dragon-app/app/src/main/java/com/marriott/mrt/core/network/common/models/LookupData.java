package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/14/16.
 */
public class LookupData extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("label")
    private String label;

    @SerializedName("description")
    private String description;

    protected LookupData(Parcel in) {
        this.code = in.readString();
        this.label = in.readString();
        this.description = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(label);
        dest.writeString(description);
    }

    public static final Creator<LookupData> CREATOR = new Creator<LookupData>() {
        @Override
        public LookupData createFromParcel(Parcel in) {
            return new LookupData(in);
        }

        @Override
        public LookupData[] newArray(int size) {
            return new LookupData[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLabel() {
        return label;
    }
}
